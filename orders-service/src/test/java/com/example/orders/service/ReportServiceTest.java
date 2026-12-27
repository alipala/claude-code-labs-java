package com.example.orders.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.example.orders.domain.DailySales;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.db.OrderLineEntity;
import com.example.orders.domain.enums.OrderStatus;
import com.example.orders.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 2);

    @Mock
    private OrderRepository orderRepository;
    @InjectMocks
    private ReportService reports;

    @Test
    void addsUpTheSalesPerCategory() {
        when(orderRepository.findByPlacedOnOrderById(DAY)).thenReturn(List.of(
                order(line("books", 2, "12.75"), line("toys", 1, "18.40")),
                order(line("books", 1, "10.00"))));

        DailySales sales = reports.dailySales(DAY);

        assertThat(sales.categories().get("books")).isEqualByComparingTo("35.50");
        assertThat(sales.categories().get("toys")).isEqualByComparingTo("18.40");
        assertThat(sales.total()).isEqualByComparingTo("53.90");
    }

    @Test
    void isEmptyForADayWithoutOrders() {
        when(orderRepository.findByPlacedOnOrderById(DAY)).thenReturn(List.of());

        assertThat(reports.dailySales(DAY).categories()).isEmpty();
    }

    private static OrderLineEntity line(String category, int quantity, String unitPrice) {
        return new OrderLineEntity("SKU-1", "A product", category, quantity, new BigDecimal(unitPrice));
    }

    private static OrderEntity order(OrderLineEntity... lines) {
        return new OrderEntity(501L, DAY, OrderStatus.NEW, List.of(lines));
    }
}
