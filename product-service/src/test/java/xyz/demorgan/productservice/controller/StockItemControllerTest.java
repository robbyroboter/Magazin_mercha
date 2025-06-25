package xyz.demorgan.productservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.entity.StockItem;
import xyz.demorgan.productservice.store.entity.Warehouse;
import xyz.demorgan.productservice.store.repo.ProductRepository;
import xyz.demorgan.productservice.store.repo.StockItemRepository;
import xyz.demorgan.productservice.store.repo.WarehouseRepository;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@TestPropertySource(properties = {
        "spring.docker.compose.enabled=true",
        "spring.docker.compose.skip.in-tests=false",
        "spring.docker.compose.stop.command=down",
        "spring.docker.compose.file=docker-compose-test.yaml"
})

@SpringBootTest
@AutoConfigureMockMvc
public class StockItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StockItemRepository stockItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Product testProduct;
    private Warehouse testWarehouse;
    private StockItem testStockItem;

    @BeforeEach
    void setUp() {
        // Очищаем базу и создаем тестовые данные
        stockItemRepository.deleteAll();
        productRepository.deleteAll();
        warehouseRepository.deleteAll();

        testProduct = new Product();
        testProduct.setName("Test Product");
        testProduct.setPrice(100.0);
        testProduct = productRepository.save(testProduct);

        testWarehouse = new Warehouse();
        testWarehouse.setAddress("Test Address");
        testWarehouse.setMaxCapacity(10000L);
        testWarehouse = warehouseRepository.save(testWarehouse);

        testStockItem = new StockItem();
        testStockItem.setProduct(testProduct);
        testStockItem.setWarehouse(testWarehouse);
        testStockItem.setQuantity(500L);
        testStockItem = stockItemRepository.save(testStockItem);
    }

    @AfterEach
    void tearDown() {
        stockItemRepository.deleteAll();
        productRepository.deleteAll();
        warehouseRepository.deleteAll();
    }

    @Test
    void getOne() throws Exception {
        mockMvc.perform(get("/stockItems/{id}", testStockItem.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testStockItem.getId().toString()))
                .andExpect(jsonPath("$.product.id").value(testProduct.getId().toString()))
                .andExpect(jsonPath("$.warehouse.id").value(testWarehouse.getId().toString()))
                .andExpect(jsonPath("$.quantity").value(500))
                .andDo(print());
    }

}