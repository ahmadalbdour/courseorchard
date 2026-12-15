-- CourseOrchard schema, part 3: flashcards and each student's practice cards (Leitner boxes).

CREATE TABLE flashcards (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    course_id   BIGINT       NOT NULL,
    front       VARCHAR(300) NOT NULL,
    back        VARCHAR(300) NOT NULL,
    created_at  TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_flashcards_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE
);

CREATE TABLE practice_cards (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    student_id    BIGINT       NOT NULL,
    flashcard_id  BIGINT       NOT NULL,
    box           INT          NOT NULL,
    due_date      DATE         NOT NULL,
    created_at    TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_practice_student_card UNIQUE (student_id, flashcard_id),
    CONSTRAINT fk_practice_student FOREIGN KEY (student_id) REFERENCES users (id),
    CONSTRAINT fk_practice_flashcard FOREIGN KEY (flashcard_id) REFERENCES flashcards (id) ON DELETE CASCADE,
    CONSTRAINT ck_practice_box CHECK (box BETWEEN 1 AND 5)
);
