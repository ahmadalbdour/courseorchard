package com.courseorchard.course.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.courseorchard.common.NotFoundException;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.learningpath.service.LearningPathService;
import com.courseorchard.rating.service.RatingService;
import com.courseorchard.user.model.Email;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.service.UserService;
import java.math.BigDecimal;
import java.util.List;
import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Only the web layer: the controller, JSON and validation. No database, no Tomcat.
 * The services are Mockito mocks (5.7), so each test decides what they answer.
 */
@WebMvcTest(CourseController.class)
@Import(CourseViews.class)
class CourseControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CourseService courses;

    @MockitoBean
    LearningPathService paths;

    @MockitoBean
    UserService users;

    @MockitoBean
    RatingService ratings;

    private Course javaCourse() {
        Course c = new Course("Java from Zero", "Your first steps.", Level.BEGINNER, 2);
        c.assignId(1);
        c.addLesson("Welcome", 12).assignId(1);
        c.publish();
        return c;
    }

    @Test
    void aCourseIsReturnedAsTheJsonOfTheContract() throws Exception {
        User oliver = new User("Oliver King", new Email("oliver@example.com"), Role.INSTRUCTOR);
        oliver.assignId(2);
        when(courses.getBySlug("java-from-zero")).thenReturn(javaCourse());
        when(users.getUser(2)).thenReturn(oliver);
        when(ratings.count(1)).thenReturn(2);
        when(ratings.averageStars(1)).thenReturn(OptionalDouble.of(4.5));

        mvc.perform(get("/api/v1/courses/java-from-zero"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java from Zero"))
                .andExpect(jsonPath("$.price").value("0.00"))                 // a string, not a number
                .andExpect(jsonPath("$.instructor.fullName").value("Oliver King"))
                .andExpect(jsonPath("$.lessons[0].position").value(1))
                .andExpect(jsonPath("$.rating.average").value(4.5));
    }

    @Test
    void anUnknownSlugIsA404ProblemDetail() throws Exception {
        when(courses.getBySlug("nope")).thenThrow(new NotFoundException("Course", "nope"));

        mvc.perform(get("/api/v1/courses/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Course nope not found"));
    }

    @Test
    void anInvalidCourseNeverReachesTheService() throws Exception {
        String body = """
                {"title": "", "summary": "Docker for Java developers", "level": "ADVANCED", "price": -5}
                """;

        mvc.perform(post("/api/v1/courses").header("X-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").value("must not be blank"))
                .andExpect(jsonPath("$.errors.price").exists());

        verify(courses, never()).createCourse(anyLong(), anyString(), anyString(), any(), any());
    }

    @Test
    void theLevelFilterKeepsOnlyThatLevel() throws Exception {
        Course spring = new Course("Spring Boot", "REST APIs.", Level.INTERMEDIATE, 2);
        spring.assignId(3);
        User oliver = new User("Oliver King", new Email("oliver@example.com"), Role.INSTRUCTOR);
        when(users.getUser(2)).thenReturn(oliver);
        when(courses.catalog()).thenReturn(List.of(javaCourse(), spring));
        when(ratings.averageStars(anyLong())).thenReturn(OptionalDouble.empty());

        mvc.perform(get("/api/v1/courses").param("level", "INTERMEDIATE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Spring Boot"))
                .andExpect(jsonPath("$.content[0].rating.average").isEmpty());
    }

    @Test
    void creatingACourseAnswers201WithItsLocation() throws Exception {
        Course docker = new Course("Docker for Java", "Containers.", Level.INTERMEDIATE, 2);
        docker.assignId(5);
        docker.changePrice(new BigDecimal("19.99"));
        User oliver = new User("Oliver King", new Email("oliver@example.com"), Role.INSTRUCTOR);
        oliver.assignId(2);
        when(courses.createCourse(2, "Docker for Java", "Containers.", Level.INTERMEDIATE,
                new BigDecimal("19.99"))).thenReturn(docker);
        when(users.getUser(2)).thenReturn(oliver);

        mvc.perform(post("/api/v1/courses").header("X-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Docker for Java", "summary": "Containers.",
                                 "level": "INTERMEDIATE", "price": 19.99}
                                """))
                .andExpect(status().isCreated())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().string("Location", "/api/v1/courses/docker-for-java"))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }
}
