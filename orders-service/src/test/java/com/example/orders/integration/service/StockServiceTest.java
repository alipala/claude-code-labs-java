package com.example.orders.integration.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.example.orders.core.exceptions.ProviderUnavailableException;
import com.example.orders.domain.StockCheck;
import com.example.orders.integration.client.StockClient;
import com.example.orders.integration.client.model.StockResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.ResourceAccessException;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private StockClient client;
    @InjectMocks
    private StockService stock;

    @Test
    void translatesTheAnswer() {
        when(client.stockOf("HOM-101")).thenReturn(new StockResponse("HOM-101", 7));

        assertThat(stock.check("HOM-101", 2)).isEqualTo(new StockCheck("HOM-101", 2, 7));
    }

    @Test
    void translatesAnError() {
        when(client.stockOf("HOM-101")).thenThrow(new ResourceAccessException("timeout"));

        assertThatThrownBy(() -> stock.check("HOM-101", 2)).isInstanceOf(ProviderUnavailableException.class);
    }
}
