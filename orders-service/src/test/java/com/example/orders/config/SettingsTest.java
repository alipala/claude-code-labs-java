package com.example.orders.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

/** A wrong setting stops the start, not the first order. */
class SettingsTest {

    private final ApplicationContextRunner application = new ApplicationContextRunner()
            .withUserConfiguration(Settings.class)
            .withPropertyValues("discount.from-amount=100.00", "discount.percent=10",
                    "stock.url=http://stock.internal.example", "stock.timeout=2s");

    @Test
    void startsWithGoodSettings() {
        application.run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    void doesNotStartWithADiscountOfMoreThan100Percent() {
        application.withPropertyValues("discount.percent=110").run(context -> assertThat(context).hasFailed());
    }

    @Test
    void doesNotStartWithoutTheAddressOfTheStockService() {
        application.withPropertyValues("stock.url=").run(context -> assertThat(context).hasFailed());
    }

    @Configuration
    @EnableConfigurationProperties({DiscountProperties.class, StockProperties.class})
    static class Settings {
    }
}
