package com.example.orders.config;

import com.example.orders.integration.client.StockClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/** Builds the HTTP client of the stock service from the interface StockClient. */
@Configuration
@Profile("!local")
public class StockClientConfig {

    @Bean
    StockClient stockClient(RestClient.Builder builder, StockProperties stock) {
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory();
        requests.setReadTimeout(stock.timeout());
        RestClient client = builder.baseUrl(stock.url()).requestFactory(requests).build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(client)).build()
                .createClient(StockClient.class);
    }
}
