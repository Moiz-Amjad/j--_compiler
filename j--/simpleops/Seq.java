import java.lang.Integer;
import java.lang.System;

public class Seq {
    public static void main(String[] args) {
        // Receive start (int), step (int), and stop (int) as command-line inputs
	    int start = Integer.parseInt(args[0]);
        int step  = Integer.parseInt(args[1]);
        int stop  = Integer.parseInt(args[2]);

        // Repeat as long as start ≤ stop
        while (start <= stop) {
            System.out.println(start); // Write start as standard output
            start = start + step;  // Increment start by step
        }
    }
}
