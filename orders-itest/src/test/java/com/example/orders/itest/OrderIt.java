package com.example.orders.itest;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Test;

class OrderIt extends BaseIt {

    private static final String TWO_ATLASES = """
            {"customerId": 600, "lines": [
              {"sku": "BOK-204", "product": "Atlas", "category": "books", "quantity": 2, "unitPrice": 20.25}]}""";

    @Test
    void placesAnOrderAndFindsItAgain() {
        STOCK.stubFor(get("/stock/BOK-204").willReturn(okJson("{\"sku\": \"BOK-204\", \"available\": 5}")));

        ValidatableResponse placed = place(TWO_ATLASES).statusCode(201)
                .header("X-Correlation-Id", notNullValue())
                .body("status", equalTo("NEW"))
                .body("total", equalTo(40.5f));
        int id = placed.extract().path("id");
        placed.header("Location", equalTo("/api/orders/" + id));

        when().get("/api/orders/{id}", id).then().statusCode(200).body("customerId", equalTo(600));
    }

    @Test
    void refusesAnOrderWhenThereIsNotEnoughStock() {
        STOCK.stubFor(get("/stock/BOK-204").willReturn(okJson("{\"sku\": \"BOK-204\", \"available\": 1}")));

        place(TWO_ATLASES).statusCode(409).body("code", equalTo("OUT_OF_STOCK"));
    }

    @Test
    void saysSoWhenTheStockServiceIsDown() {
        STOCK.stubFor(get("/stock/BOK-204").willReturn(serverError()));

        place(TWO_ATLASES).statusCode(503).body("code", equalTo("STOCK_SERVICE_UNAVAILABLE"));
    }

    @Test
    void cancelsAnOrderOnlyOnce() {
        when().post("/api/orders/6/cancel").then().statusCode(200).body("status", equalTo("CANCELLED"));
        when().post("/api/orders/6/cancel").then().statusCode(409).body("code", equalTo("ORDER_ALREADY_CANCELLED"));
    }

    @Test
    void listsTheOrdersOfOneDay() {
        given().queryParam("date", "2026-12-01").when().get("/api/orders").then().statusCode(200).body("$", hasSize(3));
    }

    private static ValidatableResponse place(String body) {
        return given().contentType(ContentType.JSON).body(body).when().post("/api/orders").then();
    }
}
