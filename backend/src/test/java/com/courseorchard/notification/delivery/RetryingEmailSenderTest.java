package com.courseorchard.notification.delivery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.courseorchard.notification.service.EmailSender;
import org.junit.jupiter.api.Test;

class RetryingEmailSenderTest {

    private final EmailSender inner = mock(EmailSender.class);
    private final EmailSender sender = new RetryingEmailSender(inner, 3);

    @Test
    void retriesUntilTheInnerSenderSucceeds() {
        doThrow(new IllegalStateException("mail server busy"))
                .doThrow(new IllegalStateException("mail server busy"))
                .doNothing()
                .when(inner).send("sara@example.com", "Hi", "...");

        sender.send("sara@example.com", "Hi", "...");

        verify(inner, times(3)).send("sara@example.com", "Hi", "...");
    }

    @Test
    void givesUpAfterTheLastAttempt() {
        doThrow(new IllegalStateException("server down")).when(inner).send("a@b.co", "Hi", "...");

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> sender.send("a@b.co", "Hi", "..."));

        assertEquals("server down", e.getMessage());
        verify(inner, times(3)).send("a@b.co", "Hi", "...");
    }

    @Test
    void sendsOnceWhenAllIsWell() {
        doNothing().when(inner).send("a@b.co", "Hi", "...");
        sender.send("a@b.co", "Hi", "...");
        verify(inner, times(1)).send("a@b.co", "Hi", "...");
    }
}
