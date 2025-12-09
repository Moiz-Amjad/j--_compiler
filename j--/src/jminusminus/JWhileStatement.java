package jminusminus;

import static jminusminus.CLConstants.GOTO;

/**
 * The AST node for a while-statement.
 */
class JWhileStatement extends JStatement {
    // Test expression.
    private JExpression condition;

    // Body.
    private JStatement body;

    // Does this statement have a break?
    boolean hasBreak;

    // Break label.
    String breakLabel;

    // Does this statement have a continue?
    boolean hasContinue;

    // Continue label.
    String continueLabel;

    /**
     * Constructs an AST node for a while-statement.
     *
     * @param line      line in which the while-statement occurs in the source file.
     * @param condition test expression.
     * @param body      the body.
     */
    public JWhileStatement(int line, JExpression condition, JStatement body) {
        super(line);
        this.condition = condition;
        this.body = body;
    }

    /**
     * {@inheritDoc}
     */
    public JWhileStatement analyze(Context context) {
        // Push this statement onto the enclosing statement stack.
        JMember.enclosingStatement.push(this);
        
        condition = condition.analyze(context);
        condition.type().mustMatchExpected(line(), Type.BOOLEAN);
        body = (JStatement) body.analyze(context);
        
        // Pop this statement from the enclosing statement stack.
        JMember.enclosingStatement.pop();
        
        return this;
    }

    /**
     * {@inheritDoc}
     */
    public void codegen(CLEmitter output) {
        String testLabel = output.createLabel();
        String endLabel = output.createLabel();
        
        // Set break and continue labels if needed.
        if (hasBreak) {
            breakLabel = endLabel;
        }
        if (hasContinue) {
            continueLabel = testLabel;
        }
        
        output.addLabel(testLabel);
        condition.codegen(output, endLabel, false);
        body.codegen(output);
        output.addBranchInstruction(GOTO, testLabel);
        output.addLabel(endLabel);
    }

    /**
     * {@inheritDoc}
     */
    public void toJSON(JSONElement json) {
        JSONElement e = new JSONElement();
        json.addChild("JWhileStatement:" + line, e);
        JSONElement e1 = new JSONElement();
        e.addChild("Condition", e1);
        condition.toJSON(e1);
        JSONElement e2 = new JSONElement();
        e.addChild("Body", e2);
        body.toJSON(e2);
    }
}
