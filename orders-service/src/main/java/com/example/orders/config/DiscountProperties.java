package com.example.orders.config;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** The settings in config/discounts.yaml. The application does not start when one is missing or makes no sense. */
@Validated
@ConfigurationProperties("discount")
public record DiscountProperties(@NotNull @PositiveOrZero BigDecimal fromAmount,
                                 @NotNull @PositiveOrZero @DecimalMax("100") BigDecimal percent) {
}
