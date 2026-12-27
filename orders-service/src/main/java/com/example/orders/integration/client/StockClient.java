package com.example.orders.integration.client;

import com.example.orders.integration.client.model.StockResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

/** The stock service of the warehouse. Spring writes the implementation: see StockClientConfig. */
public interface StockClient {

    @GetExchange("/stock/{sku}")
    StockResponse stockOf(@PathVariable String sku);
}
