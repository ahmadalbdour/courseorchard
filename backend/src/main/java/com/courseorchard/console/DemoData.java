package com.courseorchard.console;

import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.enrollment.service.EnrollmentService;
import com.courseorchard.practice.service.PracticeService;
import com.courseorchard.rating.service.RatingService;
import com.courseorchard.quiz.model.Question;
import com.courseorchard.quiz.model.Quiz;
import com.courseorchard.quiz.service.QuizService;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.service.UserService;
import java.math.BigDecimal;
import java.util.List;

/** Sample users, courses and enrollments, so the console has something to show from the first run. */
public final class DemoData {

    private DemoData() {
    }

    /** Uses the services, so the demo data follows exactly the same rules as real data. */
    public static void seed(UserService users, CourseService courses, EnrollmentService enrollments,
                            QuizService quizzes) {
        users.register("Leah Harper", "leah@example.com", Role.ADMIN);
        User oliver = users.register("Oliver King", "oliver@example.com", Role.INSTRUCTOR);
        User rose = users.register("Rose Scott", "rose@example.com", Role.INSTRUCTOR);
        User sara = users.register("Sara Fox", "sara@example.com", Role.STUDENT);
        users.register("Walter Nelson", "walter@example.com", Role.STUDENT);

        Course java = courses.createCourse(oliver.getId(), "Java from Zero",
                "Your first steps in programming with Java.", Level.BEGINNER, BigDecimal.ZERO);
        courses.addLesson(oliver.getId(), java.getId(), "Welcome to Java", 12);
        courses.addLesson(oliver.getId(), java.getId(), "Your first program", 20);
        courses.addLesson(oliver.getId(), java.getId(), "Variables and types", 25);
        courses.addLesson(oliver.getId(), java.getId(), "Decisions and loops", 30);
        courses.addLesson(oliver.getId(), java.getId(), "Methods", 28);
        courses.publish(oliver.getId(), java.getId());

        Course sql = courses.createCourse(rose.getId(), "SQL & Databases",
                "Store and query data like a professional.", Level.BEGINNER, BigDecimal.ZERO);
        courses.addLesson(rose.getId(), sql.getId(), "Tables, rows and columns", 18);
        courses.addLesson(rose.getId(), sql.getId(), "SELECT and WHERE", 26);
        courses.addLesson(rose.getId(), sql.getId(), "JOIN", 32);
        courses.addLesson(rose.getId(), sql.getId(), "GROUP BY", 22);
        courses.publish(rose.getId(), sql.getId());

        Course spring = courses.createCourse(oliver.getId(), "Spring Boot: REST APIs",
                "Build the backend of a real website.", Level.INTERMEDIATE, new BigDecimal("29.99"));
        courses.addLesson(oliver.getId(), spring.getId(), "What Spring Boot does for you", 15);
        courses.addLesson(oliver.getId(), spring.getId(), "Your first endpoint", 25);
        courses.addLesson(oliver.getId(), spring.getId(), "Saving data with JPA", 35);
        courses.addPrerequisite(oliver.getId(), spring.getId(), java.getId());
        courses.addPrerequisite(oliver.getId(), spring.getId(), sql.getId());
        courses.publish(oliver.getId(), spring.getId());

        Course react = courses.createCourse(rose.getId(), "React for Java Developers",
                "Build the face of your website.", Level.INTERMEDIATE, new BigDecimal("24.99"));
        courses.addLesson(rose.getId(), react.getId(), "Components", 20);          // still a draft

        long saraJava = enrollments.enroll(sara.getId(), java.getId()).getId();
        Course javaCourse = courses.getCourse(java.getId());
        enrollments.completeLesson(saraJava, javaCourse.getLessons().get(0).getId());
        enrollments.completeLesson(saraJava, javaCourse.getLessons().get(1).getId());

        Quiz javaQuiz = quizzes.createQuiz(oliver.getId(), java.getId(), "Java basics check", 60);
        quizzes.addQuestion(oliver.getId(), javaQuiz.getId(), new Question(
                "Which command compiles Hello.java?", List.of("java Hello.java", "javac Hello.java", "run Hello"), 1, 1));
        quizzes.addQuestion(oliver.getId(), javaQuiz.getId(), new Question(
                "Which type holds a whole number?", List.of("int", "String", "boolean"), 0, 1));
        quizzes.addQuestion(oliver.getId(), javaQuiz.getId(), new Question(
                "What does a method's return type void mean?",
                List.of("It returns zero", "It returns nothing", "It returns null"), 1, 2));
        quizzes.submit(sara.getId(), javaQuiz.getId(), List.of(1, 0, 0));
    }

    /** v0.7: flashcards and ratings. Runs once, also on data saved by older versions. */
    public static void seedSmartFeatures(UserService users, CourseService courses, EnrollmentService enrollments,
                                         PracticeService practice, RatingService ratings) {
        Course java = courses.getBySlug("java-from-zero");
        Course sql = courses.getBySlug("sql-databases");
        long oliver = java.getInstructorId();
        practice.addFlashcard(oliver, java.getId(), "Which command compiles Hello.java?", "javac Hello.java");
        practice.addFlashcard(oliver, java.getId(), "What does `final` mean for a variable?", "It can be assigned only once");
        practice.addFlashcard(oliver, java.getId(), "What is the last index of an array of length n?", "n - 1");
        User sara = users.allUsers().stream().filter(u -> u.getFullName().equals("Sara Fox")).findFirst().orElseThrow();
        User walter = users.allUsers().stream().filter(u -> u.getFullName().equals("Walter Nelson")).findFirst()
                .orElseThrow();
        ratings.rate(sara.getId(), java.getId(), 5, "Clear and practical");
        enrollments.enroll(walter.getId(), sql.getId());
        enrollments.enroll(walter.getId(), java.getId());
        ratings.rate(walter.getId(), sql.getId(), 4, "Good examples");
        ratings.rate(walter.getId(), java.getId(), 4, "");
    }
}
