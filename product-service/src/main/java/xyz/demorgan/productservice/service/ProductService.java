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
import xyz.demorgan.productservice.store.dto.ProductDto;
import xyz.demorgan.productservice.store.filter.ProductFilter;
import xyz.demorgan.productservice.store.mapper.ProductMapper;
import xyz.demorgan.productservice.store.repo.ProductRepository;
import xyz.demorgan.productservice.store.entity.Product;

import java.io.IOException;
import java.util.*;

@RequiredArgsConstructor
@Service
public class ProductService {

    private final ProductMapper productMapper;

    private final ProductRepository productRepository;

    private final ObjectMapper objectMapper;

    public Page<ProductDto> getAll(ProductFilter filter, Pageable pageable) {
        Specification<Product> spec = filter.toSpecification();
        Page<Product> products = productRepository.findAll(spec, pageable);
        return products.map(productMapper::toProductDto);
    }

    public ProductDto getOne(UUID id) {
        Optional<Product> productOptional = productRepository.findById(id);
        return productMapper.toProductDto(productOptional.orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id `%s` not found".formatted(id))));
    }

    public List<ProductDto> getMany(List<UUID> ids) {
        List<Product> products = productRepository.findAllById(ids);
        return products.stream()
                .map(productMapper::toProductDto)
                .toList();
    }

    public ProductDto create(ProductDto dto) {
        Product product = productMapper.toEntity(dto);
        Product resultProduct = productRepository.save(product);
        return productMapper.toProductDto(resultProduct);
    }

    public ProductDto patch(UUID id, JsonNode patchNode) throws IOException {
        Product product = productRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity with id `%s` not found".formatted(id)));

        ProductDto productDto = productMapper.toProductDto(product);
        objectMapper.readerForUpdating(productDto).readValue(patchNode);
        productMapper.updateWithNull(productDto, product);

        Product resultProduct = productRepository.save(product);
        return productMapper.toProductDto(resultProduct);
    }

    public List<UUID> patchMany(List<UUID> ids, JsonNode patchNode) throws IOException {
        Collection<Product> products = productRepository.findAllById(ids);

        for (Product product : products) {
            ProductDto productDto = productMapper.toProductDto(product);
            objectMapper.readerForUpdating(productDto).readValue(patchNode);
            productMapper.updateWithNull(productDto, product);
        }

        List<Product> resultProducts = productRepository.saveAll(products);
        return resultProducts.stream()
                .map(Product::getId)
                .toList();
    }

    @Transactional
    public ProductDto delete(UUID id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            productRepository.delete(product);
        }
        return productMapper.toProductDto(product);
    }

    @Transactional
    public void deleteMany(List<UUID> ids) {
        productRepository.deleteAllById(ids);
    }

    public void addPhotoUrl(UUID productId, String url) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));
        List<String> photos = product.getPhoto();
        photos.add(url);
        productRepository.save(product);
    }

    public void removePhotoUrl(UUID productId, String url) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        List<String> updatedPhotos = new ArrayList<>(product.getPhoto());
        if (!updatedPhotos.remove(url)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo URL not found in product");
        }

        product.setPhoto(updatedPhotos);
        productRepository.save(product);
    }
}
