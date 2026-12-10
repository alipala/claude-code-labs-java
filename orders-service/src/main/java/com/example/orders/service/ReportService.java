package com.example.orders.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;

import com.example.orders.domain.DailySales;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.db.OrderLineEntity;
import org.springframework.stereotype.Service;

/** Adds up the orders of a day. */
@Service
public class ReportService {

    private final OrderService orders;

    public ReportService(OrderService orders) {
        this.orders = orders;
    }

    public DailySales dailySales(LocalDate date) {
        Map<String, BigDecimal> categories = new TreeMap<>();
        for (OrderEntity order : orders.placedOn(date)) {
            for (OrderLineEntity line : order.getLines()) {
                categories.merge(line.getCategory(), line.amount(), BigDecimal::add);
            }
        }
        BigDecimal total = categories.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DailySales(date, total, categories);
    }
}
