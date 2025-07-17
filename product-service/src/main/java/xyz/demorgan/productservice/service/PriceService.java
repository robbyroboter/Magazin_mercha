package xyz.demorgan.productservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import xyz.demorgan.productservice.store.dto.PriceDto;
import xyz.demorgan.productservice.store.entity.Price;
import xyz.demorgan.productservice.store.filter.PriceFilter;
import xyz.demorgan.productservice.store.mapper.PriceMapper;
import xyz.demorgan.productservice.store.repo.PriceRepository;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class PriceService{

    private final PriceMapper priceMapper;

    private final PriceRepository priceRepository;

    private final ObjectMapper objectMapper;

    public Page<PriceDto> getAll(PriceFilter filter, Pageable pageable) {
        Specification<Price> spec = filter.toSpecification();
        Page<Price> prices = priceRepository.findAll(spec, pageable);
        return prices.map(priceMapper::toPriceDto);
    }

    public PriceDto getOne(UUID id) {
        Optional<Price> priceOptional = priceRepository.findById(id);
        return priceMapper.toPriceDto(priceOptional.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id `%s` not found".formatted(id))));
    }

    public List<PriceDto> getMany(List<UUID> ids) {
        List<Price> prices = priceRepository.findAllById(ids);
        return prices.stream()
                .map(priceMapper::toPriceDto)
                .toList();
    }

    public PriceDto create(PriceDto dto) {
        Price price = priceMapper.toEntity(dto);
        Price resultPrice = priceRepository.save(price);
        return priceMapper.toPriceDto(resultPrice);
    }

    public PriceDto patch(UUID id, JsonNode patchNode) throws IOException {
        Price price = priceRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id `%s` not found".formatted(id)));

        PriceDto priceDto = priceMapper.toPriceDto(price);
        objectMapper.readerForUpdating(priceDto).readValue(patchNode);
        priceMapper.updateWithNull(priceDto, price);

        Price resultPrice = priceRepository.save(price);
        return priceMapper.toPriceDto(resultPrice);
    }

    public List<UUID> patchMany(List<UUID> ids, JsonNode patchNode) throws IOException {
        Collection<Price> prices = priceRepository.findAllById(ids);

        for (Price price : prices) {
            PriceDto priceDto = priceMapper.toPriceDto(price);
            objectMapper.readerForUpdating(priceDto).readValue(patchNode);
            priceMapper.updateWithNull(priceDto, price);
        }

        List<Price> resultPrices = priceRepository.saveAll(prices);
        return resultPrices.stream()
                .map(Price::getId)
                .toList();
    }

    @Transactional
    public PriceDto delete(UUID id) {
        Price price = priceRepository.findById(id).orElse(null);
        if (price != null) {
            priceRepository.delete(price);
        }
        return priceMapper.toPriceDto(price);
    }

    @Transactional
    public void deleteMany(List<UUID> ids) {
        priceRepository.deleteAllById(ids);
    }
}
