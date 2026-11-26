package com.example.grocery.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    private long createAndGetId(String url, String json) throws Exception {
        String body = mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = objectMapper.readTree(body);
        return node.get("id").asLong();
    }

    @Test
    void getUnknownCustomer_returns404() throws Exception {
        mockMvc.perform(get("/api/customers/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createCustomer_invalidBody_returns400() throws Exception {
        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void fullOrderFlow() throws Exception {
        long customerId = createAndGetId("/api/customers",
                "{\"name\":\"Ravi\",\"email\":\"ravi.flow@example.com\",\"address\":\"5 Park St\",\"phone\":\"9123456780\"}");
        long milkId = createAndGetId("/api/grocery-items",
                "{\"name\":\"Milk\",\"category\":\"Dairy\",\"price\":2.50,\"quantity\":20}");
        long eggsId = createAndGetId("/api/grocery-items",
                "{\"name\":\"Eggs\",\"category\":\"Dairy\",\"price\":3.00,\"quantity\":30}");

        // duplicate email -> 409
        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ravi 2\",\"email\":\"ravi.flow@example.com\",\"address\":\"x\",\"phone\":\"9123456780\"}"))
                .andExpect(status().isConflict());

        // create order
        String orderJson = "{\"customerId\":" + customerId + ",\"groceryItemIds\":[" + milkId + "," + eggsId + "]}";
        long orderId = createAndGetId("/api/orders", orderJson);

        mockMvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(5.5))
                .andExpect(jsonPath("$.groceryItems", hasSize(2)));

        mockMvc.perform(get("/api/customers/" + customerId + "/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // update order to a single item
        mockMvc.perform(put("/api/orders/" + orderId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":" + customerId + ",\"groceryItemIds\":[" + milkId + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(2.5));

        // cannot delete customer / item that is used by an order
        mockMvc.perform(delete("/api/customers/" + customerId)).andExpect(status().isConflict());
        mockMvc.perform(delete("/api/grocery-items/" + milkId)).andExpect(status().isConflict());

        // delete order, then the rest
        mockMvc.perform(delete("/api/orders/" + orderId)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/orders/" + orderId)).andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/customers/" + customerId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/grocery-items/" + milkId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/grocery-items/" + eggsId)).andExpect(status().isNoContent());
    }

    @Test
    void createOrder_unknownCustomer_returns404() throws Exception {
        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":424242,\"groceryItemIds\":[1]}"))
                .andExpect(status().isNotFound());
    }
}
