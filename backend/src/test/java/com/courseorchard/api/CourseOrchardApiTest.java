package com.courseorchard.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.service.UserService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * The whole application: Spring, Flyway, JPA + JDBC on H2, the real services and controllers.
 * One story from the instructor to the student, through HTTP only.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CourseOrchardApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserService users;

    @Autowired
    CourseService courses;

    @Test
    void aStudentEnrollsAndFinishesALessonThroughTheApi() throws Exception {
        User oliver = users.register("Oliver King", "oliver.api@example.com", Role.INSTRUCTOR);
        User sara = users.register("Sara Fox", "sara.api@example.com", Role.STUDENT);
        Course course = courses.createCourse(oliver.getId(), "Testing Spring", "MockMvc and slices.",
                Level.INTERMEDIATE, new BigDecimal("9.99"));
        long lessonId = courses.addLesson(oliver.getId(), course.getId(), "Slices", 20).getId();
        courses.addLesson(oliver.getId(), course.getId(), "The whole app", 25);
        courses.publish(oliver.getId(), course.getId());

        mvc.perform(get("/api/v1/courses/testing-spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMinutes").value(45))
                .andExpect(jsonPath("$.lessons.length()").value(2));

        String sid = String.valueOf(sara.getId());
        String location = mvc.perform(post("/api/v1/courses/{id}/enrollments", course.getId()).header("X-User-Id", sid))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.progress.done").value(0))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(post(location + "/lessons/{lessonId}/complete", lessonId).header("X-User-Id", sid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progress.percent").value(50))
                .andExpect(jsonPath("$.completedLessonIds[0]").value(lessonId));

        mvc.perform(post("/api/v1/courses/{id}/enrollments", course.getId()).header("X-User-Id", sid))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("already enrolled in this course"));

        mvc.perform(get("/api/v1/me/enrollments").header("X-User-Id", sid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseSlug").value("testing-spring"));

        mvc.perform(get("/api/v1/me/courses").header("X-User-Id", String.valueOf(oliver.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("testing-spring"))
                .andExpect(jsonPath("$[0].status").value("PUBLISHED"));
    }

    @Test
    void theStudentCannotTouchSomeoneElsesEnrollment() throws Exception {
        User rose = users.register("Rose Scott", "rose.api@example.com", Role.INSTRUCTOR);
        User walter = users.register("Walter Nelson", "walter.api@example.com", Role.STUDENT);
        User other = users.register("Leah Harper", "leah.api@example.com", Role.STUDENT);
        Course c = courses.createCourse(rose.getId(), "Private Progress", "Only yours.", Level.BEGINNER,
                BigDecimal.ZERO);
        long lessonId = courses.addLesson(rose.getId(), c.getId(), "One", 10).getId();
        courses.publish(rose.getId(), c.getId());
        String location = mvc.perform(post("/api/v1/courses/{id}/enrollments", c.getId())
                        .header("X-User-Id", String.valueOf(walter.getId())))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(post(location + "/lessons/{lessonId}/complete", lessonId)
                        .header("X-User-Id", String.valueOf(other.getId())))
                .andExpect(status().isNotFound());
    }
}
