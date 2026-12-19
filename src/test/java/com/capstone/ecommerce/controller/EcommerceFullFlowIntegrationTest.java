package com.capstone.ecommerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EcommerceFullFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Journey 1 & 2: User Login returns token and points balance")
    void testUserLogin() throws Exception {
        String loginPayload = """
            {
                "email": "alice@example.com",
                "password": "SecureP@ssw0rd!"
            }
            """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("alice@example.com")))
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.giftPointsBalance", greaterThanOrEqualTo(0)));
    }

    @Test
    @DisplayName("Journey 5 & 6: Access Categories and Brands")
    void testCategoriesAndBrands() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].name", notNullValue()));

        mockMvc.perform(get("/api/brands"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].name", notNullValue()));
    }

    @Test
    @DisplayName("Journey 7: Product Detail includes tentative delivery date and related products")
    void testProductDetailsAndRelated() throws Exception {
        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", notNullValue()))
                .andExpect(jsonPath("$.tentativeDeliveryDate", notNullValue()))
                .andExpect(jsonPath("$.deliveryDaysEstimate", greaterThan(0)));

        mockMvc.perform(get("/api/books/1/related"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));
    }

    @Test
    @DisplayName("Journey 8: Add to Basket and retrieve updated shopping cart")
    void testCartFlow() throws Exception {
        String addPayload = """
            {
                "bookId": 1,
                "quantity": 1
            }
            """;

        mockMvc.perform(post("/api/cart/1/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", is(1)))
                .andExpect(jsonPath("$.items", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.subtotal", greaterThan(0.0)));

        mockMvc.perform(get("/api/cart/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", is(1)))
                .andExpect(jsonPath("$.estimatedTotal", greaterThan(0.0)));
    }

    @Test
    @DisplayName("Journey 10: Payment methods and Gift Points")
    void testPaymentAndGiftPoints() throws Exception {
        mockMvc.perform(get("/api/payments/methods"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        mockMvc.perform(get("/api/gift-points/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId", is(1)))
                .andExpect(jsonPath("$.availablePoints", greaterThanOrEqualTo(0)));
    }

    @Test
    @DisplayName("Journey 2, 3 & 4: Order History, Buy In Again, and Recommendations")
    void testOrderHistoryAndRecommendations() throws Exception {
        mockMvc.perform(get("/api/orders/history/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].canCancel", is(true)));

        mockMvc.perform(get("/api/recommendations/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));
    }

    @Test
    @DisplayName("Journey 12: Cancel Order within 48 hours succeeds")
    void testCancelOrderEndpoint() throws Exception {
        mockMvc.perform(post("/api/orders/1/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\": \"Test 48hr cancellation\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")))
                .andExpect(jsonPath("$.message", containsString("48-hour policy window")));
    }
}
