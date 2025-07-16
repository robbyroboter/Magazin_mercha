package xyz.demorgan.paymentservice.store.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class PaymentEvent implements Serializable {
    private String email;
    private String phone;
    private String deliveryAddress;
    private String receiptId;
    private String orderId;
}
