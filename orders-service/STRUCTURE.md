# orders-service: code structure

The Spring Boot application of the orders back end.

- **Entry point:** `com.example.orders.OrdersApplication`
- **Root package:** `com.example.orders`

## The way of a request

```
client -> controller -> service -> rule          may this happen?
                           |-----> integration   the stock service, over HTTP
                           `-----> repository    the database
```

## Packages

| Package | What belongs there | Look at |
|---|---|---|
| `config` | Spring configuration, and the settings from `application.properties` and `config/` | `StockClientConfig`, `DiscountProperties` |
| `controller` | The REST endpoints. No business logic | `OrderController`, `ReportController` |
| `controller/dto` | The JSON that comes in and goes out | `OrderRequest`, `OrderResponse` |
| `controller/mapping` | Translates between the JSON and the domain (MapStruct) | `OrderMapper` |
| `controller/exception` | Turns an exception into an HTTP status and a code | `GlobalExceptionHandler` |
| `controller/filter` | Work for every request, such as the correlation id in the log | `CorrelationIdFilter` |
| `core` | Error codes and exceptions that every layer uses | `ErrorCode`, `OrdersException` |
| `domain` | The words of the shop. `db` holds the classes that are stored | `OrderEntity`, `PricedOrder`, `DailySales` |
| `repository` | Reads and writes the database (Spring Data) | `OrderRepository` |
| `integration` | Calls to other systems, and the translation of their answers and errors | `StockClient`, `StockService` |
| `rule` | The business rules, one package per subject. The first rule that is not met stops the request | `RulesEngine`, `CancellationRules` |
| `service` | The steps of a request, in order | `OrderService`, `PriceCalculator` |

**Written during the build:** Lombok adds constructors (`@RequiredArgsConstructor`), loggers (`@Slf4j`) and the getters of the entities. MapStruct writes `OrderMapperImpl`.

## Resources

| File | What it is for |
|---|---|
| `application.properties` | The base settings |
| `application-local.properties` | Your own machine: more log lines, and a stub in place of the stock service |
| `config/discounts.yaml` | From which amount a customer gets which discount |
| `db/migration/` | The database, one numbered file per change (Flyway) |
| `logback-spring.xml` | What a log line looks like |

## Tests

| | Unit tests | Integration tests |
|---|---|---|
| Where | `orders-service/src/test`, in the same packages as the code | the module `orders-itest` |
| Name | `*Test.java` | `*It.java` |
| What runs | one class, or the web layer alone; the rest are mocks | the whole application, called over HTTP with REST Assured |
| The stock service | a mock (Mockito) | a small HTTP server that pretends to be it (WireMock) |
| Command | `./mvnw test` | `./mvnw verify`, which runs the unit tests first |
