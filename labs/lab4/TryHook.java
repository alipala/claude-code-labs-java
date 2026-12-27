import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tries the guard of Lab 4 without Claude:
 *
 *   java labs/lab4/TryHook.java <file>
 *
 * It sends .claude/hooks/MigrationGuard.java the event that Claude Code sends before it edits <file>, and shows the
 * answer. No file is changed.
 */
public class TryHook {

    public static void main(String[] args) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        Path hook = root.resolve(".claude/hooks/MigrationGuard.java");
        if (args.length != 1) {
            System.out.println("usage: java labs/lab4/TryHook.java <file>");
            System.exit(2);
        }
        if (!Files.exists(hook)) {
            System.out.println("There is no .claude/hooks/MigrationGuard.java yet. Are you in the top folder?");
            System.exit(2);
        }
        String event = "{\"hook_event_name\": \"PreToolUse\", \"tool_name\": \"Edit\", \"cwd\": \"" + escape(root)
                + "\", \"tool_input\": {\"file_path\": \"" + escape(root.resolve(args[0])) + "\"}}";

        Path errors = Files.createTempFile("try-hook", ".txt");
        ProcessBuilder builder = new ProcessBuilder("java", hook.toString()).redirectError(errors.toFile());
        builder.environment().put("CLAUDE_PROJECT_DIR", root.toString());
        Process process = builder.start();
        try (var input = process.getOutputStream()) {
            input.write(event.getBytes());
        }
        String output = new String(process.getInputStream().readAllBytes()).strip();
        int exit = process.waitFor();

        System.out.println("File:       " + args[0]);
        System.out.println("Exit code:  " + exit + switch (exit) {
            case 0 -> "   the edit happens";
            case 2 -> "   the edit is stopped";
            default -> "   the hook itself failed, so the edit still happens";
        });
        String reason = Files.readString(errors).strip();
        System.out.println(reason.isEmpty() ? "Reason:     (none)" : "Reason:     " + reason);
        if (!output.isEmpty()) {
            System.out.println("Output:     " + output);
        }
        Files.delete(errors);
    }

    static String escape(Path path) {
        return path.toString().replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
