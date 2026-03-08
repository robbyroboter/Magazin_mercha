package xyz.demorgan.reportservice.dto;

public record PageMetadata(
        int size,
        int number,
        long totalElements,
        int totalPages
) {
}
