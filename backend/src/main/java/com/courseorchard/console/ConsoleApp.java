package com.courseorchard.console;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.common.NotFoundException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Lesson;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.persistence.InMemoryCourseRepository;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.persistence.InMemoryEnrollmentRepository;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.enrollment.service.EnrollmentService;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.persistence.InMemoryUserRepository;
import com.courseorchard.user.repository.UserRepository;
import com.courseorchard.user.service.UserService;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

/**
 * CourseOrchard in the console: the first face of our learning platform.
 * The website comes later (Chapters 7-9); the menus here stay as a second way to use it.
 *
 * main() is also the "composition root": the one place where the objects are created
 * and connected to each other.
 */
public class ConsoleApp {

    static final String VERSION = "0.4";

    private static UserService userService;
    private static CourseService courseService;
    private static EnrollmentService enrollmentService;
    private static User currentUser;

    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();
        UserRepository userRepository = new InMemoryUserRepository();
        CourseRepository courseRepository = new InMemoryCourseRepository();
        EnrollmentRepository enrollmentRepository = new InMemoryEnrollmentRepository();
        userService = new UserService(userRepository, clock);
        courseService = new CourseService(courseRepository, userRepository, clock);
        enrollmentService = new EnrollmentService(enrollmentRepository, courseRepository, userRepository, clock);

        DemoData.seed(userService, courseService, enrollmentService);
        currentUser = userService.getUser(4);              // Sara, a student

        printWelcome();
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = ConsoleIO.readInt("Choose", 0, 5);
            try {
                switch (choice) {
                    case 1 -> browseCourses();
                    case 2 -> myLearning();
                    case 3 -> teach();
                    case 4 -> switchUser();
                    case 5 -> about();
                    case 0 -> running = false;
                }
            } catch (BusinessRuleException | NotFoundException e) {
                System.out.println("Sorry: " + e.getMessage());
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
        ConsoleIO.printTitle("Main menu - " + currentUser.getFullName() + " (" + currentUser.getRole().label() + ")");
        System.out.println("1. Browse courses");
        System.out.println("2. My learning");
        System.out.println("3. Teach");
        System.out.println("4. Switch user");
        System.out.println("5. About CourseOrchard");
        System.out.println("0. Exit");
    }

    static void browseCourses() {
        ConsoleIO.printTitle("Courses");
        String text = ConsoleIO.readLine("Search (Enter = all)");
        List<Course> courses = text.isEmpty() ? courseService.catalog() : courseService.search(text);
        String[][] rows = new String[courses.size()][];
        for (int i = 0; i < courses.size(); i++) {
            Course c = courses.get(i);
            rows[i] = new String[] {String.valueOf(c.getId()), c.getTitle(), c.getLevel().label(),
                                    String.valueOf(c.getLessons().size()), c.totalMinutes() + " min", price(c)};
        }
        ConsoleIO.printTable(new String[] {"#", "Title", "Level", "Lessons", "Length", "Price"}, rows);
        if (courses.isEmpty()) {
            return;
        }
        long id = ConsoleIO.readId("Course # to open (0 = back)");
        if (id != 0) {
            showCourse(courseService.getCourse(id));
        }
    }

    static void showCourse(Course course) {
        ConsoleIO.printTitle(course.getTitle());
        System.out.println(course.getSummary());
        System.out.println("Level: " + course.getLevel().label() + "   Price: " + price(course)
                + "   Instructor: " + userService.getUser(course.getInstructorId()).getFullName());
        if (!course.getPrerequisiteIds().isEmpty()) {
            System.out.print("Take first:");
            for (long requiredId : course.getPrerequisiteIds()) {
                System.out.print(" [" + courseService.getCourse(requiredId).getTitle() + "]");
            }
            System.out.println();
        }
        for (Lesson lesson : course.getLessons()) {
            System.out.println("  " + lesson);
        }
        if (currentUser.getRole() == Role.STUDENT && ConsoleIO.confirm("Enroll in this course?")) {
            enrollmentService.enroll(currentUser.getId(), course.getId());
            System.out.println("Enrolled. Find it under 'My learning'.");
        }
    }

    static void myLearning() {
        ConsoleIO.printTitle("My learning");
        List<Enrollment> mine = enrollmentService.myLearning(currentUser.getId());
        String[][] rows = new String[mine.size()][];
        for (int i = 0; i < mine.size(); i++) {
            Enrollment e = mine.get(i);
            rows[i] = new String[] {String.valueOf(e.getId()), courseService.getCourse(e.getCourseId()).getTitle(),
                                    e.getStatus().name(), enrollmentService.progress(e.getId()).toString()};
        }
        ConsoleIO.printTable(new String[] {"#", "Course", "Status", "Progress"}, rows);
        if (mine.isEmpty()) {
            return;
        }
        long id = ConsoleIO.readId("Enrollment # to continue (0 = back)");
        if (id == 0) {
            return;
        }
        Enrollment enrollment = enrollmentService.getEnrollment(id);
        if (enrollment.getStudentId() != currentUser.getId()) {
            throw new NotFoundException("Enrollment", id);
        }
        Course course = courseService.getCourse(enrollment.getCourseId());
        for (Lesson lesson : course.getLessons()) {
            String mark = enrollment.hasCompleted(lesson.getId()) ? "[x]" : "[ ]";
            System.out.println("  " + mark + " #" + lesson.getId() + " " + lesson.getTitle());
        }
        long lessonId = ConsoleIO.readId("Lesson # you finished (0 = back)");
        if (lessonId != 0) {
            enrollmentService.completeLesson(id, lessonId);
            System.out.println("Well done! Progress: " + enrollmentService.progress(id));
        }
    }

    static void teach() {
        ConsoleIO.printTitle("Teach");
        if (!currentUser.getRole().canTeach()) {
            System.out.println("Only instructors can teach. Use 'Switch user' to try it.");
            return;
        }
        System.out.println("1. My courses   2. New course   3. Add a lesson   4. Publish   0. Back");
        int choice = ConsoleIO.readInt("Choose", 0, 4);
        switch (choice) {
            case 1 -> printMyCourses();
            case 2 -> createCourse();
            case 3 -> addLesson();
            case 4 -> {
                Course course = courseService.publish(currentUser.getId(), ConsoleIO.readId("Course #"));
                System.out.println("'" + course.getTitle() + "' is now in the catalog.");
            }
            default -> { }
        }
    }

    static void printMyCourses() {
        List<Course> courses = courseService.coursesOf(currentUser.getId());
        String[][] rows = new String[courses.size()][];
        for (int i = 0; i < courses.size(); i++) {
            Course c = courses.get(i);
            rows[i] = new String[] {String.valueOf(c.getId()), c.getTitle(), c.getStatus().name(),
                                    String.valueOf(c.getLessons().size())};
        }
        ConsoleIO.printTable(new String[] {"#", "Title", "Status", "Lessons"}, rows);
    }

    static void createCourse() {
        String title = ConsoleIO.readNonBlank("Title");
        String summary = ConsoleIO.readLine("Summary");
        Level[] levels = Level.values();
        for (int i = 0; i < levels.length; i++) {
            System.out.println((i + 1) + ". " + levels[i].label());
        }
        Level level = levels[ConsoleIO.readInt("Level", 1, levels.length) - 1];
        BigDecimal price = new BigDecimal(ConsoleIO.readInt("Price in whole dollars (0 = free)", 0, 999));
        Course course = courseService.createCourse(currentUser.getId(), title, summary, level, price);
        System.out.println("Draft created: #" + course.getId() + " at /courses/" + course.getSlug());
    }

    static void addLesson() {
        long courseId = ConsoleIO.readId("Course #");
        String title = ConsoleIO.readNonBlank("Lesson title");
        int minutes = ConsoleIO.readInt("Minutes", 1, 600);
        Lesson lesson = courseService.addLesson(currentUser.getId(), courseId, title, minutes);
        System.out.println("Added: " + lesson);
    }

    static void switchUser() {
        ConsoleIO.printTitle("Switch user");
        List<User> users = userService.allUsers();
        String[][] rows = new String[users.size()][];
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            rows[i] = new String[] {String.valueOf(u.getId()), u.getFullName(), u.getEmail().value(), u.getRole().label()};
        }
        ConsoleIO.printTable(new String[] {"#", "Name", "Email", "Role"}, rows);
        currentUser = userService.getUser(ConsoleIO.readId("User #"));
        System.out.println("You are now " + currentUser);
    }

    static void about() {
        ConsoleIO.printTitle("About CourseOrchard");
        System.out.println("CourseOrchard is an online learning platform.");
        System.out.println("Students learn, instructors teach, admins keep it running.");
        System.out.println("Version " + VERSION);
    }

    static String price(Course course) {
        return course.isFree() ? "Free" : "$" + course.getPrice();
    }
}
