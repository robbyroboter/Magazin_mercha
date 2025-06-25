package xyz.demorgan.productservice.store.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import xyz.demorgan.productservice.store.entity.Price;

import java.util.UUID;

public interface PriceRepository extends JpaRepository<Price, UUID>, JpaSpecificationExecutor<Price> {
}