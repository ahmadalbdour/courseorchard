package com.courseorchard.stats.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.Map;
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

/** Acceptance test for spec.md, written BEFORE the code (A7). Other tests share the database, so we compare
 *  the numbers before and after adding known data. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StatsApiTest {

    @Autowired MockMvc mvc;
    @Autowired UserService users;
    @Autowired CourseService courses;
    private Map<String, Integer> stats() throws Exception {
        String body = mvc.perform(get("/api/v1/stats")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$");
    }

    @Test
    void countsOnlyPublishedCoursesAndStudents() throws Exception {
        Map<String, Integer> before = stats();

        User oliver = users.register("Oliver King", "oliver.stats@example.com", Role.INSTRUCTOR);
        users.register("Sara Fox", "sara.stats@example.com", Role.STUDENT);
        Course published = courses.createCourse(oliver.getId(), "Stats Course", "Counted.", Level.BEGINNER,
                BigDecimal.ZERO);
        courses.addLesson(oliver.getId(), published.getId(), "One", 20);
        courses.addLesson(oliver.getId(), published.getId(), "Two", 25);
        courses.publish(oliver.getId(), published.getId());
        Course draft = courses.createCourse(oliver.getId(), "Draft Stats", "Not counted.", Level.BEGINNER,
                BigDecimal.ZERO);
        courses.addLesson(oliver.getId(), draft.getId(), "Hidden", 60);

        Map<String, Integer> after = stats();
        assertEquals(1, after.get("publishedCourses") - before.get("publishedCourses"));
        assertEquals(2, after.get("lessons") - before.get("lessons"));
        assertEquals(45, after.get("learningMinutes") - before.get("learningMinutes"));
        assertEquals(1, after.get("students") - before.get("students"));
    }
}
