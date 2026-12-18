package com.courseorchard.user.web;

import com.courseorchard.common.web.Caller;
import com.courseorchard.user.model.Role;
import com.courseorchard.user.service.UserService;
import com.courseorchard.user.web.AuthController.UserView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** The current user, and the admin's user management (only ADMIN reaches /admin/**: SecurityConfig). */
@RestController
public class UserController {

    public record RoleChange(@NotNull Role role) { }

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    // GET /api/v1/me
    @GetMapping("/api/v1/me")
    public UserView me(@AuthenticationPrincipal Jwt token) {
        return UserView.of(users.getUser(Caller.id(token)));
    }

    // GET /api/v1/admin/users
    @GetMapping("/api/v1/admin/users")
    public List<UserView> all() {
        return users.allUsers().stream().map(UserView::of).toList();
    }

    // PUT /api/v1/admin/users/4/role  {"role": "INSTRUCTOR"}
    @PutMapping("/api/v1/admin/users/{id}/role")
    public UserView changeRole(@AuthenticationPrincipal Jwt token, @PathVariable long id,
                               @Valid @RequestBody RoleChange body) {
        return UserView.of(users.changeRole(Caller.id(token), id, body.role()));
    }
}
