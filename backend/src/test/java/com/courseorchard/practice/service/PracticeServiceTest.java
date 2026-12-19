package com.courseorchard.practice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.common.NotFoundException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.persistence.InMemoryCourseRepository;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.persistence.InMemoryEnrollmentRepository;
import com.courseorchard.practice.model.PracticeCard;
import com.courseorchard.practice.persistence.InMemoryFlashcardRepository;
import com.courseorchard.practice.persistence.InMemoryPracticeCardRepository;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.persistence.InMemoryUserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** In-memory repositories as fakes and a fixed clock (AGENTS.md). Today is 2026-12-16. */
class PracticeServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 16);

    private final InMemoryUserRepository users = new InMemoryUserRepository();
    private final InMemoryCourseRepository courses = new InMemoryCourseRepository();
    private final InMemoryEnrollmentRepository enrollments = new InMemoryEnrollmentRepository();
    private final InMemoryPracticeCardRepository cards = new InMemoryPracticeCardRepository();
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-16T09:00:00Z"), ZoneOffset.UTC);
    private PracticeService service;
    private User oliver;
    private User sara;
    private Course java;

    @BeforeEach
    void setUp() {
        service = new PracticeService(new InMemoryFlashcardRepository(), cards, courses, enrollments, users, clock);
        oliver = users.save(new User("Oliver King", new Email("oliver@example.com"), Role.INSTRUCTOR));
        sara = users.save(new User("Sara Fox", new Email("sara@example.com"), Role.STUDENT));
        java = courses.save(new Course("Java from Zero", "Start here", Level.BEGINNER, oliver.getId()));
    }

    private void enrollSara() {
        enrollments.save(new Enrollment(sara.getId(), java.getId()));
    }

    @Test
    void theInstructorAddsAFlashcard() {
        var card = service.addFlashcard(oliver.getId(), java.getId(), "What is a JVM?", "It runs bytecode");
        assertEquals("What is a JVM?", service.getFlashcard(card.getId()).getFront());
    }

    @Test
    void anotherUserCannotAddAFlashcard() {
        assertThrows(BusinessRuleException.class,
                () -> service.addFlashcard(sara.getId(), java.getId(), "Q", "A"));
    }

    @Test
    void practiceNeedsAnEnrollment() {
        assertThrows(BusinessRuleException.class, () -> service.startPractice(sara.getId(), java.getId()));
    }

    @Test
    void startPracticeGivesOneCardPerFlashcardOnlyOnce() {
        service.addFlashcard(oliver.getId(), java.getId(), "Q1", "A1");
        service.addFlashcard(oliver.getId(), java.getId(), "Q2", "A2");
        enrollSara();
        assertEquals(2, service.startPractice(sara.getId(), java.getId()));
        assertEquals(0, service.startPractice(sara.getId(), java.getId()));
        assertEquals(2, service.dueToday(sara.getId()).size());
    }

    @Test
    void dueTodayGivesTheMostOverdueCardFirst() {
        service.addFlashcard(oliver.getId(), java.getId(), "Q1", "A1");
        service.addFlashcard(oliver.getId(), java.getId(), "Q2", "A2");
        service.addFlashcard(oliver.getId(), java.getId(), "Q3", "A3");
        enrollSara();
        service.startPractice(sara.getId(), java.getId());
        List<PracticeCard> mine = cards.findByStudent(sara.getId());
        mine.get(0).restoreState(2, TODAY.minusDays(1));
        mine.get(1).restoreState(1, TODAY.minusDays(5));
        mine.get(2).restoreState(3, TODAY.plusDays(3));          // not due yet
        List<PracticeCard> due = service.dueToday(sara.getId());
        assertEquals(2, due.size());
        assertEquals(TODAY.minusDays(5), due.get(0).getDueDate());
    }

    @Test
    void aRightAnswerMovesTheCardUpOneBox() {
        PracticeCard card = startOneCard();
        PracticeCard after = service.answer(sara.getId(), card.getId(), true);
        assertEquals(2, after.getBox());
        assertEquals(TODAY.plusDays(2), after.getDueDate());
    }

    @Test
    void aWrongAnswerSendsTheCardBackToBoxOne() {
        PracticeCard card = startOneCard();
        card.restoreState(4, TODAY);
        PracticeCard after = service.answer(sara.getId(), card.getId(), false);
        assertEquals(1, after.getBox());
        assertEquals(TODAY.plusDays(1), after.getDueDate());
    }

    @Test
    void aStudentCannotAnswerSomeoneElsesCard() {
        PracticeCard card = startOneCard();
        assertThrows(NotFoundException.class, () -> service.answer(99, card.getId(), true));
    }

    @ParameterizedTest(name = "a right answer from box {0} -> box {1}, next review in {2} days")
    @CsvSource({"1, 2, 2", "2, 3, 4", "3, 4, 8", "4, 5, 16", "5, 5, 16"})
    void everyBoxHasItsInterval(int from, int to, int days) {
        PracticeCard card = startOneCard();
        card.restoreState(from, TODAY);
        PracticeCard after = service.answer(sara.getId(), card.getId(), true);
        assertEquals(to, after.getBox());
        assertEquals(TODAY.plusDays(days), after.getDueDate());
    }

    @Test
    void aCancelledEnrollmentCannotPractice() {
        Enrollment enrollment = enrollments.save(new Enrollment(sara.getId(), java.getId()));
        enrollment.cancel();
        assertThrows(BusinessRuleException.class, () -> service.startPractice(sara.getId(), java.getId()));
    }

    private PracticeCard startOneCard() {
        service.addFlashcard(oliver.getId(), java.getId(), "Q", "A");
        enrollSara();
        service.startPractice(sara.getId(), java.getId());
        return cards.findByStudent(sara.getId()).get(0);
    }
}
