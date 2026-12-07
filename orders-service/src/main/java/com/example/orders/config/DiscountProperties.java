package com.example.orders.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** The settings in config/discounts.yaml. */
@ConfigurationProperties("discount")
public record DiscountProperties(BigDecimal fromAmount, BigDecimal percent) {
}
