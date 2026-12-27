package com.example.orders.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import com.example.orders.core.enums.ErrorCode;
import com.example.orders.core.exceptions.ResourceNotFoundException;
import com.example.orders.domain.PricedOrder;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.domain.db.OrderLineEntity;
import com.example.orders.domain.enums.OrderStatus;
import com.example.orders.integration.service.StockService;
import com.example.orders.repository.OrderRepository;
import com.example.orders.rule.RulesEngine;
import com.example.orders.rule.cancellation.CancellationRules;
import com.example.orders.rule.stock.StockRules;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Places, finds and cancels orders. */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final StockService stockService;
    private final PriceCalculator prices;
    private final Clock clock;

    /** Checks the stock of every line, then stores the order. The stock service is called before the transaction. */
    public PricedOrder place(Long customerId, List<OrderLineEntity> lines) {
        for (OrderLineEntity line : lines) {
            RulesEngine.check(StockRules.ALL, stockService.check(line.getSku(), line.getQuantity()));
        }
        OrderEntity order = orderRepository.save(
                new OrderEntity(customerId, LocalDate.now(clock), OrderStatus.NEW, lines));
        log.info("Order {} placed with {} lines", order.getId(), lines.size());
        return priced(order);
    }

    @Transactional(readOnly = true)
    public PricedOrder find(Long id) {
        return priced(load(id));
    }

    @Transactional(readOnly = true)
    public List<PricedOrder> placedOn(LocalDate date) {
        return orderRepository.findByPlacedOnOrderById(date).stream().map(this::priced).toList();
    }

    /** Cancels an order. The order stays in the database, with the status CANCELLED. */
    @Transactional
    public PricedOrder cancel(Long id) {
        OrderEntity order = load(id);
        RulesEngine.check(CancellationRules.ALL, order);
        order.cancel();
        log.info("Order {} cancelled", id);
        return priced(order);
    }

    private OrderEntity load(Long id) {
        return orderRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException(ErrorCode.ORDER_NOT_FOUND, "Order " + id + " does not exist"));
    }

    private PricedOrder priced(OrderEntity order) {
        return new PricedOrder(order, prices.totalOf(order));
    }
}
