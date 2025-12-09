package jminusminus;

import java.util.ArrayList;
import java.util.TreeMap;

import static jminusminus.CLConstants.LOOKUPSWITCH;
import static jminusminus.CLConstants.TABLESWITCH;

/**
 * The AST node for a switch-statement.
 */
class JSwitchStatement extends JStatement {
    // Test expression.
    private JExpression condition;

    // List of switch-statement groups.
    private ArrayList<SwitchStatementGroup> switchStmtGroups;

    // Does this statement have a break?
    boolean hasBreak;

    // Break label.
    String breakLabel;

    /**
     * Constructs an AST node for a switch-statement.
     *
     * @param line             line in which the switch-statement occurs in the source file.
     * @param condition        test expression.
     * @param switchStmtGroups list of statement groups.
     */
    public JSwitchStatement(int line, JExpression condition, ArrayList<SwitchStatementGroup> switchStmtGroups) {
        super(line);
        this.condition = condition;
        this.switchStmtGroups = switchStmtGroups;
    }

    /**
     * {@inheritDoc}
     */
    public JStatement analyze(Context context) {
        // Push this statement onto the enclosing statement stack.
        JMember.enclosingStatement.push(this);
        
        // Analyze the condition and make sure it is an integer.
        condition = condition.analyze(context);
        condition.type().mustMatchExpected(line(), Type.INT);
        
        // Create a new LocalContext with context as the parent.
        LocalContext localContext = new LocalContext(context);
        
        // Analyze each switch statement group.
        for (SwitchStatementGroup group : switchStmtGroups) {
            // Analyze the case expressions and make sure they are integer literals.
            for (JExpression label : group.getSwitchLabels()) {
                if (label != null) {
                    label = label.analyze(localContext);
                    label.type().mustMatchExpected(line(), Type.INT);
                    if (!(label instanceof JLiteralInt)) {
                        JAST.compilationUnit.reportSemanticError(line(),
                                "case label must be an integer literal");
                    }
                }
            }
            
            // Analyze the statements in the new context.
            for (int i = 0; i < group.block().size(); i++) {
                group.block().set(i, (JStatement) group.block().get(i).analyze(localContext));
            }
        }
        
        // Pop this statement from the enclosing statement stack.
        JMember.enclosingStatement.pop();
        
        return this;
    }

    /**
     * {@inheritDoc}
     */
    public void codegen(CLEmitter output) {
        // Generate code for the condition.
        condition.codegen(output);
        
        // Collect case labels and create labels for each group.
        ArrayList<Integer> caseValues = new ArrayList<Integer>();
        ArrayList<String> caseLabels = new ArrayList<String>();
        ArrayList<String> groupLabels = new ArrayList<String>();
        String defaultLabel = null;
        String endLabel = output.createLabel();
        
        // Set break label.
        if (hasBreak) {
            breakLabel = endLabel;
        }
        
        // Create labels for each group and collect case values.
        for (SwitchStatementGroup group : switchStmtGroups) {
            String groupLabel = output.createLabel();
            groupLabels.add(groupLabel);
            
            for (JExpression label : group.getSwitchLabels()) {
                if (label == null) {
                    // Default case.
                    defaultLabel = groupLabel;
                } else {
                    // Regular case.
                    int value = ((JLiteralInt) label).toInt();
                    caseValues.add(value);
                    caseLabels.add(groupLabel);
                }
            }
        }
        
        // If there's no default case, use the end label.
        if (defaultLabel == null) {
            defaultLabel = endLabel;
        }
        
        // Determine hi, lo, and nLabels.
        int nLabels = caseValues.size();
        int hi = Integer.MIN_VALUE;
        int lo = Integer.MAX_VALUE;
        
        for (int value : caseValues) {
            if (value > hi) hi = value;
            if (value < lo) lo = value;
        }
        
        // Decide which instruction to emit.
        long tableSpaceCost = 5 + hi - lo;
        long tableTimeCost = 3;
        long lookupSpaceCost = 3 + 2 * nLabels;
        long lookupTimeCost = nLabels;
        int opcode = nLabels > 0 &&
                (tableSpaceCost + 3 * tableTimeCost <= lookupSpaceCost + 3 * lookupTimeCost) ?
                TABLESWITCH : LOOKUPSWITCH;
        
        // Emit the appropriate switch instruction.
        if (opcode == TABLESWITCH) {
            // Create label list for TABLESWITCH.
            ArrayList<String> labels = new ArrayList<String>();
            for (int i = lo; i <= hi; i++) {
                int index = caseValues.indexOf(i);
                if (index != -1) {
                    labels.add(caseLabels.get(index));
                } else {
                    labels.add(defaultLabel);
                }
            }
            output.addTABLESWITCHInstruction(defaultLabel, lo, hi, labels);
        } else {
            // Create TreeMap for LOOKUPSWITCH.
            TreeMap<Integer, String> matchLabelPairs = new TreeMap<Integer, String>();
            for (int i = 0; i < nLabels; i++) {
                matchLabelPairs.put(caseValues.get(i), caseLabels.get(i));
            }
            output.addLOOKUPSWITCHInstruction(defaultLabel, nLabels, matchLabelPairs);
        }
        
        // Generate code for each case group.
        int groupIndex = 0;
        for (SwitchStatementGroup group : switchStmtGroups) {
            // Add label for this group.
            output.addLabel(groupLabels.get(groupIndex));
            
            // Generate code for the statements.
            for (JStatement stmt : group.block()) {
                stmt.codegen(output);
            }
            
            groupIndex++;
        }
        
        // Add end label.
        output.addLabel(endLabel);
    }

    /**
     * {@inheritDoc}
     */
    public void toJSON(JSONElement json) {
        JSONElement e = new JSONElement();
        json.addChild("JSwitchStatement:" + line, e);
        JSONElement e1 = new JSONElement();
        e.addChild("Condition", e1);
        condition.toJSON(e1);
        for (SwitchStatementGroup group : switchStmtGroups) {
            group.toJSON(e);
        }
    }
}

/**
 * A switch-statement group consists of a list of switch labels and a block of statements.
 */
class SwitchStatementGroup {
    // Switch labels.
    private ArrayList<JExpression> switchLabels;

    // Block of statements.
    private ArrayList<JStatement> block;

    /**
     * Constructs a switch-statement group.
     *
     * @param switchLabels switch labels.
     * @param block        block of statements.
     */
    public SwitchStatementGroup(ArrayList<JExpression> switchLabels, ArrayList<JStatement> block) {
        this.switchLabels = switchLabels;
        this.block = block;
    }

    /**
     * Returns the switch labels associated with this switch-statement group.
     *
     * @return the switch labels associated with this switch-statement group.
     */
    public ArrayList<JExpression> getSwitchLabels() {
        return switchLabels;
    }

    /**
     * Returns the block of statements associated with this switch-statement group.
     *
     * @return the block of statements associated with this switch-statement group.
     */
    public ArrayList<JStatement> block() {
        return block;
    }

    /**
     * Stores information about this switch statement group in JSON format.
     *
     * @param json the JSON emitter.
     */
    public void toJSON(JSONElement json) {
        JSONElement e = new JSONElement();
        json.addChild("SwitchStatementGroup", e);
        for (JExpression label : switchLabels) {
            JSONElement e1 = new JSONElement();
            if (label != null) {
                e.addChild("Case", e1);
                label.toJSON(e1);
            } else {
                e.addChild("Default", e1);
            }
        }
        if (block != null) {
            for (JStatement stmt : block) {
                stmt.toJSON(e);
            }
        }
    }
}
