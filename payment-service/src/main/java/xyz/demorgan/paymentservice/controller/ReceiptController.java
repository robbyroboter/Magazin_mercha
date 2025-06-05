package xyz.demorgan.paymentservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.paymentservice.service.ReceiptService;
import xyz.demorgan.paymentservice.store.dto.ReceiptDto;

import java.io.IOException;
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
    public PagedModel<ReceiptDto> getAll(Pageable pageable) {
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

    @PostMapping
    @Operation(summary = "Create a new receipt", description = "Creates a new receipt and returns it")
    public ReceiptDto create(@RequestBody @Valid ReceiptDto dto) {
        return receiptService.create(dto);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a receipt by ID", description = "Deletes a receipt by its ID and returns the deleted receipt")
    public ReceiptDto delete(@PathVariable UUID id) {
        return receiptService.delete(id);
    }

    @DeleteMapping
    @Operation(summary = "Delete multiple receipts", description = "Deletes multiple receipts by their IDs")
    public void deleteMany(@RequestParam List<UUID> ids) {
        receiptService.deleteMany(ids);
    }
}
