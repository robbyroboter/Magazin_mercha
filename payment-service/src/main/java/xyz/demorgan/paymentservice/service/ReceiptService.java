package xyz.demorgan.paymentservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import xyz.demorgan.paymentservice.store.dto.ReceiptDto;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public interface ReceiptService {
    Page<ReceiptDto> getAll(Pageable pageable);

    ReceiptDto getOne(UUID id);

    List<ReceiptDto> getMany(List<UUID> ids);

    ReceiptDto create(ReceiptDto dto);

    ReceiptDto delete(UUID id);

    void deleteMany(List<UUID> ids);
}
