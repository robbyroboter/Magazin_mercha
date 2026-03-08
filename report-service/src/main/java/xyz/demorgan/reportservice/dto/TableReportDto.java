package xyz.demorgan.reportservice.dto;

import java.util.List;

public record TableReportDto(
        String reportName,
        List<String> headers,
        List<List<String>> rows
) {
}
