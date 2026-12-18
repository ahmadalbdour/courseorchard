package com.courseorchard.rating.web;

import com.courseorchard.common.web.Caller;
import com.courseorchard.course.web.CourseViews.RatingView;
import com.courseorchard.course.web.CourseViews;
import com.courseorchard.rating.service.RatingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/courses/{courseId}/ratings")
public class RatingController {

    public record RateRequest(@Min(1) @Max(5) int stars, @Size(max = 500) String comment) { }

    private final RatingService ratings;
    private final CourseViews views;

    public RatingController(RatingService ratings, CourseViews views) {
        this.ratings = ratings;
        this.views = views;
    }

    @GetMapping
    public RatingView get(@PathVariable long courseId) {
        return views.rating(courseId);
    }

    // POST {stars, comment}: only a student enrolled in the course (the service checks it)
    @PostMapping
    public ResponseEntity<RatingView> rate(@AuthenticationPrincipal Jwt token, @PathVariable long courseId,
                                           @Valid @RequestBody RateRequest body) {
        ratings.rate(Caller.id(token), courseId, body.stars(), body.comment() == null ? "" : body.comment());
        return ResponseEntity.status(201).body(views.rating(courseId));
    }
}
