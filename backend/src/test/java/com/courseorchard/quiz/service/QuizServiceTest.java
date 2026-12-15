package com.courseorchard.quiz.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.persistence.InMemoryCourseRepository;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.persistence.InMemoryEnrollmentRepository;
import com.courseorchard.quiz.model.Question;
import com.courseorchard.quiz.model.Quiz;
import com.courseorchard.quiz.persistence.InMemoryQuizAttemptRepository;
import com.courseorchard.quiz.persistence.InMemoryQuizRepository;
import com.courseorchard.user.persistence.InMemoryUserRepository;
import java.time.Clock;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class QuizServiceTest {

    private QuizService service;
    private Quiz quiz;

    @BeforeEach
    void setUp() {
        InMemoryCourseRepository courses = new InMemoryCourseRepository();
        InMemoryEnrollmentRepository enrollments = new InMemoryEnrollmentRepository();
        InMemoryQuizRepository quizzes = new InMemoryQuizRepository();
        service = new QuizService(quizzes, new InMemoryQuizAttemptRepository(), courses, enrollments,
                new InMemoryUserRepository(), Clock.systemUTC());
        Course course = courses.save(new Course("Java from Zero", "Start here", Level.BEGINNER, 7));
        enrollments.save(new Enrollment(5, course.getId()));
        quiz = new Quiz(course.getId(), "Java basics check", 60);
        quiz.addQuestion(new Question("Which type holds a whole number?", List.of("int", "String"), 0, 1));
        quizzes.save(quiz);
    }

    @Test
    void aStudentHasThreeAttemptsPerQuiz() {
        for (int i = 0; i < 3; i++) {
            service.submit(5, quiz.getId(), List.of(1));          // three wrong attempts are allowed
        }

        BusinessRuleException e = assertThrows(BusinessRuleException.class,
                () -> service.submit(5, quiz.getId(), List.of(0)));

        assertEquals("no attempts left for 'Java basics check' (maximum 3)", e.getMessage());
    }
}
