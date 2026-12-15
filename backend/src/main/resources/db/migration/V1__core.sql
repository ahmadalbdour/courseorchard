-- CourseOrchard schema, part 1: users, courses, lessons, prerequisites, enrollments.
-- Migration files are never edited after they run: later changes go in new files (V5, V6, ...).

CREATE TABLE users (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    full_name   VARCHAR(80)  NOT NULL,
    email       VARCHAR(120) NOT NULL,
    role        VARCHAR(20)  NOT NULL,
    created_at  TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('STUDENT', 'INSTRUCTOR', 'ADMIN'))
);

CREATE TABLE courses (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    title          VARCHAR(120)  NOT NULL,
    slug           VARCHAR(140)  NOT NULL,
    summary        VARCHAR(500)  NOT NULL,
    level          VARCHAR(20)   NOT NULL,
    instructor_id  BIGINT        NOT NULL,
    status         VARCHAR(20)   NOT NULL,
    price          DECIMAL(8, 2) NOT NULL DEFAULT 0,
    created_at     TIMESTAMP(6)  NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_courses_slug UNIQUE (slug),
    CONSTRAINT fk_courses_instructor FOREIGN KEY (instructor_id) REFERENCES users (id),
    CONSTRAINT ck_courses_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    CONSTRAINT ck_courses_price CHECK (price >= 0)
);

CREATE TABLE lessons (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    course_id         BIGINT       NOT NULL,
    position          INT          NOT NULL,
    title             VARCHAR(120) NOT NULL,
    duration_minutes  INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_lessons_position UNIQUE (course_id, position),
    CONSTRAINT fk_lessons_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT ck_lessons_minutes CHECK (duration_minutes > 0)
);

CREATE TABLE course_prerequisites (
    course_id           BIGINT NOT NULL,
    required_course_id  BIGINT NOT NULL,
    PRIMARY KEY (course_id, required_course_id),
    CONSTRAINT fk_prereq_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE,
    CONSTRAINT fk_prereq_required FOREIGN KEY (required_course_id) REFERENCES courses (id)
);

CREATE TABLE enrollments (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    student_id    BIGINT       NOT NULL,
    course_id     BIGINT       NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP(6) NULL,
    completed_at  TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_enrollments_student_course UNIQUE (student_id, course_id),
    CONSTRAINT fk_enrollments_student FOREIGN KEY (student_id) REFERENCES users (id),
    CONSTRAINT fk_enrollments_course FOREIGN KEY (course_id) REFERENCES courses (id),
    CONSTRAINT ck_enrollments_status CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED'))
);

CREATE TABLE enrollment_completed_lessons (
    enrollment_id  BIGINT NOT NULL,
    lesson_id      BIGINT NOT NULL,
    seq            INT    NOT NULL,
    PRIMARY KEY (enrollment_id, lesson_id),
    CONSTRAINT fk_completed_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollments (id) ON DELETE CASCADE,
    CONSTRAINT fk_completed_lesson FOREIGN KEY (lesson_id) REFERENCES lessons (id)
);

CREATE INDEX ix_courses_instructor ON courses (instructor_id);
CREATE INDEX ix_enrollments_course ON enrollments (course_id);
