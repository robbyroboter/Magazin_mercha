package xyz.demorgan.productservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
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
@RequestMapping("/rest/admin-ui/prices")
@RequiredArgsConstructor
public class PriceController {

    private final PriceService priceService;

    @GetMapping
    public PagedModel<PriceDto> getAll(@ModelAttribute PriceFilter filter, Pageable pageable) {
        Page<PriceDto> priceDtos = priceService.getAll(filter, pageable);
        return new PagedModel<>(priceDtos);
    }

    @GetMapping("/{id}")
    public PriceDto getOne(@PathVariable Long id) {
        return priceService.getOne(id);
    }

    @GetMapping("/by-ids")
    public List<PriceDto> getMany(@RequestParam List<Long> ids) {
        return priceService.getMany(ids);
    }

    @PostMapping
    public PriceDto create(@RequestBody PriceDto dto) {
        return priceService.create(dto);
    }

    @PatchMapping("/{id}")
    public PriceDto patch(@PathVariable Long id, @RequestBody JsonNode patchNode) throws IOException {
        return priceService.patch(id, patchNode);
    }

    @PatchMapping
    public List<Long> patchMany(@RequestParam List<Long> ids, @RequestBody JsonNode patchNode) throws IOException {
        return priceService.patchMany(ids, patchNode);
    }

    @DeleteMapping("/{id}")
    public PriceDto delete(@PathVariable Long id) {
        return priceService.delete(id);
    }

    @DeleteMapping
    public void deleteMany(@RequestParam List<Long> ids) {
        priceService.deleteMany(ids);
    }
}
