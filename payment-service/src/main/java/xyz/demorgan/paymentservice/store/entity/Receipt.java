package xyz.demorgan.paymentservice.store.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "receipts")
@Builder
@ToString
public class Receipt implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    UUID id;

    @Column(name = "order_date", nullable = false, updatable = false)
    LocalDateTime orderDate;

    @Column(name = "email", nullable = false)
    String email;

    @Column(name = "phone")
    String phone;

    @Column(name = "deliveryAddress", nullable = false)
    String deliveryAddress;

    @Column(name = "order_id", nullable = false)
    UUID orderId;
}
