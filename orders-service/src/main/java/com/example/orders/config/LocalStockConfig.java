package com.example.orders.config;

import com.example.orders.integration.client.StockClient;
import com.example.orders.integration.client.model.StockResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** On your own machine there is no stock service: this stub says that there are 25 pieces of everything. */
@Configuration
@Profile("local")
public class LocalStockConfig {

    @Bean
    StockClient stockClient() {
        return sku -> new StockResponse(sku, 25);
    }
}
