package com.courseorchard.user.service;

/** Too many wrong passwords for one email: wait before trying again (HTTP 429). */
public class TooManyLoginAttemptsException extends RuntimeException {

    public TooManyLoginAttemptsException() {
        super("Too many failed logins for this email. Try again in 15 minutes.");
    }
}
