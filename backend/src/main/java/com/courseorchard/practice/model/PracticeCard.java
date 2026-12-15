package com.courseorchard.practice.model;

import com.courseorchard.common.BaseEntity;
import com.courseorchard.common.BusinessRuleException;
import java.time.LocalDate;

/**
 * One student's progress on one flashcard, with the Leitner box system:
 * box 1 is reviewed every day, box 5 every 16 days. A right answer moves the card up one box,
 * a wrong answer sends it back to box 1.
 */
public final class PracticeCard extends BaseEntity {

    /** Days until the next review, for boxes 1..5. */
    public static final int[] INTERVALS = {1, 2, 4, 8, 16};

    private final long studentId;
    private final long flashcardId;
    private int box = 1;
    private LocalDate dueDate;

    public PracticeCard(long studentId, long flashcardId, LocalDate firstDue) {
        if (firstDue == null) {
            throw new BusinessRuleException("due date is required");
        }
        this.studentId = studentId;
        this.flashcardId = flashcardId;
        this.dueDate = firstDue;
    }

    public void answer(boolean correct, LocalDate today) {
        box = correct ? Math.min(5, box + 1) : 1;
        dueDate = today.plusDays(INTERVALS[box - 1]);
    }

    public boolean isDue(LocalDate today) {
        return !dueDate.isAfter(today);
    }

    /** Used when loading from a file: puts the card back in the box it was in. */
    public void restoreState(int savedBox, LocalDate savedDue) {
        if (savedBox < 1 || savedBox > 5) {
            throw new BusinessRuleException("box must be 1 to 5");
        }
        this.box = savedBox;
        this.dueDate = savedDue;
    }

    public long getStudentId() {
        return studentId;
    }

    public long getFlashcardId() {
        return flashcardId;
    }

    public int getBox() {
        return box;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }
}
