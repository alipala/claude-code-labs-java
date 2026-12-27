package com.example.orders.integration.service;

import com.example.orders.core.enums.ErrorCode;
import com.example.orders.core.exceptions.ProviderUnavailableException;
import com.example.orders.domain.StockCheck;
import com.example.orders.integration.client.StockClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

/** Asks the stock service, and translates its answers and its errors into our own types. */
@Service
@RequiredArgsConstructor
public class StockService {

    private final StockClient client;

    public StockCheck check(String sku, int wanted) {
        try {
            return new StockCheck(sku, wanted, client.stockOf(sku).available());
        } catch (RestClientException error) {
            throw new ProviderUnavailableException(ErrorCode.STOCK_SERVICE_UNAVAILABLE,
                    "The stock service did not answer for " + sku, error);
        }
    }
}
