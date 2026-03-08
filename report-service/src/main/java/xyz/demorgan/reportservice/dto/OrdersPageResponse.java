package xyz.demorgan.reportservice.dto;

import java.util.List;

public record OrdersPageResponse(
        List<OrderDto> content,
        PageMetadata page
) {
}
