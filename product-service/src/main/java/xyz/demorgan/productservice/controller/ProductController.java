package xyz.demorgan.productservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.productservice.store.dto.ProductDto;
import xyz.demorgan.productservice.store.filter.ProductFilter;
import xyz.demorgan.productservice.service.ProductService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "Product controller", description = "Controller for managing products")
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "Get all products", description = "Retrieve all products with optional filters and pagination")
    @GetMapping
    public PagedModel<ProductDto> getAll(@ModelAttribute ProductFilter filter, Pageable pageable) {
        Page<ProductDto> productDtos = productService.getAll(filter, pageable);
        return new PagedModel<>(productDtos);
    }

    @Operation(summary = "Get product by ID", description = "Retrieve a single product by its ID")
    @GetMapping("/{id}")
    public ProductDto getOne(@PathVariable Long id) {
        return productService.getOne(id);
    }

    @Operation(summary = "Get multiple products", description = "Retrieve multiple products by their IDs")
    @GetMapping("/by-ids")
    public List<ProductDto> getMany(@RequestParam List<Long> ids) {
        return productService.getMany(ids);
    }

    @Operation(summary = "Create product", description = "Create a new product")
    @PostMapping
    public ProductDto create(@RequestBody ProductDto dto) {
        return productService.create(dto);
    }

    @Operation(summary = "Patch product", description = "Partially update a product by its ID")
    @PatchMapping("/{id}")
    public ProductDto patch(@PathVariable Long id, @RequestBody JsonNode patchNode) throws IOException {
        return productService.patch(id, patchNode);
    }

    @Operation(summary = "Patch multiple products", description = "Partially update multiple products by their IDs")
    @PatchMapping
    public List<Long> patchMany(@RequestParam List<Long> ids, @RequestBody JsonNode patchNode) throws IOException {
        return productService.patchMany(ids, patchNode);
    }

    @Operation(summary = "Delete product", description = "Delete a product by its ID")
    @DeleteMapping("/{id}")
    public ProductDto delete(@PathVariable Long id) {
        return productService.delete(id);
    }

    @Operation(summary = "Delete multiple products", description = "Delete multiple products by their IDs")
    @DeleteMapping
    public void deleteMany(@RequestParam List<Long> ids) {
        productService.deleteMany(ids);
    }
}

