package xyz.demorgan.reportservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xyz.demorgan.reportservice.dto.OrderRevenueReportDto;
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
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        return orderReportService.getTotalRevenueReport(authorizationHeader);
    }

    @GetMapping(value = "/total-revenue/excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @Operation(summary = "Download total orders revenue report in Excel")
    public ResponseEntity<byte[]> downloadTotalRevenueExcel(
            @RequestHeader(name = "Authorization", required = false) String authorizationHeader
    ) {
        byte[] excelFile = orderReportService.buildTotalRevenueExcel(authorizationHeader);
        String filename = "total-revenue-" + LocalDate.now() + ".xlsx";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build().toString())
                .body(excelFile);
    }
}
