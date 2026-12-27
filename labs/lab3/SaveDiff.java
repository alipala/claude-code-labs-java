import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves what Claude changed, then puts the code back.
 *
 *   java labs/lab3/SaveDiff.java before     writes notes/lab3-before.diff
 *   java labs/lab3/SaveDiff.java after      writes notes/lab3-after.diff
 *
 * The diff holds every changed file and every new file, compared with the last commit. After saving, the changes are
 * undone, so that the next run of the same task starts from the same code. Three places are never touched: notes/,
 * the CLAUDE.md files and .claude/.
 */
public class SaveDiff {

    static final Path ROOT = Path.of("").toAbsolutePath();
    static final List<String> CODE = List.of("--", ".", ":(exclude)notes", ":(exclude)CLAUDE.md",
            ":(exclude)CLAUDE.local.md", ":(exclude).claude");

    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !(args[0].equals("before") || args[0].equals("after"))) {
            stop("usage: java labs/lab3/SaveDiff.java before|after");
        }
        if (!Files.exists(ROOT.resolve("labs/Check.java"))) {
            stop("Run this in the top folder of the repository, the one with pom.xml.");
        }
        List<String> created = new ArrayList<>();
        for (String file : git(List.of("ls-files", "--others", "--exclude-standard", "-z"), CODE).split("\0")) {
            if (!file.isEmpty()) {
                created.add(file);
            }
        }
        if (!created.isEmpty()) {
            git(List.of("add", "--intent-to-add", "--"), created);       // so that new files show up in the diff
        }
        String diff = git(List.of("diff", "--no-color", "--no-ext-diff", "HEAD"), CODE);
        if (diff.isBlank()) {
            stop("There is nothing to save. Did Claude change a file? "
                    + "If Claude committed its work, undo the commit with: git reset --soft HEAD~1");
        }
        Files.createDirectories(ROOT.resolve("notes"));
        String target = "notes/lab3-" + args[0] + ".diff";
        Files.writeString(ROOT.resolve(target), diff);

        git(List.of("reset", "--quiet", "HEAD"), CODE);                  // forget staged changes
        git(List.of("checkout", "HEAD"), CODE);                          // put changed and deleted files back
        for (String file : created) {                                    // remove the files Claude created
            Path path = ROOT.resolve(file);
            Files.deleteIfExists(path);
            for (Path folder = path.getParent(); !folder.equals(ROOT) && isEmpty(folder); folder = folder.getParent()) {
                Files.delete(folder);
            }
        }
        long files = diff.lines().filter(line -> line.startsWith("diff --git ")).count();
        System.out.println("Saved " + target + ": " + files + " files.");
        System.out.println("The code is back at the last commit. notes/, CLAUDE.md and .claude/ were not touched.");
    }

    static boolean isEmpty(Path folder) throws IOException {
        try (var content = Files.list(folder)) {
            return content.findAny().isEmpty();
        }
    }

    static String git(List<String> command, List<String> paths) throws Exception {
        List<String> all = new ArrayList<>(List.of("git"));
        all.addAll(command);
        all.addAll(paths);
        Path errors = Files.createTempFile("save-diff", ".txt");
        Process process = new ProcessBuilder(all).directory(ROOT.toFile()).redirectError(errors.toFile()).start();
        String text = new String(process.getInputStream().readAllBytes());
        if (process.waitFor() != 0) {
            stop("git " + command.get(0) + " failed: " + Files.readString(errors).strip());
        }
        Files.delete(errors);
        return text;
    }

    static void stop(String message) {
        System.out.println(message);
        System.exit(2);
    }
}
