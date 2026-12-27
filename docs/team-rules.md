# Team rules

Short rules the team agreed on. A change that breaks one of them is not merged.

1. **Thin controllers.** A controller receives the request and returns the answer. The steps of a request belong in `service/`, a business rule belongs in `rule/`.
2. **Constructor injection.** Dependencies come in through the constructor and are `final`. Never put `@Autowired` on a field in `src/main/`. Lombok writes the constructor: `@RequiredArgsConstructor`.
3. **Logging, not System.out.** Code uses an SLF4J logger (`@Slf4j`). Never call `System.out.println` in `src/main/`.
4. **Money is BigDecimal.** Never use `double` or `float` for an amount.
5. **No entities in the API.** A controller returns a record such as `OrderResponse`, never a JPA entity. An entity has `@Getter`, but never `@Setter` or `@Data`: its status changes only through a method such as `cancel()`.
6. **Private data stays private.** Never read files in `data/private/`. They hold personal data of customers.
7. **Released migrations never change.** Never edit, rename or delete a file in `orders-service/src/main/resources/db/migration/`. Add a new one instead: `V3__...sql`.
8. **Tests come with the change.** A change in `orders-service/src/main/` has a unit test in `orders-service/src/test/`. A new endpoint also has an integration test in `orders-itest/`.
