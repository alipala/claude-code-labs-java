package com.example.orders.rule.cancellation;

import java.util.List;

import com.example.orders.core.enums.ErrorCode;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.enums.OrderStatus;
import com.example.orders.rule.BusinessRule;

/** When a customer may cancel an order. */
public final class CancellationRules {

    public static final List<BusinessRule<OrderEntity>> ALL = List.of(
            new BusinessRule<>(ErrorCode.ORDER_ALREADY_CANCELLED, "This order is already cancelled",
                    order -> order.getStatus() != OrderStatus.CANCELLED));

    private CancellationRules() {
    }
}
