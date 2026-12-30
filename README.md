# Mini Compiler

A small educational compiler front-end written in Java. It performs lexical
analysis, expression parsing, program parsing, and basic symbol table
construction, with a Swing GUI for trying it out interactively.

## Features

- **Lexer** – scans source text into tokens and reports lexical errors.
- **Expression parser** – builds an AST for arithmetic expressions with
  operator precedence and unary operators.
- **Program parser** – parses declarations, assignments, and expression
  statements into a list of statements.
- **AST** – expression and statement node classes.
- **Symbol table** – stores symbol entries for declared identifiers.
- **GUI** (`LexicalAnalyzerUI`) – enter source code, run the analyzer, and
  inspect tokens, symbol table, AST/output, and errors.

## Supported Grammar

```text
program        → statement*

statement      → declaration
               | assignment
               | expression_statement

declaration    → type IDENTIFIER (= expression)? ;

assignment     → IDENTIFIER = expression ;

expression     → term (('+' | '-') term)*

term           → unary (('*' | '/') unary)*

unary          → ('+' | '-') unary
               | primary

primary        → NUMBER
               | IDENTIFIER
               | '(' expression ')'

type           → int | float | double | char

## Project Structure

 src/
  └── LexicalAnalyzer/
      ├── LexicalAnalyzerUI.java    # Swing GUI entry point
      ├── lexer/                    # Lexer, Token, TokenType, LexicalError
      ├── parser/                   # ExpressionParser, ProgramParser, SyntaxError
      ├── ast/                      # Expression/statement AST nodes
      ├── symbols/                  # SymbolTable, SymbolEntry
      └── Tests/                    # Test drivers (currently stale)

## Requirements

- JDK 8 or newer (verified with JDK 21).

## Build

There is no Maven or Gradle build; compile with javac and package with jar.

> Note: The files in src/LexicalAnalyzer/Tests/ are outdated and import
> old package names, so they are excluded from the build. Fix or remove them
> before compiling the whole tree.

From the project root:

mkdir -p bin
javac -d bin $(find src -name '*.java' -not -path '*/Tests/*')
jar cfm mini_compiler.jar manifest.txt -C bin .

On Windows PowerShell:

New-Item -ItemType Directory -Force bin | Out-Null
javac -d bin (Get-ChildItem -Recurse src -Filter *.java |
    Where-Object { $_.FullName -notmatch '\\Tests\\' } |
    ForEach-Object FullName)
jar cfm mini_compiler.jar manifest.txt -C bin .

## Run

java -jar mini_compiler.jar

The GUI opens with a source editor, an Analyze button, and tabs for
tokens, symbol table, output/AST, and errors.

## Status

This is a learning project and is under development. More language features
are planned.
```
