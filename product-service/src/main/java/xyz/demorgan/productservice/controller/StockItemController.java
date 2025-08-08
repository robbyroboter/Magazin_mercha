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

    @GetMapping("/{id}")
    public StockItemDto getOne(@PathVariable UUID id) {
        return stockItemService.getOne(id);
    }

    @GetMapping("/by-ids")
    public List<StockItemDto> getMany(@RequestParam List<UUID> ids) {
        return stockItemService.getMany(ids);
    }

    @GetMapping("/total-count/{productId}")
    public int getTotalCountByProductId(@PathVariable UUID productId) {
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

    @PatchMapping("/{id}")
    public StockItemDto patch(@PathVariable UUID id, @RequestBody JsonNode patchNode) throws IOException {
        return stockItemService.patch(id, patchNode);
    }

    @PatchMapping
    public List<UUID> patchMany(@RequestParam List<UUID> ids, @RequestBody JsonNode patchNode) throws IOException {
        return stockItemService.patchMany(ids, patchNode);
    }

    @DeleteMapping("/{id}")
    public StockItemDto delete(@PathVariable UUID id) {
        return stockItemService.delete(id);
    }

    @DeleteMapping
    public void deleteMany(@RequestParam List<UUID> ids) {
        stockItemService.deleteMany(ids);
    }
}
