-- CourseOrchard schema, part 4: course ratings and notifications.

CREATE TABLE course_ratings (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    course_id   BIGINT       NOT NULL,
    student_id  BIGINT       NOT NULL,
    stars       INT          NOT NULL,
    comment     VARCHAR(500) NOT NULL DEFAULT '',
    created_at  TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_ratings_student_course UNIQUE (student_id, course_id),
    CONSTRAINT fk_ratings_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT fk_ratings_student FOREIGN KEY (student_id) REFERENCES users (id),
    CONSTRAINT ck_ratings_stars CHECK (stars BETWEEN 1 AND 5)
);

CREATE TABLE notifications (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL,
    message     VARCHAR(500) NOT NULL,
    is_read     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX ix_notifications_user ON notifications (user_id);
