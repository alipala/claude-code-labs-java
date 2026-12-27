package com.example.orders.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import com.example.orders.core.exceptions.BusinessRuleException;
import com.example.orders.core.exceptions.ResourceNotFoundException;
import com.example.orders.domain.PricedOrder;
import com.example.orders.domain.StockCheck;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.db.OrderLineEntity;
import com.example.orders.domain.enums.OrderStatus;
import com.example.orders.integration.service.StockService;
import com.example.orders.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 4);

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private StockService stockService;
    @Mock
    private PriceCalculator prices;
    private OrderService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneOffset.UTC);
        service = new OrderService(orderRepository, stockService, prices, clock);
    }

    @Test
    void placesAnOrderWithTheDateOfToday() {
        when(stockService.check("HOM-101", 2)).thenReturn(new StockCheck("HOM-101", 2, 5));
        when(orderRepository.save(any())).thenAnswer(call -> call.getArgument(0));
        when(prices.totalOf(any())).thenReturn(new BigDecimal("69.90"));

        PricedOrder placed = service.place(501L, List.of(lamps(2)));

        assertThat(placed.order().getPlacedOn()).isEqualTo(TODAY);
        assertThat(placed.order().getStatus()).isEqualTo(OrderStatus.NEW);
        assertThat(placed.total()).isEqualByComparingTo("69.90");
    }

    @Test
    void storesNothingWhenAProductIsOutOfStock() {
        when(stockService.check("HOM-101", 2)).thenReturn(new StockCheck("HOM-101", 2, 1));

        assertThatThrownBy(() -> service.place(501L, List.of(lamps(2)))).isInstanceOf(BusinessRuleException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void cancelsANewOrder() {
        OrderEntity order = new OrderEntity(501L, TODAY, OrderStatus.NEW, List.of(lamps(1)));
        when(orderRepository.findById(2L)).thenReturn(Optional.of(order));

        assertThat(service.cancel(2L).order().getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void doesNotFindAnUnknownOrder() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.find(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Order 999 does not exist");
    }

    private static OrderLineEntity lamps(int quantity) {
        return new OrderLineEntity("HOM-101", "Desk lamp", "home", quantity, new BigDecimal("34.95"));
    }
}
