package com.example.orders.rule.cancellation;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import com.example.orders.core.exceptions.BusinessRuleException;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.enums.OrderStatus;
import com.example.orders.rule.RulesEngine;
import org.junit.jupiter.api.Test;

class CancellationRulesTest {

    @Test
    void allowsANewOrder() {
        RulesEngine.check(CancellationRules.ALL, orderWith(OrderStatus.NEW));
    }

    @Test
    void refusesAnOrderThatIsAlreadyCancelled() {
        assertThatThrownBy(() -> RulesEngine.check(CancellationRules.ALL, orderWith(OrderStatus.CANCELLED)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("This order is already cancelled");
    }

    private static OrderEntity orderWith(OrderStatus status) {
        return new OrderEntity(501L, LocalDate.of(2026, 12, 1), status, List.of());
    }
}
