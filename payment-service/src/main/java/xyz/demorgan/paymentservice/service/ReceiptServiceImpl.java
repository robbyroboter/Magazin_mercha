package xyz.demorgan.paymentservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import xyz.demorgan.paymentservice.store.dto.ReceiptDto;
import xyz.demorgan.paymentservice.store.entity.Receipt;
import xyz.demorgan.paymentservice.store.mapper.ReceiptMapper;
import xyz.demorgan.paymentservice.store.repo.ReceiptRepository;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ReceiptServiceImpl implements ReceiptService {

    private final ReceiptMapper receiptMapper;

    private final ReceiptRepository receiptRepository;

    private final ObjectMapper objectMapper;

    @Override
    public Page<ReceiptDto> getAll(Pageable pageable) {
        Page<Receipt> receipts = receiptRepository.findAll(pageable);
        return receipts.map(receiptMapper::toReceiptDto);
    }

    @Override
    public ReceiptDto getOne(UUID id) {
        Optional<Receipt> receiptOptional = receiptRepository.findById(id);
        return receiptMapper.toReceiptDto(receiptOptional.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id `%s` not found".formatted(id))));
    }

    @Override
    public List<ReceiptDto> getMany(List<UUID> ids) {
        List<Receipt> receipts = receiptRepository.findAllById(ids);
        return receipts.stream()
                .map(receiptMapper::toReceiptDto)
                .toList();
    }

    @Override
    public ReceiptDto create(ReceiptDto dto) {
        Receipt receipt = receiptMapper.toEntity(dto);
        Receipt resultReceipt = receiptRepository.save(receipt);
        return receiptMapper.toReceiptDto(resultReceipt);
    }

    @Override
    public ReceiptDto delete(UUID id) {
        Receipt receipt = receiptRepository.findById(id).orElse(null);
        if (receipt != null) {
            receiptRepository.delete(receipt);
        }
        return receiptMapper.toReceiptDto(receipt);
    }

    @Override
    public void deleteMany(List<UUID> ids) {
        receiptRepository.deleteAllById(ids);
    }
}
