package xyz.demorgan.paymentservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import xyz.demorgan.paymentservice.service.PaymentService;
import xyz.demorgan.paymentservice.store.dto.OrderDto;
import xyz.demorgan.paymentservice.store.dto.ReceiptDto;

import java.util.UUID;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Tag(name = "Payment controller", description = "Main controller for receipts")
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping()
    @Operation(summary = "Create a new payment", description = "Creates a new payment and returns the receipt")
    public ReceiptDto create(@RequestBody OrderDto dto) {
        return paymentService.create(dto, null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete payment", description = "Deletes a payment by its id")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        paymentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
