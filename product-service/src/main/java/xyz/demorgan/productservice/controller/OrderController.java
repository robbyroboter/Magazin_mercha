package xyz.demorgan.productservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.productservice.service.OrderService;
import xyz.demorgan.productservice.store.dto.OrderCreateDto;
import xyz.demorgan.productservice.store.dto.OrderDto;
import xyz.demorgan.productservice.store.filter.OrderFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public PagedModel<OrderDto> getAll(
            @ParameterObject @ModelAttribute OrderFilter filter,
            @ParameterObject Pageable pageable) {
        return new PagedModel<>(orderService.getAll(filter, pageable));
    }

    @GetMapping("/{id}")
    public OrderDto getOne(@PathVariable UUID id) {
        return orderService.getOne(id);
    }

    @GetMapping("/by-ids")
    @PreAuthorize("isAuthenticated()")
    public List<OrderDto> getMany(@RequestParam List<UUID> ids) {
        return orderService.getMany(ids);
    }

    @GetMapping("/by-product/{productId}")
    @PreAuthorize("isAuthenticated()")
    public List<OrderDto> getOrdersByProduct(@PathVariable UUID productId) {
        return orderService.getOrdersByProductId(productId);
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto create(@RequestBody OrderCreateDto dto) {
        return orderService.create(dto);
    }

    @PatchMapping("/{id}")
    public OrderDto patch(
            @PathVariable UUID id,
            @RequestBody JsonNode patchNode) throws IOException {
        return orderService.patch(id, patchNode);
    }

    @PatchMapping
    public List<UUID> patchMany(
            @RequestParam List<UUID> ids,
            @RequestBody JsonNode patchNode) throws IOException {
        return orderService.patchMany(ids, patchNode);
    }

    @DeleteMapping("/{id}")
    public OrderDto delete(@PathVariable UUID id) {
        return orderService.delete(id);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMany(@RequestParam List<UUID> ids) {
        orderService.deleteMany(ids);
    }
}

