package xyz.demorgan.productservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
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
@RequestMapping("/rest/admin-ui/stockItems")
@RequiredArgsConstructor
public class StockItemController {

    private final StockItemService stockItemService;

    @GetMapping
    public PagedModel<StockItemDto> getAll(@ModelAttribute StockItemFilter filter, Pageable pageable) {
        Page<StockItemDto> stockItemDtos = stockItemService.getAll(filter, pageable);
        return new PagedModel<>(stockItemDtos);
    }

    @GetMapping("/{id}")
    public StockItemDto getOne(@PathVariable Long id) {
        return stockItemService.getOne(id);
    }

    @GetMapping("/by-ids")
    public List<StockItemDto> getMany(@RequestParam List<Long> ids) {
        return stockItemService.getMany(ids);
    }

    @PostMapping
    public StockItemDto create(@RequestBody StockItemDto dto) {
        return stockItemService.create(dto);
    }

    @PatchMapping("/{id}")
    public StockItemDto patch(@PathVariable Long id, @RequestBody JsonNode patchNode) throws IOException {
        return stockItemService.patch(id, patchNode);
    }

    @PatchMapping
    public List<Long> patchMany(@RequestParam List<Long> ids, @RequestBody JsonNode patchNode) throws IOException {
        return stockItemService.patchMany(ids, patchNode);
    }

    @DeleteMapping("/{id}")
    public StockItemDto delete(@PathVariable Long id) {
        return stockItemService.delete(id);
    }

    @DeleteMapping
    public void deleteMany(@RequestParam List<Long> ids) {
        stockItemService.deleteMany(ids);
    }
}
