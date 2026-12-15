package com.courseorchard.notification.delivery;

import com.courseorchard.notification.service.EmailSender;

/**
 * Decorator: wraps another EmailSender and tries again when sending fails.
 * It IS an EmailSender, so it can wrap any sender, even another decorator.
 */
public class RetryingEmailSender implements EmailSender {

    private final EmailSender inner;
    private final int attempts;

    public RetryingEmailSender(EmailSender inner, int attempts) {
        this.inner = inner;
        this.attempts = attempts;
    }

    @Override
    public void send(String to, String subject, String body) {
        RuntimeException last = null;
        for (int i = 1; i <= attempts; i++) {
            try {
                inner.send(to, subject, body);
                return;
            } catch (RuntimeException e) {
                last = e;
                System.out.println("  [retry " + i + "/" + attempts + "] " + e.getMessage());
            }
        }
        throw last;
    }
}
