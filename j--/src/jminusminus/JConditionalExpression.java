package jminusminus;

import static jminusminus.CLConstants.GOTO;

/**
 * The AST node for a conditional expression.
 */
class JConditionalExpression extends JExpression {
    // Test expression.
    private JExpression condition;

    // Then part.
    private JExpression thenPart;

    // Else part.
    private JExpression elsePart;

    /**
     * Constructs an AST node for a conditional expression.
     *
     * @param line      line in which the conditional expression occurs in the source file.
     * @param condition test expression.
     * @param thenPart  then part.
     * @param elsePart  else part.
     */
    public JConditionalExpression(int line, JExpression condition, JExpression thenPart, JExpression elsePart) {
        super(line);
        this.condition = condition;
        this.thenPart = thenPart;
        this.elsePart = elsePart;
    }

    /**
     * {@inheritDoc}
     */
    public JExpression analyze(Context context) {
        // Analyze condition and make sure it is a boolean
        condition = condition.analyze(context);
        condition.type().mustMatchExpected(line(), Type.BOOLEAN);
        
        // Analyze thenPart and elsePart and make sure they have the same type
        thenPart = thenPart.analyze(context);
        elsePart = elsePart.analyze(context);
        thenPart.type().mustMatchExpected(line(), elsePart.type());
        
        // Set the correct type of the conditional expression to that of thenPart (or elsePart)
        type = thenPart.type();
        return this;
    }

    /**
     * {@inheritDoc}
     */
    public void codegen(CLEmitter output) {
        // Create labels elseLabel and endLabel
        String elseLabel = output.createLabel();
        String endLabel = output.createLabel();
        
        // Use the 3-argument codegen() method to generate code for condition,
        // branching to elseLabel when condition is false
        condition.codegen(output, elseLabel, false);
        
        // Generate code for thenPart
        thenPart.codegen(output);
        
        // Add an instruction to jump to endLabel
        output.addBranchInstruction(GOTO, endLabel);
        
        // Add label elseLabel
        output.addLabel(elseLabel);
        
        // Generate code for elsePart
        elsePart.codegen(output);
        
        // Add label endLabel
        output.addLabel(endLabel);
    }

    /**
     * {@inheritDoc}
     */
    public void toJSON(JSONElement json) {
        JSONElement e = new JSONElement();
        json.addChild("JConditionalExpression:" + line, e);
        JSONElement e1 = new JSONElement();
        e.addChild("Condition", e1);
        condition.toJSON(e1);
        JSONElement e2 = new JSONElement();
        e.addChild("ThenPart", e2);
        thenPart.toJSON(e2);
        JSONElement e3 = new JSONElement();
        e.addChild("ElsePart", e3);
        elsePart.toJSON(e3);
    }
}
