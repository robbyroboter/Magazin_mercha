package xyz.demorgan.productservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.productservice.store.dto.WarehouseDto;
import xyz.demorgan.productservice.store.filter.WarehouseFilter;
import xyz.demorgan.productservice.service.WarehouseService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/warehouses")
@RequiredArgsConstructor
@Tag(name = "Warehouse controller", description = "Controller for managing warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;

    @Operation(summary = "Get all warehouses", description = "Retrieve all warehouses with optional filters and pagination")
    @GetMapping
    public PagedModel<WarehouseDto> getAll(@ModelAttribute WarehouseFilter filter, Pageable pageable) {
        Page<WarehouseDto> warehouseDtos = warehouseService.getAll(filter, pageable);
        return new PagedModel<>(warehouseDtos);
    }

    @Operation(summary = "Get warehouse by ID", description = "Retrieve a single warehouse by its ID")
    @GetMapping("/{id}")
    public WarehouseDto getOne(@PathVariable Long id) {
        return warehouseService.getOne(id);
    }

    @Operation(summary = "Get multiple warehouses", description = "Retrieve multiple warehouses by their IDs")
    @GetMapping("/by-ids")
    public List<WarehouseDto> getMany(@RequestParam List<Long> ids) {
        return warehouseService.getMany(ids);
    }

    @Operation(summary = "Create warehouse", description = "Create a new warehouse")
    @PostMapping
    public WarehouseDto create(@RequestBody WarehouseDto dto) {
        return warehouseService.create(dto);
    }

    @Operation(summary = "Patch warehouse", description = "Partially update a warehouse by its ID")
    @PatchMapping("/{id}")
    public WarehouseDto patch(@PathVariable Long id, @RequestBody JsonNode patchNode) throws IOException {
        return warehouseService.patch(id, patchNode);
    }

    @Operation(summary = "Patch multiple warehouses", description = "Partially update multiple warehouses by their IDs")
    @PatchMapping
    public List<Long> patchMany(@RequestParam List<Long> ids, @RequestBody JsonNode patchNode) throws IOException {
        return warehouseService.patchMany(ids, patchNode);
    }

    @Operation(summary = "Delete warehouse", description = "Delete a warehouse by its ID")
    @DeleteMapping("/{id}")
    public WarehouseDto delete(@PathVariable Long id) {
        return warehouseService.delete(id);
    }

    @Operation(summary = "Delete multiple warehouses", description = "Delete multiple warehouses by their IDs")
    @DeleteMapping
    public void deleteMany(@RequestParam List<Long> ids) {
        warehouseService.deleteMany(ids);
    }
}

