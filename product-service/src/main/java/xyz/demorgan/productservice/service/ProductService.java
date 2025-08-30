package xyz.demorgan.productservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import xyz.demorgan.productservice.exception.ResourceNotFoundException;
import xyz.demorgan.productservice.store.dto.ProductDto;
import xyz.demorgan.productservice.store.filter.ProductFilter;
import xyz.demorgan.productservice.store.mapper.ProductMapper;
import xyz.demorgan.productservice.store.repo.ProductRepository;
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.dto.ProductStatusDto;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
                new ResourceNotFoundException("Product", id)));
    }

    public List<ProductDto> getMany(List<UUID> ids) {
        List<Product> products = productRepository.findAllById(ids);
        return products.stream()
                .map(productMapper::toProductDto)
                .toList();
    }

    public List<String> getAllCategories() {
        return productRepository.findAllDistinctCategories();
    }

    public ProductDto create(ProductDto dto) {
        Product product = productMapper.toEntity(dto);
        Product resultProduct = productRepository.save(product);
        return productMapper.toProductDto(resultProduct);
    }

    public ProductDto patch(UUID id, JsonNode patchNode) throws IOException {
        Product product = productRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Product", id));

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
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        product.setVisible(false);
        productRepository.save(product);

        return productMapper.toProductDto(product);
    }

    @Transactional
    public void deleteMany(List<UUID> ids) {
        List<Product> products = productRepository.findAllById(ids);
        for (Product product : products) {
            product.setVisible(false);
        }
        productRepository.saveAll(products);
    }

    @Transactional
    public void addPhotoUrl(UUID productId, String url) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));
        List<String> photos = product.getPhoto();
        photos.add(url);
        productRepository.save(product);
    }

    @Transactional
    public List<String> removeAllPhotos(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));
        List<String> photoUrls = List.copyOf(product.getPhoto());
        product.getPhoto().clear();
        productRepository.save(product);
        return photoUrls;
    }

    @Transactional
    public ProductDto restore(UUID id) {
        int updated = productRepository.restoreVisibleById(id);

        if (updated == 0) {
            throw new ResourceNotFoundException("Product", id);
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        return productMapper.toProductDto(product);
    }

    @Transactional
    public List<ProductStatusDto> getAllForAdmin() {
        List<Product> products = productRepository.findAllRaw();
        return products.stream()
                .map(p -> new ProductStatusDto(productMapper.toProductDto(p), p.isVisible()))
                .toList();
    }
}
