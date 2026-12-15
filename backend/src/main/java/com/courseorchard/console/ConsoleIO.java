package com.courseorchard.console;

import java.util.Scanner;

/**
 * Everything the console needs to talk to the user: print titles and read safe input.
 * Every menu of CourseOrchard uses these methods.
 */
public class ConsoleIO {

    private static final Scanner IN = new Scanner(System.in);

    /** Prints an empty line and a title such as: === Main menu === */
    public static void printTitle(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    /**
     * Asks for a whole number between min and max (both included).
     * Keeps asking until the user types a valid number.
     */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " (" + min + "-" + max + "): ");
            if (IN.hasNextInt()) {
                int value = IN.nextInt();
                IN.nextLine();                 // drop the rest of the line (the Enter key)
                if (value >= min && value <= max) {
                    return value;
                }
            } else {
                IN.nextLine();                 // drop the wrong input, for example "abc"
            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }
}
