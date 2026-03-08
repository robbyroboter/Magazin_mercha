package xyz.demorgan.reportservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import xyz.demorgan.reportservice.dto.StockItemsPageResponse;

@FeignClient(name = "product-service", contextId = "productStockClient", path = "/stockItems")
public interface ProductStockClient {

    @GetMapping
    StockItemsPageResponse getStockItems(
            @RequestParam("page") int page,
            @RequestParam("size") int size
    );
}
