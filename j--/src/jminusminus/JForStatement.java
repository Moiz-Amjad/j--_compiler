package jminusminus;

import java.util.ArrayList;

/**
 * The AST node for a for-statement.
 */
class JForStatement extends JStatement {
    // Initialization.
    private ArrayList<JStatement> init;

    // Test expression
    private JExpression condition;

    // Update.
    private ArrayList<JStatement> update;

    // The body.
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
     * Constructs an AST node for a for-statement.
     *
     * @param line      line in which the for-statement occurs in the source file.
     * @param init      the initialization.
     * @param condition the test expression.
     * @param update    the update.
     * @param body      the body.
     */
    public JForStatement(int line, ArrayList<JStatement> init, JExpression condition, ArrayList<JStatement> update,
                         JStatement body) {
        super(line);
        this.init = init;
        this.condition = condition;
        this.update = update;
        this.body = body;
    }

    /**
     * {@inheritDoc}
     */
    public JForStatement analyze(Context context) {
        // Push this statement onto the enclosing statement stack.
        JMember.enclosingStatement.push(this);
        
        // Create a new LocalContext with context as the parent.
        LocalContext localContext = new LocalContext(context);
        
        // Analyze the initialization statements.
        if (init != null) {
            for (int i = 0; i < init.size(); i++) {
                init.set(i, (JStatement) init.get(i).analyze(localContext));
            }
        }
        
        // Analyze the condition.
        if (condition != null) {
            condition = condition.analyze(localContext);
            condition.type().mustMatchExpected(line(), Type.BOOLEAN);
        }
        
        // Analyze the update statements.
        if (update != null) {
            for (int i = 0; i < update.size(); i++) {
                update.set(i, (JStatement) update.get(i).analyze(localContext));
            }
        }
        
        // Analyze the body.
        if (body != null) {
            body = (JStatement) body.analyze(localContext);
        }
        
        // Pop this statement from the enclosing statement stack.
        JMember.enclosingStatement.pop();
        
        return this;
    }

    /**
     * {@inheritDoc}
     */
    public void codegen(CLEmitter output) {
        // Generate code for the initialization.
        if (init != null) {
            for (JStatement stmt : init) {
                stmt.codegen(output);
            }
        }
        
        // Create labels for loop control.
        String testLabel = output.createLabel();
        String bodyLabel = output.createLabel();
        String updateLabel = output.createLabel();
        String endLabel = output.createLabel();
        
        // Set break and continue labels if needed.
        if (hasBreak) {
            breakLabel = endLabel;
        }
        if (hasContinue) {
            continueLabel = updateLabel;
        }
        
        // Jump to the test.
        output.addBranchInstruction(CLConstants.GOTO, testLabel);
        
        // Label for the body.
        output.addLabel(bodyLabel);
        
        // Generate code for the body.
        if (body != null) {
            body.codegen(output);
        }
        
        // Label for update (continue target).
        output.addLabel(updateLabel);
        
        // Generate code for the update.
        if (update != null) {
            for (JStatement stmt : update) {
                stmt.codegen(output);
            }
        }
        
        // Label for the test.
        output.addLabel(testLabel);
        
        // Generate code for the condition test.
        if (condition != null) {
            condition.codegen(output, bodyLabel, true);
        } else {
            // No condition means infinite loop - jump back to body.
            output.addBranchInstruction(CLConstants.GOTO, bodyLabel);
        }
        
        // Label for the end of the loop (break target).
        if (hasBreak) {
            output.addLabel(breakLabel);
        } else {
            output.addLabel(endLabel);
        }
    }

    /**
     * {@inheritDoc}
     */
    public void toJSON(JSONElement json) {
        JSONElement e = new JSONElement();
        json.addChild("JForStatement:" + line, e);
        if (init != null && init.size() > 0) {
            JSONElement e1 = new JSONElement();
            e.addChild("Init", e1);
            for (JStatement stmt : init) {
                stmt.toJSON(e1);
            }
        }
        if (condition != null) {
            JSONElement e1 = new JSONElement();
            e.addChild("Condition", e1);
            condition.toJSON(e1);
        }
        // If there's no init, put Update before Body
        if ((init == null || init.size() == 0) && update != null && update.size() > 0) {
            JSONElement e1 = new JSONElement();
            e.addChild("Update", e1);
            for (JStatement stmt : update) {
                stmt.toJSON(e1);
            }
        }
        if (body != null) {
            JSONElement e1 = new JSONElement();
            e.addChild("Body", e1);
            body.toJSON(e1);
        }
        // If there's an init, put Update after Body
        if (init != null && init.size() > 0 && update != null && update.size() > 0) {
            JSONElement e1 = new JSONElement();
            e.addChild("Update", e1);
            for (JStatement stmt : update) {
                stmt.toJSON(e1);
            }
        }
    }
}
