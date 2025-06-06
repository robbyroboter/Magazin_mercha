package xyz.demorgan.productservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.productservice.store.dto.StockItemDto;
import xyz.demorgan.productservice.store.filter.StockItemFilter;
import xyz.demorgan.productservice.service.StockItemService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/stockItems")
@RequiredArgsConstructor
@Tag(name = "StockItem controller", description = "Controller for managing stock items")
public class StockItemController {

    private final StockItemService stockItemService;

    @Operation(summary = "Get all stock items", description = "Retrieve all stock items with optional filters and pagination")
    @GetMapping
    public PagedModel<StockItemDto> getAll(@ModelAttribute StockItemFilter filter, Pageable pageable) {
        Page<StockItemDto> stockItemDtos = stockItemService.getAll(filter, pageable);
        return new PagedModel<>(stockItemDtos);
    }

    @Operation(summary = "Get stock item by ID", description = "Retrieve a single stock item by its ID")
    @GetMapping("/{id}")
    public StockItemDto getOne(@PathVariable Long id) {
        return stockItemService.getOne(id);
    }

    @Operation(summary = "Get multiple stock items", description = "Retrieve multiple stock items by their IDs")
    @GetMapping("/by-ids")
    public List<StockItemDto> getMany(@RequestParam List<Long> ids) {
        return stockItemService.getMany(ids);
    }

    @Operation(summary = "Create stock item", description = "Create a new stock item")
    @PostMapping
    public StockItemDto create(@RequestBody StockItemDto dto) {
        return stockItemService.create(dto);
    }

    @Operation(summary = "Patch stock item", description = "Partially update a stock item by its ID")
    @PatchMapping("/{id}")
    public StockItemDto patch(@PathVariable Long id, @RequestBody JsonNode patchNode) throws IOException {
        return stockItemService.patch(id, patchNode);
    }

    @Operation(summary = "Patch multiple stock items", description = "Partially update multiple stock items by their IDs")
    @PatchMapping
    public List<Long> patchMany(@RequestParam List<Long> ids, @RequestBody JsonNode patchNode) throws IOException {
        return stockItemService.patchMany(ids, patchNode);
    }

    @Operation(summary = "Delete stock item", description = "Delete a stock item by its ID")
    @DeleteMapping("/{id}")
    public StockItemDto delete(@PathVariable Long id) {
        return stockItemService.delete(id);
    }

    @Operation(summary = "Delete multiple stock items", description = "Delete multiple stock items by their IDs")
    @DeleteMapping
    public void deleteMany(@RequestParam List<Long> ids) {
        stockItemService.deleteMany(ids);
    }
}

