package xyz.demorgan.productservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import xyz.demorgan.productservice.store.dto.WarehouseDto;
import xyz.demorgan.productservice.store.entity.Warehouse;
import xyz.demorgan.productservice.store.filter.WarehouseFilter;
import xyz.demorgan.productservice.store.mapper.WarehouseMapper;
import xyz.demorgan.productservice.store.repo.WarehouseRepository;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class WarehouseService{

    private final WarehouseMapper warehouseMapper;

    private final WarehouseRepository warehouseRepository;

    private final ObjectMapper objectMapper;

    public Page<WarehouseDto> getAll(WarehouseFilter filter, Pageable pageable) {
        Specification<Warehouse> spec = filter.toSpecification();
        Page<Warehouse> warehouses = warehouseRepository.findAll(spec, pageable);
        return warehouses.map(warehouseMapper::toWarehouseDto);
    }

    public WarehouseDto getOne(UUID id) {
        Optional<Warehouse> warehouseOptional = warehouseRepository.findById(id);
        return warehouseMapper.toWarehouseDto(warehouseOptional.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id `%s` not found".formatted(id))));
    }

    public List<WarehouseDto> getMany(List<UUID> ids) {
        List<Warehouse> warehouses = warehouseRepository.findAllById(ids);
        return warehouses.stream()
                .map(warehouseMapper::toWarehouseDto)
                .toList();
    }

    public WarehouseDto create(WarehouseDto dto) {
        Warehouse warehouse = warehouseMapper.toEntity(dto);
        Warehouse resultWarehouse = warehouseRepository.save(warehouse);
        return warehouseMapper.toWarehouseDto(resultWarehouse);
    }

    public WarehouseDto patch(UUID id, JsonNode patchNode) throws IOException {
        Warehouse warehouse = warehouseRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id `%s` not found".formatted(id)));

        WarehouseDto warehouseDto = warehouseMapper.toWarehouseDto(warehouse);
        objectMapper.readerForUpdating(warehouseDto).readValue(patchNode);
        warehouseMapper.updateWithNull(warehouseDto, warehouse);

        Warehouse resultWarehouse = warehouseRepository.save(warehouse);
        return warehouseMapper.toWarehouseDto(resultWarehouse);
    }

    public List<UUID> patchMany(List<UUID> ids, JsonNode patchNode) throws IOException {
        Collection<Warehouse> warehouses = warehouseRepository.findAllById(ids);

        for (Warehouse warehouse : warehouses) {
            WarehouseDto warehouseDto = warehouseMapper.toWarehouseDto(warehouse);
            objectMapper.readerForUpdating(warehouseDto).readValue(patchNode);
            warehouseMapper.updateWithNull(warehouseDto, warehouse);
        }

        List<Warehouse> resultWarehouses = warehouseRepository.saveAll(warehouses);
        return resultWarehouses.stream()
                .map(Warehouse::getId)
                .toList();
    }

    public WarehouseDto delete(UUID id) {
        Warehouse warehouse = warehouseRepository.findById(id).orElse(null);
        if (warehouse != null) {
            warehouseRepository.delete(warehouse);
        }
        return warehouseMapper.toWarehouseDto(warehouse);
    }

    public void deleteMany(List<UUID> ids) {
        warehouseRepository.deleteAllById(ids);
    }
}
