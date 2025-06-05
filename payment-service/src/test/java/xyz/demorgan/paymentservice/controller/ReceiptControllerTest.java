package xyz.demorgan.paymentservice.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for the {@link ReceiptController}
 */
@SpringBootTest
@AutoConfigureMockMvc
public class ReceiptControllerTest {

    @Test
    public void getMany() throws Exception {
        mockMvc.perform(get("/receipts/by-ids")
                        .param("ids", ""))
                .andExpect(status().isOk())
                .andDo(print());
    }

    @Test
    public void getOne() throws Exception {
        mockMvc.perform(get("/receipts/{0}", ""))
                .andExpect(status().isOk())
                .andDo(print());
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void getAll() throws Exception {
        mockMvc.perform(get("/receipts")
                        .param("pageNumber", "0")
                        .param("pageSize", "10")
                        .param("sort", ""))
                .andExpect(status().isOk())
                .andDo(print());
    }

    @BeforeEach
    public void setup() {

    }
}
