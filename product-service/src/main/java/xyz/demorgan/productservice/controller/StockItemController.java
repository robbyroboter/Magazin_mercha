package xyz.demorgan.productservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.productservice.service.StockItemService;
import xyz.demorgan.productservice.store.dto.StockItemDto;
import xyz.demorgan.productservice.store.entity.StockItemId;
import xyz.demorgan.productservice.store.filter.StockItemFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/stockItems")
@RequiredArgsConstructor
public class StockItemController {

    private final StockItemService stockItemService;

    @GetMapping
    public PagedModel<StockItemDto> getAll(@ParameterObject @ModelAttribute StockItemFilter filter, @ParameterObject Pageable pageable) {
        Page<StockItemDto> stockItemDtos = stockItemService.getAll(filter, pageable);
        return new PagedModel<>(stockItemDtos);
    }

    @GetMapping("/{productId}/{warehouseId}")
    public StockItemDto getOne(
            @PathVariable UUID productId,
            @PathVariable UUID warehouseId
    ) {
        return stockItemService.getOne(productId, warehouseId);
    }

    @GetMapping("/by-ids")
    public List<StockItemDto> getMany(@RequestParam List<StockItemId> ids) {
        return stockItemService.getMany(ids);
    }

    @GetMapping("/total-count/{productId}")
    public Long getTotalCountByProductId(@PathVariable UUID productId) {
        return stockItemService.getTotalCountByProductId(productId);
    }

    @GetMapping("/by-product/{productId}")
    public List<StockItemDto> getAllByProductId(@PathVariable UUID productId) {
        return stockItemService.getAllByProductId(productId);
    }

    @PostMapping
    public StockItemDto create(@RequestBody StockItemDto dto) {
        return stockItemService.create(dto);
    }

    @PatchMapping("/{productId}/{warehouseId}")
    public StockItemDto patch(
            @PathVariable UUID productId,
            @PathVariable UUID warehouseId,
            @RequestBody JsonNode patchNode
    ) throws IOException {
        return stockItemService.patch(productId, warehouseId, patchNode);
    }

    @PatchMapping
    public List<StockItemId> patchMany(@RequestParam List<StockItemId> ids, @RequestBody JsonNode patchNode) throws IOException {
        return stockItemService.patchMany(ids, patchNode);
    }

    @DeleteMapping("/{productId}/{warehouseId}")
    public StockItemDto delete(
            @PathVariable UUID productId,
            @PathVariable UUID warehouseId
    ) {
        return stockItemService.delete(productId, warehouseId);
    }

    @DeleteMapping
    public void deleteMany(@RequestParam List<StockItemId> ids) {
        stockItemService.deleteMany(ids);
    }
}
