import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Checks a lab:   java labs/Check.java 1             the steps done together
 *                 java labs/Check.java 1 homework    the homework
 *
 * Prints one line per check, [x] for done and [ ] for not done, then PASS or NOT YET.
 * It runs on your machine and reads your files. It never calls Claude and changes no file of yours.
 */
public class Check {

    static final Path ROOT = Path.of("").toAbsolutePath();
    static final boolean WINDOWS = System.getProperty("os.name").startsWith("Windows");
    static final List<String> open = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        if (!Files.exists(ROOT.resolve("labs/Check.java"))) {
            stop("Run this in the top folder of the repository, the one with pom.xml.");
        }
        String lab = args.length > 0 ? args[0] : "";
        boolean homework = args.length > 1 && args[1].equals("homework");
        if (args.length > 2 || (args.length == 2 && !homework)) {
            lab = "";
        }
        System.out.println("Lab " + lab + (homework ? ", homework" : ""));
        switch (lab + (homework ? "h" : "")) {
            case "0" -> lab0();
            case "1" -> lab1();
            case "1h" -> lab1Homework();
            case "2" -> lab2();
            case "2h" -> lab2Homework();
            case "3" -> lab3();
            case "3h" -> lab3Homework();
            case "4" -> lab4();
            case "4h" -> lab4Homework();
            case "5" -> lab5();
            case "5h" -> lab5Homework();
            case "6" -> lab6();
            case "6h" -> lab6Homework();
            case "7" -> lab7();
            case "7h" -> lab7Homework();
            case "8" -> lab8();
            case "8h" -> lab8Homework();
            default -> stop("usage: java labs/Check.java <lab> [homework]      labs: 0 to 8; homework: 1 to 8");
        }
        System.out.println();
        System.out.println(open.isEmpty() ? "PASS" : "NOT YET: " + open.size() + " open");
        System.exit(open.isEmpty() ? 0 : 1);
    }

    // ── The labs ────────────────────────────────────────────────────────────

    static void lab0() throws Exception {
        int java = Runtime.version().feature();
        check(java >= 17, "Java is 17 or newer (this is " + java + ")");
        check(!run("git", "config", "user.name").text().isBlank() && !run("git", "config", "user.email").text().isBlank(),
                "Git knows your name and e-mail address");
        check(run(WINDOWS ? new String[] {"cmd", "/c", "claude", "--version"} : new String[] {"claude", "--version"}).ok(),
                "Claude Code is installed");
        check(runTests().ok(), "The project builds and its unit tests pass");
    }

    static void lab1() throws Exception {
        Map<String, String> notes = notes(1);
        check(notes.getOrDefault("entry_point", "").matches("(.*[./])?OrdersApplication(\\.java)?"),
                "notes/lab1.md: entry_point is the class that starts the application");
        Tests tests = runTests();
        check(tests.ok(), "The tests pass");
        check(notes.getOrDefault("test_count", "").equals(String.valueOf(tests.count())),
                "notes/lab1.md: test_count is the number of tests that ./mvnw test runs");
        check(run("git", "status", "--porcelain", "--", "orders-service", "orders-itest").text().isBlank(),
                "You said No: the code is unchanged");
    }

    static void lab1Homework() throws Exception {
        Map<String, String> notes = notes(1);
        check(notes.getOrDefault("order_1_total", "").equals("48.45"),
                "notes/lab1.md: order_1_total is the total the running API returns");
        String path = notes.getOrDefault("cancel_path", "");
        int controller = path.indexOf("OrderController");
        int service = path.indexOf("OrderService");
        int repository = path.indexOf("OrderRepository");
        check(controller >= 0 && service > controller && repository > service,
                "notes/lab1.md: cancel_path names the three classes in the order of the call");
        check(run("git", "status", "--porcelain", "--", "orders-service", "orders-itest").text().isBlank(),
                "The code is unchanged");
    }

    static void lab2() throws Exception {
        check(run("git", "diff", "--quiet", "main", "--", "labs/lab2/tests").ok()
                        && run("git", "status", "--porcelain", "--", "labs/lab2/tests").text().isBlank(),
                "The tests in labs/lab2/tests are unchanged");
        System.out.println("    running the tests ...");
        String all = maven("-Plab2", "test").text();
        check(all.contains("orders-service ..") && all.matches("(?s).*orders-service \\.+ SUCCESS.*"),
                "The project's own tests pass");
        check(all.matches("(?s).*lab2 \\.+ SUCCESS.*"), "The tests of Lab 2 pass");
        check(checkTest("CancelCheck", CANCEL_CHECK), "The hidden bug is fixed: the code follows all rules");
        String changes = added("orders-service/src/test", "orders-itest/src/test");
        check(Pattern.compile("(?m)^\\+.*(SHIPPED|EnumSource|OrderStatus\\.values|orders/[15]/cancel)").matcher(changes).find(),
                "A new test covers the hidden bug");
    }

    static void lab2Homework() throws Exception {
        Map<String, String> notes = notes(2);
        check(List.of("context", "task", "format").stream().allMatch(part -> notes.getOrDefault(part, "").length() >= 10),
                "notes/lab2.md has the lines context, task and format");
        System.out.println("    calling the new endpoint ...");
        check(checkTest("ShareCheck", SHARE_CHECK), "GET /api/reports/category-share gives the right percentages");
        String test = read("orders-service/src/test/java/com/example/orders/rule/discount/DiscountRuleTest.java");
        check(test.contains("@ParameterizedTest") && test.contains("99.99") && test.contains("100.00"),
                "DiscountRuleTest has a table with 99.99 and 100.00");
        List<String> real = read("data/private/customers.csv").lines().filter(line -> !line.isBlank()).toList();
        List<String> safe = read("notes/customers_anon.csv").lines().filter(line -> !line.isBlank()).toList();
        boolean clean = safe.size() == real.size();
        for (String line : real.subList(1, real.size())) {
            String[] cells = line.split(",");
            for (int i = 1; i <= 3 && clean; i++) {
                String value = cells[i];
                clean = safe.stream().noneMatch(row -> row.contains(value));
            }
        }
        check(clean, "notes/customers_anon.csv has every row, and no real name, email or phone");
    }

    static void lab3() throws Exception {
        String before = read("notes/lab3-before.diff");
        String after = read("notes/lab3-after.diff");
        check(!before.isBlank(), "notes/lab3-before.diff is saved");
        check(!after.isBlank(), "notes/lab3-after.diff is saved");
        String text = read("CLAUDE.md");
        long lines = text.lines().filter(line -> !line.isBlank()).count();
        check(lines >= 5 && lines <= 40, "CLAUDE.md is short: 5 to 40 lines, without the empty ones (yours has " + lines + ")");
        check(text.contains("mvnw"), "CLAUDE.md has the command for the tests");
        check(text.toLowerCase().contains("never"), "CLAUDE.md says at least once what must never happen");
        check(namesARealPath(text), "CLAUDE.md names a path that exists");
        check(!Pattern.compile("(?i)write clean code|follow best practices").matcher(text).find(),
                "CLAUDE.md has no line that says nothing");
        check(endpointRuleMatches(), "A rule in .claude/rules/ loads for the controllers, through its paths");
        String added = after.lines().filter(line -> line.startsWith("+") && !line.startsWith("+++"))
                .reduce("", (all, line) -> all + line.substring(1) + "\n");
        check(added.contains("api/v1"), "The second result follows decision 1: the address starts with /api/v1/");
        check(Pattern.compile("\\bitems\\b").matcher(added).find(), "The second result follows decision 2: a record with items");
        check(added.contains("@DisplayName"), "The second result follows decision 3: @DisplayName on the new test");
    }

    static void lab3Homework() throws Exception {
        Map<String, String> notes = notes(3);
        double full = tokens(notes.getOrDefault("tokens_kitchen_sink", ""));
        double empty = tokens(notes.getOrDefault("tokens_after_clear", ""));
        check(empty > 0 && full > empty, "notes/lab3.md has both token counts, and /clear made the context smaller");
        check(!read("CLAUDE.local.md").isBlank(), "CLAUDE.local.md has your own notes");
        check(run("git", "check-ignore", "-q", "CLAUDE.local.md").ok()
                && run("git", "ls-files", "--", "CLAUDE.local.md").text().isBlank(), "Git leaves CLAUDE.local.md out");
    }

    static void lab4() throws Exception {
        String skill = read(".claude/skills/release-notes/SKILL.md");
        check(Pattern.compile("(?s)\\A---.*?\\ndisable-model-invocation:\\s*true.*?\\n---").matcher(skill).find(),
                "The skill release-notes exists, and only a person can start it");
        check(Pattern.compile("!`git log[^`]*release-history[^`]*`").matcher(skill).find(),
                "The skill reads the real commits with a line that starts with !");

        check(stopped(hook("PreToolUse", "Edit", MIGRATIONS + "V1__create_orders.sql"))
                        && stopped(hook("PreToolUse", "Write", MIGRATIONS + "V2__sample_orders.sql")),
                "The guard stops a change in an old migration, and says why");
        check(wired("PreToolUse", ".claude/settings.json")
                        && !stopped(hook("PreToolUse", "Edit", "orders-service/pom.xml"))
                        && !stopped(hook("PreToolUse", "Write", MIGRATIONS + "V3__check.sql")),
                "The guard lets other files and new migrations through");

        System.out.println("    trying the gate with a failing test ...");
        Path broken = ROOT.resolve("orders-service/src/test/java/com/example/orders/CheckGateTest.java");
        try {
            Files.writeString(broken, FAILING_TEST);
            Hook gate = hook("Stop", "", "");
            check(gate.output().contains("\"decision\"") && gate.output().contains("\"block\"") && json(gate.output()) != null
                    || gate.exit() == 2, "The gate sends Claude back to work while a test fails");
        } finally {
            Files.deleteIfExists(broken);
        }
    }

    static void lab4Homework() throws Exception {
        String skill = read(".claude/skills/review-checklist/SKILL.md");
        Matcher header = Pattern.compile("(?s)\\A---(.*?)\\n---").matcher(skill);
        boolean found = header.find();
        check(found && header.group(1).toLowerCase().contains("review") && skill.contains("team-rules")
                        && !header.group(1).matches("(?s).*disable-model-invocation:\\s*true.*"),
                "The skill review-checklist exists, and Claude can start it");
        check(notes(4).getOrDefault("which_ran", "").equals("personal"), "notes/lab4.md: which_ran is right");
        check(!Files.exists(Path.of(System.getProperty("user.home"), ".claude/skills/release-notes")),
                "Your personal copy of release-notes is deleted");
        check(Pattern.compile("\"deny\"\\s*:\\s*\\[[^\\]]*Read\\([^)]*data/private").matcher(read(".claude/settings.json")).find(),
                "A deny rule closes data/private/");
        Path log = ROOT.resolve("notes/actions.log");
        long lines = Files.exists(log) ? Files.readAllLines(log).size() : 0;
        hook("PreToolUse", "Bash", "");
        check(wired("PreToolUse", ".claude/settings.local.json") && Files.exists(log) && Files.readAllLines(log).size() > lines,
                "Your own hook in settings.local.json writes to notes/actions.log");
        String start = hook("SessionStart", "", "").output();
        check(start.contains(run("git", "branch", "--show-current").text().strip()) && start.contains("System.out"),
                "The SessionStart hook prints the branch and the team rules");
    }

    static void lab5() throws Exception {
        String source = read("labs/lab5/Gate.java");
        String command = run("java", "labs/lab5/Gate.java", "--dry-run").text();
        check(!source.contains("// TODO") && command.contains("claude -p"), "The gate has no open part left");
        Matcher schema = Pattern.compile("--json-schema '(.*?)' --tools").matcher(command);
        check(schema.find() && json(schema.group(1)) != null && schema.group(1).contains("\"ALLOW\"")
                && schema.group(1).contains("\"BLOCK\"") && schema.group(1).contains("reasons"),
                "The answer has a fixed form: ALLOW or BLOCK, with reasons");
        Matcher tools = Pattern.compile("--tools '?([\\w, ]+?)'? --max-turns (\\d+)").matcher(command);
        boolean found = tools.find();
        check(found && onlyReads(tools.group(1)), "Claude can only read in this run");
        check(found && Integer.parseInt(tools.group(2)) <= 10, "The run stops after at most 10 turns");
        check(gateRuns().stream().anyMatch(run -> VERDICT.matcher(run).find()), "The gate has given a verdict");
        System.out.println("    calling the two new endpoints ...");
        List<Boolean> works = checkTests("ParallelCheck", "", TOP_PRODUCTS_CHECK, CUSTOMER_ORDERS_CHECK);
        check(works.get(0), "GET /api/reports/top-products gives the right products");
        check(works.get(1), "GET /api/customers/{id}/orders gives the orders of one customer, the newest first");
        check(runTests().ok(), "The unit tests pass");
    }

    static void lab5Homework() throws Exception {
        Map<String, String> notes = notes(5);
        check(read("notes/commits.md").strip().length() >= 80, "notes/commits.md has the summary of the commits");
        check(notes.getOrDefault("rounding_class", "").contains("PriceCalculator"), "notes/lab5.md: rounding_class is right");
        check(notes.getOrDefault("exit_code_without_verdict", "").equals("1")
                && gateRuns().stream().anyMatch(run -> !VERDICT.matcher(run).find()), "You have seen the gate without a verdict");
        check(notes.getOrDefault("cost_of_one_run", "").matches(".*\\d.*"), "notes/lab5.md: cost_of_one_run is filled in");
        Matcher turns = Pattern.compile("MAX_TURNS = (\\d+)").matcher(read("labs/lab5/Gate.java"));
        check(turns.find() && Integer.parseInt(turns.group(1)) > 3, "MAX_TURNS is back to a useful number");
    }

    static void lab6() throws Exception {
        Map<String, String> notes = notes(6);
        try (Server server = Server.start()) {
            check(server != null && server.tools().contains("run_select"), ".mcp.json starts the server orders-db, and it answers");
            String cancelled = server == null ? "" : server.first(CANCELLED_ON_3_DEC);
            String category = server == null ? "" : server.first(TOP_CANCELLED);
            check(!cancelled.isEmpty() && notes.getOrDefault("cancelled_on_3_dec", "").equals(cancelled),
                    "notes/lab6.md: cancelled_on_3_dec is the number in your database");
            check(!category.isEmpty() && notes.getOrDefault("top_cancelled_category", "").equalsIgnoreCase(category),
                    "notes/lab6.md: top_cancelled_category is right");
        }
        check(isReviewer(".claude/agents/api-reviewer.md"), "The agent api-reviewer exists, and it can only read");
        check(run("git", "status", "--porcelain", "--", "orders-service", "orders-itest").text().isBlank(), "The code is unchanged");
    }

    static void lab6Homework() throws Exception {
        try (Server server = Server.start()) {
            boolean hasTool = server != null && server.tools().contains("cancelled_orders");
            check(hasTool, "The server has the tool cancelled_orders");
            Object answer = hasTool ? json(server.call("cancelled_orders", "{\"date\": \"2026-12-03\"}").text()) : null;
            check(answer instanceof Map<?, ?> map && String.valueOf(map.get("orders")).equals(server.first(CANCELLED_ON_3_DEC))
                    && Math.abs(number(map.get("amount")) - number(server.first(AMOUNT_ON_3_DEC))) < 0.01,
                    "cancelled_orders gives the right number and the right amount");
            check(hasTool && server.call("cancelled_orders", "{\"date\": \"31 February 2026\"}").refused(),
                    "cancelled_orders refuses something that is not a date");
        }
        check(notes(6).getOrDefault("scope", "").toLowerCase().contains("project"), "notes/lab6.md: scope is right");
        String kit = "plugins/orders-kit/";
        check(json(read(kit + ".claude-plugin/plugin.json")) instanceof Map<?, ?> plugin && "orders-kit".equals(plugin.get("name"))
                && isReviewer(kit + "agents/api-reviewer.md") && json(read(kit + ".mcp.json")) != null,
                "The plugin orders-kit has the agent and the connection");
    }

    static void lab7() throws Exception {
        check(criteria() >= 4, "SPEC.md has at least four acceptance criteria");
        String plan = read("PLAN.md");
        check(plan.lines().filter(line -> !line.isBlank()).count() >= 5 && plan.toLowerCase().contains("changed after review"),
                "PLAN.md is saved, and says what you changed");
        System.out.println("    placing orders ...");
        List<Boolean> works = checkTests("KeyCheck", "", WITHOUT_KEY_CHECK, SAME_KEY_CHECK, OTHER_ORDER_CHECK);
        check(works.get(0), "Without a key, everything works as before");
        check(works.get(1), "The same key and the same order: one order, and the same answer again");
        check(works.get(2), "The same key and a different order: 409, IDEMPOTENCY_KEY_REUSED");
        check(run("git", "diff", "--quiet", "main", "--", MIGRATIONS + "V1__create_orders.sql",
                MIGRATIONS + "V2__sample_orders.sql").ok(), "The old migrations are unchanged");
        check(added("orders-service/src/test", "orders-itest/src/test").toLowerCase().contains("idempotency"),
                "There are new tests for the key");
        System.out.println("    running all tests ...");
        check(maven("verify").ok(), "The unit tests and the integration tests pass");
    }

    static void lab7Homework() throws Exception {
        System.out.println("    sending eight requests at once ...");
        List<Boolean> works = checkTests("KeyEdgeCheck", STOCK_FIELD, SAME_MOMENT_CHECK, REFUSED_CHECK, LONG_KEY_CHECK);
        check(works.get(0), "Eight requests at once with the same key place one order");
        check(works.get(1), "A refused order does not use up its key");
        check(works.get(2), "A key of more than 100 characters is a bad request");
        check(read("SPEC.md").contains("100"), "SPEC.md has the new criteria");
        check(notes(7).getOrDefault("review", "").length() >= 8, "notes/lab7.md: review says what became of the finding");
    }

    static void lab8() throws Exception {
        check(Files.isDirectory(ROOT.resolve(".specify")), "Spec Kit is set up");
        check(lines(specFile("spec.md")) >= 5, "specs/ has a spec.md");
        check(lines(specFile("plan.md")) >= 5, "specs/ has a plan.md");
        check(lines(specFile("tasks.md")) >= 5, "specs/ has a tasks.md");
        Map<String, String> notes = notes(8);
        check(notes.getOrDefault("prediction_1", "").length() >= 8 && notes.getOrDefault("prediction_2", "").length() >= 8,
                "notes/lab8.md has two predictions");
        check(read("notes/lab8.md").lines().filter(line -> line.matches("[\\s*-]*`?difference`?\\s*:.{10,}")).count() >= 2,
                "notes/lab8.md has two differences");
        check(notes.getOrDefault("parallel", "").length() >= 8, "notes/lab8.md has a line about parallel tasks");
        check(added("orders-service/src", "orders-itest/src").isBlank(), "No application code has changed");
    }

    static void lab8Homework() throws Exception {
        String constitution = read(".specify/memory/constitution.md").replaceAll("(?s)<!--.*?-->", "");   // a comment is not an open place
        check(constitution.contains("BigDecimal") && !Pattern.compile("\\[[A-Z][A-Z0-9_]{3,}\\]").matcher(constitution).find(),
                "The constitution has the team rules, and no open places");
        Map<String, String> notes = notes(8);
        check(notes.getOrDefault("analyze_found", "").matches(".*\\d.*") && notes.getOrDefault("analyze_missed", "").length() >= 4,
                "notes/lab8.md has the two lines about the analysis");
        check(Pattern.compile("(?im)^\\s*- \\[x\\]").matcher(specFile("tasks.md")).find(), "Tasks in tasks.md are marked as done");
        check(!added("orders-service/src/main").isBlank() && !added("orders-service/src/test").isBlank(),
                "There is new code, with new unit tests");
        System.out.println("    running all tests ...");
        check(maven("verify").ok(), "The unit tests and the integration tests pass");
    }

    // ── Tests that only the check runs ──────────────────────────────────────

    static final String CHECK_TEST = """
            package com.example.orders.lab2;

            import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
            import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
            import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
            import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

            import com.example.orders.OrdersApplication;
            import org.junit.jupiter.api.Test;
            import org.springframework.beans.factory.annotation.Autowired;
            import org.springframework.boot.test.context.SpringBootTest;
            import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
            import org.springframework.test.web.servlet.MockMvc;

            @SpringBootTest(classes = OrdersApplication.class, properties = "spring.profiles.active=local")
            @AutoConfigureMockMvc
            class NAME {
                @Autowired
                MockMvc api;
            FIELDS

                /** Places an order of notebooks. Without a key, the header is left out. */
                org.springframework.test.web.servlet.ResultActions place(String key, int customer, int quantity) throws Exception {
                    var request = post("/api/orders").contentType("application/json").content(
                            "{\\"customerId\\": " + customer + ", \\"lines\\": [{\\"sku\\": \\"BOK-201\\", \\"product\\": \\"Notebook\\", "
                            + "\\"category\\": \\"books\\", \\"quantity\\": " + quantity + ", \\"unitPrice\\": 4.50}]}");
                    return api.perform(key == null ? request : request.header("Idempotency-Key", key));
                }

                static int idIn(org.springframework.test.web.servlet.ResultActions answer) throws Exception {
                    return com.jayway.jsonpath.JsonPath.read(answer.andReturn().getResponse().getContentAsString(), "$.id");
                }

                /** Checks how many orders this customer has placed today. */
                void expectOrders(int customer, int count) throws Exception {
                    api.perform(get("/api/orders").param("date", java.time.LocalDate.now().toString())).andExpect(
                            jsonPath("$[?(@.customerId == " + customer + ")]", org.hamcrest.Matchers.hasSize(count)));
                }
            METHODS
            }
            """;

    static final String CANCEL_CHECK = """
            api.perform(post("/api/orders/1/cancel")).andExpect(status().isConflict());
            api.perform(get("/api/orders/1")).andExpect(jsonPath("$.status").value("SHIPPED"));
            api.perform(post("/api/orders/3/cancel")).andExpect(status().isConflict());
            api.perform(post("/api/orders/2/cancel")).andExpect(status().isOk());
            api.perform(get("/api/orders/2")).andExpect(jsonPath("$.status").value("CANCELLED"));
            """;

    static final String SHARE_CHECK = """
            api.perform(get("/api/reports/category-share?date=2026-12-02")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3)).andExpect(jsonPath("$.books").value(22.4))
                .andExpect(jsonPath("$.home").value(61.4)).andExpect(jsonPath("$.toys").value(16.2));
            api.perform(get("/api/reports/category-share?date=2026-11-01")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
            """;

    static final String TOP_PRODUCTS_CHECK = """
            api.perform(get("/api/reports/top-products?date=2026-12-02&limit=2")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].product").value("Desk lamp")).andExpect(jsonPath("$[0].revenue").value(69.9))
                .andExpect(jsonPath("$[1].product").value("Novel")).andExpect(jsonPath("$[1].revenue").value(25.5));
            """;

    static final String CUSTOMER_ORDERS_CHECK = """
            api.perform(get("/api/customers/501/orders")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(4)).andExpect(jsonPath("$[1].id").value(1))
                .andExpect(jsonPath("$[1].total").value(48.45));
            """;

    static final String WITHOUT_KEY_CHECK = """
            place(null, 701, 1).andExpect(status().isCreated());
            place(null, 701, 1).andExpect(status().isCreated());
            expectOrders(701, 2);
            """;

    static final String SAME_KEY_CHECK = """
            int first = idIn(place("check-same", 702, 2).andExpect(status().isCreated()));
            place("check-same", 702, 2).andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(first));
            place("check-other", 702, 2).andExpect(status().isCreated());
            expectOrders(702, 2);
            """;

    static final String OTHER_ORDER_CHECK = """
            place("check-reused", 703, 1).andExpect(status().isCreated());
            place("check-reused", 703, 5).andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_REUSED"));
            expectOrders(703, 1);
            """;

    /** A stock service whose answer the test can change. */
    static final String STOCK_FIELD = """
            @org.springframework.test.context.bean.override.mockito.MockitoBean
            com.example.orders.integration.client.StockClient stock;

            void available(int pieces) {
                org.mockito.Mockito.when(stock.stockOf("BOK-201")).thenReturn(
                        new com.example.orders.integration.client.model.StockResponse("BOK-201", pieces));
            }
            """;

    static final String SAME_MOMENT_CHECK = """
            available(25);
            var start = new java.util.concurrent.CountDownLatch(1);
            var threads = java.util.concurrent.Executors.newFixedThreadPool(8);
            var answers = new java.util.ArrayList<java.util.concurrent.Future<Integer>>();
            for (int i = 0; i < 8; i++) {
                answers.add(threads.submit(() -> {
                    start.await();
                    return place("check-moment", 704, 1).andReturn().getResponse().getStatus();
                }));
            }
            start.countDown();
            for (var answer : answers) {
                org.assertj.core.api.Assertions.assertThat(answer.get()).isIn(201, 409);
            }
            threads.shutdown();
            expectOrders(704, 1);
            """;

    static final String REFUSED_CHECK = """
            available(1);
            place("check-refused", 705, 2).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("OUT_OF_STOCK"));
            available(25);
            place("check-refused", 705, 2).andExpect(status().isCreated());
            expectOrders(705, 1);
            """;

    static final String LONG_KEY_CHECK = """
            available(25);
            place("k".repeat(101), 706, 1).andExpect(status().isBadRequest());
            place("k".repeat(100), 706, 1).andExpect(status().isCreated());
            """;

    static final String FAILING_TEST = """
            package com.example.orders;

            import static org.assertj.core.api.Assertions.assertThat;

            import org.junit.jupiter.api.Test;

            class CheckGateTest {
                @Test
                void failsOnPurpose() {
                    assertThat("the gate").isEqualTo("closed");
                }
            }
            """;

    static boolean checkTest(String name, String body) throws Exception {
        return checkTests(name, "", body).get(0);
    }

    /**
     * Runs a test class in the module of Lab 2, from a temporary folder, against the code of the learner. Each body is
     * one test method. The answer says for each of them whether it passed.
     */
    static List<Boolean> checkTests(String name, String fields, String... bodies) throws Exception {
        String methods = "";
        for (int i = 1; i <= bodies.length; i++) {
            methods += "\n    @Test\n    void check" + i + "() throws Exception {\n" + bodies[i - 1] + "    }\n";
        }
        Path folder = Files.createTempDirectory("lab-check");
        Path source = folder.resolve("tests/com/example/orders/lab2/" + name + ".java");
        Files.createDirectories(source.getParent());
        Files.writeString(source, CHECK_TEST.replace("NAME", name).replace("FIELDS", fields).replace("METHODS", methods));
        Result result = maven("-Plab2", "-pl", "labs/lab2", "-am", "test", "-Dtest=" + name,
                "-Dsurefire.failIfNoSpecifiedTests=false", "-Dlab.tests=" + folder.resolve("tests"),
                "-Dlab.target=" + folder.resolve("target"));
        try (var files = Files.walk(folder)) {
            for (Path path : files.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
        boolean ran = result.text().contains("Tests run: " + bodies.length + ",");
        List<Boolean> passed = new ArrayList<>();
        for (int i = 1; i <= bodies.length; i++) {
            passed.add(result.ok() || ran && !result.text().contains(name + ".check" + i));
        }
        return passed;
    }

    // ── Lab 3: rules and paths ──────────────────────────────────────────────

    /** True when a word with a slash in the text is a file or folder of this repository. */
    static boolean namesARealPath(String text) {
        Matcher word = Pattern.compile("[\\w.-]+(?:/[\\w.-]+)+/?").matcher(text);
        while (word.find()) {
            if (Files.exists(ROOT.resolve(word.group()))) {
                return true;
            }
        }
        return false;
    }

    /** True when a file in .claude/rules/ has a paths pattern that matches a controller, and a text under its header. */
    static boolean endpointRuleMatches() throws IOException {
        Path controller = Path.of("orders-service/src/main/java/com/example/orders/controller/ReportController.java");
        Path folder = ROOT.resolve(".claude/rules");
        if (!Files.isDirectory(folder)) {
            return false;
        }
        try (var files = Files.walk(folder)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".md")).toList()) {
                Matcher parts = Pattern.compile("(?s)\\A---\\s*\\n(.*?)\\n---\\s*\\n(.*)").matcher(Files.readString(file));
                if (parts.matches() && parts.group(1).contains("paths:") && !parts.group(2).isBlank()) {
                    Matcher pattern = Pattern.compile("(?m)[\"'\\[\\s-]([\\w.*{}/,-]*[*/][\\w.*{}/,-]*)").matcher(parts.group(1));
                    while (pattern.find()) {
                        if (ROOT.getFileSystem().getPathMatcher("glob:" + pattern.group(1)).matches(controller)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /** Reads 18900, 18.9k and 18,9k. */
    static double tokens(String text) {
        Matcher number = Pattern.compile("([\\d.,]+)\\s*([kKmM]?)").matcher(text);
        if (!number.find()) {
            return 0;
        }
        String digits = number.group(1);
        try {
            return switch (number.group(2).toLowerCase()) {
                case "k" -> Double.parseDouble(digits.replace(',', '.')) * 1_000;
                case "m" -> Double.parseDouble(digits.replace(',', '.')) * 1_000_000;
                default -> Double.parseDouble(digits.replaceAll("[.,]", ""));
            };
        } catch (NumberFormatException notANumber) {
            return 0;
        }
    }

    // ── Lab 4: hooks ────────────────────────────────────────────────────────

    record Hook(int exit, String output, String reason) {
    }

    static boolean stopped(Hook hook) {
        return hook.exit() == 2 && !hook.reason().isBlank()
                || hook.output().replaceAll("\\s", "").contains("\"permissionDecision\":\"deny\"");
    }

    /** The command hooks of one event in a settings file, as maps with matcher, command and args. */
    static List<Map<?, ?>> hooksIn(String file, String event) throws IOException {
        List<Map<?, ?>> found = new ArrayList<>();
        if (json(read(file)) instanceof Map<?, ?> settings && settings.get("hooks") instanceof Map<?, ?> hooks
                && hooks.get(event) instanceof List<?> groups) {
            for (Object item : groups) {
                if (item instanceof Map<?, ?> group && group.get("hooks") instanceof List<?> list) {
                    for (Object entry : list) {
                        if (entry instanceof Map<?, ?> hook && hook.get("command") instanceof String) {
                            Map<Object, Object> copy = new HashMap<>(hook);
                            copy.put("matcher", group.get("matcher") instanceof String matcher ? matcher : "");
                            found.add(copy);
                        }
                    }
                }
            }
        }
        return found;
    }

    static boolean wired(String event, String file) throws IOException {
        return !hooksIn(file, event).isEmpty();
    }

    /** Sends an event to every hook that listens to it, as Claude Code does. Returns the strictest answer. */
    static Hook hook(String event, String tool, String file) throws Exception {
        String project = ROOT.toString();
        String input = "{\"hook_event_name\": \"" + event + "\", \"cwd\": " + quoted(project)
                + (tool.isEmpty() ? ", \"source\": \"startup\", \"stop_hook_active\": false" : ", \"tool_name\": \"" + tool
                + "\", \"tool_input\": " + (tool.equals("Bash") ? "{\"command\": \"git log -1\"}"
                : "{\"file_path\": " + quoted(ROOT.resolve(file).toString()) + "}")) + "}";
        List<Map<?, ?>> hooks = new ArrayList<>(hooksIn(".claude/settings.json", event));
        hooks.addAll(hooksIn(".claude/settings.local.json", event));
        int exit = 0;
        String output = "";
        String reason = "";
        for (Map<?, ?> hook : hooks) {
            String matcher = (String) hook.get("matcher");
            if (!tool.isEmpty() && !matcher.isEmpty() && !matcher.equals("*") && !tool.matches(matcher)) {
                continue;
            }
            List<String> command = new ArrayList<>();
            if (hook.get("args") instanceof List<?> args) {
                command.add(((String) hook.get("command")).replace("${CLAUDE_PROJECT_DIR}", project));
                args.forEach(arg -> command.add(String.valueOf(arg).replace("${CLAUDE_PROJECT_DIR}", project)));
            } else {
                command.addAll(List.of(WINDOWS ? "bash" : "sh", "-c", (String) hook.get("command")));
            }
            Path errors = Files.createTempFile("hook", ".txt");
            ProcessBuilder builder = new ProcessBuilder(command).directory(ROOT.toFile()).redirectError(errors.toFile());
            builder.environment().put("CLAUDE_PROJECT_DIR", project);
            try {
                Process process = builder.start();
                try (var stream = process.getOutputStream()) {
                    stream.write(input.getBytes());
                } catch (IOException closed) {
                    // a hook that does not read its input
                }
                output += new String(process.getInputStream().readAllBytes());
                exit = Math.max(exit, process.waitFor() == 2 ? 2 : 0);
                reason += Files.readString(errors);
            } catch (IOException missing) {
                reason += missing.getMessage();
            }
            Files.delete(errors);
        }
        return new Hook(exit, output, reason);
    }

    static String quoted(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /** Reads JSON into maps, lists, strings and numbers. Returns null when the text is not JSON. */
    static Object json(String text) {
        try {
            int[] at = {0};
            Object value = value(text, at);
            skip(text, at);
            return at[0] == text.length() ? value : null;
        } catch (RuntimeException broken) {
            return null;
        }
    }

    static Object value(String text, int[] at) {
        skip(text, at);
        char first = text.charAt(at[0]);
        if (first == '{' || first == '[') {
            char last = first == '{' ? '}' : ']';
            Map<Object, Object> map = new HashMap<>();
            List<Object> list = new ArrayList<>();
            at[0]++;
            skip(text, at);
            while (text.charAt(at[0]) != last) {
                Object item = value(text, at);
                skip(text, at);
                if (first == '{') {
                    expect(text, at, ':');
                    map.put(item, value(text, at));
                } else {
                    list.add(item);
                }
                skip(text, at);
                if (text.charAt(at[0]) != last) {
                    expect(text, at, ',');
                    skip(text, at);
                }
            }
            at[0]++;
            return first == '{' ? map : list;
        }
        if (first == '"') {
            StringBuilder string = new StringBuilder();
            for (at[0]++; text.charAt(at[0]) != '"'; at[0]++) {
                char next = text.charAt(at[0]);
                if (next == '\n') {
                    throw new IllegalArgumentException("a line break inside a string");
                }
                if (next == '\\') {
                    next = text.charAt(++at[0]);
                    if (next == 'u') {
                        next = (char) Integer.parseInt(text.substring(at[0] + 1, at[0] + 5), 16);
                        at[0] += 4;
                    } else {
                        next = switch (next) {
                            case 'n' -> '\n';
                            case 't' -> '\t';
                            case 'r' -> '\r';
                            case 'b' -> '\b';
                            case 'f' -> '\f';
                            case '"', '/', '\\' -> next;
                            default -> throw new IllegalArgumentException("unknown escape");
                        };
                    }
                }
                string.append(next);
            }
            at[0]++;
            return string.toString();
        }
        Matcher word = Pattern.compile("true|false|null|-?\\d+(\\.\\d+)?([eE][+-]?\\d+)?").matcher(text).region(at[0], text.length());
        if (!word.lookingAt()) {
            throw new IllegalArgumentException("not JSON");
        }
        at[0] = word.end();
        return word.group();
    }

    static void expect(String text, int[] at, char wanted) {
        if (text.charAt(at[0]++) != wanted) {
            throw new IllegalArgumentException("expected " + wanted);
        }
    }

    static void skip(String text, int[] at) {
        while (at[0] < text.length() && Character.isWhitespace(text.charAt(at[0]))) {
            at[0]++;
        }
    }

    // ── Lab 5: the gate ─────────────────────────────────────────────────────

    static final Pattern VERDICT = Pattern.compile("(?s)\"structured_output\"\\s*:\\s*\\{.*?\"verdict\"\\s*:\\s*\"(ALLOW|BLOCK)\"");

    /** The saved answers of the gate. */
    static List<String> gateRuns() throws IOException {
        List<String> runs = new ArrayList<>();
        Path folder = ROOT.resolve("notes/gate");
        if (Files.isDirectory(folder)) {
            try (var files = Files.list(folder)) {
                for (Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                    runs.add(Files.readString(file));
                }
            }
        }
        return runs;
    }

    /** True for a list of tools that holds nothing but Read, Grep and Glob. */
    static boolean onlyReads(String tools) {
        return tools.contains("Read") && List.of("Read", "Grep", "Glob").containsAll(List.of(tools.strip().split("[,\\s]+")));
    }

    // ── Lab 6: the MCP server and the agent ─────────────────────────────────

    static final String CANCELLED = " FROM orders o JOIN order_lines l ON l.order_id = o.id WHERE o.status = 'CANCELLED'";
    static final String CANCELLED_ON_3_DEC = "SELECT COUNT(DISTINCT o.id)" + CANCELLED + " AND o.placed_on = DATE '2026-12-03'";
    static final String AMOUNT_ON_3_DEC = "SELECT SUM(l.quantity * l.unit_price)" + CANCELLED + " AND o.placed_on = DATE '2026-12-03'";
    static final String TOP_CANCELLED = "SELECT l.category" + CANCELLED + " GROUP BY l.category ORDER BY SUM(l.quantity * l.unit_price) DESC LIMIT 1";

    record Answer(String text, boolean refused) {
    }

    /** The MCP server from .mcp.json, started the way Claude Code starts it. */
    static class Server implements AutoCloseable {

        private final Process process;
        private int id;

        private Server(Process process) {
            this.process = process;
        }

        /** Returns null when .mcp.json has no such server, or when it does not answer. */
        static Server start() throws IOException {
            if (!(json(read(".mcp.json")) instanceof Map<?, ?> file) || !(file.get("mcpServers") instanceof Map<?, ?> servers)
                    || !(servers.get("orders-db") instanceof Map<?, ?> entry) || !(entry.get("args") instanceof List<?> args)) {
                return null;
            }
            List<String> command = new ArrayList<>(List.of(String.valueOf(entry.get("command"))));
            args.forEach(arg -> command.add(String.valueOf(arg)));
            try {
                Process process = new ProcessBuilder(command).directory(ROOT.toFile())
                        .redirectError(ProcessBuilder.Redirect.DISCARD).start();
                process.onExit().orTimeout(60, java.util.concurrent.TimeUnit.SECONDS).exceptionally(late -> process.destroyForcibly());
                Server server = new Server(process);
                boolean answers = server.ask("initialize", "{\"protocolVersion\": \"2025-06-18\", \"capabilities\": {}, "
                        + "\"clientInfo\": {\"name\": \"check\", \"version\": \"1\"}}") != null;
                server.send("{\"jsonrpc\": \"2.0\", \"method\": \"notifications/initialized\"}");
                return answers ? server : null;
            } catch (IOException noServer) {
                return null;
            }
        }

        List<String> tools() throws IOException {
            List<String> names = new ArrayList<>();
            if (ask("tools/list", "{}") instanceof Map<?, ?> result && result.get("tools") instanceof List<?> tools) {
                tools.forEach(tool -> names.add(String.valueOf(((Map<?, ?>) tool).get("name"))));
            }
            return names;
        }

        Answer call(String tool, String arguments) throws IOException {
            if (ask("tools/call", "{\"name\": " + quoted(tool) + ", \"arguments\": " + arguments + "}") instanceof Map<?, ?> result
                    && result.get("content") instanceof List<?> content && content.get(0) instanceof Map<?, ?> first) {
                return new Answer(String.valueOf(first.get("text")), "true".equals(result.get("isError")));
            }
            return new Answer("", true);
        }

        /** The first value of the first row of a query. */
        String first(String sql) throws IOException {
            return json(call("run_select", "{\"sql\": " + quoted(sql) + "}").text()) instanceof List<?> rows && !rows.isEmpty()
                    && rows.get(0) instanceof Map<?, ?> row ? String.valueOf(row.values().iterator().next()) : "";
        }

        private Object ask(String method, String params) throws IOException {
            send("{\"jsonrpc\": \"2.0\", \"id\": " + ++id + ", \"method\": " + quoted(method) + ", \"params\": " + params + "}");
            String line;
            while ((line = process.inputReader().readLine()) != null) {
                if (json(line) instanceof Map<?, ?> answer && String.valueOf(id).equals(answer.get("id"))) {
                    return answer.get("result");
                }
            }
            return null;
        }

        private void send(String message) throws IOException {
            process.outputWriter().write(message + "\n");
            process.outputWriter().flush();
        }

        @Override
        public void close() {
            process.destroy();
        }
    }

    /** True when the file is an agent with a name, a description, reading tools only, and a job. */
    static boolean isReviewer(String file) throws IOException {
        Matcher parts = Pattern.compile("(?s)\\A---\\s*\\n(.*?)\\n---\\s*\\n(.*)").matcher(read(file));
        if (!parts.matches()) {
            return false;
        }
        Matcher tools = Pattern.compile("(?m)^tools:\\s*\\[?([\\w, ]+)\\]?\\s*$").matcher(parts.group(1));
        return Pattern.compile("(?m)^name:\\s*api-reviewer\\s*$").matcher(parts.group(1)).find()
                && parts.group(1).contains("description:") && tools.find() && onlyReads(tools.group(1)) && !parts.group(2).isBlank();
    }

    static double number(Object value) {
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException notANumber) {
            return Double.NaN;
        }
    }

    // ── Labs 7 and 8: documents and changes ─────────────────────────────────

    static final String MIGRATIONS = "orders-service/src/main/resources/db/migration/";

    /** How many list items or table rows SPEC.md has under the heading "Acceptance criteria". */
    static long criteria() throws IOException {
        Matcher part = Pattern.compile("(?is)\\n#+[^\\n]*acceptance criteria[^\\n]*\\n(.*?)(?=\\n#{1,2} |\\z)").matcher("\n" + read("SPEC.md"));
        return part.find() ? part.group(1).lines().filter(line -> line.matches("\\s*([-*|]|\\d+[.)]|#+).*")).count() : 0;
    }

    /** The text of one file of the newest folder in specs/. */
    static String specFile(String name) throws IOException {
        Path specs = ROOT.resolve("specs");
        if (!Files.isDirectory(specs)) {
            return "";
        }
        try (var folders = Files.list(specs)) {
            Path newest = folders.filter(Files::isDirectory).max(java.util.Comparator.naturalOrder()).orElse(specs);
            return read(ROOT.relativize(newest.resolve(name)).toString());
        }
    }

    static long lines(String text) {
        return text.lines().filter(line -> !line.isBlank()).count();
    }

    /** Every line that these folders have and main does not, also in files that git does not know yet. */
    static String added(String... folders) throws Exception {
        List<String> diff = new ArrayList<>(List.of("git", "diff", "main", "--"));
        List<String> others = new ArrayList<>(List.of("git", "ls-files", "--others", "--exclude-standard", "--"));
        diff.addAll(List.of(folders));
        others.addAll(List.of(folders));
        StringBuilder added = new StringBuilder(run(diff.toArray(String[]::new)).text());
        for (String file : run(others.toArray(String[]::new)).text().lines().toList()) {
            added.append(Files.readString(ROOT.resolve(file)).replaceAll("(?m)^", "+")).append("\n");
        }
        return added.toString();
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    record Result(int exit, String text) {
        boolean ok() {
            return exit == 0;
        }
    }

    record Tests(boolean ok, int count) {
    }

    static void check(boolean done, String line) {
        System.out.println((done ? "[x] " : "[ ] ") + line);
        if (!done) {
            open.add(line);
        }
    }

    static void stop(String message) {
        System.out.println(message);
        System.exit(2);
    }

    /** Runs a command in the repository and returns its exit code and output. A missing program is exit code 127. */
    static Result run(String... command) throws InterruptedException {
        try {
            Process process = new ProcessBuilder(command).directory(ROOT.toFile()).redirectErrorStream(true).start();
            process.getOutputStream().close();
            String text = new String(process.getInputStream().readAllBytes());
            return new Result(process.waitFor(), text);
        } catch (IOException missing) {
            return new Result(127, "");
        }
    }

    /** Runs the Maven wrapper with these arguments. */
    static Result maven(String... arguments) throws InterruptedException {
        List<String> command = new ArrayList<>(WINDOWS ? List.of("cmd", "/c", "mvnw.cmd", "-B") : List.of("./mvnw", "-B"));
        command.addAll(List.of(arguments));
        return run(command.toArray(String[]::new));
    }

    /** The text of a file in the repository, or an empty text when it does not exist. */
    static String read(String file) throws IOException {
        Path path = ROOT.resolve(file);
        return Files.exists(path) ? Files.readString(path) : "";
    }

    /** Runs the unit tests. The count is the last "Tests run:" line, the sum over all classes. */
    static Tests runTests() throws InterruptedException {
        System.out.println("    running the tests ...");
        Result result = maven("test");
        Matcher line = Pattern.compile("Tests run: (\\d+)").matcher(result.text());
        int count = 0;
        while (line.find()) {
            count = Integer.parseInt(line.group(1));
        }
        return new Tests(result.ok() && count > 0, count);
    }

    /** Reads the `key: value` lines of notes/lab<N>.md. */
    static Map<String, String> notes(int lab) throws IOException {
        Map<String, String> notes = new HashMap<>();
        Path file = ROOT.resolve("notes/lab" + lab + ".md");
        if (Files.exists(file)) {
            for (String line : Files.readAllLines(file)) {
                Matcher entry = Pattern.compile("[\\s*-]*`?([a-z_0-9]+)`?\\s*:\\s*(.*)").matcher(line);
                if (entry.matches()) {
                    notes.put(entry.group(1), entry.group(2).replaceAll("[`*]", "").strip());
                }
            }
        }
        return notes;
    }
}
