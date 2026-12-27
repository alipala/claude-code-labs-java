package com.example.orders.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.example.orders.config.DiscountProperties;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.db.OrderLineEntity;
import com.example.orders.domain.enums.OrderStatus;
import com.example.orders.rule.discount.DiscountRule;
import org.junit.jupiter.api.Test;

class PriceCalculatorTest {

    private final PriceCalculator prices = new PriceCalculator(
            new DiscountRule(new DiscountProperties(new BigDecimal("100.00"), new BigDecimal("10"))));

    @Test
    void addsUpTheLines() {
        assertThat(prices.totalOf(orderOf(line(1, "34.95"), line(3, "4.50")))).isEqualByComparingTo("48.45");
    }

    @Test
    void takesTheDiscountOff() {
        assertThat(prices.totalOf(orderOf(line(2, "100.00")))).isEqualByComparingTo("180.00");
    }

    private static OrderLineEntity line(int quantity, String unitPrice) {
        return new OrderLineEntity("HOM-101", "Desk lamp", "home", quantity, new BigDecimal(unitPrice));
    }

    private static OrderEntity orderOf(OrderLineEntity... lines) {
        return new OrderEntity(501L, LocalDate.of(2026, 12, 1), OrderStatus.NEW, List.of(lines));
    }
}
