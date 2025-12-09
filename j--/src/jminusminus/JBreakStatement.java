package jminusminus;

/**
 * An AST node for a break-statement.
 */
class JBreakStatement extends JStatement {
    // The enclosing statement.
    private JStatement enclosingStatement;

    /**
     * Constructs an AST node for a break-statement.
     *
     * @param line line in which the break-statement occurs in the source file.
     */
    public JBreakStatement(int line) {
        super(line);
    }

    /**
     * {@inheritDoc}
     */
    public JStatement analyze(Context context) {
        // Get the enclosing statement from the stack.
        if (JMember.enclosingStatement.isEmpty()) {
            JAST.compilationUnit.reportSemanticError(line(), "break statement not enclosed by a loop or switch");
        } else {
            enclosingStatement = JMember.enclosingStatement.peek();
            
            // Set hasBreak to true in the enclosing statement.
            if (enclosingStatement instanceof JForStatement) {
                ((JForStatement) enclosingStatement).hasBreak = true;
            } else if (enclosingStatement instanceof JWhileStatement) {
                ((JWhileStatement) enclosingStatement).hasBreak = true;
            } else if (enclosingStatement instanceof JDoStatement) {
                ((JDoStatement) enclosingStatement).hasBreak = true;
            } else if (enclosingStatement instanceof JSwitchStatement) {
                ((JSwitchStatement) enclosingStatement).hasBreak = true;
            }
        }
        return this;
    }

    /**
     * {@inheritDoc}
     */
    public void codegen(CLEmitter output) {
        // Generate an unconditional jump to the break label of the enclosing statement.
        if (enclosingStatement instanceof JForStatement) {
            output.addBranchInstruction(CLConstants.GOTO, ((JForStatement) enclosingStatement).breakLabel);
        } else if (enclosingStatement instanceof JWhileStatement) {
            output.addBranchInstruction(CLConstants.GOTO, ((JWhileStatement) enclosingStatement).breakLabel);
        } else if (enclosingStatement instanceof JDoStatement) {
            output.addBranchInstruction(CLConstants.GOTO, ((JDoStatement) enclosingStatement).breakLabel);
        } else if (enclosingStatement instanceof JSwitchStatement) {
            output.addBranchInstruction(CLConstants.GOTO, ((JSwitchStatement) enclosingStatement).breakLabel);
        }
    }

    /**
     * {@inheritDoc}
     */
    public void toJSON(JSONElement json) {
        JSONElement e = new JSONElement();
        json.addChild("JBreakStatement:" + line, e);
    }
}
