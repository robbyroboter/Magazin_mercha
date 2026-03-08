package xyz.demorgan.reportservice.dto;

import java.util.List;

public record StockItemsPageResponse(
        List<StockItemDto> content,
        PageMetadata page
) {
}
