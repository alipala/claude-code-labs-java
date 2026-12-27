package com.example.orders.config;

import java.time.Duration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Where the stock service is, and how long we wait for an answer. */
@Validated
@ConfigurationProperties("stock")
public record StockProperties(@NotBlank String url, @NotNull Duration timeout) {
}
