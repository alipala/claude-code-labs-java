package com.example.orders.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import com.example.orders.controller.dto.OrderRequest;
import com.example.orders.controller.dto.OrderResponse;
import com.example.orders.controller.mapping.OrderMapper;
import com.example.orders.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;
    private final OrderMapper mapper;

    @PostMapping
    public ResponseEntity<OrderResponse> place(@Valid @RequestBody OrderRequest request) {
        OrderResponse order = mapper.toResponse(service.place(request.customerId(), mapper.toLines(request.lines())));
        return ResponseEntity.created(URI.create("/api/orders/" + order.id())).body(order);
    }

    @GetMapping("/{id}")
    public OrderResponse find(@PathVariable Long id) {
        return mapper.toResponse(service.find(id));
    }

    @GetMapping
    public List<OrderResponse> placedOn(@RequestParam LocalDate date) {
        return service.placedOn(date).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id) {
        return mapper.toResponse(service.cancel(id));
    }
}
