package com.example.orders.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import com.example.orders.core.enums.ErrorCode;
import com.example.orders.core.exceptions.ResourceNotFoundException;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.db.OrderLineEntity;
import com.example.orders.domain.enums.OrderStatus;
import com.example.orders.integration.service.StockService;
import com.example.orders.repository.OrderRepository;
import com.example.orders.rule.RulesEngine;
import com.example.orders.rule.cancellation.CancellationRules;
import com.example.orders.rule.stock.StockRules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Places, finds and cancels orders. */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orders;
    private final StockService stock;
    private final Clock clock;

    public OrderService(OrderRepository orders, StockService stock, Clock clock) {
        this.orders = orders;
        this.stock = stock;
        this.clock = clock;
    }

    /** Checks the stock of every line, then stores the order. The stock service is called before the transaction. */
    public OrderEntity place(Long customerId, List<OrderLineEntity> lines) {
        for (OrderLineEntity line : lines) {
            RulesEngine.check(StockRules.ALL, stock.check(line.getSku(), line.getQuantity()));
        }
        OrderEntity order = orders.save(new OrderEntity(customerId, LocalDate.now(clock), OrderStatus.NEW, lines));
        log.info("Order {} placed with {} lines", order.getId(), lines.size());
        return order;
    }

    @Transactional(readOnly = true)
    public OrderEntity find(Long id) {
        return orders.findById(id).orElseThrow(
                () -> new ResourceNotFoundException(ErrorCode.ORDER_NOT_FOUND, "Order " + id + " does not exist"));
    }

    @Transactional(readOnly = true)
    public List<OrderEntity> placedOn(LocalDate date) {
        return orders.findByPlacedOnOrderById(date);
    }

    /** Cancels an order. The order stays in the database, with the status CANCELLED. */
    @Transactional
    public OrderEntity cancel(Long id) {
        OrderEntity order = find(id);
        RulesEngine.check(CancellationRules.ALL, order);
        order.setStatus(OrderStatus.CANCELLED);
        log.info("Order {} cancelled", id);
        return order;
    }
}
