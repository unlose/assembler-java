package hackasm;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Tests real output against the course fixtures and CLI contracts. */
public final class AssemblerTest {
    private static int checks;

    public static void main(String[] args) throws Exception {
        for (String name : List.of("Add", "Max", "MaxL", "Rect", "RectL", "Pong", "PongL")) {
            equal(Files.readString(Path.of("tests/hack/" + name + ".hack")).replace("\r\n", "\n").stripTrailing() + "\n",
                    HackAssembler.assemble(Files.readString(Path.of("tests/asm/" + name + ".asm"))));
            System.out.println("PASS " + name);
        }
        equal("", HackAssembler.assemble("// comment\n\n"));
        equal("0000000000000000\n0111111111111111\n", HackAssembler.assemble("@0\n@32767"));
        equal("0000000000000010\n1110101010000111\n0000000000010000\n0000000000010000\n",
                HackAssembler.assemble("@END\n0;JMP\n(END)\n@x\n@x"));
        equal("0000000000000000\n", HackAssembler.assemble("\uFEFF@ 0 // text\r\n"));
        equal(HackAssembler.assemble("(LOOP)\n@LOOP\nD=M;JGT"),
                HackAssembler.assemble("( LOOP )\n@ LOOP\nD = M ; JGT"));
        String[] builtins = {"SP", "LCL", "ARG", "THIS", "THAT", "R15", "SCREEN", "KBD"};
        int[] values = {0, 1, 2, 3, 4, 15, 16384, 24576};
        for (int i = 0; i < builtins.length; i++) {
            equal(HackAssembler.assemble("@" + values[i]), HackAssembler.assemble("@" + builtins[i]));
        }
        for (String bad : List.of("@", "@-1", "@٣", "@1x", "(1X)", "(LOOP", "( )",
                "@32768", "@999999999999999999999999999999", "D=Q", "Q=D", "D;BAD",
                "(X)\n(X)", "(R0)", "D==M", "D=M;;JMP", "=D", "D;", "=D;")) {
            try {
                HackAssembler.assemble("// first line\n" + bad);
                throw new AssertionError("Accepted: " + bad);
            } catch (AssemblyException expected) {
                if (expected.line() < 2) throw new AssertionError("Missing line number");
                checks++;
            }
        }
        Path dir = Files.createTempDirectory("assembler test ");
        Path input = dir.resolve("input file.asm");
        Path output = dir.resolve("output file.hack");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        try (PrintStream stdout = new PrintStream(out, true, StandardCharsets.UTF_8);
             PrintStream stderr = new PrintStream(err, true, StandardCharsets.UTF_8)) {
            Files.writeString(input, "\uFEFF@2\r\nD=A\r\n");
            equal(0, Main.run(new String[]{input.toString(), output.toString()}, stdout, stderr));
            equal("0000000000000010\n1110110000010000\n", Files.readString(output));
            equal(0, Main.run(new String[]{input.toString()}, stdout, stderr));
            equal(Files.readString(output), Files.readString(dir.resolve("input file.hack")));
            Files.writeString(input, "// comment\nD=Q");
            Files.writeString(output, "keep existing output");
            err.reset();
            equal(1, Main.run(new String[]{input.toString(), output.toString()}, stdout, stderr));
            equal("keep existing output", Files.readString(output));
            if (!err.toString(StandardCharsets.UTF_8).contains(input + ":2:")) {
                throw new AssertionError("Missing positioned CLI diagnostic: " + err);
            }
            checks++;
            Files.delete(output);
            equal(1, Main.run(new String[]{input.toString(), output.toString()}, stdout, stderr));
            equal(false, Files.exists(output));
            equal(1, Main.run(new String[]{dir.resolve("missing.asm").toString()}, stdout, stderr));
            equal(1, Main.run(new String[]{}, stdout, stderr));
            equal(1, Main.run(new String[]{"a", "b", "c"}, stdout, stderr));
            Files.writeString(input, "@0");
            equal(1, Main.run(new String[]{input.toString(), dir.toString()}, stdout, stderr));
        } finally {
            try (var files = Files.list(dir)) {
                for (Path file : files.toList()) Files.delete(file);
            }
            Files.delete(dir);
        }
        System.out.println("PASS: " + checks + " checks");
    }

    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) throw new AssertionError("Expected " + expected + ", got " + actual);
        checks++;
    }
}
