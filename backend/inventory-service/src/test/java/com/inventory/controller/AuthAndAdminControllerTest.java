package com.inventory.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.model.InventoryType;
import com.inventory.model.Role;
import com.inventory.model.UserAccount;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockMovementRepository;
import com.inventory.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndAdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockMovementRepository movementRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void resetDatabase() {
        movementRepository.deleteAll();
        productRepository.deleteAll();
        userAccountRepository.deleteAll();

        userAccountRepository.save(new UserAccount(
                "Admin User",
                "admin@test.local",
                passwordEncoder.encode("AdminPass123"),
                "HQ",
                Role.ADMIN,
                InventoryType.GENERAL_RETAIL
        ));
    }

    @Test
    void enforcesRoleAccessAndAllowsPublicOverview() throws Exception {
        mockMvc.perform(get("/api/v1/public/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.verticals.length()").value(5));

        String registerResponse = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "School Manager",
                                  "email": "school@test.local",
                                  "password": "UserPass123",
                                  "organizationName": "Oakridge",
                                  "inventoryType": "SCHOOL_STOCK"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String customerToken = objectMapper.readTree(registerResponse).path("data").path("token").asText();

        mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "productCode": "SCH-BOOK-1",
                                  "name": "Science Book",
                                  "category": "Textbooks",
                                  "unitPrice": 350.00,
                                  "quantity": 12,
                                  "reorderLevel": 3
                                }
                                """))
                .andExpect(status().isCreated());

        // Customer cannot access Admin routes
        mockMvc.perform(get("/api/v1/admin/products")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.statusCode").value(403));

        // Admin logs in and views all customers' uploaded products
        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@test.local\",\"password\":\"AdminPass123\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String adminToken = objectMapper.readTree(loginResponse).path("data").path("token").asText();

        mockMvc.perform(get("/api/v1/admin/products")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].productCode").value("SCH-BOOK-1"))
                .andExpect(jsonPath("$.data[0].organizationName").value("Oakridge"));
    }
}
