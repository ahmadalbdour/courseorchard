package com.courseorchard.course.web;

import com.courseorchard.course.model.Level;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** What a client may send. Bean Validation checks it before the controller method runs (@Valid). */
public final class CourseRequests {

    private CourseRequests() {
    }

    public record CreateCourse(
            @NotBlank @Size(max = 120) String title,
            @NotBlank @Size(max = 500) String summary,
            @NotNull Level level,
            @NotNull @DecimalMin("0.00") BigDecimal price) { }

    public record AddLesson(
            @NotBlank @Size(max = 120) String title,
            @Positive @Max(600) int durationMinutes) { }
}
