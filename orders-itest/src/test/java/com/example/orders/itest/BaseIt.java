package com.example.orders.itest;

import com.example.orders.OrdersApplication;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * The base of every integration test. It starts the whole application on a free port, with WireMock in place of the
 * stock service. The tests call the application from outside, over HTTP.
 */
@SpringBootTest(classes = OrdersApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
abstract class BaseIt {

    static final WireMockServer STOCK = new WireMockServer(WireMockConfiguration.options().dynamicPort());

    static {
        STOCK.start();
    }

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void useWireMock(DynamicPropertyRegistry properties) {
        properties.add("stock.url", STOCK::baseUrl);
    }

    @BeforeEach
    void startClean() {
        STOCK.resetAll();
        RestAssured.port = port;
    }
}
