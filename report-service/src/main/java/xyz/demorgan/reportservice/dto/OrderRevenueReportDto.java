package xyz.demorgan.reportservice.dto;

import java.math.BigDecimal;

public record OrderRevenueReportDto(
        long ordersCount,
        BigDecimal totalRevenue
) {
}
