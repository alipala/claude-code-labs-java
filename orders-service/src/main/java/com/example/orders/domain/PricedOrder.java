package com.example.orders.domain;

import java.math.BigDecimal;

import com.example.orders.domain.db.OrderEntity;

/** An order, and what the customer pays for it. */
public record PricedOrder(OrderEntity order, BigDecimal total) {
}
