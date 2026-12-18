package com.courseorchard.user.service;

/**
 * Turns a password into a one-way hash and checks a password against a hash.
 * The service depends on this interface; Chapter 10's adapter uses BCrypt (config/BcryptPasswordHasher).
 */
public interface PasswordHasher {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String hash);

    /** For programs without passwords (the console): any use is a mistake. */
    static PasswordHasher none() {
        return new PasswordHasher() {
            @Override
            public String hash(String rawPassword) {
                throw new UnsupportedOperationException("passwords are not available here");
            }

            @Override
            public boolean matches(String rawPassword, String hash) {
                return false;
            }
        };
    }
}
