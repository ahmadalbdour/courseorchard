package com.courseorchard.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.courseorchard.course.model.Course;
import com.courseorchard.course.model.Level;
import com.courseorchard.course.service.CourseService;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.model.User;
import com.courseorchard.user.service.UserService;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * The whole application with Spring Security: real register and login, real tokens, real attacks.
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

    private String login(String email, String password) throws Exception {
        String json = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(json, "$.token");
    }

    private String register(String name, String email, String password) throws Exception {
        String json = mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"" + name + "\",\"email\":\"" + email + "\",\"password\":\""
                                + password + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("STUDENT"))
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(json, "$.token");
    }

    private Course publishedCourse(String instructorEmail, String title) {
        User oliver = users.register("Oliver King", instructorEmail, Role.INSTRUCTOR);
        users.setPassword(oliver.getId(), "instructor-pass-1");
        Course course = courses.createCourse(oliver.getId(), title, "A course.", Level.BEGINNER, BigDecimal.ZERO);
        courses.addLesson(oliver.getId(), course.getId(), "Lesson one", 20);
        courses.addLesson(oliver.getId(), course.getId(), "Lesson two", 25);
        return courses.publish(oliver.getId(), course.getId());
    }

    @Test
    void aStudentRegistersEnrollsAndFinishesALesson() throws Exception {
        Course course = publishedCourse("oliver.api@example.com", "Testing Spring");
        long lessonId = course.getLessons().get(0).getId();
        String sara = register("Sara Fox", "sara.api@example.com", "correct-horse-1");

        String location = mvc.perform(post("/api/v1/courses/{id}/enrollments", course.getId())
                        .header("Authorization", sara))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(post(location + "/lessons/{lessonId}/complete", lessonId).header("Authorization", sara))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progress.percent").value(50))
                .andExpect(jsonPath("$.completedLessonIds[0]").value(lessonId));

        mvc.perform(get("/api/v1/me/enrollments").header("Authorization", sara))
                .andExpect(jsonPath("$[0].courseSlug").value("testing-spring"));

        String oliver = login("oliver.api@example.com", "instructor-pass-1");
        mvc.perform(get("/api/v1/me/courses").header("Authorization", oliver))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PUBLISHED"));
    }

    @Test
    void theCatalogIsPublicButMyDataNeedsAToken() throws Exception {
        mvc.perform(get("/api/v1/courses")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/me/enrollments"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Log in first: this needs a bearer token."));
    }

    @Test
    void aWrongPasswordAndAnUnknownEmailGetTheSameAnswer() throws Exception {
        register("Leah Harper", "leah.api@example.com", "right-password-1");
        String wrongPassword = """
                {"email": "leah.api@example.com", "password": "wrong-password-1"}""";
        String unknownEmail = """
                {"email": "nobody@example.com", "password": "wrong-password-1"}""";

        for (String body : new String[] {wrongPassword, unknownEmail}) {
            mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("Invalid email or password"));
        }
    }

    @Test
    void registeringCannotChooseARole() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"fullName": "Mallory", "email": "mallory@example.com",
                         "password": "i-want-admin-1", "role": "ADMIN"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("STUDENT"));       // the extra field is ignored
    }

    @Test
    void aStudentCannotCreateCoursesOrManageUsers() throws Exception {
        String walter = register("Walter Nelson", "walter.api@example.com", "student-pass-1");

        mvc.perform(post("/api/v1/courses").header("Authorization", walter)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hacked\",\"summary\":\"x\",\"level\":\"BEGINNER\",\"price\":0}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/users").header("Authorization", walter))
                .andExpect(status().isForbidden());
    }

    @Test
    void aChangedTokenIsRejected() throws Exception {
        String token = register("Rose Scott", "rose.api@example.com", "student-pass-2").substring(7);
        String[] parts = token.split("\\.");
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        String forged = Base64.getUrlEncoder().withoutPadding().encodeToString(
                payload.replace("\"STUDENT\"", "\"ADMIN\"").getBytes(StandardCharsets.UTF_8));
        assertThat(forged).isNotEqualTo(parts[1]);

        mvc.perform(get("/api/v1/admin/users").header("Authorization",
                        "Bearer " + parts[0] + "." + forged + "." + parts[2]))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("The token is invalid or expired. Log in again."));
    }

    @Test
    void anAdminChangesARole() throws Exception {
        User admin = users.register("Admin Api", "admin.api@example.com", Role.ADMIN);
        users.setPassword(admin.getId(), "admin-pass-123");
        register("Hugh Kelly", "hugh.api@example.com", "student-pass-3");
        long hughId = users.allUsers().stream().filter(u -> u.getEmail().value().equals("hugh.api@example.com"))
                .findFirst().orElseThrow().getId();
        String token = login("admin.api@example.com", "admin-pass-123");

        mvc.perform(put("/api/v1/admin/users/{id}/role", hughId).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"INSTRUCTOR\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("INSTRUCTOR"));
    }
}
