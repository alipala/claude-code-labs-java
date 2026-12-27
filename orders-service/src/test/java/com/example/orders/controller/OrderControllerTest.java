package com.example.orders.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.example.orders.controller.mapping.OrderMapperImpl;
import com.example.orders.core.enums.ErrorCode;
import com.example.orders.core.exceptions.ResourceNotFoundException;
import com.example.orders.domain.PricedOrder;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.db.OrderLineEntity;
import com.example.orders.domain.enums.OrderStatus;
import com.example.orders.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** The web layer alone: requests, answers and error codes. The services are mocks. */
@WebMvcTest(OrderController.class)
@Import(OrderMapperImpl.class)
class OrderControllerTest {

    @Autowired
    private MockMvc api;
    @MockitoBean
    private OrderService service;

    @Test
    void returnsAnOrder() throws Exception {
        OrderLineEntity line = new OrderLineEntity("HOM-101", "Desk lamp", "home", 1, new BigDecimal("34.95"));
        OrderEntity order = new OrderEntity(501L, LocalDate.of(2026, 12, 1), OrderStatus.NEW, List.of(line));
        when(service.find(1L)).thenReturn(new PricedOrder(order, new BigDecimal("34.95")));

        api.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(501))
                .andExpect(jsonPath("$.total").value(34.95))
                .andExpect(jsonPath("$.lines[0].sku").value("HOM-101"));
    }

    @Test
    void answersNotFoundWithACode() throws Exception {
        when(service.find(999L)).thenThrow(
                new ResourceNotFoundException(ErrorCode.ORDER_NOT_FOUND, "Order 999 does not exist"));

        api.perform(get("/api/orders/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ORDER_NOT_FOUND"));
    }

    @Test
    void refusesAnOrderWithoutLines() throws Exception {
        api.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\": 600, \"lines\": []}"))
                .andExpect(status().isBadRequest());
    }
}
