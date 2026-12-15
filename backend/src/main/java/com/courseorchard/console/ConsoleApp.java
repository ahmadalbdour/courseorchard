package com.courseorchard.console;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.common.TransactionRunner;
import com.courseorchard.common.jdbc.Database;
import com.courseorchard.common.jdbc.Migrations;
import com.courseorchard.console.command.Command;
import com.courseorchard.console.command.FinishLessonCommand;
import com.courseorchard.console.command.RateCourseCommand;
import com.courseorchard.console.menu.Menu;
import com.courseorchard.console.menu.MenuItem;
import com.courseorchard.common.NotFoundException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Lesson;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.enrollment.service.EnrollmentService;
import com.courseorchard.enrollment.service.ReportService;
import com.courseorchard.learningpath.model.LearningPath;
import com.courseorchard.learningpath.service.LearningPathService;
import com.courseorchard.notification.delivery.ConsoleEmailSender;
import com.courseorchard.notification.delivery.RetryingEmailSender;
import com.courseorchard.notification.service.EmailSender;
import com.courseorchard.notification.service.NotificationListener;
import com.courseorchard.notification.model.Notification;
import com.courseorchard.notification.service.NotificationService;
import com.courseorchard.practice.model.Flashcard;
import com.courseorchard.practice.model.PracticeCard;
import com.courseorchard.practice.repository.FlashcardRepository;
import com.courseorchard.practice.service.PracticeService;
import com.courseorchard.quiz.model.GradingMode;
import com.courseorchard.quiz.model.Question;
import com.courseorchard.quiz.model.Quiz;
import com.courseorchard.quiz.model.QuizAttempt;
import com.courseorchard.quiz.repository.QuizAttemptRepository;
import com.courseorchard.quiz.repository.QuizRepository;
import com.courseorchard.quiz.service.QuizService;
import com.courseorchard.rating.service.RatingService;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import com.courseorchard.user.service.UserService;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * CourseOrchard in the console: the first face of our learning platform.
 * The website comes later (Chapters 7-9); the menus here stay as a second way to use it.
 *
 * main() is also the "composition root": the one place where the objects are created
 * and connected to each other.
 */
public class ConsoleApp {

    static final String VERSION = "0.10";

    private static UserService userService;
    private static CourseService courseService;
    private static EnrollmentService enrollmentService;
    private static QuizService quizService;
    private static ReportService reportService;
    private static NotificationService notificationService;
    private static PracticeService practiceService;
    private static RatingService ratingService;
    private static LearningPathService learningPathService;
    private static final Deque<Command> history = new ArrayDeque<>();        // undo stack of commands
    private static User currentUser;

    /** Run with --memory to keep everything in memory; by default data is saved in the data/ folder. */
    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();
        Storage storage = chooseStorage(List.of(args));                // Abstract Factory: one choice, one place
        UserRepository userRepository = storage.users();
        CourseRepository courseRepository = storage.courses();
        EnrollmentRepository enrollmentRepository = storage.enrollments();
        QuizRepository quizRepository = storage.quizzes();
        QuizAttemptRepository attemptRepository = storage.quizAttempts();
        FlashcardRepository flashcardRepository = storage.flashcards();

        userService = new UserService(userRepository, clock);
        courseService = new CourseService(courseRepository, userRepository, clock);
        TransactionRunner transactions = storage.transactions();
        enrollmentService = new EnrollmentService(enrollmentRepository, courseRepository, userRepository, clock,
                transactions);
        quizService = new QuizService(quizRepository, attemptRepository, courseRepository,
                enrollmentRepository, userRepository, clock, transactions);
        reportService = new ReportService(courseRepository, enrollmentRepository, quizRepository, attemptRepository);
        EmailSender email = new RetryingEmailSender(new ConsoleEmailSender(800), 3);          // Decorator
        notificationService = new NotificationService(storage.notifications(), userRepository, email,
                Executors.newVirtualThreadPerTaskExecutor(), clock);
        practiceService = new PracticeService(flashcardRepository, storage.practiceCards(), courseRepository,
                enrollmentRepository, userRepository, clock);
        ratingService = new RatingService(storage.ratings(), enrollmentRepository, courseRepository, clock);
        learningPathService = new LearningPathService(courseRepository, enrollmentRepository);

        if (userService.allUsers().isEmpty()) {           // first run: fill with sample data
            DemoData.seed(userService, courseService, enrollmentService, quizService);
        }
        if (flashcardRepository.findAll().isEmpty()) {    // v0.7 features, also for data saved by v0.6
            DemoData.seedSmartFeatures(userService, courseService, enrollmentService, practiceService, ratingService);
        }
        NotificationListener notifier = new NotificationListener(notificationService, userRepository);   // Observer
        enrollmentService.addListener(notifier);
        quizService.addListener(notifier);
        currentUser = userService.allUsers().stream()
                .filter(u -> u.getRole() == Role.STUDENT).findFirst().orElseThrow();

        Menu mainMenu = new Menu(
                () -> "Main menu - " + currentUser.getFullName() + " (" + currentUser.getRole().label() + ")",
                List.of(MenuItem.of("Browse courses", ConsoleApp::browseCourses),
                        MenuItem.of("My learning", ConsoleApp::myLearning),
                        new MenuItem(() -> "Notifications (" + notificationService.unreadCount(currentUser.getId())
                                + " new)", ConsoleApp::notifications),
                        MenuItem.of("Teach", ConsoleApp::teach),
                        MenuItem.of("Reports", ConsoleApp::reports),
                        MenuItem.of("Switch user", ConsoleApp::switchUser),
                        MenuItem.of("About CourseOrchard", ConsoleApp::about),
                        new MenuItem(ConsoleApp::undoLabel, ConsoleApp::undoLast)));

        printWelcome();
        boolean running = true;
        while (running) {
            try {
                running = mainMenu.showOnce();
            } catch (BusinessRuleException | NotFoundException e) {
                System.out.println("Sorry: " + e.getMessage());
            }
        }
        notificationService.close();                      // let the last emails finish
        System.out.println("Goodbye. Keep learning!");
    }

    /** --memory: nothing saved · --db: MySQL (v0.10) · default: CSV files in data/. */
    static Storage chooseStorage(List<String> args) {
        if (args.contains("--memory")) {
            return new MemoryStorage();
        }
        if (args.contains("--db")) {
            Database database = Database.fromEnvironment();
            List<String> ran = Migrations.migrate(database);
            System.out.println("Database " + database.url() + (ran.isEmpty() ? " is up to date" : " migrated: " + ran));
            return new JdbcStorage(database);
        }
        return new FileStorage(Path.of("data"));
    }

    /** Runs a command and remembers it so it can be undone (Command pattern). */
    static void run(Command command) {
        command.execute();
        history.push(command);
    }

    static void printWelcome() {
        System.out.println("**********************************");
        System.out.println("*  CourseOrchard                     *");
        System.out.println("*  Learn anything, step by step  *");
        System.out.println("**********************************");
    }

    static void browseCourses() {
        ConsoleIO.printTitle("Courses");
        String text = ConsoleIO.readLine("Search (Enter = all)");
        List<Course> courses = text.isEmpty() ? courseService.catalog() : courseService.search(text);
        if (!text.isEmpty()) {
            List<String> titles = courseService.suggest(text, 5).stream().map(Course::getTitle).toList();
            System.out.println("Words starting with '" + text + "': " + (titles.isEmpty() ? "none" : titles));
            if (courses.isEmpty()) {
                courses = courseService.suggest(text, 10);
            }
        }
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
            LearningPath path = learningPathService.remainingFor(currentUser.getId(), course.getId());
            System.out.println("Learning path: " + path + "  (" + path.totalMinutes() + " min)");
            System.out.print("Take first:");
            for (long requiredId : course.getPrerequisiteIds()) {
                System.out.print(" [" + courseService.getCourse(requiredId).getTitle() + "]");
            }
            System.out.println();
        }
        ratingService.averageStars(course.getId()).ifPresent(avg -> System.out.println(
                "Rating: " + String.format("%.1f", avg) + " / 5 (" + ratingService.count(course.getId()) + " ratings)"));
        for (Lesson lesson : course.getLessons()) {
            System.out.println("  " + lesson);
        }
        if (currentUser.getRole() == Role.STUDENT && ConsoleIO.confirm("Enroll in this course?")) {
            enrollmentService.enroll(currentUser.getId(), course.getId());    // listeners send the notifications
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
        List<Quiz> quizzes = quizService.quizzesOf(course.getId());
        for (Quiz quiz : quizzes) {
            System.out.println("  Quiz #" + quiz.getId() + ": " + quiz.getTitle());
        }
        System.out.println("1. Mark a lesson as finished   2. Take a quiz   3. Practice cards   4. Rate   0. Back");
        int choice = ConsoleIO.readInt("Choose", 0, 4);
        if (choice == 3) {
            practice(course);
        } else if (choice == 4) {
            int stars = ConsoleIO.readInt("Stars", 1, 5);
            run(new RateCourseCommand(ratingService, currentUser.getId(), course.getId(), stars,
                    ConsoleIO.readLine("Comment")));
            System.out.println("Thank you! Average now " + String.format("%.1f",
                    ratingService.averageStars(course.getId()).orElse(0)));
        } else if (choice == 1) {
            long lessonId = ConsoleIO.readId("Lesson #");
            run(new FinishLessonCommand(enrollmentService, id, lessonId));
            System.out.println("Well done! Progress: " + enrollmentService.progress(id));
        } else if (choice == 2) {
            takeQuiz(quizService.getQuiz(ConsoleIO.readId("Quiz #")));
        }
    }

    static void takeQuiz(Quiz quiz) {
        ConsoleIO.printTitle(quiz.getTitle() + " (pass mark " + quiz.getPassMark() + "%)");
        List<Integer> answers = new ArrayList<>();
        List<Question> questions = quiz.getQuestions();
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            System.out.println((i + 1) + ") " + q.text() + "  [" + q.points() + " pt]");
            for (int o = 0; o < q.options().size(); o++) {
                System.out.println("   " + (o + 1) + ". " + q.options().get(o));
            }
            answers.add(ConsoleIO.readInt("Your answer (0 = skip)", 0, q.options().size()) - 1);
        }
        QuizAttempt attempt = quizService.submit(currentUser.getId(), quiz.getId(), answers);
        System.out.println("Result: " + attempt.getResult());
    }

    static void practice(Course course) {
        int added = practiceService.startPractice(currentUser.getId(), course.getId());
        if (added > 0) {
            System.out.println(added + " new cards added to your practice box.");
        }
        List<PracticeCard> due = practiceService.dueToday(currentUser.getId());
        System.out.println(due.size() + " card(s) due today, earliest first.");
        for (PracticeCard card : due) {
            Flashcard f = practiceService.getFlashcard(card.getFlashcardId());
            System.out.println("\n[box " + card.getBox() + "] " + f.getFront());
            ConsoleIO.readLine("Press Enter to see the answer");
            System.out.println("Answer: " + f.getBack());
            PracticeCard updated = practiceService.answer(currentUser.getId(), card.getId(),
                    ConsoleIO.confirm("Did you know it?"));
            System.out.println("Next review: " + updated.getDueDate() + " (box " + updated.getBox() + ")");
        }
    }

    static String undoLabel() {
        return history.isEmpty() ? "Undo (nothing yet)" : "Undo: " + history.peek().description();
    }

    static void undoLast() {
        ConsoleIO.printTitle("Undo");
        if (history.isEmpty()) {
            System.out.println("Nothing to undo.");
            return;
        }
        Command last = history.pop();                         // LIFO: the most recent action first
        last.undo();
        System.out.println("Undone: " + last.description());
    }

    static void notifications() {
        ConsoleIO.printTitle("Notifications");
        List<Notification> inbox = notificationService.inbox(currentUser.getId());
        if (inbox.isEmpty()) {
            System.out.println("Nothing yet.");
            return;
        }
        for (Notification n : inbox) {
            System.out.println((n.isRead() ? "   " : " * ") + n.getMessage());
        }
        notificationService.markAllRead(currentUser.getId());
    }

    static void teach() {
        ConsoleIO.printTitle("Teach");
        if (!currentUser.getRole().canTeach()) {
            System.out.println("Only instructors can teach. Use 'Switch user' to try it.");
            return;
        }
        System.out.println("1. My courses   2. New course   3. Add a lesson   4. Publish");
        System.out.println("5. New quiz     6. Add a question   7. Add a flashcard   8. Grading mode   0. Back");
        int choice = ConsoleIO.readInt("Choose", 0, 8);
        switch (choice) {
            case 1 -> printMyCourses();
            case 2 -> createCourse();
            case 3 -> addLesson();
            case 4 -> {
                Course course = courseService.publish(currentUser.getId(), ConsoleIO.readId("Course #"));
                System.out.println("'" + course.getTitle() + "' is now in the catalog.");
            }
            case 5 -> {
                Quiz quiz = quizService.createQuiz(currentUser.getId(), ConsoleIO.readId("Course #"),
                        ConsoleIO.readNonBlank("Quiz title"), ConsoleIO.readInt("Pass mark %", 1, 100));
                System.out.println("Quiz #" + quiz.getId() + " created. Add questions with option 6.");
            }
            case 6 -> addQuestion();
            case 7 -> {
                practiceService.addFlashcard(currentUser.getId(), ConsoleIO.readId("Course #"),
                        ConsoleIO.readNonBlank("Front (question)"), ConsoleIO.readNonBlank("Back (answer)"));
                System.out.println("Flashcard added.");
            }
            case 8 -> {
                long quizId = ConsoleIO.readId("Quiz #");
                GradingMode[] modes = GradingMode.values();
                for (int i = 0; i < modes.length; i++) {
                    System.out.println((i + 1) + ". " + modes[i]);
                }
                Quiz quiz = quizService.changeGradingMode(currentUser.getId(), quizId,
                        modes[ConsoleIO.readInt("Mode", 1, modes.length) - 1]);
                System.out.println("'" + quiz.getTitle() + "' now uses " + quiz.getGradingMode());
            }
            default -> { }
        }
    }

    static void addQuestion() {
        long quizId = ConsoleIO.readId("Quiz #");
        String text = ConsoleIO.readNonBlank("Question");
        int count = ConsoleIO.readInt("How many options", 2, 6);
        List<String> options = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            options.add(ConsoleIO.readNonBlank("Option " + i));
        }
        int correct = ConsoleIO.readInt("Correct option", 1, count) - 1;
        int points = ConsoleIO.readInt("Points", 1, 10);
        quizService.addQuestion(currentUser.getId(), quizId, new Question(text, options, correct, points));
        System.out.println("Question added.");
    }

    static void reports() {
        ConsoleIO.printTitle("Reports");
        if (currentUser.getRole() == Role.STUDENT) {
            System.out.println("Reports are for instructors and admins.");
            return;
        }
        List<ReportService.CourseStats> stats = reportService.courseStats();
        String[][] rows = new String[stats.size()][];
        for (int i = 0; i < stats.size(); i++) {
            ReportService.CourseStats s = stats.get(i);
            String quiz = s.averageQuizPercent().isPresent()
                    ? Math.round(s.averageQuizPercent().getAsDouble()) + "%" : "-";
            rows[i] = new String[] {s.title(), String.valueOf(s.enrolled()), String.valueOf(s.completed()),
                                    s.completionPercent() + "%", quiz};
        }
        ConsoleIO.printTable(new String[] {"Course", "Enrolled", "Completed", "Completion", "Avg quiz"}, rows);
        System.out.println("Enrollments by status: " + reportService.enrollmentsByStatus());
        System.out.println("Top rated: " + ratingService.topRated(3));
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
