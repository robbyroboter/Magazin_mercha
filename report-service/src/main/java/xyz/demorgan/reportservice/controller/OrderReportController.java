package xyz.demorgan.reportservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import xyz.demorgan.reportservice.dto.OrderRevenueReportDto;
import xyz.demorgan.reportservice.dto.PeriodGranularity;
import xyz.demorgan.reportservice.dto.TableReportDto;
import xyz.demorgan.reportservice.service.OrderReportService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@RestController
@RequestMapping("/reports/orders")
@Tag(name = "Order reports", description = "Reports based on orders data")
public class OrderReportController {

    private final OrderReportService orderReportService;

    public OrderReportController(OrderReportService orderReportService) {
        this.orderReportService = orderReportService;
    }

    @GetMapping("/total-revenue")
    @Operation(summary = "Get total orders revenue", description = "Returns summary with total orders count and total revenue")
    public OrderRevenueReportDto getTotalRevenue(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        return orderReportService.getTotalRevenueReport(authorizationHeader);
    }

    @GetMapping(value = "/total-revenue/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @Operation(summary = "Download total orders revenue report in Excel")
    public ResponseEntity<byte[]> downloadTotalRevenueExcel(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        byte[] excelFile = orderReportService.buildTotalRevenueExcel(authorizationHeader);
        return toExcelResponse(excelFile, "total-revenue-");
    }

    @GetMapping(value = "/category-analysis/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @Operation(summary = "Revenue and sales distribution by product categories")
    public ResponseEntity<byte[]> downloadCategoryAnalysisExcel(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        byte[] excelFile = orderReportService.buildCategoryAnalysisExcel(authorizationHeader);
        return toExcelResponse(excelFile, "category-analysis-");
    }

    @GetMapping("/category-analysis")
    @Operation(summary = "Revenue and sales distribution by product categories (JSON)")
    public TableReportDto getCategoryAnalysis(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        return orderReportService.getCategoryAnalysisReportData(authorizationHeader);
    }

    @GetMapping(value = "/top-products/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @Operation(summary = "Top 10-15 best selling products by quantity and revenue")
    public ResponseEntity<byte[]> downloadTopProductsExcel(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader,
            @RequestParam(defaultValue = "10") int limit
    ) {
        byte[] excelFile = orderReportService.buildTopProductsExcel(authorizationHeader, limit);
        return toExcelResponse(excelFile, "top-products-");
    }

    @GetMapping("/top-products")
    @Operation(summary = "Top 10-15 best selling products by quantity and revenue (JSON)")
    public TableReportDto getTopProducts(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return orderReportService.getTopProductsReportData(authorizationHeader, limit);
    }

    @GetMapping(value = "/low-turnover/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @Operation(summary = "Products not sold for N days while still in stock")
    public ResponseEntity<byte[]> downloadLowTurnoverExcel(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader,
            @RequestParam(defaultValue = "60") int days
    ) {
        byte[] excelFile = orderReportService.buildLowTurnoverExcel(authorizationHeader, days);
        return toExcelResponse(excelFile, "low-turnover-");
    }

    @GetMapping("/low-turnover")
    @Operation(summary = "Products not sold for N days while still in stock (JSON)")
    public TableReportDto getLowTurnover(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader,
            @RequestParam(defaultValue = "60") int days
    ) {
        return orderReportService.getLowTurnoverReportData(authorizationHeader, days);
    }

    @GetMapping(value = "/average-check-basket-dynamics/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @Operation(summary = "Average check dynamics by period and basket size segments")
    public ResponseEntity<byte[]> downloadAverageCheckBasketDynamicsExcel(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "DAY") PeriodGranularity period
    ) {
        LocalDate endDate = to == null ? LocalDate.now() : to;
        LocalDate startDate = from == null ? endDate.minusDays(30) : from;

        byte[] excelFile = orderReportService.buildAverageCheckBasketDynamicsExcel(
                authorizationHeader,
                startDate,
                endDate,
                period
        );
        return toExcelResponse(excelFile, "average-check-basket-dynamics-");
    }

    @GetMapping("/average-check-basket-dynamics")
    @Operation(summary = "Average check dynamics by period and basket size segments (JSON)")
    public TableReportDto getAverageCheckBasketDynamics(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "DAY") PeriodGranularity period
    ) {
        LocalDate endDate = to == null ? LocalDate.now() : to;
        LocalDate startDate = from == null ? endDate.minusDays(30) : from;

        return orderReportService.getAverageCheckBasketDynamicsReportData(
                authorizationHeader,
                startDate,
                endDate,
                period
        );
    }

    @GetMapping(value = "/cross-sell-index/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @Operation(summary = "Cross-sell index: multi-SKU orders and top co-purchased pairs")
    public ResponseEntity<byte[]> downloadCrossSellIndexExcel(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader,
            @RequestParam(defaultValue = "15") int top
    ) {
        byte[] excelFile = orderReportService.buildCrossSellIndexExcel(authorizationHeader, top);
        return toExcelResponse(excelFile, "cross-sell-index-");
    }

    @GetMapping("/cross-sell-index")
    @Operation(summary = "Cross-sell index: multi-SKU orders and top co-purchased pairs (JSON)")
    public TableReportDto getCrossSellIndex(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader,
            @RequestParam(defaultValue = "15") int top
    ) {
        return orderReportService.getCrossSellIndexReportData(authorizationHeader, top);
    }

    @GetMapping(value = "/abc-revenue/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @Operation(summary = "ABC analysis of products by revenue contribution")
    public ResponseEntity<byte[]> downloadAbcRevenueExcel(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        byte[] excelFile = orderReportService.buildAbcRevenueExcel(authorizationHeader);
        return toExcelResponse(excelFile, "abc-revenue-");
    }

    @GetMapping("/abc-revenue")
    @Operation(summary = "ABC analysis of products by revenue contribution (JSON)")
    public TableReportDto getAbcRevenue(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        return orderReportService.getAbcRevenueReportData(authorizationHeader);
    }

    @GetMapping(value = "/stock-coverage/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @Operation(summary = "Stock coverage (days of supply) based on sales velocity in selected period")
    public ResponseEntity<byte[]> downloadStockCoverageExcel(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        LocalDate endDate = to == null ? LocalDate.now() : to;
        LocalDate startDate = from == null ? endDate.minusDays(30) : from;

        byte[] excelFile = orderReportService.buildStockCoverageExcel(
                authorizationHeader,
                startDate,
                endDate
        );
        return toExcelResponse(excelFile, "stock-coverage-");
    }

    @GetMapping("/stock-coverage")
    @Operation(summary = "Stock coverage (days of supply) based on sales velocity in selected period (JSON)")
    public TableReportDto getStockCoverage(
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        LocalDate endDate = to == null ? LocalDate.now() : to;
        LocalDate startDate = from == null ? endDate.minusDays(30) : from;

        return orderReportService.getStockCoverageReportData(
                authorizationHeader,
                startDate,
                endDate
        );
    }

    private ResponseEntity<byte[]> toExcelResponse(byte[] excelFile, String filenamePrefix) {
        String filename = filenamePrefix + LocalDate.now() + ".xlsx";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build().toString())
                .body(excelFile);
    }
}
