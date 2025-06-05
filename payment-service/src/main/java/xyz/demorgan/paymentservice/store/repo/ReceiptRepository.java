package xyz.demorgan.paymentservice.store.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import xyz.demorgan.paymentservice.store.entity.Receipt;

import java.util.UUID;

public interface ReceiptRepository extends JpaRepository<Receipt, UUID> {
}