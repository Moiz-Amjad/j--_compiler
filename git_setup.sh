#!/bin/bash

# Git Setup Script for j-- Compiler Portfolio
# Run this script from the /Users/moiz/workspace directory
# 
# This script provides the commit messages you should use.
# You'll need to manually stage and commit files in order.

echo "=== j-- Compiler Portfolio - Git Setup Guide ==="
echo ""
echo "Follow these steps to create an organized commit history:"
echo ""

# Initialize repo
echo "STEP 1: Initialize the repository"
echo "----------------------------------------"
echo "git init"
echo "git checkout -b portfolio"
echo ""

# Initial commit
echo "STEP 2: Initial commit with base framework"
echo "----------------------------------------"
echo "git add ."
echo "git commit -m \"Initial commit: Base j-- and iota compiler framework"
echo ""
echo "This is the original j-- and iota compiler framework provided for"
echo "the Compilers course (CS at UMass Boston). The j-- compiler translates"
echo "a Java subset to JVM bytecode, while iota targets Marvin architecture."
echo ""
echo "Framework includes:"
echo "- Lexical analyzer (Scanner)"  
echo "- Recursive descent parser (Parser)"
echo "- Abstract Syntax Tree nodes (J*.java)"
echo "- Code emitter for JVM bytecode (CLEmitter)"
echo "- Build configuration (Ant)\""
echo ""

# Feature commits - you'll need to do these manually by resetting
# and recommitting files in order. For simplicity, here are the messages:

echo "=== COMMIT MESSAGES FOR FUTURE REFERENCE ==="
echo ""
echo "If you want to create individual commits for each feature,"
echo "you can use 'git commit --allow-empty -m \"message\"' or"
echo "reorganize your git history using interactive rebase."
echo ""
echo "Alternatively, use these as commit messages for documentation:"

cat << 'EOF'

### Scanning Phase Commits:

feat(scanner): Add multiline comment support /* ... */

Implemented handling for C-style multiline comments in Scanner.java.
The scanner now correctly ignores all characters between /* and */.

---

feat(scanner): Add reserved words (break, case, continue, default, do, double, for, long, switch)

Added 9 new reserved keywords to TokenInfo.java and Scanner.java
to support control flow and new data types.

---

feat(scanner): Add operators (/, %, ?:, -=, *=, /=, %=, !=, >=, <, ||)

Extended operator recognition in Scanner.java for:
- Division and remainder: / %
- Ternary operator components: ? :
- Compound assignments: -= *= /= %=
- Comparison operators: != >= <
- Logical OR: ||

---

feat(scanner): Add long and double literal support

Updated getNextToken() to recognize:
- Long literals: 123L
- Double literals: 3.14, 1e-5, .5d, 123D

### Parsing Phase Commits:

feat(parser): Add compound assignment operators (-=, *=, /=, %=)

Modified assignmentExpression() in Parser.java to handle
compound assignment operators with proper AST construction.

---

feat(parser): Add pre/post increment/decrement (++x, x++, --x, x--)

Extended unaryExpression() and postfixExpression() in Parser.java
to support prefix and postfix increment/decrement operators.

---

feat(parser): Add comparison and logical operators (!=, >=, <, ||)

Added:
- conditionalOrExpression() for || operator
- Extended relationalExpression() for >= and <
- Extended equalityExpression() for !=

---

feat(parser): Add long and double basic types

Updated basicType(), literal(), seeBasicType(), and seeReferenceType()
in Parser.java to recognize LONG and DOUBLE tokens.

---

feat(parser): Implement for statement parsing

Added forInit() and forUpdate() helper methods and modified
statement() to parse: for (init; condition; update) body

---

feat(parser): Implement break statement

Added BREAK case in statement() to create JBreakStatement AST node.

---

feat(parser): Implement continue statement

Added CONTINUE case in statement() to create JContinueStatement AST node.

---

feat(parser): Implement switch statement with case/default

Added switchBlockStatementGroup() and switchLabel() methods.
Modified statement() to parse switch with proper case grouping.

### Code Generation Phase Commits:

feat(codegen): Add operator type checking and bytecode generation

Implemented analyze() and codegen() methods for:
- JAssignment: compound assignments (ISUB, IMUL, IDIV, IREM)
- JComparisonExpression: relational operators with branching
- JUnaryExpression: increment/decrement with IINC

---

feat(codegen): Add long/double support with 2-slot stack handling

Updated JBinaryExpression, JUnaryExpression, JAssignment to use
correct JVM instructions (LADD, DMUL, etc.) and handle 2-slot
stack requirements for long and double types.

---

feat(codegen): Implement for statement code generation

Implemented analyze() and codegen() in JForStatement.java:
- LocalContext creation for loop variables
- Label-based loop control (condition check, body, update)

---

feat(codegen): Implement break with label management

Added hasBreak and breakLabel fields to JForStatement, JWhileStatement,
JDoStatement, JSwitchStatement. JBreakStatement generates GOTO to
enclosing statement's breakLabel.

---

feat(codegen): Implement continue with label management

Added hasContinue and continueLabel fields to loop statements.
JContinueStatement generates GOTO to appropriate loop position
(before update for for-loops, before condition for do/while).

---

feat(codegen): Implement switch with TABLESWITCH/LOOKUPSWITCH optimization

Implemented JSwitchStatement codegen with cost-based decision:
- TABLESWITCH for dense case values (lower space cost)
- LOOKUPSWITCH for sparse case values (lower lookup cost)

Heuristic: tableSpaceCost = 5 + hi - lo
           lookupCost = 3 + 2*nLabels + nLabels (time)

### JavaCC Frontend Phase:

feat(javacc): Implement complete JavaCC grammar for j--

Created comprehensive j--.jj grammar file with:
- Lexical specifications for all tokens (comments, keywords, operators, literals)
- Grammar productions for complete j-- syntax
- AST node construction for all language features

Covers 12 problems: multiline comments, reserved words, operators,
literals, parser operators, basic types, conditional expression,
do statement, for statement, break, continue, switch statement.

### Documentation:

docs: Add comprehensive README with portfolio documentation

Added detailed README.md with:
- Project overview and architecture diagram
- Skills mapping for software engineering roles
- Technical implementation details
- Build and run instructions
- Portfolio branch explanation

EOF

echo ""
echo "=== QUICK SINGLE-COMMIT APPROACH ==="
echo ""
echo "If you prefer a simpler approach, use this single commit:"
echo ""
echo "git add ."
echo 'git commit -m "feat: Complete j-- compiler implementation

Implemented full compiler pipeline for j-- (Java subset) to JVM bytecode:

Scanning:
- Multiline comments, reserved words, operators, long/double literals

Parsing:  
- Compound assignments, increment/decrement, comparison operators
- For, break, continue, switch statements
- Long and double basic types

Code Generation:
- Type checking and bytecode emission for all operators
- Control flow with proper label management
- Switch optimization (TABLESWITCH vs LOOKUPSWITCH)

JavaCC Frontend:
- Complete grammar rewrite with all 12 language features

Built as coursework for CS Compilers at UMass Boston."'
echo ""
echo "=== PUSH TO GITHUB ==="
echo ""
echo "git remote add origin https://github.com/Moiz-Amjad/j--_compiler.git"
echo "git branch -M main"
echo "git push -u origin main"
echo ""
echo "# Or for portfolio branch:"
echo "git push -u origin portfolio"
