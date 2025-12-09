# j-- Compiler

A **Java-based compiler** for j--, a non-trivial subset of the Java programming language. This project implements the **complete compiler pipeline**—from lexical analysis to JVM bytecode generation—demonstrating deep understanding of language processing, software architecture, and low-level system design.

> **Built during CS Compilers course at UMass Boston (Fall 2024)**

[![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![JVM](https://img.shields.io/badge/JVM-Bytecode-007396?style=for-the-badge&logo=java&logoColor=white)](https://docs.oracle.com/javase/specs/jvms/se8/html/)
[![Ant](https://img.shields.io/badge/Apache_Ant-A81C7D?style=for-the-badge&logo=apache-ant&logoColor=white)](https://ant.apache.org/)

---

## 🎯 Project Overview

This repository contains two compiler implementations:

| Compiler | Source Language | Target Architecture | My Contributions |
|----------|-----------------|---------------------|------------------|
| **j--** | Java subset | JVM Bytecode | ✅ Full implementation |
| **iota** | iota language | Marvin (register-based) | Professor-provided |

### What is j--?

j-- is a subset of Java that includes:
- Classes, methods, and constructors
- Control flow: `if/else`, `while`, `for`, `switch`, `break`, `continue`
- Operators: arithmetic, relational, logical, compound assignments
- Types: `int`, `long`, `double`, `boolean`, `char`, arrays, objects
- OOP: inheritance, method overloading, access modifiers

The compiler translates j-- source code → **JVM bytecode** (`.class` files) that run on any Java Virtual Machine.

---

## 🏗️ Compiler Architecture

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        j-- COMPILER PIPELINE                            │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│   Source Code (.java)                                                   │
│         │                                                               │
│         ▼                                                               │
│   ┌─────────────┐     Tokens      ┌─────────────┐                      │
│   │   SCANNER   │ ──────────────► │   PARSER    │                      │
│   │  (Lexer)    │                 │ (Syntax)    │                      │
│   └─────────────┘                 └─────────────┘                      │
│         │                               │                               │
│   TokenInfo.java                        │ AST                           │
│   Scanner.java                          ▼                               │
│                                   ┌─────────────┐                      │
│                                   │  ANALYZER   │                      │
│                                   │ (Semantic)  │                      │
│                                   └─────────────┘                      │
│                                         │                               │
│                                         │ Validated AST                 │
│                                         ▼                               │
│                                   ┌─────────────┐                      │
│                                   │  CODEGEN    │                      │
│                                   │ (Bytecode)  │                      │
│                                   └─────────────┘                      │
│                                         │                               │
│                                         ▼                               │
│                               JVM Bytecode (.class)                     │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 💼 Skills Demonstrated

> **Relevant for Full-Stack, Backend, and Software Engineering roles**

### Core Java Expertise

| Skill | Implementation |
|-------|----------------|
| **Advanced OOP** | 80+ Java classes with inheritance hierarchies, polymorphism, encapsulation |
| **Design Patterns** | Visitor pattern (AST traversal), Factory pattern (token creation), Strategy pattern (code generation) |
| **Data Structures** | Trees (AST), Hash tables (symbol tables), Stacks (context management) |
| **Algorithms** | Recursive descent parsing, graph traversal, optimization heuristics |

### Low-Level Systems Knowledge

| Skill | Implementation |
|-------|----------------|
| **JVM Internals** | Direct bytecode generation using CLEmitter, stack frame management |
| **Memory Management** | 2-slot handling for `long`/`double` types, local variable indexing |
| **Instruction Set** | Generated 50+ JVM opcodes (ILOAD, IADD, GOTO, TABLESWITCH, etc.) |

### Software Engineering Practices

| Skill | Implementation |
|-------|----------------|
| **Build Systems** | Apache Ant for compilation (similar to Maven/Gradle) |
| **Testing** | Output comparison testing against reference implementations |
| **Documentation** | Formal language specification, implementation notes |
| **Version Control** | Organized commit history with conventional commits |

---

## 🔧 Technical Implementations

### Phase 1: Lexical Analysis (Scanner)

Extended the lexer to tokenize additional language constructs:

```java
// Multiline comment support /* ... */
// Reserved words: break, case, continue, default, do, double, for, long, switch
// Operators: / % ? : -= *= /= %= != >= < ||
// Literals: long (123L), double (3.14, 1e-5, .5d)
```

**Key files:** `Scanner.java`, `TokenInfo.java`

### Phase 2: Syntactic Analysis (Parser)

Implemented recursive descent parsing for new language constructs:

```java
// For statement: for (init; condition; update) body
// Switch statement: switch (expr) { case val: ... default: ... }
// Break/Continue statements for loop control
// Compound assignments: -=, *=, /=, %=
// Pre/Post increment/decrement: ++x, x++, --x, x--
```

**Key files:** `Parser.java`, AST node classes (`JForStatement.java`, `JSwitchStatement.java`, etc.)

### Phase 3: Semantic Analysis & Type Checking

Implemented type validation and context management:

```java
// Type checking for long/double arithmetic
// Symbol table management for variable scoping
// Break/continue label resolution across nested loops
// Switch case value uniqueness validation
```

### Phase 4: JVM Bytecode Generation

Generated correct bytecode for all language constructs:

```java
// Control flow: conditional jumps, loop structures
// Switch optimization: TABLESWITCH vs LOOKUPSWITCH based on density heuristic
// Long/double operations: LADD, LSUB, DADD, DMUL (2-slot stack values)
// Increment optimization: IINC instruction for ++/--
```

**Optimization Example - Switch Statement:**
```java
// Heuristic: Use TABLESWITCH when table density > 50%
// Cost analysis: tableSpaceCost vs lookupSpaceCost + timeCost
long tableSpaceCost = 5 + hi - lo;
long lookupTimeCost = nLabels;
// Choose instruction with lower total cost
```

### Phase 5: JavaCC Frontend

Rewrote the entire frontend using JavaCC parser generator:

- Lexical specifications for all tokens
- Grammar productions for complete j-- syntax
- AST construction for all 12 language features

**Key file:** `j--.jj`

---

## 🚀 Quick Start

### Prerequisites

- [OpenJDK 11+](https://openjdk.org/)
- [Apache Ant](https://ant.apache.org/)

### Build & Run

```bash
# Clone the repository
git clone https://github.com/Moiz-Amjad/j--_compiler.git
cd j--_compiler

# Build the compiler
cd j--
ant

# Compile a j-- program
./bin/j-- tests/HelloWorld.java

# Run the compiled program
java HelloWorld
```

### Example Program

```java
// Factorial.java - demonstrates for loop and arithmetic
public class Factorial {
    public static void main(String[] args) {
        int n = 5;
        long result = 1L;
        for (int i = 1; i <= n; i++) {
            result *= i;
        }
        System.out.println(result);  // Output: 120
    }
}
```

---

## 📁 Project Structure

```
j--_compiler/
├── j--/                          # Java subset compiler
│   ├── src/jminusminus/          # Source code (81 Java files)
│   │   ├── Scanner.java          # Lexical analyzer
│   │   ├── Parser.java           # Recursive descent parser
│   │   ├── CLEmitter.java        # Bytecode emitter
│   │   ├── J*.java               # AST node classes
│   │   └── j--.jj                # JavaCC grammar
│   ├── tests/                    # Test programs
│   ├── bin/                      # Compiled output
│   └── build.xml                 # Ant build configuration
│
├── iota/                         # Register-based compiler (reference)
│   ├── src/iota/                 # Source code
│   └── tests/                    # Test programs
│
└── README.md                     # This file
```

---

## 📊 What I Implemented

### Summary by Module

| Module | Problems | Key Implementations |
|--------|----------|---------------------|
| **Scanning** | 4 | Multiline comments, reserved words, operators, literals |
| **Parsing** | 6 | Operators, types, for/break/continue/switch statements |
| **Simple Ops** | 5 | JVM programming, arithmetic operators, ternary, do-while |
| **Code Gen** | 6 | Type checking, bytecode generation, control flow, switch optimization |
| **JavaCC** | 12 | Complete grammar rewrite with all features |

### Files Modified/Created

- `Scanner.java` - Token recognition
- `TokenInfo.java` - Token types and keywords
- `Parser.java` - Syntax parsing
- `JForStatement.java` - For loop AST
- `JBreakStatement.java` - Break statement AST
- `JContinueStatement.java` - Continue statement AST
- `JSwitchStatement.java` - Switch statement AST
- `JDoStatement.java` - Do-while AST
- `JConditionalExpression.java` - Ternary operator AST
- `JBinaryExpression.java` - Arithmetic operators
- `JComparisonExpression.java` - Relational operators
- `JAssignment.java` - Compound assignments
- `JUnaryExpression.java` - Increment/decrement
- `JLiteralLong.java` - Long literals
- `JLiteralDouble.java` - Double literals
- `j--.jj` - Complete JavaCC grammar

---

## 🎓 Portfolio Branch

The **`portfolio`** branch is a curated presentation of this work for professional purposes:

| Aspect | Description |
|--------|-------------|
| **Purpose** | Showcase for recruiters, hiring managers, and technical interviews |
| **Commit History** | Organized commits following conventional commit format |
| **Documentation** | Comprehensive README with skills mapping |
| **Code Quality** | Clean, well-documented implementations |

This branch demonstrates:
- **Problem-solving ability** through compiler design challenges
- **Java proficiency** with 80+ classes and advanced OOP
- **Systems thinking** through understanding JVM internals
- **Software engineering** practices (testing, documentation, version control)

---

## 🔗 Related Experience

This compiler project complements my full-stack development experience:

- **Parser Design** → Understanding API request parsing, DSL creation
- **Code Generation** → Backend code templating, GraphQL resolvers
- **Type Systems** → TypeScript, strongly-typed APIs
- **Optimization** → Performance tuning in production systems
- **Build Tools** → CI/CD pipelines, bundlers (Webpack, Vite)

---

## 📜 License

This project was completed as coursework for CS Compilers at UMass Boston. The base j-- framework was provided by the professor; all implementations documented in this README are my own work.

---

## 👤 Author

**Moiz Amjad**

- 📧 moiz.amjad37@gmail.com
- 💼 [LinkedIn](https://linkedin.com/in/moiz-amjad)
- 🐙 [GitHub](https://github.com/Moiz-Amjad)
- 🌐 [Portfolio](https://moiz-amjad.com)

---

*Built with ☕ Java and countless hours of debugging bytecode*
