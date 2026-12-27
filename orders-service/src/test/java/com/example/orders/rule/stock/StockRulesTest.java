package com.example.orders.rule.stock;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.orders.core.exceptions.BusinessRuleException;
import com.example.orders.domain.StockCheck;
import com.example.orders.rule.RulesEngine;
import org.junit.jupiter.api.Test;

class StockRulesTest {

    @Test
    void allowsTheLastPiece() {
        RulesEngine.check(StockRules.ALL, new StockCheck("HOM-101", 1, 1));
    }

    @Test
    void refusesMoreThanThereIs() {
        assertThatThrownBy(() -> RulesEngine.check(StockRules.ALL, new StockCheck("HOM-101", 3, 2)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("There is not enough stock for HOM-101");
    }
}
