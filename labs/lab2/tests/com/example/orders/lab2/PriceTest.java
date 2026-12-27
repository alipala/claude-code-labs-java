package com.example.orders.lab2;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.example.orders.config.DiscountProperties;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.db.OrderLineEntity;
import com.example.orders.domain.enums.OrderStatus;
import com.example.orders.rule.discount.DiscountRule;
import com.example.orders.service.PriceCalculator;
import org.junit.jupiter.api.Test;

/** Lab 2: what a customer pays. Never change this file: fix the code. */
class PriceTest {

    private final PriceCalculator prices = new PriceCalculator(
            new DiscountRule(new DiscountProperties(new BigDecimal("100.00"), new BigDecimal("10"))));

    @Test
    void anOrderJustBelow100GetsNoDiscount() {
        assertThat(prices.totalOf(orderOf("99.99"))).isEqualByComparingTo("99.99");
    }

    @Test
    void anOrderOfExactly100GetsTheDiscount() {
        assertThat(prices.totalOf(orderOf("100.00"))).isEqualByComparingTo("90.00");
    }

    @Test
    void halfACentGoesUp() {
        assertThat(prices.totalOf(orderOf("112.35"))).isEqualByComparingTo("101.12");
    }

    private static OrderEntity orderOf(String amount) {
        OrderLineEntity line = new OrderLineEntity("HOM-101", "Desk lamp", "home", 1, new BigDecimal(amount));
        return new OrderEntity(501L, LocalDate.of(2026, 12, 1), OrderStatus.NEW, List.of(line));
    }
}
