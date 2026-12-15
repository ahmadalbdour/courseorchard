package com.courseorchard.notification.delivery;

import com.courseorchard.notification.service.EmailSender;

/** Pretends to send an email: waits like a slow mail server, then prints it. */
public class ConsoleEmailSender implements EmailSender {

    private final long delayMillis;

    public ConsoleEmailSender(long delayMillis) {
        this.delayMillis = delayMillis;
    }

    @Override
    public void send(String to, String subject, String body) {
        try {
            Thread.sleep(delayMillis);                 // a real mail server is slow
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        System.out.println("\n  [email to " + to + "] " + subject + " - " + body
                + "  (sent by " + Thread.currentThread() + ")");
    }
}
