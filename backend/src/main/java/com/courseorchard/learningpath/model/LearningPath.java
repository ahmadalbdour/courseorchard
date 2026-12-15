package com.courseorchard.learningpath.model;

import com.courseorchard.course.model.Course;
import java.util.List;

/** The courses to take, in order, to reach a goal course; the goal is the last one. */
public record LearningPath(List<Course> courses) {

    public LearningPath {
        courses = List.copyOf(courses);
    }

    public int totalMinutes() {
        return courses.stream().mapToInt(Course::totalMinutes).sum();
    }

    @Override
    public String toString() {
        return String.join(" -> ", courses.stream().map(Course::getTitle).toList());
    }
}
