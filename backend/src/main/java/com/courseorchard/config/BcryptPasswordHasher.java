package com.courseorchard.config;

import com.courseorchard.user.service.PasswordHasher;
import org.springframework.security.crypto.password.PasswordEncoder;

/** The PasswordHasher of UserService, done by Spring Security's BCrypt (a slow, salted, one-way hash). */
public class BcryptPasswordHasher implements PasswordHasher {

    private final PasswordEncoder bcrypt;

    public BcryptPasswordHasher(PasswordEncoder bcrypt) {
        this.bcrypt = bcrypt;
    }

    @Override
    public String hash(String rawPassword) {
        return bcrypt.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String hash) {
        return bcrypt.matches(rawPassword, hash);
    }
}
