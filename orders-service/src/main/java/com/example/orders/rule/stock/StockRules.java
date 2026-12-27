package com.example.orders.rule.stock;

import java.util.List;

import com.example.orders.core.enums.ErrorCode;
import com.example.orders.domain.StockCheck;
import com.example.orders.rule.BusinessRule;

/** When there is enough stock for an order line. */
public final class StockRules {

    public static final List<BusinessRule<StockCheck>> ALL = List.of(
            new BusinessRule<>(ErrorCode.OUT_OF_STOCK, stock -> "There is not enough stock for " + stock.sku(),
                    stock -> stock.available() >= stock.wanted()));

    private StockRules() {
    }
}
