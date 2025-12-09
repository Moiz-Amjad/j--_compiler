package jminusminus;

/**
 * An AST node for a continue-statement.
 */
class JContinueStatement extends JStatement {
    // The enclosing statement.
    private JStatement enclosingStatement;

    /**
     * Constructs an AST node for a continue-statement.
     *
     * @param line line in which the continue-statement occurs in the source file.
     */
    public JContinueStatement(int line) {
        super(line);
    }

    /**
     * {@inheritDoc}
     */
    public JStatement analyze(Context context) {
        // Get the enclosing statement from the stack.
        if (JMember.enclosingStatement.isEmpty()) {
            JAST.compilationUnit.reportSemanticError(line(), "continue statement not enclosed by a loop");
        } else {
            enclosingStatement = JMember.enclosingStatement.peek();
            
            // Set hasContinue to true in the enclosing statement.
            if (enclosingStatement instanceof JForStatement) {
                ((JForStatement) enclosingStatement).hasContinue = true;
            } else if (enclosingStatement instanceof JWhileStatement) {
                ((JWhileStatement) enclosingStatement).hasContinue = true;
            } else if (enclosingStatement instanceof JDoStatement) {
                ((JDoStatement) enclosingStatement).hasContinue = true;
            } else if (enclosingStatement instanceof JSwitchStatement) {
                JAST.compilationUnit.reportSemanticError(line(), "continue statement not allowed in switch");
            }
        }
        return this;
    }

    /**
     * {@inheritDoc}
     */
    public void codegen(CLEmitter output) {
        // Generate an unconditional jump to the continue label of the enclosing statement.
        if (enclosingStatement instanceof JForStatement) {
            output.addBranchInstruction(CLConstants.GOTO, ((JForStatement) enclosingStatement).continueLabel);
        } else if (enclosingStatement instanceof JWhileStatement) {
            output.addBranchInstruction(CLConstants.GOTO, ((JWhileStatement) enclosingStatement).continueLabel);
        } else if (enclosingStatement instanceof JDoStatement) {
            output.addBranchInstruction(CLConstants.GOTO, ((JDoStatement) enclosingStatement).continueLabel);
        }
    }

    /**
     * {@inheritDoc}
     */
    public void toJSON(JSONElement json) {
        JSONElement e = new JSONElement();
        json.addChild("JContinueStatement:" + line, e);
    }
}
