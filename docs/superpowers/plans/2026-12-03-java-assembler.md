# Java assembler Implementation Plan

> **For agentic workers:** Use superpowers:executing-plans; steps use checkbox syntax.

**Goal:** Рабочий перенос Python Hack assembler на Java с демонстрацией VS Code.
**Architecture:** Parser → инструкции с номерами строк → SymbolTable → CodeGenerator.
HackAssembler выполняет два прохода, Main отвечает за файлы и CLI.
**Tech Stack:** JDK 17+, стандартная библиотека, shell, GitHub Actions.
**Spec:** ../specs/2026-12-03-java-assembler-design.md (одобрено пользователем).

## Global Constraints
- Java без сторонних библиотек; MIT и атрибуция исходника.
- 16 бит, A-адреса 0..32767, переменные с RAM[16].
- Ошибки с номером строки, stderr и кодом 1.

## Review Focus
- BOM и CRLF: одинаковый результат на Windows/macOS.
- Метки вперёд: разрешаются до выделения переменных.
- Большие числовые адреса: ошибка диапазона, без переполнения.
- Ошибка входа: выходной файл не создаётся и не перезаписывается.
- Пути с пробелами: скрипты работают независимо от cwd.

### Task 1: Ядро и CLI
Files: src/hackasm/{AssemblyException,Instruction,Parser,SymbolTable,CodeGenerator,HackAssembler,Main}.java;
tests/java/AssemblerTest.java; tests/{asm,hack}/*; scripts/{build,test,assemble}.sh.
Interfaces: HackAssembler.assemble(String): String; Main.run(String[],PrintStream,PrintStream): int.
- [ ] Написать проверки эталонов, символов, BOM, диапазонов и ошибок CLI.
- [ ] Запустить проверки до реализации: ожидается отсутствие классов Java.
- [ ] Реализовать интерфейсы, таблицы Hack и два прохода.
- [ ] scripts/test.sh: все проверки проходят; javac --release 17 -Xlint:all.
- [ ] Коммит реализации.

### Task 2: Документация и показ
Files: README.md, AGENTS.md, LICENSE, NOTICE, .vscode/*, .github/workflows/tests.yml.
- [ ] Описать запуск, устройство, происхождение и сценарий демонстрации агента.
- [ ] Настроить VS Code tasks и GitHub Actions с JDK 17.
- [ ] Повторить tests и пример Add.asm из каталога с пробелами.
- [ ] Коммит, публикация в GitHub, открытие папки VS Code.
