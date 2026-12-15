-- CourseOrchard schema, part 2: quizzes, questions, options, attempts.

CREATE TABLE quizzes (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    course_id     BIGINT       NOT NULL,
    title         VARCHAR(120) NOT NULL,
    pass_mark     INT          NOT NULL,
    grading_mode  VARCHAR(30)  NOT NULL DEFAULT 'STANDARD',
    created_at    TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_quizzes_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT ck_quizzes_pass_mark CHECK (pass_mark BETWEEN 1 AND 100)
);

CREATE TABLE questions (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    quiz_id        BIGINT       NOT NULL,
    position       INT          NOT NULL,
    text           VARCHAR(500) NOT NULL,
    correct_index  INT          NOT NULL,
    points         INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_questions_position UNIQUE (quiz_id, position),
    CONSTRAINT fk_questions_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes (id) ON DELETE CASCADE
);

CREATE TABLE question_options (
    question_id  BIGINT       NOT NULL,
    position     INT          NOT NULL,
    text         VARCHAR(200) NOT NULL,
    PRIMARY KEY (question_id, position),
    CONSTRAINT fk_options_question FOREIGN KEY (question_id) REFERENCES questions (id) ON DELETE CASCADE
);

CREATE TABLE quiz_attempts (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    quiz_id     BIGINT       NOT NULL,
    student_id  BIGINT       NOT NULL,
    score       INT          NOT NULL,
    max_score   INT          NOT NULL,
    passed      BOOLEAN      NOT NULL,
    created_at  TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_attempts_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes (id) ON DELETE CASCADE,
    CONSTRAINT fk_attempts_student FOREIGN KEY (student_id) REFERENCES users (id)
);

CREATE TABLE quiz_attempt_answers (
    attempt_id  BIGINT NOT NULL,
    position    INT    NOT NULL,
    answer      INT    NOT NULL,
    PRIMARY KEY (attempt_id, position),
    CONSTRAINT fk_answers_attempt FOREIGN KEY (attempt_id) REFERENCES quiz_attempts (id) ON DELETE CASCADE
);

CREATE INDEX ix_attempts_student_quiz ON quiz_attempts (student_id, quiz_id);
