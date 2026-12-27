package com.example.orders.mcp;

import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.Tool;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * An MCP server that lets Claude ask questions about a shop database, and nothing else.
 *
 * <pre>
 * java -jar tools/orders-mcp.jar create data/shop    makes the database, with new data every time
 * java -jar tools/orders-mcp.jar data/shop           the server; Claude Code starts it for you
 * </pre>
 *
 * Claude Code and this program talk over standard input and output. Never print anything else to System.out.
 */
public final class OrdersMcp {

    private static final Logger log = LoggerFactory.getLogger(OrdersMcp.class);

    private OrdersMcp() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("create")) {
            System.out.println(TestData.create(Path.of(args[1])));
        } else if (args.length == 1) {
            serve(new ReadOnlyDatabase(Path.of(args[0])));
        } else {
            System.err.println("usage: orders-mcp.jar [create] <database>");
            System.exit(2);
        }
    }

    private static void serve(ReadOnlyDatabase database) {
        Tool listTables = Tool.builder("list_tables", input(Map.of()))
                .description("Lists the tables of the shop database, with the columns of each.")
                .build();
        Tool runSelect = Tool.builder("run_select", input(Map.of("sql", "One SELECT statement, in the SQL of H2")))
                .description("Runs one SELECT on the shop database and returns at most " + ReadOnlyDatabase.MAX_ROWS
                        + " rows. It cannot change data. The e-mail and phone of a customer are masked.")
                .build();

        McpServer.sync(new StdioServerTransportProvider(McpJsonDefaults.getMapper()))
                .serverInfo("orders-db", "1.0.0")
                .toolCall(listTables, (session, request) -> answer(request, database::tables))
                .toolCall(runSelect, (session, request) -> answer(request, () -> database.select(text(request, "sql"))))
                .build();
    }

    /** The input of a tool: the name of each field, and what it means. Every field is a text, and none is optional. */
    private static Map<String, Object> input(Map<String, String> fields) {
        Map<String, Object> properties = new TreeMap<>();
        fields.forEach((name, meaning) -> properties.put(name, Map.of("type", "string", "description", meaning)));
        return Map.of("type", "object", "properties", properties, "required", List.copyOf(properties.keySet()));
    }

    private static String text(CallToolRequest request, String field) {
        return String.valueOf(request.arguments().get(field));
    }

    /** Runs a tool and logs it. When something is refused, Claude gets the reason as the answer. */
    private static CallToolResult answer(CallToolRequest request, Work work) {
        log.info("{} {}", request.name(), request.arguments());
        try {
            return CallToolResult.builder().addTextContent(work.run()).isError(false).build();
        } catch (Exception refused) {
            String reason = refused.getMessage().split("; SQL statement:")[0];
            return CallToolResult.builder().addTextContent("Refused: " + reason).isError(true).build();
        }
    }

    private interface Work {
        String run() throws Exception;
    }
}
