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
import xyz.demorgan.productservice.exception.BusinessLogicException;
import xyz.demorgan.productservice.exception.InvalidRequestException;
import xyz.demorgan.productservice.exception.ResourceNotFoundException;
import xyz.demorgan.productservice.store.dto.OrderCreateDto;
import xyz.demorgan.productservice.store.dto.OrderDto;
import xyz.demorgan.productservice.store.dto.OrderItemDto;
import xyz.demorgan.productservice.store.entity.Order;
import xyz.demorgan.productservice.store.entity.OrderItem;
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.entity.StockItem;
import xyz.demorgan.productservice.store.event.ProductStockChangedEvent;
import xyz.demorgan.productservice.store.filter.OrderFilter;
import xyz.demorgan.productservice.store.mapper.OrderMapper;
import xyz.demorgan.productservice.store.repo.OrderRepository;
import xyz.demorgan.productservice.store.repo.ProductRepository;
import xyz.demorgan.productservice.store.repo.StockItemRepository;

import java.io.IOException;
import java.util.*;

@RequiredArgsConstructor
@Service
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final StockItemRepository stockItemRepository;
    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher eventPublisher;

    public Page<OrderDto> getAll(OrderFilter filter, Pageable pageable) {
        Specification<Order> spec = filter.toSpecification();
        return orderRepository.findAll(spec, pageable)
                .map(orderMapper::toOrderDto);
    }

    public OrderDto getOne(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        return orderMapper.toOrderDto(order);
    }

    public List<OrderDto> getMany(List<UUID> ids) {
        return orderRepository.findAllById(ids).stream()
                .map(orderMapper::toOrderDto)
                .toList();
    }

    public List<OrderDto> getOrdersByProductId(UUID productId) {
        List<Order> orders = orderRepository.findOrdersByProductId(productId);
        return orders.stream()
                .map(orderMapper::toOrderDto)
                .toList();
    }

    @Transactional
    public OrderDto create(OrderCreateDto dto) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new InvalidRequestException("Order must contain at least one item");
        }

        Order order = new Order();
        order.setCode(dto.getCode());
        order.setCost(dto.getCost());
        order.setItems(new ArrayList<>());
        Map<UUID, Long> requestedQuantityByProduct = new HashMap<>();

        for (OrderItemDto itemDto : dto.getItems()) {
            if (itemDto == null || itemDto.getProductId() == null) {
                throw new InvalidRequestException("Order item productId is required");
            }
            if (itemDto.getQuantity() == null || itemDto.getQuantity() <= 0) {
                throw new InvalidRequestException("Order item quantity must be greater than 0");
            }

            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", itemDto.getProductId()));
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(itemDto.getQuantity());
            order.getItems().add(item);
            requestedQuantityByProduct.merge(product.getId(), itemDto.getQuantity().longValue(), Long::sum);
        }

        reserveStock(requestedQuantityByProduct);

        Order saved = orderRepository.save(order);
        return orderMapper.toOrderDto(saved);
    }

    @Transactional
    public OrderDto patch(UUID id, JsonNode patchNode) throws IOException {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));

        OrderDto dto = orderMapper.toOrderDto(order);
        objectMapper.readerForUpdating(dto).readValue(patchNode);
        orderMapper.updateOrderFromDto(dto, order);

        Order updated = orderRepository.save(order);
        return orderMapper.toOrderDto(updated);
    }

    public List<UUID> patchMany(List<UUID> ids, JsonNode patchNode) throws IOException {
        List<Order> orders = orderRepository.findAllById(ids);
        for (Order order : orders) {
            OrderDto dto = orderMapper.toOrderDto(order);
            objectMapper.readerForUpdating(dto).readValue(patchNode);
            orderMapper.updateOrderFromDto(dto, order);
        }
        List<Order> updated = orderRepository.saveAll(orders);
        return updated.stream().map(Order::getId).toList();
    }

    @Transactional
    public OrderDto delete(UUID id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            orderRepository.delete(order);
        }
        return order == null ? null : orderMapper.toOrderDto(order);
    }

    @Transactional
    public void deleteMany(List<UUID> ids) {
        orderRepository.deleteAllById(ids);
    }

    private void reserveStock(Map<UUID, Long> requestedQuantityByProduct) {
        for (Map.Entry<UUID, Long> entry : requestedQuantityByProduct.entrySet()) {
            UUID productId = entry.getKey();
            long requestedQuantity = entry.getValue();

            List<StockItem> stockItems = new ArrayList<>(stockItemRepository.findStockItemsByProductId(productId));
            stockItems.sort(Comparator.comparing(stockItem -> stockItem.getId().getWarehouseId()));

            long availableQuantity = stockItems.stream()
                    .map(StockItem::getQuantity)
                    .filter(Objects::nonNull)
                    .mapToLong(Long::longValue)
                    .sum();

            if (availableQuantity < requestedQuantity) {
                throw new BusinessLogicException(
                        "Insufficient stock for product '%s': requested %d, available %d"
                                .formatted(productId, requestedQuantity, availableQuantity)
                );
            }

            long remainingToReserve = requestedQuantity;
            for (StockItem stockItem : stockItems) {
                long currentQuantity = stockItem.getQuantity() == null ? 0L : stockItem.getQuantity();
                if (currentQuantity <= 0 || remainingToReserve == 0) {
                    continue;
                }

                long reservedQuantity = Math.min(currentQuantity, remainingToReserve);
                stockItem.setQuantity(currentQuantity - reservedQuantity);
                remainingToReserve -= reservedQuantity;
            }

            stockItemRepository.saveAll(stockItems);
            eventPublisher.publishEvent(new ProductStockChangedEvent(productId));
        }
    }
}
