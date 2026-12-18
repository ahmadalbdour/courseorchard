package com.courseorchard.user.service;

/** Wrong email or wrong password: deliberately the same message for both (no user enumeration). */
public class LoginFailedException extends RuntimeException {

    public LoginFailedException() {
        super("Invalid email or password");
    }
}
