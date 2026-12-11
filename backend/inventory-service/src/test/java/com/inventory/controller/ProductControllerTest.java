package com.inventory.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockMovementRepository;
import com.inventory.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockMovementRepository movementRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    private String customerToken;

    @BeforeEach
    void resetAndRegisterCustomer() throws Exception {
        movementRepository.deleteAll();
        productRepository.deleteAll();
        userAccountRepository.deleteAll();

        String registerPayload = """
                {
                  "fullName": "Anita Banking",
                  "email": "anita@metrobank.local",
                  "password": "Password123",
                  "organizationName": "MetroBank",
                  "inventoryType": "BANKING_INVENTORY"
                }
                """;
        String body = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.statusCode").value(201))
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        customerToken = root.path("data").path("token").asText();
    }

    @Test
    void fullProductRestLifecycleWithCommonEnvelope() throws Exception {
        String createBody = """
                {
                  "productCode": "BNK-TOKEN-900",
                  "name": "Hardware Security Token",
                  "category": "Security Tokens",
                  "unitPrice": 1499.00,
                  "quantity": 6,
                  "reorderLevel": 2
                }
                """;

        mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.productCode").value("BNK-TOKEN-900"))
                .andExpect(jsonPath("$.data.stockValue").value(8994.00));

        mockMvc.perform(post("/api/v1/products/BNK-TOKEN-900/sell")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 4, \"note\": \"Branch issue\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.quantity").value(2))
                .andExpect(jsonPath("$.data.lowStock").value(true));

        mockMvc.perform(post("/api/v1/products/BNK-TOKEN-900/sell")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 5}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.statusCode").value(409));

        mockMvc.perform(get("/api/v1/products/summary")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalProducts").value(1))
                .andExpect(jsonPath("$.data.lowStockCount").value(1));

        mockMvc.perform(delete("/api/v1/products/BNK-TOKEN-900")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void rejectsUnauthenticatedAndInvalidPayloads() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.statusCode").value(401));

        mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productCode\":\"\",\"name\":\"\",\"category\":\"\",\"unitPrice\":-5,\"quantity\":-1,\"reorderLevel\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data.productCode").exists())
                .andExpect(jsonPath("$.data.unitPrice").exists());
    }
}
