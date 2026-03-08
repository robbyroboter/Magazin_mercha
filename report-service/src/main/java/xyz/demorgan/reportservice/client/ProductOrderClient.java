package xyz.demorgan.reportservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import xyz.demorgan.reportservice.dto.OrdersPageResponse;

@FeignClient(name = "product-service", contextId = "productOrderClient", path = "/orders")
public interface ProductOrderClient {

    @GetMapping
    OrdersPageResponse getOrders(
            @RequestHeader(name = "Authorization", required = false) String authorization,
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );
}
