package com.courseorchard.user.model;

import com.courseorchard.common.BusinessRuleException;

/**
 * An email address that is always valid and always lower case.
 * "  Sara@Example.COM " becomes "sara@example.com"; "sara.example.com" is refused.
 */
public record Email(String value) {

    public Email {
        if (value == null) {
            throw new BusinessRuleException("email is required");
        }
        value = value.strip().toLowerCase();
        if (!value.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new BusinessRuleException("invalid email: " + value);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
