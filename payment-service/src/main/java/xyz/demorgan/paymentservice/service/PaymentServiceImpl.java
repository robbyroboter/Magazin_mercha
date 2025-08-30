package xyz.demorgan.paymentservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate; // Импорт KafkaTemplate
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import xyz.demorgan.paymentservice.store.dto.OrderDto;
import xyz.demorgan.paymentservice.store.dto.PaymentEvent;
import xyz.demorgan.paymentservice.store.dto.ReceiptDto;
import xyz.demorgan.paymentservice.store.entity.Receipt;
import xyz.demorgan.paymentservice.store.mapper.ReceiptMapper;
import xyz.demorgan.paymentservice.store.repo.ReceiptRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final ReceiptMapper receiptMapper;
    private final ReceiptRepository receiptRepository;
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    private static final String RECEIPT_TOPIC = "receipt-topic";

    @Override
    public ReceiptDto create(OrderDto dto, Acknowledgment acknowledgment) {
        Receipt receipt = receiptMapper.toEntityFromOrder(dto, new Receipt());
        receipt.setOrderDate(LocalDateTime.now());

        Receipt resultReceipt = receiptRepository.save(receipt);

        PaymentEvent paymentEvent = new PaymentEvent();
        paymentEvent.setEmail(resultReceipt.getEmail());
        paymentEvent.setPhone(resultReceipt.getPhone());
        paymentEvent.setDeliveryAddress(resultReceipt.getDeliveryAddress());
        paymentEvent.setReceiptId(resultReceipt.getId().toString());
        paymentEvent.setOrderId(resultReceipt.getOrderId().toString());

        kafkaTemplate.send(RECEIPT_TOPIC, paymentEvent);

        if (acknowledgment != null) {
            acknowledgment.acknowledge();
        }

        return receiptMapper.toReceiptDto(resultReceipt);
    }

    @Override
    public void delete(UUID id) {
        if (!receiptRepository.existsById(id)) {
            throw new IllegalArgumentException("Receipt with id " + id + " not found");
        }
        receiptRepository.deleteById(id);
    }
}