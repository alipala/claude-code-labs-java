package com.example.orders.rule.discount;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import com.example.orders.config.DiscountProperties;
import org.junit.jupiter.api.Test;

class DiscountRuleTest {

    private final DiscountRule rule =
            new DiscountRule(new DiscountProperties(new BigDecimal("100.00"), new BigDecimal("10")));

    @Test
    void givesNoDiscountOnASmallOrder() {
        assertThat(rule.percentFor(new BigDecimal("40.00"))).isEqualByComparingTo("0");
    }

    @Test
    void givesTheDiscountOnALargeOrder() {
        assertThat(rule.percentFor(new BigDecimal("250.00"))).isEqualByComparingTo("10");
    }
}
