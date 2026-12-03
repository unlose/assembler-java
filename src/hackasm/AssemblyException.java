package hackasm;

/** An invalid Hack instruction, with its one-based source line. */
public final class AssemblyException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final int line;

    public AssemblyException(String message, int line) {
        super(message);
        this.line = line;
    }

    public int line() {
        return line;
    }
}
