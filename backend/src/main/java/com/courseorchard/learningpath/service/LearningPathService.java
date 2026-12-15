package com.courseorchard.learningpath.service;

import com.courseorchard.common.NotFoundException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.PrerequisiteGraph;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.enrollment.model.EnrollmentStatus;
import com.courseorchard.enrollment.repository.EnrollmentRepository;
import com.courseorchard.learningpath.model.LearningPath;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** "What should I learn first?" answered with a topological sort of the prerequisite graph. */
public class LearningPathService {

    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;

    public LearningPathService(CourseRepository courses, EnrollmentRepository enrollments) {
        this.courses = courses;
        this.enrollments = enrollments;
    }

    public LearningPath pathTo(long goalCourseId) {
        List<Long> order = PrerequisiteGraph.of(courses.findAll()).learningOrder(goalCourseId);
        return new LearningPath(order.stream().map(this::course).toList());
    }

    /** The same path without the courses the student already completed. */
    public LearningPath remainingFor(long studentId, long goalCourseId) {
        Set<Long> completed = enrollments.findByStudent(studentId).stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.COMPLETED)
                .map(e -> e.getCourseId())
                .collect(Collectors.toSet());
        return new LearningPath(pathTo(goalCourseId).courses().stream()
                .filter(c -> !completed.contains(c.getId()))
                .toList());
    }

    private Course course(long id) {
        return courses.findById(id).orElseThrow(() -> new NotFoundException("Course", id));
    }
}
