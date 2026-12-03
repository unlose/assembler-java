package hackasm;

import java.util.HashMap;
import java.util.Map;

/** Predefined symbols, ROM labels, and variables allocated from RAM[16]. */
final class SymbolTable {
    private final Map<String, Integer> symbols = new HashMap<>();
    private int nextVariable = 16;

    SymbolTable() {
        for (int i = 0; i < 16; i++) symbols.put("R" + i, i);
        symbols.put("SP", 0);
        symbols.put("LCL", 1);
        symbols.put("ARG", 2);
        symbols.put("THIS", 3);
        symbols.put("THAT", 4);
        symbols.put("SCREEN", 16384);
        symbols.put("KBD", 24576);
    }

    void addLabel(String name, int address, int line) {
        if (symbols.containsKey(name)) {
            throw new AssemblyException("duplicate label: " + name, line);
        }
        symbols.put(name, address);
    }

    int resolve(String name) {
        return symbols.computeIfAbsent(name, key -> nextVariable++);
    }
}
