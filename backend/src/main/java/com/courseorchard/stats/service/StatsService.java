package com.courseorchard.stats.service;

import com.courseorchard.course.model.Course;
import com.courseorchard.course.repository.CourseRepository;
import com.courseorchard.stats.model.PlatformStats;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.repository.UserRepository;
import java.util.List;

/** Counts for the home page: only published courses, only students. */
public class StatsService {

    private final CourseRepository courses;
    private final UserRepository users;

    public StatsService(CourseRepository courses, UserRepository users) {
        this.courses = courses;
        this.users = users;
    }

    public PlatformStats current() {
        List<Course> published = courses.findAll().stream().filter(Course::isPublished).toList();
        int lessons = published.stream().mapToInt(c -> c.getLessons().size()).sum();
        int minutes = published.stream().mapToInt(Course::totalMinutes).sum();
        long students = users.findAll().stream().filter(u -> u.getRole() == Role.STUDENT).count();
        return new PlatformStats(published.size(), lessons, minutes, students);
    }
}
