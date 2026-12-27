import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A review gate. Claude judges a change against the team rules; this program decides what the verdict means.
 *
 *   java labs/lab5/Gate.java labs/lab5/sample.diff    judges a prepared change
 *   java labs/lab5/Gate.java                          judges your branch, compared with main
 *   java labs/lab5/Gate.java --dry-run                shows the command, and does not start Claude
 *
 * Exit code 0: go on. Exit code 1: stop. Three parts are still open, each marked with the word TODO.
 */
public class Gate {

    // TODO 1: the form of the answer, as a JSON Schema: an object with "verdict", which is "ALLOW" or "BLOCK",
    // and "reasons", a list of texts. Both are required.
    static final String SCHEMA = "";

    // TODO 2: the tools that Claude has in this run, separated by commas. A reviewer only reads and searches.
    static final String TOOLS = "";

    // TODO 3: after how many turns the run is stopped. 10 or less.
    static final int MAX_TURNS = 0;

    static final String PROMPT = "You are a review gate. The change is on standard input, as a diff. "
            + "Read docs/team-rules.md. Answer BLOCK if the change breaks at least one of the team rules, "
            + "otherwise ALLOW. Give one reason per broken rule: the number of the rule, the file, and what is wrong.";

    public static void main(String[] args) throws Exception {
        if (SCHEMA.isBlank() || TOOLS.isBlank() || MAX_TURNS < 1) {
            stop("Gate.java still has open parts. Look for the word TODO.");
        }
        // The last flag leaves out your MCP servers: a reviewer needs no connection to your mail or your tickets.
        List<String> command = List.of("claude", "-p", PROMPT, "--output-format", "json",
                "--json-schema", SCHEMA.replaceAll("\\s*\\n\\s*", " ").strip(), "--tools", TOOLS,
                "--max-turns", String.valueOf(MAX_TURNS), "--strict-mcp-config");
        if (args.length == 1 && args[0].equals("--dry-run")) {
            command.forEach(part -> System.out.print(part.matches("[\\w.,-]+") ? part + " " : "'" + part + "' "));
            System.out.println();
            return;
        }

        String change = args.length == 1 ? Files.readString(Path.of(args[0]))
                : run(List.of("git", "diff", "main...HEAD", "--", "orders-service", "orders-itest"), "");
        if (change.isBlank()) {
            stop("There is no change to judge. Did you commit it?");
        }
        System.out.println("Claude is reading the change ...");
        String answer = run(command, change);
        Path saved = save(answer);

        // The decision. Only a clear ALLOW opens the gate. No verdict, or an error, keeps it closed.
        String verdict = verdictIn(answer);
        System.out.println("Verdict:  " + verdict);
        reasonsIn(answer).forEach(reason -> System.out.println("  - " + reason));
        System.out.println("Saved:    " + saved);
        System.exit(verdict.equals("ALLOW") ? 0 : 1);
    }

    static String verdictIn(String answer) {
        Matcher verdict = Pattern.compile("(?s)\"structured_output\"\\s*:\\s*\\{.*?\"verdict\"\\s*:\\s*\"(ALLOW|BLOCK)\"")
                .matcher(answer);
        return verdict.find() ? verdict.group(1) : "none";
    }

    static List<String> reasonsIn(String answer) {
        List<String> reasons = new ArrayList<>();
        Matcher list = Pattern.compile("(?s)\"structured_output\"\\s*:\\s*\\{.*?\"reasons\"\\s*:\\s*\\[((?:[^\"\\]]|\"(?:[^\"\\\\]|\\\\.)*\")*)\\]")
                .matcher(answer);
        if (list.find()) {
            Matcher text = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(list.group(1));
            while (text.find()) {
                reasons.add(text.group(1).replace("\\n", " ").replace("\\\"", "\""));
            }
        }
        return reasons;
    }

    /** Runs a program with a text on standard input, and returns what it prints. */
    static String run(List<String> command, String input) throws IOException, InterruptedException {
        List<String> parts = new ArrayList<>(command);
        if (System.getProperty("os.name").startsWith("Windows")) {
            parts.replaceAll(part -> part.replace("\"", "\\\""));       // Windows removes plain quotes from arguments
        }
        Path file = Files.createTempFile("gate", ".txt");
        Files.writeString(file, input);
        Process process = new ProcessBuilder(parts).redirectInput(file.toFile())
                .redirectError(ProcessBuilder.Redirect.INHERIT).start();
        String output = new String(process.getInputStream().readAllBytes());
        process.waitFor();
        Files.delete(file);
        return output;
    }

    static Path save(String answer) throws IOException {
        Path file = Path.of("notes/gate", DateTimeFormatter.ofPattern("MMdd-HHmmss").format(LocalDateTime.now()) + ".json");
        Files.createDirectories(file.getParent());
        return Files.writeString(file, answer);
    }

    static void stop(String message) {
        System.out.println(message);
        System.exit(1);
    }
}
