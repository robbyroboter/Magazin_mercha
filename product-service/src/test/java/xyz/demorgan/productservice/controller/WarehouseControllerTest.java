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
import xyz.demorgan.productservice.store.entity.Warehouse;
import xyz.demorgan.productservice.store.repo.WarehouseRepository;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for the {@link WarehouseController}
 */

@TestPropertySource(properties = {
        "spring.docker.compose.enabled=true",
        "spring.docker.compose.skip.in-tests=false",
        "spring.docker.compose.stop.command=down",
        "spring.docker.compose.file=docker-compose-test.yaml"
})

@SpringBootTest
@AutoConfigureMockMvc
public class WarehouseControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private WarehouseRepository warehouseRepository;

    @BeforeEach
    public void setup() {

    }

    @Test
    public void create() throws Exception {
        String dto = """
                {
                    "address": "Подлесная 2",
                    "maxCapacity": 9999
                }""";

        MvcResult mvcResult = mockMvc.perform(post("/warehouses")
                        .content(dto)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.address").value("Подлесная 2"))
                .andExpect(jsonPath("$.maxCapacity").value(9999))
                .andReturn();

        String asString = mvcResult.getResponse().getContentAsString();
        UUID id = UUID.fromString(JsonPath.parse(asString).read("$.id", String.class));

        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow();

        assertThat(warehouse.getAddress()).isEqualTo("Подлесная 2");
        assertThat(warehouse.getMaxCapacity()).isEqualTo(9999);

        warehouseRepository.delete(warehouse);
    }
}
