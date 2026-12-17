package com.courseorchard.course.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** One row of the table lessons. */
@Entity
@Table(name = "lessons")
public class LessonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id")                      // the foreign key column
    CourseEntity course;

    @Column(nullable = false)
    int position;

    @Column(nullable = false, length = 120)
    String title;

    @Column(name = "duration_minutes", nullable = false)
    int durationMinutes;

    protected LessonEntity() {
    }

    LessonEntity(CourseEntity course, int position, String title, int durationMinutes) {
        this.course = course;
        this.position = position;
        this.title = title;
        this.durationMinutes = durationMinutes;
    }
}
