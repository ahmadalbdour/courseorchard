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

    /** Asks for an id such as a course number. 0 usually means "back". */
    public static long readId(String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            if (IN.hasNextLong()) {
                long value = IN.nextLong();
                IN.nextLine();
                if (value >= 0) {
                    return value;
                }
            } else {
                IN.nextLine();
            }
            System.out.println("Please enter a number (0 or more).");
        }
    }

    /** Asks a question and returns the answer without spaces at the start or the end. */
    public static String readLine(String prompt) {
        System.out.print(prompt + ": ");
        return IN.nextLine().strip();
    }

    /** Like readLine, but keeps asking until the answer is not empty. */
    public static String readNonBlank(String prompt) {
        String answer = readLine(prompt);
        while (answer.isEmpty()) {
            System.out.println("This field is required.");
            answer = readLine(prompt);
        }
        return answer;
    }

    /** Asks a yes/no question. Accepts y, yes, n, no in any letter case. */
    public static boolean confirm(String question) {
        while (true) {
            String answer = readLine(question + " (y/n)").toLowerCase();
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }

    /**
     * Prints rows as a table with aligned columns, for example:
     * <pre>
     * #  | Title             | Level
     * ---+-------------------+---------
     * 1  | Java from Zero    | Beginner
     * </pre>
     */
    public static void printTable(String[] headers, String[][] rows) {
        int[] widths = new int[headers.length];
        for (int c = 0; c < headers.length; c++) {
            widths[c] = headers[c].length();
        }
        for (String[] row : rows) {
            for (int c = 0; c < row.length; c++) {
                widths[c] = Math.max(widths[c], row[c].length());
            }
        }
        printRow(headers, widths);
        StringBuilder line = new StringBuilder();
        for (int c = 0; c < widths.length; c++) {
            if (c > 0) {
                line.append("-+-");
            }
            line.append("-".repeat(widths[c]));
        }
        System.out.println(line);
        for (String[] row : rows) {
            printRow(row, widths);
        }
        if (rows.length == 0) {
            System.out.println("(nothing to show)");
        }
    }

    private static void printRow(String[] cells, int[] widths) {
        StringBuilder line = new StringBuilder();
        for (int c = 0; c < cells.length; c++) {
            if (c > 0) {
                line.append(" | ");
            }
            line.append(String.format("%-" + widths[c] + "s", cells[c]));
        }
        System.out.println(line.toString().stripTrailing());
    }
}
