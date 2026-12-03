package hackasm;

/** Two-pass translator from Hack source text to newline-separated binary words. */
public final class HackAssembler {
    private HackAssembler() { }

    public static String assemble(String source) {
        var instructions = Parser.parse(source);
        SymbolTable symbols = new SymbolTable();
        int rom = 0;
        // Pass 1 resolves every label before any variable gets a RAM address.
        for (Instruction instruction : instructions) {
            if (instruction instanceof Instruction.Label label) {
                symbols.addLabel(label.name(), rom, label.line());
            } else {
                rom++;
            }
        }
        StringBuilder output = new StringBuilder();
        // Pass 2 allocates variables on first use and emits machine instructions.
        for (Instruction instruction : instructions) {
            if (instruction instanceof Instruction.Address address) {
                int value;
                if (address.value().charAt(0) >= '0' && address.value().charAt(0) <= '9') {
                    try {
                        value = Integer.parseInt(address.value());
                    } catch (NumberFormatException exception) {
                        throw new AssemblyException("A-instruction address out of 0..32767 range: "
                                + address.value(), address.line());
                    }
                } else {
                    value = symbols.resolve(address.value());
                }
                output.append(CodeGenerator.encodeAddress(value, address.line())).append('\n');
            } else if (instruction instanceof Instruction.Compute compute) {
                output.append(CodeGenerator.encodeCompute(compute)).append('\n');
            }
        }
        return output.toString();
    }
}
