package com.courseorchard.config;

import com.courseorchard.user.model.User;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

/** Issues the signed token a user receives after logging in. Spring checks it on every request. */
public class JwtTokens {

    public static final String ISSUER = "courseorchard";

    private final JwtEncoder encoder;
    private final Clock clock;
    private final Duration lifetime;

    public JwtTokens(JwtEncoder encoder, Clock clock, Duration lifetime) {
        this.encoder = encoder;
        this.clock = clock;
        this.lifetime = lifetime;
    }

    public String issue(User user) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .issuedAt(now)
                .expiresAt(now.plus(lifetime))             // a token cannot be taken back: keep it short
                .subject(String.valueOf(user.getId()))     // who: the user id
                .claim("name", user.getFullName())
                .claim("role", user.getRole().name())      // what they may do
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long lifetimeSeconds() {
        return lifetime.toSeconds();
    }
}
