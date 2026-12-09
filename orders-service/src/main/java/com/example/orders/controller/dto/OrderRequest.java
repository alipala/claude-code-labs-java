package com.example.orders.controller.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** The request body of POST /api/orders. */
public record OrderRequest(@NotNull Long customerId, @NotEmpty List<@Valid Line> lines) {

    public record Line(@NotBlank String sku, @NotBlank String product, @NotBlank String category,
                       @Positive int quantity, @NotNull @Positive BigDecimal unitPrice) {
    }
}
