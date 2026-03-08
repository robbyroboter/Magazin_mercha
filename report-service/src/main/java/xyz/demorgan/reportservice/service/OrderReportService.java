package xyz.demorgan.reportservice.service;

import feign.FeignException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import xyz.demorgan.reportservice.client.PaymentReceiptClient;
import xyz.demorgan.reportservice.client.ProductCatalogClient;
import xyz.demorgan.reportservice.client.ProductOrderClient;
import xyz.demorgan.reportservice.client.ProductStockClient;
import xyz.demorgan.reportservice.dto.*;
import xyz.demorgan.reportservice.exception.ExternalServiceException;
import xyz.demorgan.reportservice.exception.InvalidRequestException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class OrderReportService {

    private static final int PRODUCT_REQUEST_CHUNK_SIZE = 100;
    private static final String UNKNOWN_CATEGORY = "UNDEFINED";
    private static final String INF_VALUE = "INF";

    private final ProductOrderClient productOrderClient;
    private final ProductCatalogClient productCatalogClient;
    private final ProductStockClient productStockClient;
    private final PaymentReceiptClient paymentReceiptClient;
    private final int pageSize;

    public OrderReportService(ProductOrderClient productOrderClient,
                              ProductCatalogClient productCatalogClient,
                              ProductStockClient productStockClient,
                              PaymentReceiptClient paymentReceiptClient,
                              @Value("${report-service.orders.page-size:200}") int pageSize) {
        this.productOrderClient = productOrderClient;
        this.productCatalogClient = productCatalogClient;
        this.productStockClient = productStockClient;
        this.paymentReceiptClient = paymentReceiptClient;
        this.pageSize = pageSize;
    }

    public OrderRevenueReportDto getTotalRevenueReport(String authorizationHeader) {
        validateAuthorization(authorizationHeader);

        long totalOrders = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (OrderDto order : loadAllOrders(authorizationHeader)) {
            totalOrders++;
            totalRevenue = totalRevenue.add(toMoney(order.cost()));
        }

        return new OrderRevenueReportDto(totalOrders, totalRevenue.setScale(2, RoundingMode.HALF_UP));
    }

    public byte[] buildTotalRevenueExcel(String authorizationHeader) {
        OrderRevenueReportDto report = getTotalRevenueReport(authorizationHeader);

        List<String> headers = List.of("Metric", "Value");
        List<List<Object>> rows = new ArrayList<>();
        rows.add(List.of("Orders count", report.ordersCount()));
        rows.add(List.of("Total revenue", report.totalRevenue()));

        return buildExcel("Total Revenue", headers, rows);
    }

    public TableReportDto getCategoryAnalysisReportData(String authorizationHeader) {
        return toTableReport(buildCategoryAnalysisExcel(authorizationHeader));
    }

    public byte[] buildCategoryAnalysisExcel(String authorizationHeader) {
        validateAuthorization(authorizationHeader);

        List<OrderDto> orders = loadAllOrders(authorizationHeader);
        Map<UUID, ProductDto> productById = loadProductsByIds(extractProductIdsFromOrders(orders));

        Map<String, CategoryStats> statsByCategory = new HashMap<>();
        for (OrderDto order : orders) {
            if (order.items() == null) {
                continue;
            }
            for (OrderItemDto item : order.items()) {
                if (item == null || item.productId() == null) {
                    continue;
                }

                ProductDto product = productById.get(item.productId());
                String category = normalizeCategory(product == null ? null : product.category());

                long quantity = Math.max(item.quantity() == null ? 0 : item.quantity(), 0);
                BigDecimal revenue = toMoney(product == null ? null : product.price())
                        .multiply(BigDecimal.valueOf(quantity));

                CategoryStats stats = statsByCategory.computeIfAbsent(category, ignored -> new CategoryStats());
                stats.quantity += quantity;
                stats.revenue = stats.revenue.add(revenue);
            }
        }

        List<Map.Entry<String, CategoryStats>> sorted = new ArrayList<>(statsByCategory.entrySet());
        sorted.sort((a, b) -> b.getValue().revenue.compareTo(a.getValue().revenue));

        List<String> headers = List.of("Category", "Sold quantity", "Revenue");
        List<List<Object>> rows = new ArrayList<>();

        for (Map.Entry<String, CategoryStats> entry : sorted) {
            rows.add(List.of(entry.getKey(), entry.getValue().quantity, entry.getValue().revenue));
        }

        return buildExcel("Category Analysis", headers, rows);
    }

    public TableReportDto getTopProductsReportData(String authorizationHeader, int requestedLimit) {
        return toTableReport(buildTopProductsExcel(authorizationHeader, requestedLimit));
    }

    public byte[] buildTopProductsExcel(String authorizationHeader, int requestedLimit) {
        validateAuthorization(authorizationHeader);

        int limit = Math.max(10, Math.min(requestedLimit, 15));

        List<OrderDto> orders = loadAllOrders(authorizationHeader);
        Map<UUID, ProductDto> productById = loadProductsByIds(extractProductIdsFromOrders(orders));

        Map<UUID, ProductStats> statsByProduct = new HashMap<>();
        for (OrderDto order : orders) {
            if (order.items() == null) {
                continue;
            }

            for (OrderItemDto item : order.items()) {
                if (item == null || item.productId() == null) {
                    continue;
                }

                ProductDto product = productById.get(item.productId());
                long quantity = Math.max(item.quantity() == null ? 0 : item.quantity(), 0);
                BigDecimal revenue = toMoney(product == null ? null : product.price())
                        .multiply(BigDecimal.valueOf(quantity));

                ProductStats stats = statsByProduct.computeIfAbsent(item.productId(), ignored -> new ProductStats());
                stats.quantity += quantity;
                stats.revenue = stats.revenue.add(revenue);
            }
        }

        List<Map.Entry<UUID, ProductStats>> sorted = new ArrayList<>(statsByProduct.entrySet());
        sorted.sort((a, b) -> {
            int byQuantity = Long.compare(b.getValue().quantity, a.getValue().quantity);
            if (byQuantity != 0) {
                return byQuantity;
            }
            return b.getValue().revenue.compareTo(a.getValue().revenue);
        });

        List<String> headers = List.of("Rank", "Product ID", "Product name", "Category", "Sold quantity", "Revenue");
        List<List<Object>> rows = new ArrayList<>();

        int rank = 1;
        for (Map.Entry<UUID, ProductStats> entry : sorted.stream().limit(limit).toList()) {
            ProductDto product = productById.get(entry.getKey());
            rows.add(List.of(
                    rank++,
                    entry.getKey().toString(),
                    product == null ? "UNKNOWN" : safeText(product.name(), "UNKNOWN"),
                    product == null ? UNKNOWN_CATEGORY : normalizeCategory(product.category()),
                    entry.getValue().quantity,
                    entry.getValue().revenue
            ));
        }

        return buildExcel("Top Products", headers, rows);
    }

    public TableReportDto getLowTurnoverReportData(String authorizationHeader, int daysThreshold) {
        return toTableReport(buildLowTurnoverExcel(authorizationHeader, daysThreshold));
    }

    public byte[] buildLowTurnoverExcel(String authorizationHeader, int daysThreshold) {
        validateAuthorization(authorizationHeader);

        if (daysThreshold <= 0) {
            throw new InvalidRequestException("days must be greater than 0");
        }

        List<OrderDto> orders = loadAllOrders(authorizationHeader);
        List<ReceiptDto> receipts = loadAllReceipts(authorizationHeader);
        List<StockItemDto> stockItems = loadAllStockItems();

        Map<UUID, LocalDateTime> orderDateByOrderId = buildOrderDateMap(receipts);

        Map<UUID, Long> stockByProductId = buildStockByProduct(stockItems);
        Map<UUID, ProductDto> stockProductById = extractProductsFromStock(stockItems);

        Map<UUID, LocalDateTime> lastSaleByProductId = new HashMap<>();
        Set<UUID> orderedProductIds = new HashSet<>();

        for (OrderDto order : orders) {
            if (order == null || order.id() == null || order.items() == null) {
                continue;
            }

            LocalDateTime orderDate = orderDateByOrderId.get(order.id());
            if (orderDate == null) {
                continue;
            }

            for (OrderItemDto item : order.items()) {
                if (item == null || item.productId() == null) {
                    continue;
                }

                orderedProductIds.add(item.productId());
                lastSaleByProductId.merge(item.productId(), orderDate,
                        (left, right) -> right.isAfter(left) ? right : left);
            }
        }

        Set<UUID> allProductIds = new HashSet<>(stockByProductId.keySet());
        allProductIds.addAll(orderedProductIds);
        Map<UUID, ProductDto> productById = loadProductsByIds(allProductIds);

        LocalDate today = LocalDate.now();
        LocalDateTime thresholdDateTime = LocalDateTime.now().minusDays(daysThreshold);

        List<LowTurnoverRow> lowTurnoverRows = new ArrayList<>();

        for (Map.Entry<UUID, Long> stockEntry : stockByProductId.entrySet()) {
            UUID productId = stockEntry.getKey();
            LocalDateTime lastSale = lastSaleByProductId.get(productId);

            if (lastSale != null && !lastSale.isBefore(thresholdDateTime)) {
                continue;
            }

            ProductDto product = productById.get(productId);
            if (product == null) {
                product = stockProductById.get(productId);
            }

            String daysSinceLastSale = lastSale == null
                    ? "never sold"
                    : String.valueOf(ChronoUnit.DAYS.between(lastSale.toLocalDate(), today));

            lowTurnoverRows.add(new LowTurnoverRow(
                    productId,
                    product == null ? "UNKNOWN" : safeText(product.name(), "UNKNOWN"),
                    product == null ? UNKNOWN_CATEGORY : normalizeCategory(product.category()),
                    stockEntry.getValue(),
                    lastSale,
                    daysSinceLastSale
            ));
        }

        lowTurnoverRows.sort((a, b) -> {
            if (a.lastSale == null && b.lastSale == null) {
                return 0;
            }
            if (a.lastSale == null) {
                return -1;
            }
            if (b.lastSale == null) {
                return 1;
            }
            return a.lastSale.compareTo(b.lastSale);
        });

        List<String> headers = List.of(
                "Product ID",
                "Product name",
                "Category",
                "Stock quantity",
                "Last sale date",
                "Days since last sale",
                "Threshold (days)"
        );

        List<List<Object>> rows = new ArrayList<>();
        for (LowTurnoverRow row : lowTurnoverRows) {
            rows.add(List.of(
                    row.productId.toString(),
                    row.productName,
                    row.category,
                    row.stockQuantity,
                    row.lastSale == null ? "-" : row.lastSale,
                    row.daysSinceLastSale,
                    daysThreshold
            ));
        }

        return buildExcel("Low Turnover", headers, rows);
    }

    public TableReportDto getAverageCheckBasketDynamicsReportData(String authorizationHeader,
                                                                  LocalDate from,
                                                                  LocalDate to,
                                                                  PeriodGranularity granularity) {
        return toTableReport(buildAverageCheckBasketDynamicsExcel(authorizationHeader, from, to, granularity));
    }

    public byte[] buildAverageCheckBasketDynamicsExcel(String authorizationHeader,
                                                       LocalDate from,
                                                       LocalDate to,
                                                       PeriodGranularity granularity) {
        validateAuthorization(authorizationHeader);

        if (from.isAfter(to)) {
            throw new InvalidRequestException("from date must be before or equal to to date");
        }

        List<OrderDto> orders = loadAllOrders(authorizationHeader);
        List<ReceiptDto> receipts = loadAllReceipts(authorizationHeader);

        Map<UUID, OrderDto> orderById = new HashMap<>();
        for (OrderDto order : orders) {
            if (order != null && order.id() != null) {
                orderById.put(order.id(), order);
            }
        }

        Map<BasketDynamicsKey, BasketDynamicsStats> statsByKey = new HashMap<>();

        for (ReceiptDto receipt : receipts) {
            if (receipt == null || receipt.orderId() == null || receipt.orderDate() == null) {
                continue;
            }

            LocalDate orderDay = receipt.orderDate().toLocalDate();
            if (orderDay.isBefore(from) || orderDay.isAfter(to)) {
                continue;
            }

            OrderDto order = orderById.get(receipt.orderId());
            if (order == null) {
                continue;
            }

            long totalItems = 0;
            Set<UUID> distinctSku = new HashSet<>();

            if (order.items() != null) {
                for (OrderItemDto item : order.items()) {
                    if (item == null) {
                        continue;
                    }
                    long qty = Math.max(item.quantity() == null ? 0 : item.quantity(), 0);
                    totalItems += qty;
                    if (item.productId() != null) {
                        distinctSku.add(item.productId());
                    }
                }
            }

            String bucket = resolveBasketBucket(totalItems);
            LocalDate periodBucket = normalizePeriod(orderDay, granularity);

            BasketDynamicsKey key = new BasketDynamicsKey(periodBucket, bucket);
            BasketDynamicsStats stats = statsByKey.computeIfAbsent(key, ignored -> new BasketDynamicsStats());

            stats.ordersCount += 1;
            stats.totalRevenue = stats.totalRevenue.add(toMoney(order.cost()));
            stats.totalItems += totalItems;
            stats.totalDistinctSku += distinctSku.size();
        }

        List<Map.Entry<BasketDynamicsKey, BasketDynamicsStats>> sorted = new ArrayList<>(statsByKey.entrySet());
        sorted.sort((a, b) -> {
            int byPeriod = a.getKey().period.compareTo(b.getKey().period);
            if (byPeriod != 0) {
                return byPeriod;
            }
            return Integer.compare(bucketOrder(a.getKey().bucket), bucketOrder(b.getKey().bucket));
        });

        List<String> headers = List.of(
                "Period",
                "Basket segment",
                "Orders count",
                "Average check",
                "Avg items per order",
                "Avg distinct SKU per order"
        );

        List<List<Object>> rows = new ArrayList<>();

        for (Map.Entry<BasketDynamicsKey, BasketDynamicsStats> entry : sorted) {
            BasketDynamicsStats stats = entry.getValue();
            if (stats.ordersCount == 0) {
                continue;
            }

            BigDecimal ordersCount = BigDecimal.valueOf(stats.ordersCount);
            BigDecimal avgCheck = stats.totalRevenue.divide(ordersCount, 2, RoundingMode.HALF_UP);
            BigDecimal avgItems = BigDecimal.valueOf(stats.totalItems).divide(ordersCount, 2, RoundingMode.HALF_UP);
            BigDecimal avgDistinct = BigDecimal.valueOf(stats.totalDistinctSku).divide(ordersCount, 2, RoundingMode.HALF_UP);

            rows.add(List.of(
                    entry.getKey().period,
                    entry.getKey().bucket,
                    stats.ordersCount,
                    avgCheck,
                    avgItems,
                    avgDistinct
            ));
        }

        return buildExcel("Avg Check Basket Dynamics", headers, rows);
    }

    public TableReportDto getCrossSellIndexReportData(String authorizationHeader, int topLimit) {
        return toTableReport(buildCrossSellIndexExcel(authorizationHeader, topLimit));
    }

    public byte[] buildCrossSellIndexExcel(String authorizationHeader, int topLimit) {
        validateAuthorization(authorizationHeader);

        int top = Math.max(5, Math.min(topLimit, 50));

        List<OrderDto> orders = loadAllOrders(authorizationHeader);
        Map<UUID, ProductDto> productById = loadProductsByIds(extractProductIdsFromOrders(orders));

        long totalOrders = orders.size();
        long ordersWith2Sku = 0;
        long ordersWith2Categories = 0;

        Map<String, Long> skuPairCount = new HashMap<>();
        Map<String, Long> categoryPairCount = new HashMap<>();

        for (OrderDto order : orders) {
            if (order == null || order.items() == null) {
                continue;
            }

            Set<String> skuSet = new TreeSet<>();
            Set<String> categorySet = new TreeSet<>();

            for (OrderItemDto item : order.items()) {
                if (item == null || item.productId() == null) {
                    continue;
                }

                skuSet.add(item.productId().toString());
                ProductDto product = productById.get(item.productId());
                categorySet.add(normalizeCategory(product == null ? null : product.category()));
            }

            if (skuSet.size() >= 2) {
                ordersWith2Sku++;
            }
            if (categorySet.size() >= 2) {
                ordersWith2Categories++;
            }

            countPairs(skuSet, skuPairCount);
            countPairs(categorySet, categoryPairCount);
        }

        BigDecimal shareOrders2Sku = percent(ordersWith2Sku, totalOrders);
        BigDecimal shareOrders2Categories = percent(ordersWith2Categories, totalOrders);

        List<String> headers = List.of("Section", "Key", "Value", "Extra");
        List<List<Object>> rows = new ArrayList<>();

        rows.add(List.of("SUMMARY", "Orders analyzed", totalOrders, ""));
        rows.add(List.of("SUMMARY", "Orders with 2+ SKU", ordersWith2Sku, shareOrders2Sku + "%"));
        rows.add(List.of("SUMMARY", "Orders with 2+ categories", ordersWith2Categories, shareOrders2Categories + "%"));
        rows.add(List.of("", "", "", ""));

        rows.add(List.of("TOP SKU PAIRS", "Pair", "Orders count", ""));
        appendTopPairsRows(rows, skuPairCount, top, "TOP SKU PAIRS");
        rows.add(List.of("", "", "", ""));

        rows.add(List.of("TOP CATEGORY PAIRS", "Pair", "Orders count", ""));
        appendTopPairsRows(rows, categoryPairCount, top, "TOP CATEGORY PAIRS");

        return buildExcel("Cross Sell Index", headers, rows);
    }

    public TableReportDto getAbcRevenueReportData(String authorizationHeader) {
        return toTableReport(buildAbcRevenueExcel(authorizationHeader));
    }

    public byte[] buildAbcRevenueExcel(String authorizationHeader) {
        validateAuthorization(authorizationHeader);

        List<OrderDto> orders = loadAllOrders(authorizationHeader);
        Map<UUID, ProductDto> productById = loadProductsByIds(extractProductIdsFromOrders(orders));

        Map<UUID, ProductStats> statsByProduct = new HashMap<>();
        for (OrderDto order : orders) {
            if (order == null || order.items() == null) {
                continue;
            }

            for (OrderItemDto item : order.items()) {
                if (item == null || item.productId() == null) {
                    continue;
                }

                ProductDto product = productById.get(item.productId());
                long quantity = Math.max(item.quantity() == null ? 0 : item.quantity(), 0);
                BigDecimal revenue = toMoney(product == null ? null : product.price())
                        .multiply(BigDecimal.valueOf(quantity));

                ProductStats stats = statsByProduct.computeIfAbsent(item.productId(), ignored -> new ProductStats());
                stats.quantity += quantity;
                stats.revenue = stats.revenue.add(revenue);
            }
        }

        List<Map.Entry<UUID, ProductStats>> sorted = new ArrayList<>(statsByProduct.entrySet());
        sorted.sort((a, b) -> b.getValue().revenue.compareTo(a.getValue().revenue));

        BigDecimal totalRevenue = BigDecimal.ZERO;
        for (Map.Entry<UUID, ProductStats> entry : sorted) {
            totalRevenue = totalRevenue.add(entry.getValue().revenue);
        }

        List<String> headers = List.of(
                "Product ID",
                "Product name",
                "Category",
                "Sold quantity",
                "Revenue",
                "Revenue share %",
                "Cumulative share %",
                "ABC class"
        );

        List<List<Object>> rows = new ArrayList<>();
        BigDecimal cumulative = BigDecimal.ZERO;

        for (Map.Entry<UUID, ProductStats> entry : sorted) {
            ProductStats stats = entry.getValue();
            ProductDto product = productById.get(entry.getKey());

            BigDecimal share = totalRevenue.signum() == 0
                    ? BigDecimal.ZERO
                    : stats.revenue.multiply(BigDecimal.valueOf(100)).divide(totalRevenue, 2, RoundingMode.HALF_UP);

            cumulative = cumulative.add(share).setScale(2, RoundingMode.HALF_UP);
            String abcClass = resolveAbcClass(cumulative);

            rows.add(List.of(
                    entry.getKey().toString(),
                    product == null ? "UNKNOWN" : safeText(product.name(), "UNKNOWN"),
                    product == null ? UNKNOWN_CATEGORY : normalizeCategory(product.category()),
                    stats.quantity,
                    stats.revenue,
                    share,
                    cumulative,
                    abcClass
            ));
        }

        return buildExcel("ABC Revenue", headers, rows);
    }

    public TableReportDto getStockCoverageReportData(String authorizationHeader,
                                                     LocalDate from,
                                                     LocalDate to) {
        return toTableReport(buildStockCoverageExcel(authorizationHeader, from, to));
    }

    public byte[] buildStockCoverageExcel(String authorizationHeader,
                                         LocalDate from,
                                         LocalDate to) {
        validateAuthorization(authorizationHeader);

        if (from.isAfter(to)) {
            throw new InvalidRequestException("from date must be before or equal to to date");
        }

        List<OrderDto> orders = loadAllOrders(authorizationHeader);
        List<ReceiptDto> receipts = loadAllReceipts(authorizationHeader);
        List<StockItemDto> stockItems = loadAllStockItems();

        Map<UUID, OrderDto> orderById = new HashMap<>();
        for (OrderDto order : orders) {
            if (order != null && order.id() != null) {
                orderById.put(order.id(), order);
            }
        }

        Map<UUID, Long> soldQtyByProduct = new HashMap<>();
        for (ReceiptDto receipt : receipts) {
            if (receipt == null || receipt.orderDate() == null || receipt.orderId() == null) {
                continue;
            }

            LocalDate orderDate = receipt.orderDate().toLocalDate();
            if (orderDate.isBefore(from) || orderDate.isAfter(to)) {
                continue;
            }

            OrderDto order = orderById.get(receipt.orderId());
            if (order == null || order.items() == null) {
                continue;
            }

            for (OrderItemDto item : order.items()) {
                if (item == null || item.productId() == null) {
                    continue;
                }
                long qty = Math.max(item.quantity() == null ? 0 : item.quantity(), 0);
                soldQtyByProduct.merge(item.productId(), qty, Long::sum);
            }
        }

        Map<UUID, Long> stockByProduct = buildStockByProduct(stockItems);
        Map<UUID, ProductDto> stockProductById = extractProductsFromStock(stockItems);

        Set<UUID> allProductIds = new HashSet<>(stockByProduct.keySet());
        allProductIds.addAll(soldQtyByProduct.keySet());
        Map<UUID, ProductDto> productById = loadProductsByIds(allProductIds);

        long days = ChronoUnit.DAYS.between(from, to) + 1;
        if (days <= 0) {
            throw new InvalidRequestException("period must include at least one day");
        }

        List<String> headers = List.of(
                "Product ID",
                "Product name",
                "Category",
                "Stock quantity",
                "Sold quantity (period)",
                "Avg daily sales",
                "Days of supply",
                "Risk",
                "Period from",
                "Period to"
        );

        List<List<Object>> rows = new ArrayList<>();

        for (UUID productId : allProductIds) {
            long stockQty = stockByProduct.getOrDefault(productId, 0L);
            long soldQty = soldQtyByProduct.getOrDefault(productId, 0L);

            BigDecimal avgDailySales = BigDecimal.valueOf(soldQty)
                    .divide(BigDecimal.valueOf(days), 4, RoundingMode.HALF_UP);

            String daysOfSupply;
            String risk;

            if (stockQty <= 0) {
                daysOfSupply = "0";
                risk = "OUT_OF_STOCK";
            } else if (avgDailySales.signum() == 0) {
                daysOfSupply = INF_VALUE;
                risk = "NO_SALES_STOCK";
            } else {
                BigDecimal dos = BigDecimal.valueOf(stockQty)
                        .divide(avgDailySales, 1, RoundingMode.HALF_UP);
                daysOfSupply = dos.toString();
                risk = resolveStockRisk(dos);
            }

            ProductDto product = productById.get(productId);
            if (product == null) {
                product = stockProductById.get(productId);
            }

            rows.add(List.of(
                    productId.toString(),
                    product == null ? "UNKNOWN" : safeText(product.name(), "UNKNOWN"),
                    product == null ? UNKNOWN_CATEGORY : normalizeCategory(product.category()),
                    stockQty,
                    soldQty,
                    avgDailySales,
                    daysOfSupply,
                    risk,
                    from,
                    to
            ));
        }

        rows.sort(Comparator.comparing(o -> o.get(0).toString()));

        return buildExcel("Stock Coverage", headers, rows);
    }

    private TableReportDto toTableReport(byte[] excelBytes) {
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(excelBytes))) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            Row headerRow = sheet.getRow(0);
            int columns = headerRow == null ? 0 : headerRow.getLastCellNum();

            List<String> headers = new ArrayList<>();
            for (int i = 0; i < columns; i++) {
                Cell cell = headerRow.getCell(i);
                headers.add(cell == null ? "" : formatter.formatCellValue(cell));
            }

            List<List<String>> rows = new ArrayList<>();
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    continue;
                }

                List<String> values = new ArrayList<>();
                boolean hasNonEmpty = false;
                for (int col = 0; col < columns; col++) {
                    Cell cell = row.getCell(col);
                    String value = cell == null ? "" : formatter.formatCellValue(cell);
                    if (!value.isBlank()) {
                        hasNonEmpty = true;
                    }
                    values.add(value);
                }

                if (hasNonEmpty) {
                    rows.add(values);
                }
            }

            return new TableReportDto(sheet.getSheetName(), headers, rows);
        } catch (IOException ex) {
            throw new ExternalServiceException("Failed to parse report data", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void validateAuthorization(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new InvalidRequestException("Authorization header is required to fetch secured source data");
        }
    }

    private List<OrderDto> loadAllOrders(String authorizationHeader) {
        List<OrderDto> orders = new ArrayList<>();
        int pageNumber = 0;
        int totalPages = 1;

        do {
            OrdersPageResponse page = fetchOrdersPage(authorizationHeader, pageNumber);
            List<OrderDto> content = page.content() == null ? List.of() : page.content();
            orders.addAll(content);
            totalPages = resolveTotalPages(page.page(), pageNumber, content.size());
            pageNumber++;
        } while (pageNumber < totalPages);

        return orders;
    }

    private List<ReceiptDto> loadAllReceipts(String authorizationHeader) {
        List<ReceiptDto> receipts = new ArrayList<>();
        int pageNumber = 0;
        int totalPages = 1;

        do {
            ReceiptsPageResponse page = fetchReceiptsPage(authorizationHeader, pageNumber);
            List<ReceiptDto> content = page.content() == null ? List.of() : page.content();
            receipts.addAll(content);
            totalPages = resolveTotalPages(page.page(), pageNumber, content.size());
            pageNumber++;
        } while (pageNumber < totalPages);

        return receipts;
    }

    private List<StockItemDto> loadAllStockItems() {
        List<StockItemDto> stockItems = new ArrayList<>();
        int pageNumber = 0;
        int totalPages = 1;

        do {
            StockItemsPageResponse page = fetchStockItemsPage(pageNumber);
            List<StockItemDto> content = page.content() == null ? List.of() : page.content();
            stockItems.addAll(content);
            totalPages = resolveTotalPages(page.page(), pageNumber, content.size());
            pageNumber++;
        } while (pageNumber < totalPages);

        return stockItems;
    }

    private int resolveTotalPages(PageMetadata metadata, int currentPage, int contentSize) {
        if (metadata != null) {
            return Math.max(metadata.totalPages(), 1);
        }
        return contentSize == 0 ? currentPage + 1 : currentPage + 2;
    }

    private Set<UUID> extractProductIdsFromOrders(List<OrderDto> orders) {
        Set<UUID> productIds = new HashSet<>();
        for (OrderDto order : orders) {
            if (order == null || order.items() == null) {
                continue;
            }
            for (OrderItemDto item : order.items()) {
                if (item != null && item.productId() != null) {
                    productIds.add(item.productId());
                }
            }
        }
        return productIds;
    }

    private Map<UUID, ProductDto> loadProductsByIds(Set<UUID> productIds) {
        if (productIds.isEmpty()) {
            return Map.of();
        }

        List<UUID> ids = new ArrayList<>(productIds);
        Map<UUID, ProductDto> productById = new HashMap<>();

        for (int i = 0; i < ids.size(); i += PRODUCT_REQUEST_CHUNK_SIZE) {
            int toIndex = Math.min(i + PRODUCT_REQUEST_CHUNK_SIZE, ids.size());
            List<UUID> chunk = ids.subList(i, toIndex);

            try {
                List<ProductDto> products = productCatalogClient.getProductsByIds(chunk);
                if (products == null) {
                    continue;
                }
                for (ProductDto product : products) {
                    if (product != null && product.id() != null) {
                        productById.put(product.id(), product);
                    }
                }
            } catch (FeignException ex) {
                throw new ExternalServiceException("Failed to fetch products from product-service: HTTP " + ex.status(), HttpStatus.BAD_GATEWAY);
            }
        }

        return productById;
    }

    private Map<UUID, LocalDateTime> buildOrderDateMap(List<ReceiptDto> receipts) {
        Map<UUID, LocalDateTime> orderDateByOrderId = new HashMap<>();
        for (ReceiptDto receipt : receipts) {
            if (receipt == null || receipt.orderId() == null || receipt.orderDate() == null) {
                continue;
            }
            orderDateByOrderId.merge(receipt.orderId(), receipt.orderDate(),
                    (left, right) -> right.isAfter(left) ? right : left);
        }
        return orderDateByOrderId;
    }

    private Map<UUID, Long> buildStockByProduct(List<StockItemDto> stockItems) {
        Map<UUID, Long> stockByProductId = new HashMap<>();

        for (StockItemDto stockItem : stockItems) {
            if (stockItem == null || stockItem.productId() == null || stockItem.quantity() == null) {
                continue;
            }
            if (stockItem.quantity() <= 0) {
                continue;
            }
            stockByProductId.merge(stockItem.productId(), stockItem.quantity(), Long::sum);
        }

        return stockByProductId;
    }

    private Map<UUID, ProductDto> extractProductsFromStock(List<StockItemDto> stockItems) {
        Map<UUID, ProductDto> stockProductById = new HashMap<>();

        for (StockItemDto stockItem : stockItems) {
            if (stockItem == null || stockItem.productId() == null || stockItem.product() == null) {
                continue;
            }
            stockProductById.putIfAbsent(stockItem.productId(), stockItem.product());
        }

        return stockProductById;
    }

    private String resolveBasketBucket(long totalItems) {
        if (totalItems <= 1) {
            return "1 item";
        }
        if (totalItems <= 3) {
            return "2-3 items";
        }
        return "4+ items";
    }

    private int bucketOrder(String bucket) {
        return switch (bucket) {
            case "1 item" -> 1;
            case "2-3 items" -> 2;
            case "4+ items" -> 3;
            default -> 99;
        };
    }

    private void countPairs(Set<String> values, Map<String, Long> counter) {
        List<String> sorted = new ArrayList<>(values);
        Collections.sort(sorted);

        for (int i = 0; i < sorted.size(); i++) {
            for (int j = i + 1; j < sorted.size(); j++) {
                String key = sorted.get(i) + " + " + sorted.get(j);
                counter.merge(key, 1L, Long::sum);
            }
        }
    }

    private void appendTopPairsRows(List<List<Object>> rows, Map<String, Long> pairs, int top, String section) {
        List<Map.Entry<String, Long>> sorted = new ArrayList<>(pairs.entrySet());
        sorted.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));

        int rank = 1;
        for (Map.Entry<String, Long> entry : sorted.stream().limit(top).toList()) {
            rows.add(List.of(section, rank + ". " + entry.getKey(), entry.getValue(), ""));
            rank++;
        }
    }

    private BigDecimal percent(long part, long total) {
        if (total <= 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(part)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    private String resolveAbcClass(BigDecimal cumulativeShare) {
        if (cumulativeShare.compareTo(BigDecimal.valueOf(80)) <= 0) {
            return "A";
        }
        if (cumulativeShare.compareTo(BigDecimal.valueOf(95)) <= 0) {
            return "B";
        }
        return "C";
    }

    private String resolveStockRisk(BigDecimal daysOfSupply) {
        if (daysOfSupply.compareTo(BigDecimal.valueOf(14)) < 0) {
            return "LOW_STOCK";
        }
        if (daysOfSupply.compareTo(BigDecimal.valueOf(90)) <= 0) {
            return "OK";
        }
        return "OVERSTOCK";
    }

    private LocalDate normalizePeriod(LocalDate date, PeriodGranularity granularity) {
        return switch (granularity) {
            case DAY -> date;
            case WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> date.withDayOfMonth(1);
        };
    }

    private OrdersPageResponse fetchOrdersPage(String authorizationHeader, int pageNumber) {
        try {
            return productOrderClient.getOrders(authorizationHeader, pageNumber, pageSize);
        } catch (FeignException.Unauthorized ex) {
            throw new ExternalServiceException("Unauthorized in product-service. Pass a valid Authorization header.", HttpStatus.UNAUTHORIZED);
        } catch (FeignException.Forbidden ex) {
            throw new ExternalServiceException("Access denied in product-service", HttpStatus.FORBIDDEN);
        } catch (FeignException ex) {
            throw new ExternalServiceException("Failed to fetch orders from product-service: HTTP " + ex.status(), HttpStatus.BAD_GATEWAY);
        }
    }

    private ReceiptsPageResponse fetchReceiptsPage(String authorizationHeader, int pageNumber) {
        try {
            return paymentReceiptClient.getReceipts(authorizationHeader, pageNumber, pageSize);
        } catch (FeignException.Unauthorized ex) {
            throw new ExternalServiceException("Unauthorized in payment-service. Pass a valid Authorization header.", HttpStatus.UNAUTHORIZED);
        } catch (FeignException.Forbidden ex) {
            throw new ExternalServiceException("Access denied in payment-service", HttpStatus.FORBIDDEN);
        } catch (FeignException ex) {
            throw new ExternalServiceException("Failed to fetch receipts from payment-service: HTTP " + ex.status(), HttpStatus.BAD_GATEWAY);
        }
    }

    private StockItemsPageResponse fetchStockItemsPage(int pageNumber) {
        try {
            return productStockClient.getStockItems(pageNumber, pageSize);
        } catch (FeignException ex) {
            throw new ExternalServiceException("Failed to fetch stock items from product-service: HTTP " + ex.status(), HttpStatus.BAD_GATEWAY);
        }
    }

    private byte[] buildExcel(String sheetName, List<String> headers, List<List<Object>> rows) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(sheetName);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            CellStyle decimalStyle = workbook.createCellStyle();
            DataFormat dataFormat = workbook.createDataFormat();
            decimalStyle.setDataFormat(dataFormat.getFormat("#,##0.00"));

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell headerCell = headerRow.createCell(i);
                headerCell.setCellValue(headers.get(i));
                headerCell.setCellStyle(headerStyle);
            }

            int rowNumber = 1;
            for (List<Object> rowData : rows) {
                Row row = sheet.createRow(rowNumber++);
                for (int col = 0; col < rowData.size(); col++) {
                    Cell cell = row.createCell(col);
                    Object value = rowData.get(col);
                    writeCellValue(cell, value, decimalStyle);
                }
            }

            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException ex) {
            throw new ExternalServiceException("Failed to build Excel report", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void writeCellValue(Cell cell, Object value, CellStyle decimalStyle) {
        if (value == null) {
            cell.setCellValue("");
            return;
        }

        if (value instanceof Integer intValue) {
            cell.setCellValue(intValue);
            return;
        }

        if (value instanceof Long longValue) {
            cell.setCellValue(longValue);
            return;
        }

        if (value instanceof Double doubleValue) {
            cell.setCellValue(doubleValue);
            return;
        }

        if (value instanceof BigDecimal decimal) {
            cell.setCellValue(decimal.doubleValue());
            cell.setCellStyle(decimalStyle);
            return;
        }

        if (value instanceof LocalDate date) {
            cell.setCellValue(date.toString());
            return;
        }

        if (value instanceof LocalDateTime dateTime) {
            cell.setCellValue(dateTime.toString());
            return;
        }

        cell.setCellValue(value.toString());
    }

    private String normalizeCategory(String category) {
        return safeText(category, UNKNOWN_CATEGORY);
    }

    private String safeText(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }

    private BigDecimal toMoney(Double value) {
        return value == null ? BigDecimal.ZERO : BigDecimal.valueOf(value);
    }

    private static final class CategoryStats {
        private long quantity = 0;
        private BigDecimal revenue = BigDecimal.ZERO;
    }

    private static final class ProductStats {
        private long quantity = 0;
        private BigDecimal revenue = BigDecimal.ZERO;
    }

    private static final class BasketDynamicsStats {
        private long ordersCount = 0;
        private long totalItems = 0;
        private long totalDistinctSku = 0;
        private BigDecimal totalRevenue = BigDecimal.ZERO;
    }

    private record BasketDynamicsKey(LocalDate period, String bucket) {
    }

    private record LowTurnoverRow(
            UUID productId,
            String productName,
            String category,
            long stockQuantity,
            LocalDateTime lastSale,
            String daysSinceLastSale
    ) {
    }
}
