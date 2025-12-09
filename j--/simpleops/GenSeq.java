import java.util.ArrayList;
import jminusminus.CLEmitter;
import static jminusminus.CLConstants.*;

public class GenSeq {
    public static void main(String[] args) {
        // Create a CLEmitter object e
        CLEmitter e = new CLEmitter(true);

        ArrayList<String> modifiers = new ArrayList<String>();

        // Add public class header Seq to e
        modifiers.add("public");
        e.addClass(modifiers, "Seq", "java/lang/Object", null, true);

        // Add public static method header main(String[]) to e
        modifiers.clear();
        modifiers.add("public");
        modifiers.add("static");
        e.addMethod(modifiers, "main", "([Ljava/lang/String;)V", null, true);

        // Add instructions to read start (int) from command-line args (offset 1) to e
        e.addNoArgInstruction(ALOAD_0);
        e.addNoArgInstruction(ICONST_0);
        e.addNoArgInstruction(AALOAD);
        e.addMemberAccessInstruction(INVOKESTATIC, "java/lang/Integer", "parseInt", "(Ljava/lang/String;)I");
        e.addNoArgInstruction(ISTORE_1); // start

        // Add instructions to read step (int) from command-line args (offset 2) to e
        e.addNoArgInstruction(ALOAD_0);
        e.addNoArgInstruction(ICONST_1);
        e.addNoArgInstruction(AALOAD);
        e.addMemberAccessInstruction(INVOKESTATIC, "java/lang/Integer", "parseInt", "(Ljava/lang/String;)I");
        e.addNoArgInstruction(ISTORE_2); // step

        // Add instructions to read stop (int) from command-line args (offset 3) to e
        e.addNoArgInstruction(ALOAD_0);
        e.addNoArgInstruction(ICONST_2);
        e.addNoArgInstruction(AALOAD);
        e.addMemberAccessInstruction(INVOKESTATIC, "java/lang/Integer", "parseInt", "(Ljava/lang/String;)I");
        e.addNoArgInstruction(ISTORE_3); // stop

        // Add label "topLabel" to e
        e.addLabel("topLabel");

        // Add instructions to load start and stop, and branch to "endLabel" if start > stop to e
        e.addNoArgInstruction(ILOAD_1);
        e.addNoArgInstruction(ILOAD_3);
        e.addBranchInstruction(IF_ICMPGT, "endLabel");

        // Add instructions to write the current value of start to standard output to e
        e.addMemberAccessInstruction(GETSTATIC, "java/lang/System", "out", "Ljava/io/PrintStream;");
        e.addNoArgInstruction(ILOAD_1);
        e.addMemberAccessInstruction(INVOKEVIRTUAL, "java/io/PrintStream", "println", "(I)V");

        // Add instructions to compute start + step and store result in start to e
        e.addNoArgInstruction(ILOAD_1);
        e.addNoArgInstruction(ILOAD_2);
        e.addNoArgInstruction(IADD);
        e.addNoArgInstruction(ISTORE_1);

        // Add unconditional branch to "topLabel" to e
        e.addBranchInstruction(GOTO, "topLabel");

        // Add label "endLabel" to e
        e.addLabel("endLabel");

        // Add RETURN instruction to e
        e.addNoArgInstruction(RETURN);

        // Write e to the file system
        e.write();
    }
}
