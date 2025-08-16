package xyz.demorgan.productservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xyz.demorgan.productservice.exception.ResourceNotFoundException;
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.entity.StockItemId;
import xyz.demorgan.productservice.store.event.ProductStockChangedEvent;
import xyz.demorgan.productservice.store.repo.StockItemRepository;
import xyz.demorgan.productservice.store.dto.StockItemDto;
import xyz.demorgan.productservice.store.entity.StockItem;
import xyz.demorgan.productservice.store.filter.StockItemFilter;
import xyz.demorgan.productservice.store.mapper.StockItemMapper;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class StockItemService {

    private final StockItemMapper stockItemMapper;

    private final StockItemRepository stockItemRepository;

    private final ObjectMapper objectMapper;

    private final ApplicationEventPublisher eventPublisher;

    public Page<StockItemDto> getAll(StockItemFilter filter, Pageable pageable) {
        Specification<StockItem> spec = filter.toSpecification();
        Page<StockItem> stockItems = stockItemRepository.findAll(spec, pageable);
        return stockItems.map(stockItemMapper::toStockItemDto);
    }

    public StockItemDto getOne(UUID productId, UUID warehouseId) {
        StockItemId id = new StockItemId(productId, warehouseId);
        Optional<StockItem> stockItemOptional = stockItemRepository.findById(id);
        return stockItemMapper.toStockItemDto(stockItemOptional.orElseThrow(() ->
                new ResourceNotFoundException("StockItem", id)));
    }

    public List<StockItemDto> getMany(List<StockItemId> ids) {
        List<StockItem> stockItems = stockItemRepository.findAllById(ids);
        return stockItems.stream()
                .map(stockItemMapper::toStockItemDto)
                .toList();
    }

    public Long getTotalCountByProductId(UUID productId) {
        return stockItemRepository.sumCountByProductId(productId);
    }

    public List<StockItemDto> getAllByProductId(UUID productId) {
        List<StockItem> stockItems = stockItemRepository.findStockItemsByProductId(productId);
        return stockItems.stream()
                .map(stockItemMapper::toStockItemDto)
                .toList();
    }

    @Transactional
    public StockItemDto create(StockItemDto dto) {
        StockItem stockItem = stockItemMapper.toEntity(dto);
        StockItem resultStockItem = stockItemRepository.save(stockItem);
        eventPublisher.publishEvent(new ProductStockChangedEvent(dto.getProductId()));
        return stockItemMapper.toStockItemDto(resultStockItem);
    }

    @Transactional
    public StockItemDto patch(UUID productId, UUID warehouseId, JsonNode patchNode) throws IOException {
        StockItemId id = new StockItemId(productId, warehouseId);
        StockItem stockItem = stockItemRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("StockItem", id));

        StockItemDto stockItemDto = stockItemMapper.toStockItemDto(stockItem);
        objectMapper.readerForUpdating(stockItemDto).readValue(patchNode);
        stockItemMapper.updateWithNull(stockItemDto, stockItem);

        StockItem resultStockItem = stockItemRepository.save(stockItem);
        eventPublisher.publishEvent(new ProductStockChangedEvent(productId));
        return stockItemMapper.toStockItemDto(resultStockItem);
    }

    @Transactional
    public List<StockItemId> patchMany(List<StockItemId> ids, JsonNode patchNode) throws IOException {
        Collection<StockItem> stockItems = stockItemRepository.findAllById(ids);

        for (StockItem stockItem : stockItems) {
            StockItemDto stockItemDto = stockItemMapper.toStockItemDto(stockItem);
            objectMapper.readerForUpdating(stockItemDto).readValue(patchNode);
            stockItemMapper.updateWithNull(stockItemDto, stockItem);
        }

        List<StockItem> resultStockItems = stockItemRepository.saveAll(stockItems);

        resultStockItems.stream()
                .map(StockItem::getProduct)
                .map(Product::getId)
                .distinct()
                .forEach(productId -> eventPublisher.publishEvent(new ProductStockChangedEvent(productId)));

        return resultStockItems.stream()
                .map(StockItem::getId)
                .toList();
    }

    @Transactional
    public StockItemDto delete(UUID productId, UUID warehouseId) {
        StockItemId id = new StockItemId(productId, warehouseId);
        StockItem stockItem = stockItemRepository.findById(id).orElse(null);
        if (stockItem != null) {
            stockItemRepository.delete(stockItem);
            eventPublisher.publishEvent(new ProductStockChangedEvent(productId));
        }
        return stockItemMapper.toStockItemDto(stockItem);
    }

    @Transactional
    public void deleteMany(List<StockItemId> ids) {
        List<UUID> affectedProductIds = stockItemRepository.findAllById(ids).stream()
                .map(StockItem::getProduct)
                .map(Product::getId)
                .distinct()
                .toList();

        stockItemRepository.deleteAllById(ids);

        affectedProductIds.forEach(productId ->
                eventPublisher.publishEvent(new ProductStockChangedEvent(productId)));
    }
}
