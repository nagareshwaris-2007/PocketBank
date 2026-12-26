// PocketBank.java: the program. It opens the menu with two made-up accounts to try things on.
//
// Build and run it in this folder:
//
//     javac -d out *.java
//     java -cp out PocketBank

import java.util.Scanner;

public class PocketBank {
    public static void main(String[] args) {
        Desk.run(new Scanner(System.in), System.out, Desk.sampleAccounts());
    }
}
