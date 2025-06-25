package xyz.demorgan.productservice.controller;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.productservice.service.WarehouseService;
import xyz.demorgan.productservice.store.dto.WarehouseDto;
import xyz.demorgan.productservice.store.filter.WarehouseFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @GetMapping
    public PagedModel<WarehouseDto> getAll(@ParameterObject @ModelAttribute WarehouseFilter filter, @ParameterObject Pageable pageable) {
        Page<WarehouseDto> warehouseDtos = warehouseService.getAll(filter, pageable);
        return new PagedModel<>(warehouseDtos);
    }

    @GetMapping("/{id}")
    public WarehouseDto getOne(@PathVariable UUID id) {
        return warehouseService.getOne(id);
    }

    @GetMapping("/by-ids")
    public List<WarehouseDto> getMany(@RequestParam List<UUID> ids) {
        return warehouseService.getMany(ids);
    }

    @PostMapping
    public WarehouseDto create(@RequestBody WarehouseDto dto) {
        return warehouseService.create(dto);
    }

    @PatchMapping("/{id}")
    public WarehouseDto patch(@PathVariable UUID id, @RequestBody JsonNode patchNode) throws IOException {
        return warehouseService.patch(id, patchNode);
    }

    @PatchMapping
    public List<UUID> patchMany(@RequestParam List<UUID> ids, @RequestBody JsonNode patchNode) throws IOException {
        return warehouseService.patchMany(ids, patchNode);
    }

    @DeleteMapping("/{id}")
    public WarehouseDto delete(@PathVariable UUID id) {
        return warehouseService.delete(id);
    }

    @DeleteMapping
    public void deleteMany(@RequestParam List<UUID> ids) {
        warehouseService.deleteMany(ids);
    }
}
