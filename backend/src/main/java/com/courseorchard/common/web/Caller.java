package com.courseorchard.common.web;

import org.springframework.security.oauth2.jwt.Jwt;

/** Who is calling: the user id inside the verified token (the "sub" claim). Replaces X-User-Id. */
public final class Caller {

    private Caller() {
    }

    public static long id(Jwt token) {
        return Long.parseLong(token.getSubject());
    }
}
