package com.example.orders.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Where the stock service is, and how long we wait for an answer. */
@ConfigurationProperties("stock")
public record StockProperties(String url, Duration timeout) {
}
