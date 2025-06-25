package xyz.demorgan.productservice.controller;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.productservice.service.ProductService;
import xyz.demorgan.productservice.store.dto.ProductDto;
import xyz.demorgan.productservice.store.filter.ProductFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public PagedModel<ProductDto> getAll(@ParameterObject @ModelAttribute ProductFilter filter, @ParameterObject Pageable pageable) {
        Page<ProductDto> productDtos = productService.getAll(filter, pageable);
        return new PagedModel<>(productDtos);
    }

    @GetMapping("/{id}")
    public ProductDto getOne(@PathVariable UUID id) {
        return productService.getOne(id);
    }

    @GetMapping("/by-ids")
    public List<ProductDto> getMany(@RequestParam List<UUID> ids) {
        return productService.getMany(ids);
    }

    @PostMapping
    public ProductDto create(@RequestBody ProductDto dto) {
        return productService.create(dto);
    }

    @PatchMapping("/{id}")
    public ProductDto patch(@PathVariable UUID id, @RequestBody JsonNode patchNode) throws IOException {
        return productService.patch(id, patchNode);
    }

    @PatchMapping
    public List<UUID> patchMany(@RequestParam List<UUID> ids, @RequestBody JsonNode patchNode) throws IOException {
        return productService.patchMany(ids, patchNode);
    }

    @DeleteMapping("/{id}")
    public ProductDto delete(@PathVariable UUID id) {
        return productService.delete(id);
    }

    @DeleteMapping
    public void deleteMany(@RequestParam List<UUID> ids) {
        productService.deleteMany(ids);
    }
}
