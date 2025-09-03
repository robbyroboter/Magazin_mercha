package xyz.demorgan.productservice.controller;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import xyz.demorgan.productservice.service.ProductService;
import xyz.demorgan.productservice.store.dto.ProductDto;
import xyz.demorgan.productservice.store.dto.ProductStatusDto;
import xyz.demorgan.productservice.store.filter.ProductFilter;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Validated
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<PagedModel<ProductDto>> getAll(@ParameterObject @ModelAttribute ProductFilter filter, @ParameterObject Pageable pageable) {
        Page<ProductDto> productDtos = productService.getAll(filter, pageable);
        return ResponseEntity.ok(new PagedModel<>(productDtos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getOne(@PathVariable UUID id) {
        return ResponseEntity.ok(productService.getOne(id));
    }

    @GetMapping("/by-ids")
    public ResponseEntity<List<ProductDto>> getMany(@RequestParam @NotEmpty List<UUID> ids) {
        return ResponseEntity.ok(productService.getMany(ids));
    }

    @GetMapping("/categories")
    public List<String> getCategories() {
        return productService.getAllCategories();
    }

    @GetMapping("/admin/full")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProductStatusDto> getFullAdmin() {
        return productService.getAllForAdmin();
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ProductDto> create(@Valid @RequestBody ProductDto dto) {
        ProductDto Product = productService.create(dto);
        URI location = URI.create("/product-service/products/" + Product.getId());
        return ResponseEntity.created(location).body(Product);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductDto> patch(@PathVariable UUID id, @RequestBody JsonNode patchNode) throws IOException {
        return ResponseEntity.ok(productService.patch(id, patchNode));
    }

    @PatchMapping
    public ResponseEntity<List<UUID>> patchMany(@RequestParam @NotEmpty List<UUID> ids, @RequestBody JsonNode patchNode) throws IOException {
        return ResponseEntity.ok(productService.patchMany(ids, patchNode));
    }

    @PatchMapping("/{id}/restore")
    @ResponseStatus(HttpStatus.OK)
    public ProductDto restoreProduct(@PathVariable UUID id) {
        return productService.restore(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteMany(@RequestParam @NotEmpty List<UUID> ids) {
        productService.deleteMany(ids);
        return ResponseEntity.noContent().build();
    }
}
