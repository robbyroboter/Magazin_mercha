package xyz.demorgan.productservice.controller;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.productservice.service.PriceService;
import xyz.demorgan.productservice.store.dto.PriceDto;
import xyz.demorgan.productservice.store.filter.PriceFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/prices")
@RequiredArgsConstructor
public class PriceController {

    private final PriceService priceService;

    @GetMapping
    public PagedModel<PriceDto> getAll(@ParameterObject @ModelAttribute PriceFilter filter, @ParameterObject Pageable pageable) {
        Page<PriceDto> priceDtos = priceService.getAll(filter, pageable);
        return new PagedModel<>(priceDtos);
    }

    @GetMapping("/{id}")
    public PriceDto getOne(@PathVariable UUID id) {
        return priceService.getOne(id);
    }

    @GetMapping("/by-ids")
    public List<PriceDto> getMany(@RequestParam List<UUID> ids) {
        return priceService.getMany(ids);
    }

    @PostMapping
    public PriceDto create(@RequestBody PriceDto dto) {
        return priceService.create(dto);
    }

    @PatchMapping("/{id}")
    public PriceDto patch(@PathVariable UUID id, @RequestBody JsonNode patchNode) throws IOException {
        return priceService.patch(id, patchNode);
    }

    @PatchMapping
    public List<UUID> patchMany(@RequestParam List<UUID> ids, @RequestBody JsonNode patchNode) throws IOException {
        return priceService.patchMany(ids, patchNode);
    }

    @DeleteMapping("/{id}")
    public PriceDto delete(@PathVariable UUID id) {
        return priceService.delete(id);
    }

    @DeleteMapping
    public void deleteMany(@RequestParam List<UUID> ids) {
        priceService.deleteMany(ids);
    }
}
