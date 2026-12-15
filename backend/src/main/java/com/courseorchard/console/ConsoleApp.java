package com.courseorchard.console;

import com.courseorchard.course.model.Course;

/**
 * CourseOrchard in the console: the first face of our learning platform.
 * The website comes later (Chapters 7-9); the menus here stay as a second way to use it.
 */
public class ConsoleApp {

    static final String VERSION = "0.3";

    public static void main(String[] args) {
        printWelcome();
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = ConsoleIO.readInt("Choose", 0, 3);
            switch (choice) {
                case 1 -> browseCourses();
                case 2 -> myLearning();
                case 3 -> about();
                case 0 -> running = false;
            }
        }
        System.out.println("Goodbye. Keep learning!");
    }

    static void printWelcome() {
        System.out.println("**********************************");
        System.out.println("*  CourseOrchard                     *");
        System.out.println("*  Learn anything, step by step  *");
        System.out.println("**********************************");
    }

    static void printMainMenu() {
        ConsoleIO.printTitle("Main menu");
        System.out.println("1. Browse courses");
        System.out.println("2. My learning");
        System.out.println("3. About CourseOrchard");
        System.out.println("0. Exit");
    }

    static void browseCourses() {
        ConsoleIO.printTitle("Courses");
        // Demo objects until the real catalog arrives in v0.4
        Course[] courses = DemoData.courses();
        String[][] rows = new String[courses.length][];
        for (int i = 0; i < courses.length; i++) {
            Course c = courses[i];
            rows[i] = new String[] {String.valueOf(c.getId()), c.getTitle(), c.getLevel().label(),
                                    c.getStatus().name(), c.getSlug()};
        }
        ConsoleIO.printTable(new String[] {"#", "Title", "Level", "Status", "Address"}, rows);
    }

    static void myLearning() {
        ConsoleIO.printTitle("My learning");
        System.out.println("Your enrollments and progress arrive in the next versions.");
    }

    static void about() {
        ConsoleIO.printTitle("About CourseOrchard");
        System.out.println("CourseOrchard is an online learning platform.");
        System.out.println("Students learn, instructors teach, admins keep it running.");
        System.out.println("Version " + VERSION);
    }
}
