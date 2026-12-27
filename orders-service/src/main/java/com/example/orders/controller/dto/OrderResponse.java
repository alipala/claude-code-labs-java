package com.example.orders.controller.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.example.orders.domain.enums.OrderStatus;

/** What the API returns for an order. */
public record OrderResponse(Long id, Long customerId, LocalDate placedOn, OrderStatus status,
                            BigDecimal total, List<Line> lines) {

    public record Line(String sku, String product, String category, int quantity, BigDecimal unitPrice) {
    }
}
