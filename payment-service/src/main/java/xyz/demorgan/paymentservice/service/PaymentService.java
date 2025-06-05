package xyz.demorgan.paymentservice.service;

import org.springframework.kafka.support.Acknowledgment;
import xyz.demorgan.paymentservice.store.dto.OrderDto;
import xyz.demorgan.paymentservice.store.dto.ReceiptDto;

public interface PaymentService {
    ReceiptDto create(OrderDto dto, Acknowledgment acknowledgment);
    }
