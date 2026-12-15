package com.courseorchard.notification.service;

/**
 * Sends an email. The console version only prints it; a real mail server (or a service
 * such as Amazon SES) can be plugged in later without touching NotificationService.
 */
public interface EmailSender {

    void send(String to, String subject, String body);
}
