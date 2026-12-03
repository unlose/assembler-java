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
- [x] Написать проверки эталонов, символов, BOM, диапазонов и ошибок CLI.
- [x] Запустить проверки до реализации: ожидается отсутствие классов Java.
- [x] Реализовать интерфейсы, таблицы Hack и два прохода.
- [x] scripts/test.sh: все проверки проходят; javac --release 17 -Xlint:all.
- [x] Коммит реализации.

### Task 2: Документация и показ
Files: README.md, AGENTS.md, LICENSE, NOTICE, .vscode/*, .github/workflows/tests.yml.
- [x] Описать запуск, устройство, происхождение и сценарий демонстрации агента.
- [x] Настроить VS Code tasks и GitHub Actions с JDK 17.
- [x] Повторить tests и пример Add.asm из каталога с пробелами.
- [x] Публикация в GitHub после авторизации; папка и панель Codex открыты в VS Code.

## Проверка выполнения
- Исходный Python: 7 golden, 29 unit и 11 CLI — PASS.
- Java: 52 проверки — PASS, сборка --release 17 -Xlint:all без предупреждений.
- Отдельный JAR и запуск shell из другого cwd с пробелами в путях — PASS.
- Независимое ревью: исправлен P2 (пустые поля =D / D; / =D;) через RED→GREEN.
- Совместимость: добавлена строгая проверка пустых полей C-команд, которых исходная Python-версия не отклоняет.
- GitHub Actions на JDK 17: PASS, https://github.com/unlose/assembler-java/actions/runs/47177947489
