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
import xyz.demorgan.productservice.store.entity.Product;
import xyz.demorgan.productservice.store.repo.ProductRepository;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for the {@link ProductController}
 */
@TestPropertySource(properties = {
        "spring.docker.compose.enabled=true",
        "spring.docker.compose.skip.in-tests=false",
        "spring.docker.compose.stop.command=down",
        "spring.docker.compose.file=docker-compose-test.yaml"
})

@SpringBootTest
@AutoConfigureMockMvc
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    public void setup() {

    }

    @Test
    public void getAll() throws Exception {
        mockMvc.perform(get("/products")
                        .param("code", "0")
                        .param("nameStarts", "")
                        .param("priceGte", "0")
                        .param("priceLte", "0")
                        .param("photo", "")
                        .param("description", "")
                        .param("pageNumber", "0")
                        .param("pageSize", "0")
                        .param("sort", ""))
                .andExpect(status().isOk())
                .andDo(print());
    }

    @Test
    public void create() throws Exception {
        String dto = """
                {
                    "code": 43242,
                    "name": "Товар",
                    "price": 300,
                    "photo": "string",
                    "description": "Товар"
                }""";

        MvcResult mvcResult = mockMvc.perform(post("/products")
                        .content(dto)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(43242))
                .andExpect(jsonPath("$.name").value("Товар"))
                .andExpect(jsonPath("$.price").value(300))
                .andExpect(jsonPath("$.photo").value("string"))
                .andExpect(jsonPath("$.description").value("Товар"))
                .andReturn();

        String asString = mvcResult.getResponse().getContentAsString();
        UUID id = UUID.fromString(JsonPath.parse(asString).read("$.id", String.class));

        Product product = productRepository.findById(id)
                .orElseThrow();

        assertThat(product.getCode()).isEqualTo(43242);
        assertThat(product.getName()).isEqualTo("Товар");
        assertThat(product.getPrice()).isEqualTo(300);
        assertThat(product.getPhoto()).isEqualTo("string");
        assertThat(product.getDescription()).isEqualTo("Товар");

        productRepository.delete(product);
    }
}
