package com.example.orders.integration.client.model;

/** The answer of the stock service, as it sends it. */
public record StockResponse(String sku, int available) {
}
