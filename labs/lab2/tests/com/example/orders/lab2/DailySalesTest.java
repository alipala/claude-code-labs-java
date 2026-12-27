package com.example.orders.lab2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.example.orders.domain.DailySales;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.db.OrderLineEntity;
import com.example.orders.domain.enums.OrderStatus;
import com.example.orders.repository.OrderRepository;
import com.example.orders.service.ReportService;
import org.junit.jupiter.api.Test;

/** Lab 2: the report of a day. Never change this file: fix the code. */
class DailySalesTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    private final OrderRepository orders = mock(OrderRepository.class);
    private final ReportService reports = new ReportService(orders);

    @Test
    void aCancelledOrderDoesNotCount() {
        when(orders.findByPlacedOnOrderById(DAY)).thenReturn(List.of(
                order(OrderStatus.SHIPPED, "50.00"),
                order(OrderStatus.CANCELLED, "20.00")));

        DailySales sales = reports.dailySales(DAY);

        assertThat(sales.total()).isEqualByComparingTo("50.00");
    }

    @Test
    void aDayWithOnlyCancelledOrdersIsEmpty() {
        when(orders.findByPlacedOnOrderById(DAY)).thenReturn(List.of(order(OrderStatus.CANCELLED, "20.00")));

        assertThat(reports.dailySales(DAY).categories()).isEmpty();
    }

    private static OrderEntity order(OrderStatus status, String amount) {
        OrderLineEntity line = new OrderLineEntity("TOY-302", "Puzzle", "toys", 1, new BigDecimal(amount));
        return new OrderEntity(501L, DAY, status, List.of(line));
    }
}
