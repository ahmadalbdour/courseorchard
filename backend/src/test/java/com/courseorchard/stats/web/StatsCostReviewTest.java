package com.courseorchard.stats.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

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

/** Review only (A7): how many SQL statements does one GET /api/v1/stats cost? */
@SpringBootTest(properties = "logging.level.org.hibernate.SQL=debug")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StatsCostReviewTest {

    @Autowired MockMvc mvc;
    @Autowired UserService users;
    @Autowired CourseService courses;

    @Test
    void measure() throws Exception {
        User oliver = users.register("Oliver King", "oliver.cost@example.com", Role.INSTRUCTOR);
        for (int i = 0; i < 300; i++) {
            users.register("Student " + i, "student" + i + ".cost@example.com", Role.STUDENT);
        }
        for (int i = 0; i < 30; i++) {
            Course c = courses.createCourse(oliver.getId(), "Cost course " + i, "s", Level.BEGINNER, BigDecimal.ZERO);
            for (int l = 0; l < 3; l++) {
                courses.addLesson(oliver.getId(), c.getId(), "Lesson " + l, 10);
            }
            courses.publish(oliver.getId(), c.getId());
        }
        System.out.println("=== STATS START");
        mvc.perform(get("/api/v1/stats"));
        System.out.println("=== STATS END");
    }
}
