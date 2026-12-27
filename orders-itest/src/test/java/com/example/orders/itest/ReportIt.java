package com.example.orders.itest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import org.junit.jupiter.api.Test;

class ReportIt extends BaseIt {

    @Test
    void reportsTheSalesOfADay() {
        given().queryParam("date", "2026-12-02").when().get("/api/reports/daily-sales").then()
                .statusCode(200)
                .body("total", equalTo(113.8f))
                .body("categories.books", equalTo(25.5f));
    }
}
