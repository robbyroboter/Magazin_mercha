package xyz.demorgan.productservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.productservice.store.dto.PriceDto;
import xyz.demorgan.productservice.store.filter.PriceFilter;
import xyz.demorgan.productservice.service.PriceService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/prices")
@RequiredArgsConstructor
@Tag(name = "Price controller", description = "Controller for managing prices")
public class PriceController {

    private final PriceService priceService;

    @Operation(summary = "Get all prices", description = "Retrieve all prices with optional filters and pagination")
    @GetMapping
    public PagedModel<PriceDto> getAll(@ModelAttribute PriceFilter filter, Pageable pageable) {
        Page<PriceDto> priceDtos = priceService.getAll(filter, pageable);
        return new PagedModel<>(priceDtos);
    }

    @Operation(summary = "Get price by ID", description = "Retrieve a single price by its ID")
    @GetMapping("/{id}")
    public PriceDto getOne(@PathVariable Long id) {
        return priceService.getOne(id);
    }

    @Operation(summary = "Get multiple prices", description = "Retrieve multiple prices by their IDs")
    @GetMapping("/by-ids")
    public List<PriceDto> getMany(@RequestParam List<Long> ids) {
        return priceService.getMany(ids);
    }

    @Operation(summary = "Create price", description = "Create a new price")
    @PostMapping
    public PriceDto create(@RequestBody PriceDto dto) {
        return priceService.create(dto);
    }

    @Operation(summary = "Patch price", description = "Partially update a price by its ID")
    @PatchMapping("/{id}")
    public PriceDto patch(@PathVariable Long id, @RequestBody JsonNode patchNode) throws IOException {
        return priceService.patch(id, patchNode);
    }

    @Operation(summary = "Patch multiple prices", description = "Partially update multiple prices by their IDs")
    @PatchMapping
    public List<Long> patchMany(@RequestParam List<Long> ids, @RequestBody JsonNode patchNode) throws IOException {
        return priceService.patchMany(ids, patchNode);
    }

    @Operation(summary = "Delete price", description = "Delete a price by its ID")
    @DeleteMapping("/{id}")
    public PriceDto delete(@PathVariable Long id) {
        return priceService.delete(id);
    }

    @Operation(summary = "Delete multiple prices", description = "Delete multiple prices by their IDs")
    @DeleteMapping
    public void deleteMany(@RequestParam List<Long> ids) {
        priceService.deleteMany(ids);
    }
}

