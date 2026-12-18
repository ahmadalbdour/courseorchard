package com.courseorchard.user.web;

import com.courseorchard.config.JwtTokens;
import com.courseorchard.user.model.User;
import com.courseorchard.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Register and log in. The answer carries a signed token the client sends back on every request. */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    public record RegisterRequest(@NotBlank @Size(min = 2, max = 80) String fullName,
                                  @NotBlank @Email @Size(max = 120) String email,
                                  @NotBlank @Size(min = 8, max = 72) String password) { }   // no "role" field

    public record LoginRequest(@NotBlank String email, @NotBlank String password) { }

    public record UserView(long id, String fullName, String email, String role) {
        static UserView of(User u) {
            return new UserView(u.getId(), u.getFullName(), u.getEmail().value(), u.getRole().name());
        }
    }

    public record TokenResponse(String token, String tokenType, long expiresIn, UserView user) { }

    private final UserService users;
    private final JwtTokens tokens;

    public AuthController(UserService users, JwtTokens tokens) {
        this.users = users;
        this.tokens = tokens;
    }

    // POST /api/v1/auth/register  {fullName, email, password}  -> 201 + token (always a STUDENT)
    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest body) {
        User user = users.registerStudent(body.fullName(), body.email(), body.password());
        return ResponseEntity.status(201).body(answer(user));
    }

    // POST /api/v1/auth/login  {email, password}  -> 200 + token, or 401 "Invalid email or password"
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest body) {
        return answer(users.authenticate(body.email(), body.password()));
    }

    private TokenResponse answer(User user) {
        return new TokenResponse(tokens.issue(user), "Bearer", tokens.lifetimeSeconds(), UserView.of(user));
    }
}
