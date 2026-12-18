package com.courseorchard.user.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Brute-force protection: after MAX_FAILURES wrong logins for one email within WINDOW, that email is blocked
 * until the oldest failure leaves the window. Kept in memory: enough for one server (Chapter 11 discusses more).
 */
public class LoginAttempts {

    public static final int MAX_FAILURES = 5;
    public static final Duration WINDOW = Duration.ofMinutes(15);

    private final Clock clock;
    private final Map<String, Deque<Instant>> failures = new ConcurrentHashMap<>();

    public LoginAttempts(Clock clock) {
        this.clock = clock;
    }

    public boolean isBlocked(String email) {
        Deque<Instant> recent = recent(email);
        synchronized (recent) {
            return recent.size() >= MAX_FAILURES;
        }
    }

    public void failed(String email) {
        Deque<Instant> recent = recent(email);
        synchronized (recent) {
            recent.addLast(clock.instant());
        }
    }

    public void succeeded(String email) {
        failures.remove(key(email));
    }

    /** The failures of the last WINDOW, oldest first (a queue, 3.8): older ones are dropped. */
    private Deque<Instant> recent(String email) {
        Deque<Instant> recent = failures.computeIfAbsent(key(email), k -> new ArrayDeque<>());
        Instant limit = clock.instant().minus(WINDOW);
        synchronized (recent) {
            while (!recent.isEmpty() && recent.peekFirst().isBefore(limit)) {
                recent.removeFirst();
            }
        }
        return recent;
    }

    private static String key(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
