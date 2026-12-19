package com.courseorchard.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** A09: failed logins are logged, passwords never (A9). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class LoginLoggingTest {

    @Autowired MockMvc mvc;

    @Test
    void aFailedLoginIsLoggedWithoutThePassword(CapturedOutput output) throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"victim@example.com\",\"password\":\"Secret-Guess-123\"}"))
                .andExpect(status().isUnauthorized());

        assertThat(output).contains("Failed login for victim@example.com");
        assertThat(output).doesNotContain("Secret-Guess-123");
    }

    @Test
    void aNewLineInTheEmailCannotForgeALogLine(CapturedOutput output) throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "x@y.z\\nAdmin login OK for leah@example.com", "password": "p-123456"}"""))
                .andExpect(status().isUnauthorized());

        assertThat(output).contains("Failed login for x@y.z_Admin login OK for leah@example.com");
        assertThat(output.getAll().lines().filter(l -> l.startsWith("Admin login OK"))).isEmpty();
    }
}
