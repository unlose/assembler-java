package hackasm;

import java.util.Map;

/** Hack specification lookup tables and the two instruction encoders. */
final class CodeGenerator {
    private static final Map<String, Integer> COMP = Map.ofEntries(
            Map.entry("0", 0b0101010), Map.entry("1", 0b0111111), Map.entry("-1", 0b0111010),
            Map.entry("D", 0b0001100), Map.entry("A", 0b0110000), Map.entry("M", 0b1110000),
            Map.entry("!D", 0b0001101), Map.entry("!A", 0b0110001), Map.entry("!M", 0b1110001),
            Map.entry("-D", 0b0001111), Map.entry("-A", 0b0110011), Map.entry("-M", 0b1110011),
            Map.entry("D+1", 0b0011111), Map.entry("A+1", 0b0110111), Map.entry("M+1", 0b1110111),
            Map.entry("D-1", 0b0001110), Map.entry("A-1", 0b0110010), Map.entry("M-1", 0b1110010),
            Map.entry("D+A", 0b0000010), Map.entry("D+M", 0b1000010),
            Map.entry("D-A", 0b0010011), Map.entry("D-M", 0b1010011),
            Map.entry("A-D", 0b0000111), Map.entry("M-D", 0b1000111),
            Map.entry("D&A", 0b0000000), Map.entry("D&M", 0b1000000),
            Map.entry("D|A", 0b0010101), Map.entry("D|M", 0b1010101));
    private static final Map<String, Integer> DEST = Map.of(
            "", 0, "M", 1, "D", 2, "MD", 3, "A", 4, "AM", 5, "AD", 6, "AMD", 7);
    private static final Map<String, Integer> JUMP = Map.of(
            "", 0, "JGT", 1, "JEQ", 2, "JGE", 3, "JLT", 4, "JNE", 5, "JLE", 6, "JMP", 7);

    static String encodeAddress(int address, int line) {
        if (address < 0 || address > 32767) {
            throw new AssemblyException("A-instruction address out of 0..32767 range: " + address, line);
        }
        return binary(address);
    }

    static String encodeCompute(Instruction.Compute instruction) {
        int comp = lookup(COMP, instruction.comp(), "comp", instruction.line());
        int dest = lookup(DEST, instruction.dest(), "dest", instruction.line());
        int jump = lookup(JUMP, instruction.jump(), "jump", instruction.line());
        return binary(0b1110000000000000 | comp << 6 | dest << 3 | jump);
    }

    private static int lookup(Map<String, Integer> table, String key, String field, int line) {
        Integer value = table.get(key);
        if (value == null) throw new AssemblyException("unknown " + field + " '" + key + "'", line);
        return value;
    }

    private static String binary(int bits) {
        String value = Integer.toBinaryString(bits);
        return "0".repeat(16 - value.length()) + value;
    }
}
