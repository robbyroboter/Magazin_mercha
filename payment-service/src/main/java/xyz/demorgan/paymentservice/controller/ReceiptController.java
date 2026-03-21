package xyz.demorgan.paymentservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.paymentservice.service.ReceiptService;
import xyz.demorgan.paymentservice.store.dto.ReceiptDto;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/receipts")
@RequiredArgsConstructor
@Tag(name = "Receipt controller", description = "Main controller for receipts")
public class ReceiptController {

    private final ReceiptService receiptService;


    @GetMapping
    @Operation(summary = "Get all receipts", description = "Returns a paginated list of all receipts")
    public PagedModel<ReceiptDto> getAll(
            @ParameterObject Pageable pageable,
            @Parameter(hidden = true) @RequestParam(name = "pageable[page]", required = false) Integer nestedPage,
            @Parameter(hidden = true) @RequestParam(name = "pageable[size]", required = false) Integer nestedSize,
            @Parameter(hidden = true) @RequestParam(name = "pageable[sort]", required = false) List<String> nestedSort
    ) {
        Page<ReceiptDto> receiptDtos = receiptService.getAll(resolvePageable(pageable, nestedPage, nestedSize, nestedSort));
        return new PagedModel<>(receiptDtos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get receipt by ID", description = "Returns a receipt by its ID")
    public ReceiptDto getOne(@PathVariable UUID id) {
        return receiptService.getOne(id);
    }

    @GetMapping("/by-ids")
    @Operation(summary = "Get multiple receipts by IDs", description = "Returns a list of receipts by their IDs")
    public List<ReceiptDto> getMany(@RequestParam List<UUID> ids) {
        return receiptService.getMany(ids);
    }

    @GetMapping("/by-order/{orderId}")
    @Operation(summary = "Get receipts by Order ID", description = "Returns all receipts related to a specific order")
    public List<ReceiptDto> getByOrderId(@PathVariable UUID orderId) {
        return receiptService.getByOrderId(orderId);
    }

    private Pageable resolvePageable(
            Pageable pageable,
            Integer nestedPage,
            Integer nestedSize,
            List<String> nestedSort
    ) {
        if (nestedPage == null && nestedSize == null && (nestedSort == null || nestedSort.isEmpty())) {
            return pageable;
        }

        int page = nestedPage != null ? nestedPage : pageable.getPageNumber();
        int size = nestedSize != null ? nestedSize : pageable.getPageSize();
        Sort sort = buildSort(nestedSort, pageable.getSort());

        return PageRequest.of(page, size, sort);
    }

    private Sort buildSort(List<String> nestedSort, Sort fallbackSort) {
        if (nestedSort == null || nestedSort.isEmpty()) {
            return fallbackSort;
        }

        List<Sort.Order> orders = nestedSort.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(value -> value.split(",", 2))
                .map(parts -> {
                    String property = parts[0].trim();
                    Sort.Direction direction = parts.length > 1
                            ? Sort.Direction.fromOptionalString(parts[1].trim()).orElse(Sort.Direction.ASC)
                            : Sort.Direction.ASC;
                    return new Sort.Order(direction, property);
                })
                .collect(Collectors.toList());

        return orders.isEmpty() ? fallbackSort : Sort.by(orders);
    }

}
