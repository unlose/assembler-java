package hackasm;

/** Parsed instructions retain source positions for diagnostics. */
sealed interface Instruction {
    int line();

    record Address(String value, int line) implements Instruction { }
    record Compute(String dest, String comp, String jump, int line) implements Instruction { }
    record Label(String name, int line) implements Instruction { }
}
