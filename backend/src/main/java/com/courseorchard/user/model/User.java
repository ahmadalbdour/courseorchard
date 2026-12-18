package com.courseorchard.user.model;

import com.courseorchard.common.BaseEntity;
import com.courseorchard.common.BusinessRuleException;

/** A person who uses CourseOrchard: a student, an instructor or an admin. */
public final class User extends BaseEntity {

    private String fullName;
    private final Email email;
    private Role role;
    private String passwordHash;       // Chapter 10: a BCrypt hash, never the password (null = cannot log in)

    public User(String fullName, Email email, Role role) {
        this.fullName = checkName(fullName);
        if (email == null || role == null) {
            throw new BusinessRuleException("email and role are required");
        }
        this.email = email;
        this.role = role;
    }

    public void rename(String newName) {
        this.fullName = checkName(newName);
    }

    public void changeRole(Role newRole) {
        if (newRole == null) {
            throw new BusinessRuleException("role is required");
        }
        this.role = newRole;
    }

    private static String checkName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleException("full name is required");
        }
        String clean = name.strip();
        if (clean.length() < 2 || clean.length() > 80) {
            throw new BusinessRuleException("full name must have 2 to 80 characters");
        }
        return clean;
    }

    public String getFullName() {
        return fullName;
    }

    public Email getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    /** Stores the hash made by a PasswordHasher. The model never sees or keeps the raw password. */
    public void changePasswordHash(String newHash) {
        if (newHash == null || newHash.isBlank()) {
            throw new BusinessRuleException("password hash is required");
        }
        this.passwordHash = newHash;
    }

    /** Restores the hash read from storage (persistence adapters only). */
    public void restorePasswordHash(String hash) {
        this.passwordHash = hash;
    }

    @Override
    public String toString() {
        return fullName + " <" + email + "> (" + role.label() + ")";
    }
}
