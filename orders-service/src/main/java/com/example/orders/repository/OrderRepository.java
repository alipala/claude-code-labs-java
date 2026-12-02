package com.example.orders.repository;

import java.time.LocalDate;
import java.util.List;

import com.example.orders.domain.db.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    List<OrderEntity> findByPlacedOnOrderById(LocalDate placedOn);
}
