package com.courseorchard.practice.service;

import com.courseorchard.common.BusinessRuleException;
import com.courseorchard.common.NotFoundException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.practice.model.Flashcard;
import com.courseorchard.practice.model.PracticeCard;
import com.courseorchard.practice.repository.FlashcardRepository;
import com.courseorchard.practice.repository.PracticeCardRepository;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/** Revision cards: instructors write them, students practice the ones that are due, earliest first. */
public class PracticeService {

    private final FlashcardRepository flashcards;
    private final PracticeCardRepository cards;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final UserRepository users;
    private final Clock clock;

    public PracticeService(FlashcardRepository flashcards, PracticeCardRepository cards, CourseRepository courses,
                           EnrollmentRepository enrollments, UserRepository users, Clock clock) {
        this.flashcards = flashcards;
        this.cards = cards;
        this.courses = courses;
        this.enrollments = enrollments;
        this.users = users;
        this.clock = clock;
    }

    public Flashcard addFlashcard(long actorId, long courseId, String front, String back) {
        Course course = courses.findById(courseId).orElseThrow(() -> new NotFoundException("Course", courseId));
        User actor = users.findById(actorId).orElseThrow(() -> new NotFoundException("User", actorId));
        if (course.getInstructorId() != actorId && actor.getRole() != Role.ADMIN) {
            throw new BusinessRuleException("only the instructor of '" + course.getTitle() + "' can add flashcards");
        }
        Flashcard card = new Flashcard(courseId, front, back);
        card.markCreated(clock.instant());
        return flashcards.save(card);
    }

    /** Gives the student a practice card for every flashcard of the course they do not have yet. */
    public int startPractice(long studentId, long courseId) {
        boolean enrolled = enrollments.findByStudentAndCourse(studentId, courseId)
                .filter(e -> e.getStatus() != EnrollmentStatus.CANCELLED)
                .isPresent();
        if (!enrolled) {
            throw new BusinessRuleException("enroll in the course before practicing");
        }
        int added = 0;
        for (Flashcard f : flashcards.findByCourse(courseId)) {
            if (cards.findByStudentAndFlashcard(studentId, f.getId()).isEmpty()) {
                PracticeCard card = new PracticeCard(studentId, f.getId(), today());
                card.markCreated(clock.instant());
                cards.save(card);
                added++;
            }
        }
        return added;
    }

    /**
     * The cards due today, the most overdue first. A priority queue (a heap) always gives the card with the
     * earliest due date next, in O(log n), without sorting everything.
     */
    public List<PracticeCard> dueToday(long studentId) {
        PriorityQueue<PracticeCard> queue = new PriorityQueue<>(
                Comparator.comparing(PracticeCard::getDueDate).thenComparingInt(PracticeCard::getBox));
        LocalDate today = today();
        for (PracticeCard c : cards.findByStudent(studentId)) {
            if (c.isDue(today)) {
                queue.add(c);
            }
        }
        List<PracticeCard> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            result.add(queue.poll());
        }
        return result;
    }

    public PracticeCard answer(long studentId, long cardId, boolean correct) {
        PracticeCard card = cards.findById(cardId).orElseThrow(() -> new NotFoundException("Practice card", cardId));
        if (card.getStudentId() != studentId) {
            throw new NotFoundException("Practice card", cardId);
        }
        card.answer(correct, today());
        return cards.save(card);
    }

    public Flashcard getFlashcard(long id) {
        return flashcards.findById(id).orElseThrow(() -> new NotFoundException("Flashcard", id));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
