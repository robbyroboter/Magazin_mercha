package xyz.demorgan.productservice.controller;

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
import xyz.demorgan.productservice.store.entity.Order;
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.repo.OrderRepository;
import xyz.demorgan.productservice.store.repo.PriceRepository;
import xyz.demorgan.productservice.store.repo.ProductRepository;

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
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private PriceRepository priceRepository;

    private Product testProduct;

    @BeforeEach
    public void setup() {
        orderRepository.deleteAll();
        priceRepository.deleteAll();
        productRepository.deleteAll();

        testProduct = new Product();
        testProduct.setName("Test Product");
        testProduct.setPrice(Double.valueOf(100.00));
        testProduct = productRepository.save(testProduct);
    }

    @Test
    public void create() throws Exception {
        String dto = String.format("""
                {
                    "code": "ORDER-123",
                    "product": {
                        "id": "%s"
                    },
                    "cost": 5423.50
                }""", testProduct.getId().toString());

        MvcResult mvcResult = mockMvc.perform(post("/orders")
                        .content(dto)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("ORDER-123"))
                .andExpect(jsonPath("$.product.id").value(testProduct.getId().toString()))
                .andExpect(jsonPath("$.cost").value(5423.50))
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        String response = mvcResult.getResponse().getContentAsString();
        UUID orderId = UUID.fromString(JsonPath.parse(response).read("$.id", String.class));

        Order order = orderRepository.findById(orderId).orElseThrow();

        assertThat(order.getCode()).isEqualTo("ORDER-123");
        assertThat(order.getProduct().getId()).isEqualTo(testProduct.getId());
        assertThat(order.getCost()).isEqualByComparingTo(Double.valueOf(5423.50));

    }

    @Test
    public void getOne() throws Exception {
        Order order = new Order();
        order.setCode("TEST-ORDER");
        order.setProduct(testProduct);
        order.setCost(Double.valueOf(100.00));
        order = orderRepository.save(order);

        mockMvc.perform(get("/orders/{id}", order.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId().toString()))
                .andExpect(jsonPath("$.code").value("TEST-ORDER"))
                .andExpect(jsonPath("$.product.id").value(testProduct.getId().toString()))
                .andExpect(jsonPath("$.cost").value(100.00))
                .andDo(print());

        orderRepository.delete(order);
    }
}