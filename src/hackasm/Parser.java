package hackasm;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Removes comments and whitespace, then parses A, C and label instructions. */
final class Parser {
    private static final Pattern SYMBOL = Pattern.compile("[A-Za-z_.$:][A-Za-z0-9_.$:]*");
    private static final Pattern NUMBER = Pattern.compile("[0-9]+");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

    static List<Instruction> parse(String source) {
        if (source.startsWith("\uFEFF")) source = source.substring(1);
        List<Instruction> instructions = new ArrayList<>();
        String[] lines = source.split("\\R", -1);
        for (int i = 0; i < lines.length; i++) {
            String raw = lines[i].split("//", 2)[0];
            String text = WHITESPACE.matcher(raw).replaceAll("");
            int line = i + 1;
            if (text.isEmpty()) continue;
            if (text.startsWith("(")) {
                if (!text.endsWith(")")) {
                    throw new AssemblyException("malformed label, missing ')'", line);
                }
                String name = text.substring(1, text.length() - 1);
                if (!SYMBOL.matcher(name).matches()) {
                    throw new AssemblyException("invalid label name: '" + name + "'", line);
                }
                instructions.add(new Instruction.Label(name, line));
            } else if (text.startsWith("@")) {
                String value = text.substring(1);
                if (!NUMBER.matcher(value).matches() && !SYMBOL.matcher(value).matches()) {
                    throw new AssemblyException("invalid A-instruction: '" + text + "'", line);
                }
                instructions.add(new Instruction.Address(value, line));
            } else {
                String[] branch = text.split(";", 2);
                String[] assignment = branch[0].split("=", 2);
                String dest = assignment.length == 2 ? assignment[0] : "";
                String comp = assignment.length == 2 ? assignment[1] : assignment[0];
                String jump = branch.length == 2 ? branch[1] : "";
                if ((assignment.length == 2 && dest.isEmpty())
                        || (branch.length == 2 && jump.isEmpty())) {
                    throw new AssemblyException("empty field in C-instruction: '" + text + "'", line);
                }
                instructions.add(new Instruction.Compute(dest, comp, jump, line));
            }
        }
        return instructions;
    }
}
