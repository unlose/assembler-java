# Instructions for coding agents

This is a Java 17+ two-pass Hack assembler. No external runtime or test libraries.
Read README.md before editing. Keep parsing, symbols, encoding and CLI separate.
Preserve MIT attribution in LICENSE and NOTICE.

## Contracts
- A-addresses: 0..32767, exactly 16 output bits.
- Labels are resolved before variables; variables start at RAM[16].
- Built-in symbols cannot be redefined as labels.
- UTF-8/BOM, comments and inner whitespace are supported.
- Assembly errors include a one-based source line; CLI uses stderr and exit 1.
- Do not overwrite output when assembly fails.

## Validation
Run `sh scripts/test.sh` after code changes. Golden fixtures in tests/hack
are independent course references; do not rewrite them to match implementation.
Build with `javac --release 17 -Xlint:all`; do not introduce dependencies casually.
Keep README examples and VS Code tasks runnable.
