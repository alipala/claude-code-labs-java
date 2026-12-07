package com.example.orders.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.db.OrderLineEntity;
import com.example.orders.rule.discount.DiscountRule;
import org.springframework.stereotype.Service;

/** Works out what a customer pays for an order. */
@Service
public class PriceCalculator {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final DiscountRule discountRule;

    public PriceCalculator(DiscountRule discountRule) {
        this.discountRule = discountRule;
    }

    /** The sum of all lines, minus the discount, in euros and cents. */
    public BigDecimal totalOf(OrderEntity order) {
        BigDecimal sum = order.getLines().stream()
                .map(OrderLineEntity::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal percentToPay = HUNDRED.subtract(discountRule.percentFor(sum));
        return sum.multiply(percentToPay).divide(HUNDRED, 2, RoundingMode.DOWN);
    }
}
