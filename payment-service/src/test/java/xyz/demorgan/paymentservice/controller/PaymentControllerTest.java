package xyz.demorgan.paymentservice.controller;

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
import xyz.demorgan.paymentservice.store.entity.Receipt;
import xyz.demorgan.paymentservice.store.repo.ReceiptRepository;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for the {@link PaymentController}
 */
@TestPropertySource(properties = {
        "spring.docker.compose.enabled=true",
        "spring.docker.compose.skip.in-tests=false",
        "spring.docker.compose.stop.command=down",
        "spring.docker.compose.file=docker-compose-test.yaml"
})
@SpringBootTest
@AutoConfigureMockMvc
public class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ReceiptRepository receiptRepository;

    @BeforeEach
    public void setup() {

    }

    @Test
    public void create() throws Exception {
        String dto = """
                {
                    "email": "any@mail.su",
                    "orderId": "71d67a9c-15ee-4ba0-b40c-9992ae2acc68"
                }""";

        MvcResult result = mockMvc.perform(post("/payments")
                        .content(dto)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.orderId").value("71d67a9c-15ee-4ba0-b40c-9992ae2acc68"))
                .andExpect(jsonPath("$.email").value("any@mail.su"))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andReturn();

        String asString = result.getResponse()
                .getContentAsString();
        UUID id = JsonPath.parse(asString)
                .read("$.id");

        Receipt receipt = receiptRepository.findById(id)
                .orElseThrow();

        assertThat(receipt.getEmail()).isEqualTo("any@mail.su");
        assertThat(receipt.getOrderId()).isEqualTo(UUID.fromString("71d67a9c-15ee-4ba0-b40c-9992ae2acc68"));

        receiptRepository.delete(receipt);
    }
}
