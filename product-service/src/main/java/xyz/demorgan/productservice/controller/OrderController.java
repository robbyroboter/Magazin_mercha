package xyz.demorgan.productservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.productservice.store.dto.OrderDto;
import xyz.demorgan.productservice.store.filter.OrderFilter;
import xyz.demorgan.productservice.service.OrderService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Order controller", description = "Controller for managing orders")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Get all orders", description = "Retrieve all orders with optional filters and pagination")
    @GetMapping
    public PagedModel<OrderDto> getAll(@ModelAttribute OrderFilter filter, Pageable pageable) {
        Page<OrderDto> orderDtos = orderService.getAll(filter, pageable);
        return new PagedModel<>(orderDtos);
    }

    @Operation(summary = "Get order by ID", description = "Retrieve a single order by its ID")
    @GetMapping("/{id}")
    public OrderDto getOne(@PathVariable Long id) {
        return orderService.getOne(id);
    }

    @Operation(summary = "Get multiple orders", description = "Retrieve multiple orders by their IDs")
    @GetMapping("/by-ids")
    public List<OrderDto> getMany(@RequestParam List<Long> ids) {
        return orderService.getMany(ids);
    }

    @Operation(summary = "Create order", description = "Create a new order")
    @PostMapping
    public OrderDto create(@RequestBody OrderDto dto) {
        return orderService.create(dto);
    }

    @Operation(summary = "Patch order", description = "Partially update a single order by its ID")
    @PatchMapping("/{id}")
    public OrderDto patch(@PathVariable Long id, @RequestBody JsonNode patchNode) throws IOException {
        return orderService.patch(id, patchNode);
    }

    @Operation(summary = "Patch multiple orders", description = "Partially update multiple orders by their IDs")
    @PatchMapping
    public List<Long> patchMany(@RequestParam List<Long> ids, @RequestBody JsonNode patchNode) throws IOException {
        return orderService.patchMany(ids, patchNode);
    }

    @Operation(summary = "Delete order", description = "Delete an order by its ID")
    @DeleteMapping("/{id}")
    public OrderDto delete(@PathVariable Long id) {
        return orderService.delete(id);
    }

    @Operation(summary = "Delete multiple orders", description = "Delete multiple orders by their IDs")
    @DeleteMapping
    public void deleteMany(@RequestParam List<Long> ids) {
        orderService.deleteMany(ids);
    }
}
