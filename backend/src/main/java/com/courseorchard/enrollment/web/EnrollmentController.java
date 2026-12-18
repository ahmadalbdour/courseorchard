package com.courseorchard.enrollment.web;

import com.courseorchard.common.NotFoundException;
import com.courseorchard.common.web.Caller;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.enrollment.model.Enrollment;
import com.courseorchard.enrollment.model.Progress;
import com.courseorchard.enrollment.service.EnrollmentService;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** Enrolling and learning. "me" is the caller: the user id inside the verified JWT (Chapter 10). */
@RestController
public class EnrollmentController {

    public record ProgressView(int done, int total, int percent) { }

    public record EnrollmentView(long id, long courseId, String courseSlug, String courseTitle, String status,
                                 ProgressView progress, List<Long> completedLessonIds) { }   // v2.0: + lesson ids

    private final EnrollmentService enrollments;
    private final CourseService courses;

    public EnrollmentController(EnrollmentService enrollments, CourseService courses) {
        this.enrollments = enrollments;
        this.courses = courses;
    }

    // POST /api/v1/courses/1/enrollments  -> 201
    @PostMapping("/api/v1/courses/{courseId}/enrollments")
    public ResponseEntity<EnrollmentView> enroll(@AuthenticationPrincipal Jwt token,
                                                 @PathVariable long courseId) {
        Enrollment e = enrollments.enroll(Caller.id(token), courseId);
        return ResponseEntity.created(URI.create("/api/v1/enrollments/" + e.getId())).body(view(e));
    }

    // GET /api/v1/me/enrollments
    @GetMapping("/api/v1/me/enrollments")
    public List<EnrollmentView> mine(@AuthenticationPrincipal Jwt token) {
        return enrollments.myLearning(Caller.id(token)).stream().map(this::view).toList();
    }

    // POST /api/v1/enrollments/7/lessons/12/complete
    @PostMapping("/api/v1/enrollments/{id}/lessons/{lessonId}/complete")
    public EnrollmentView complete(@AuthenticationPrincipal Jwt token, @PathVariable long id,
                                   @PathVariable long lessonId) {
        Enrollment e = enrollments.getEnrollment(id);
        if (e.getStudentId() != Caller.id(token)) {          // someone else's enrollment: answer as if it did not exist
            throw new NotFoundException("Enrollment", id);
        }
        return view(enrollments.completeLesson(id, lessonId));
    }

    private EnrollmentView view(Enrollment e) {
        Course c = courses.getCourse(e.getCourseId());
        Progress p = e.progress(c.getLessons().size());
        return new EnrollmentView(e.getId(), c.getId(), c.getSlug(), c.getTitle(), e.getStatus().name(),
                new ProgressView(p.done(), p.total(), p.percent()), List.copyOf(e.getCompletedLessonIds()));
    }
}
