package com.courseorchard.course.web;

import com.courseorchard.common.web.Caller;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.course.web.CourseViews.CourseDetails;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** v2.0: the instructor's own courses, drafts included (the public catalog shows only published ones). */
@RestController
public class InstructorController {

    private final CourseService courses;
    private final CourseViews views;

    public InstructorController(CourseService courses, CourseViews views) {
        this.courses = courses;
        this.views = views;
    }

    // GET /api/v1/me/courses
    @GetMapping("/api/v1/me/courses")
    public List<CourseDetails> mine(@AuthenticationPrincipal Jwt token) {
        return courses.coursesOf(Caller.id(token)).stream().map(views::details).toList();
    }
}
