package xyz.demorgan.productservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import xyz.demorgan.productservice.store.dto.OrderDto;
import xyz.demorgan.productservice.store.entity.Order;
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.filter.OrderFilter;
import xyz.demorgan.productservice.store.mapper.OrderMapper;
import xyz.demorgan.productservice.store.repo.OrderRepository;
import xyz.demorgan.productservice.store.repo.ProductRepository;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class OrderService {

    private final OrderMapper orderMapper;

    private final OrderRepository orderRepository;

    private final ProductRepository productRepository;

    private final ObjectMapper objectMapper;

    public Page<OrderDto> getAll(OrderFilter filter, Pageable pageable) {
        Specification<Order> spec = filter.toSpecification();
        Page<Order> orders = orderRepository.findAll(spec, pageable);
        return orders.map(orderMapper::toOrderDto);
    }

    public OrderDto getOne(UUID id) {
        Optional<Order> orderOptional = orderRepository.findById(id);
        return orderMapper.toOrderDto(orderOptional.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id `%s` not found".formatted(id))));
    }

    public List<OrderDto> getMany(List<UUID> ids) {
        List<Order> orders = orderRepository.findAllById(ids);
        return orders.stream()
                .map(orderMapper::toOrderDto)
                .toList();
    }

    @Transactional
    public OrderDto create(OrderDto dto) {

        Order order = new Order();
        order.setCode(dto.getCode());
        order.setCost(dto.getCost());

        List<Product> products = dto.getProducts().stream()
                .map(pdto -> productRepository.findById(pdto.getId())
                        .orElseThrow(() -> new EntityNotFoundException("Product not found: " + pdto.getId())))
                .collect(Collectors.toList());

        order.setProducts(products);

        Order resultOrder = orderRepository.save(order);
        return orderMapper.toOrderDto(resultOrder);
    }

    public OrderDto patch(UUID id, JsonNode patchNode) throws IOException {
        Order order = orderRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id `%s` not found".formatted(id)));

        OrderDto orderDto = orderMapper.toOrderDto(order);
        objectMapper.readerForUpdating(orderDto).readValue(patchNode);
        orderMapper.updateWithNull(orderDto, order);

        Order resultOrder = orderRepository.save(order);
        return orderMapper.toOrderDto(resultOrder);
    }

    public List<UUID> patchMany(List<UUID> ids, JsonNode patchNode) throws IOException {
        Collection<Order> orders = orderRepository.findAllById(ids);

        for (Order order : orders) {
            OrderDto orderDto = orderMapper.toOrderDto(order);
            objectMapper.readerForUpdating(orderDto).readValue(patchNode);
            orderMapper.updateWithNull(orderDto, order);
        }

        List<Order> resultOrders = orderRepository.saveAll(orders);
        return resultOrders.stream()
                .map(Order::getId)
                .toList();
    }

    public OrderDto delete(UUID id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            orderRepository.delete(order);
        }
        return orderMapper.toOrderDto(order);
    }

    public void deleteMany(List<UUID> ids) {
        orderRepository.deleteAllById(ids);
    }
}
