package xyz.demorgan.reportservice.service;

import feign.FeignException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import xyz.demorgan.reportservice.client.ProductOrderClient;
import xyz.demorgan.reportservice.dto.OrderDto;
import xyz.demorgan.reportservice.dto.OrderRevenueReportDto;
import xyz.demorgan.reportservice.dto.OrdersPageResponse;
import xyz.demorgan.reportservice.exception.ExternalServiceException;
import xyz.demorgan.reportservice.exception.InvalidRequestException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class OrderReportService {

    private final ProductOrderClient productOrderClient;
    private final int orderPageSize;

    public OrderReportService(ProductOrderClient productOrderClient,
                              @Value("${report-service.orders.page-size:200}") int orderPageSize) {
        this.productOrderClient = productOrderClient;
        this.orderPageSize = orderPageSize;
    }

    public OrderRevenueReportDto getTotalRevenueReport(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new InvalidRequestException("Authorization header is required to fetch orders from product-service");
        }

        long totalOrders = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        int pageNumber = 0;
        int totalPages = 1;

        do {
            OrdersPageResponse response = fetchOrdersPage(authorizationHeader, pageNumber);
            List<OrderDto> orders = response.content() == null ? List.of() : response.content();

            totalOrders += orders.size();
            for (OrderDto order : orders) {
                if (order.cost() != null) {
                    totalRevenue = totalRevenue.add(BigDecimal.valueOf(order.cost()));
                }
            }

            if (response.page() != null) {
                totalPages = Math.max(response.page().totalPages(), 1);
            } else if (orders.isEmpty()) {
                totalPages = pageNumber + 1;
            } else {
                totalPages = pageNumber + 2;
            }

            pageNumber++;
        } while (pageNumber < totalPages);

        return new OrderRevenueReportDto(totalOrders, totalRevenue.setScale(2, RoundingMode.HALF_UP));
    }

    public byte[] buildTotalRevenueExcel(String authorizationHeader) {
        OrderRevenueReportDto report = getTotalRevenueReport(authorizationHeader);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Total Revenue");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            CellStyle moneyStyle = workbook.createCellStyle();
            DataFormat dataFormat = workbook.createDataFormat();
            moneyStyle.setDataFormat(dataFormat.getFormat("#,##0.00"));

            Row headerRow = sheet.createRow(0);
            Cell headerCell1 = headerRow.createCell(0);
            headerCell1.setCellValue("Metric");
            headerCell1.setCellStyle(headerStyle);

            Cell headerCell2 = headerRow.createCell(1);
            headerCell2.setCellValue("Value");
            headerCell2.setCellStyle(headerStyle);

            Row ordersCountRow = sheet.createRow(1);
            ordersCountRow.createCell(0).setCellValue("Orders count");
            ordersCountRow.createCell(1).setCellValue(report.ordersCount());

            Row totalRevenueRow = sheet.createRow(2);
            totalRevenueRow.createCell(0).setCellValue("Total revenue");
            Cell revenueCell = totalRevenueRow.createCell(1);
            revenueCell.setCellValue(report.totalRevenue().doubleValue());
            revenueCell.setCellStyle(moneyStyle);

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException ex) {
            throw new ExternalServiceException("Failed to build Excel report", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private OrdersPageResponse fetchOrdersPage(String authorizationHeader, int pageNumber) {
        try {
            return productOrderClient.getOrders(authorizationHeader, pageNumber, orderPageSize);
        } catch (FeignException.Unauthorized ex) {
            throw new ExternalServiceException("Unauthorized in product-service. Pass a valid Authorization header.", HttpStatus.UNAUTHORIZED);
        } catch (FeignException.Forbidden ex) {
            throw new ExternalServiceException("Access denied in product-service", HttpStatus.FORBIDDEN);
        } catch (FeignException ex) {
            throw new ExternalServiceException("Failed to fetch orders from product-service: HTTP " + ex.status(), HttpStatus.BAD_GATEWAY);
        }
    }
}
