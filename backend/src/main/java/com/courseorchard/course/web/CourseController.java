package com.courseorchard.course.web;

import com.courseorchard.common.web.PageResponse;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.course.web.CourseViews.CourseDetails;
import com.courseorchard.course.web.CourseViews.CourseLink;
import com.courseorchard.course.web.CourseViews.CourseSummary;
import com.courseorchard.course.web.CourseViews.LearningPathView;
import com.courseorchard.course.web.CourseViews.LessonView;
import com.courseorchard.learningpath.service.LearningPathService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The courses part of the REST API. Each method: read the request, call ONE service, shape the answer. */
@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {

    /** TEMPORARY until Chapter 10: the caller says who they are. Anyone can lie here; Chapter 10 fixes it. */
    static final String USER_HEADER = "X-User-Id";

    private final CourseService courses;
    private final LearningPathService paths;
    private final CourseViews views;

    public CourseController(CourseService courses, LearningPathService paths, CourseViews views) {
        this.courses = courses;
        this.paths = paths;
        this.views = views;
    }

    // GET /api/v1/courses?query=java&level=BEGINNER&page=0&size=20
    @GetMapping
    public PageResponse<CourseSummary> catalog(@RequestParam(defaultValue = "") String query,
                                               @RequestParam(required = false) Level level,
                                               @RequestParam(defaultValue = "0") @Min(0) int page,
                                               @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        List<Course> found = query.isBlank() ? courses.catalog() : courses.search(query);
        List<CourseSummary> summaries = found.stream()
                .filter(c -> level == null || c.getLevel() == level)
                .map(views::summary)
                .toList();
        return PageResponse.of(summaries, page, size);
    }

    // GET /api/v1/courses/suggest?prefix=ja   (the trie of 3.16)
    @GetMapping("/suggest")
    public List<CourseLink> suggest(@RequestParam String prefix, @RequestParam(defaultValue = "5") int limit) {
        return courses.suggest(prefix, limit).stream().map(c -> new CourseLink(c.getSlug(), c.getTitle())).toList();
    }

    // GET /api/v1/courses/java-from-zero
    @GetMapping("/{slug}")
    public CourseDetails bySlug(@PathVariable String slug) {
        return views.details(courses.getBySlug(slug));
    }

    // GET /api/v1/courses/3/learning-path   (topological sort, 3.15)
    @GetMapping("/{id}/learning-path")
    public LearningPathView learningPath(@PathVariable long id) {
        return views.learningPath(id, paths.pathTo(id));
    }

    // POST /api/v1/courses   {title, summary, level, price}  -> 201 Created + Location
    @PostMapping
    public ResponseEntity<CourseDetails> create(@RequestHeader(USER_HEADER) long userId,
                                                @Valid @RequestBody CourseRequests.CreateCourse body) {
        Course course = courses.createCourse(userId, body.title(), body.summary(), body.level(), body.price());
        return ResponseEntity.created(URI.create("/api/v1/courses/" + course.getSlug()))
                .body(views.details(course));
    }

    // POST /api/v1/courses/5/lessons   {title, durationMinutes}
    @PostMapping("/{id}/lessons")
    public ResponseEntity<LessonView> addLesson(@RequestHeader(USER_HEADER) long userId, @PathVariable long id,
                                                @Valid @RequestBody CourseRequests.AddLesson body) {
        var lesson = courses.addLesson(userId, id, body.title(), body.durationMinutes());
        return ResponseEntity.status(201).body(new LessonView(lesson.getId(), lesson.getPosition(),
                lesson.getTitle(), lesson.getDurationMinutes()));
    }

    // POST /api/v1/courses/5/publish
    @PostMapping("/{id}/publish")
    public CourseDetails publish(@RequestHeader(USER_HEADER) long userId, @PathVariable long id) {
        return views.details(courses.publish(userId, id));
    }
}
