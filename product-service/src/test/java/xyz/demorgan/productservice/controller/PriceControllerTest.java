package xyz.demorgan.productservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import xyz.demorgan.productservice.store.entity.Price;
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.repo.PriceRepository;
import xyz.demorgan.productservice.store.repo.ProductRepository;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.docker.compose.enabled=true",
        "spring.docker.compose.skip.in-tests=false",
        "spring.docker.compose.stop.command=down",
        "spring.docker.compose.file=docker-compose-test.yaml"
})
public class PriceControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PriceRepository priceRepository;
    @Autowired
    private ProductRepository productRepository;

    private Product testProduct;

    @BeforeEach
    public void setup() {

        priceRepository.deleteAll();
        productRepository.deleteAll();

        testProduct = new Product();
        testProduct.setName("Test Product");
        testProduct.setPrice(Double.valueOf(100));
        testProduct = productRepository.save(testProduct);
    }

    @Test
    public void getAll() throws Exception {

        Price price = new Price();
        price.setPrice(Double.valueOf(100));
        price.setDate_from(LocalDateTime.now());
        price.setDate_to(LocalDateTime.now().plusDays(1));
        price.setProduct(testProduct);
        priceRepository.save(price);

        mockMvc.perform(get("/prices")
                        .param("priceGte", "50")
                        .param("priceLte", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andDo(print());
    }

    @Test
    public void create() throws Exception {
        String dto = String.format("""
                {
                    "price": 150.00,
                    "date_from": "2025-06-08T21:51:52.328129",
                    "date_to": "2025-06-08T21:51:52.328272",
                    "product": {
                        "id": "%s"
                    }
                }""", testProduct.getId().toString());

        MvcResult mvcResult = mockMvc.perform(post("/prices")
                        .content(dto)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.price").value(150.00))
                .andExpect(jsonPath("$.date_from").value("2025-06-08T21:51:52.328129"))
                .andExpect(jsonPath("$.date_to").value("2025-06-08T21:51:52.328272"))
                .andExpect(jsonPath("$.product.id").value(testProduct.getId().toString()))
                .andReturn();

        String asString = mvcResult.getResponse().getContentAsString();
        UUID id = UUID.fromString(JsonPath.parse(asString).read("$.id", String.class));

        Price price = priceRepository.findById(id)
                .orElseThrow();

        assertThat(price.getPrice()).isEqualByComparingTo(Double.valueOf(150.00));
        assertThat(price.getDate_from().toString()).contains("2025-06-08T21:51:52.328129");
        assertThat(price.getDate_to().toString()).contains("2025-06-08T21:51:52.328272");
        assertThat(price.getProduct().getId()).isEqualTo(testProduct.getId());

        priceRepository.delete(price);
    }
}