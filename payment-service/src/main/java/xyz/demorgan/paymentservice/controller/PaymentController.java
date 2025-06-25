package xyz.demorgan.paymentservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xyz.demorgan.paymentservice.service.PaymentService;
import xyz.demorgan.paymentservice.store.dto.OrderDto;
import xyz.demorgan.paymentservice.store.dto.ReceiptDto;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Tag(name = "Payment controller", description = "Main controller for receipts")
public class PaymentController {
    // This controller can be expanded with payment-related endpoints in the future.
    // Currently, it serves as a placeholder for payment-related operations.
    private final PaymentService paymentService;

    @PostMapping()
    @Operation(summary = "Create a new payment", description = "Creates a new payment and returns the receipt")
    public ReceiptDto create(@RequestBody OrderDto dto) {
        return paymentService.create(dto, null);
    }
}
