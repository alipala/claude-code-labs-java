package com.example.orders.rule.discount;

import java.math.BigDecimal;

import com.example.orders.config.DiscountProperties;
import org.springframework.stereotype.Component;

/** Which discount an order gets. The amounts are in config/discounts.yaml. */
@Component
public class DiscountRule {

    private final DiscountProperties discount;

    public DiscountRule(DiscountProperties discount) {
        this.discount = discount;
    }

    /** The discount in percent for an order of this amount: 0 when there is none. */
    public BigDecimal percentFor(BigDecimal amount) {
        return amount.compareTo(discount.fromAmount()) > 0 ? discount.percent() : BigDecimal.ZERO;
    }
}
