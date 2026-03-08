package xyz.demorgan.reportservice.dto;

import java.util.List;

public record ReceiptsPageResponse(
        List<ReceiptDto> content,
        PageMetadata page
) {
}
