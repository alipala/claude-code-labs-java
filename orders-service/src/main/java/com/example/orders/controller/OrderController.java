package com.example.orders.controller;

import java.time.LocalDate;
import java.util.List;

import com.example.orders.controller.dto.OrderRequest;
import com.example.orders.controller.dto.OrderResponse;
import com.example.orders.controller.mapping.OrderMapper;
import com.example.orders.domain.db.OrderEntity;
import com.example.orders.service.OrderService;
import com.example.orders.service.PriceCalculator;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;
    private final PriceCalculator prices;
    private final OrderMapper mapper;

    public OrderController(OrderService service, PriceCalculator prices, OrderMapper mapper) {
        this.service = service;
        this.prices = prices;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(@Valid @RequestBody OrderRequest request) {
        return respond(service.place(request.customerId(), mapper.toLines(request.lines())));
    }

    @GetMapping("/{id}")
    public OrderResponse find(@PathVariable Long id) {
        return respond(service.find(id));
    }

    @GetMapping
    public List<OrderResponse> placedOn(@RequestParam LocalDate date) {
        return service.placedOn(date).stream().map(this::respond).toList();
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id) {
        return respond(service.cancel(id));
    }

    private OrderResponse respond(OrderEntity order) {
        return mapper.toResponse(order, prices.totalOf(order));
    }
}
