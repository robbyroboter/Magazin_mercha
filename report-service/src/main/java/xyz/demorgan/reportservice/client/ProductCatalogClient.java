package xyz.demorgan.reportservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import xyz.demorgan.reportservice.dto.ProductDto;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "product-service", contextId = "productCatalogClient", path = "/products")
public interface ProductCatalogClient {

    @GetMapping("/by-ids")
    List<ProductDto> getProductsByIds(@RequestParam("ids") List<UUID> ids);
}
