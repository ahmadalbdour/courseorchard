package com.courseorchard.course.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A course row, its lessons (one-to-many) and its prerequisite ids (a collection table): three tables, one object. */
@Entity
@Table(name = "courses")
public class CourseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 120)
    String title;

    @Column(nullable = false, length = 140, unique = true)
    String slug;

    @Column(nullable = false, length = 500)
    String summary;

    @Column(nullable = false, length = 20)
    String level;

    @Column(name = "instructor_id", nullable = false)
    long instructorId;

    @Column(nullable = false, length = 20)
    String status;

    @Column(nullable = false, precision = 8, scale = 2)
    BigDecimal price;

    @Column(name = "created_at")
    Instant createdAt;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    List<LessonEntity> lessons = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "course_prerequisites", joinColumns = @JoinColumn(name = "course_id"))
    @Column(name = "required_course_id")
    Set<Long> prerequisiteIds = new HashSet<>();

    protected CourseEntity() {
    }
}
