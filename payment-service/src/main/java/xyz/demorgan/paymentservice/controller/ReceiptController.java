package xyz.demorgan.paymentservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.paymentservice.service.ReceiptService;
import xyz.demorgan.paymentservice.store.dto.ReceiptDto;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/receipts")
@RequiredArgsConstructor
@Tag(name = "Receipt controller", description = "Main controller for receipts")
public class ReceiptController {

    private final ReceiptService receiptService;


    @GetMapping
    @Operation(summary = "Get all receipts", description = "Returns a paginated list of all receipts")
    public PagedModel<ReceiptDto> getAll(@ParameterObject Pageable pageable) {
        Page<ReceiptDto> receiptDtos = receiptService.getAll(pageable);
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

}
