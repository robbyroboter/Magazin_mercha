package xyz.demorgan.paymentservice.service;

import org.springframework.kafka.support.Acknowledgment;
import xyz.demorgan.paymentservice.store.dto.PaymentEvent;

public interface EmailService {
    void sendEmail(PaymentEvent event, Acknowledgment acknowledgment);
}
