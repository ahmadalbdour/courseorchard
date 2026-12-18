package com.courseorchard.user;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.courseorchard.user.service.LoginAttempts;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/** Time is a dependency (Clock, 4.7): the test moves it forward instead of waiting 15 minutes. */
class LoginAttemptsTest {

    private Instant now = Instant.parse("2026-12-18T10:00:00Z");
    private final LoginAttempts attempts = new LoginAttempts(new Clock() {
        @Override public ZoneOffset getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    });

    @Test
    void blocksAfterFiveFailuresAndForgetsThemAfterTheWindow() {
        for (int i = 0; i < 5; i++) {
            attempts.failed("Sara@Example.com");
        }
        assertTrue(attempts.isBlocked("sara@example.com"));          // the same email, other case

        now = now.plus(LoginAttempts.WINDOW).plus(Duration.ofSeconds(1));
        assertFalse(attempts.isBlocked("sara@example.com"));
    }

    @Test
    void aSuccessfulLoginClearsTheFailures() {
        for (int i = 0; i < 4; i++) {
            attempts.failed("sara@example.com");
        }
        attempts.succeeded("sara@example.com");
        attempts.failed("sara@example.com");

        assertFalse(attempts.isBlocked("sara@example.com"));
    }
}
