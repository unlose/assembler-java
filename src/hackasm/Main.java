package hackasm;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

/** Command-line file adapter; assembly finishes before the output is opened. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    public static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length < 1 || args.length > 2) {
            err.println("Usage: java -jar assembler.jar <input.asm> [output.hack]");
            return 1;
        }
        try {
            Path input = Path.of(args[0]);
            Path output = args.length == 2 ? Path.of(args[1]) : defaultOutput(input);
            String source = Files.readString(input, StandardCharsets.UTF_8);
            String result = HackAssembler.assemble(source);
            Files.writeString(output, result, StandardCharsets.UTF_8);
            out.println("OK: " + input + " -> " + output + " (" + result.lines().count() + " instr)");
            return 0;
        } catch (AssemblyException exception) {
            err.println("Error: " + args[0] + ":" + exception.line() + ": " + exception.getMessage());
        } catch (IOException | InvalidPathException | SecurityException exception) {
            err.println("Error: " + args[0] + ": " + exception.getMessage());
        }
        return 1;
    }

    private static Path defaultOutput(Path input) {
        String filename = input.getFileName().toString();
        int dot = filename.lastIndexOf('.');
        String stem = dot > 0 ? filename.substring(0, dot) : filename;
        return input.resolveSibling(stem + ".hack");
    }
}
