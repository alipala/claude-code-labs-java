package com.example.orders.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/** The sales of one day: the total, and the amount per category in alphabetical order. */
public record DailySales(LocalDate date, BigDecimal total, Map<String, BigDecimal> categories) {
}
