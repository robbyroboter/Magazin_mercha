package xyz.demorgan.reportservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import xyz.demorgan.reportservice.dto.ReceiptsPageResponse;

@FeignClient(name = "payment-service", path = "/receipts")
public interface PaymentReceiptClient {

    @GetMapping
    ReceiptsPageResponse getReceipts(
            @RequestHeader(name = "Authorization", required = false) String authorization,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );
}
