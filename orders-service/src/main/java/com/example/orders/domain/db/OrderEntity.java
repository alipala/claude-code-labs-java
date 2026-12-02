package com.example.orders.domain.db;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.example.orders.domain.enums.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/** An order of one customer: a row of the table orders, with its lines. */
@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long customerId;
    private LocalDate placedOn;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id", nullable = false)
    private List<OrderLineEntity> lines = new ArrayList<>();

    protected OrderEntity() {
        // for JPA
    }

    public OrderEntity(Long customerId, LocalDate placedOn, OrderStatus status, List<OrderLineEntity> lines) {
        this.customerId = customerId;
        this.placedOn = placedOn;
        this.status = status;
        this.lines.addAll(lines);
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public LocalDate getPlacedOn() {
        return placedOn;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public List<OrderLineEntity> getLines() {
        return lines;
    }
}
