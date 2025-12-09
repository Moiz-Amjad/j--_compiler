package jminusminus;

/**
 * The AST node for a do-statement.
 */
class JDoStatement extends JStatement {
    // Body.
    private JStatement body;

    // Test expression.
    private JExpression condition;

    // Does this statement have a break?
    boolean hasBreak;

    // Break label.
    String breakLabel;

    // Does this statement have a continue?
    boolean hasContinue;

    // Continue label.
    String continueLabel;

    /**
     * Constructs an AST node for a do-statement.
     *
     * @param line      line in which the do-statement occurs in the source file.
     * @param body      the body.
     * @param condition test expression.
     */
    public JDoStatement(int line, JStatement body, JExpression condition) {
        super(line);
        this.body = body;
        this.condition = condition;
    }

    /**
     * {@inheritDoc}
     */
    public JStatement analyze(Context context) {
        // Push this statement onto the enclosing statement stack.
        JMember.enclosingStatement.push(this);
        
        // Analyze body
        body = (JStatement) body.analyze(context);
        
        // Analyze condition and make sure it is a boolean
        condition = condition.analyze(context);
        condition.type().mustMatchExpected(line(), Type.BOOLEAN);
        
        // Pop this statement from the enclosing statement stack.
        JMember.enclosingStatement.pop();
        
        return this;
    }

    /**
     * {@inheritDoc}
     */
    public void codegen(CLEmitter output) {
        // Create label topLabel
        String topLabel = output.createLabel();
        String continueTarget = output.createLabel();
        String endLabel = output.createLabel();
        
        // Set break and continue labels if needed.
        if (hasBreak) {
            breakLabel = endLabel;
        }
        if (hasContinue) {
            continueLabel = continueTarget;
        }
        
        // Add label topLabel
        output.addLabel(topLabel);
        
        // Generate code for body
        body.codegen(output);
        
        // Add continue label (before condition check)
        output.addLabel(continueTarget);
        
        // Use the 3-argument codegen() method to generate code for condition,
        // branching to topLabel when condition is true
        condition.codegen(output, topLabel, true);
        
        // Add end label (for break)
        output.addLabel(endLabel);
    }

    /**
     * {@inheritDoc}
     */
    public void toJSON(JSONElement json) {
        JSONElement e = new JSONElement();
        json.addChild("JDoStatement:" + line, e);
        JSONElement e1 = new JSONElement();
        e.addChild("Body", e1);
        body.toJSON(e1);
        JSONElement e2 = new JSONElement();
        e.addChild("Condition", e2);
        condition.toJSON(e2);
    }
}
