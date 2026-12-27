package com.example.orders.domain;

/** How many pieces of a product a customer wants, and how many there are. */
public record StockCheck(String sku, int wanted, int available) {
}
