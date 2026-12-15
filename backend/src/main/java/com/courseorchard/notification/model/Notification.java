package com.courseorchard.notification.model;

import com.courseorchard.common.BaseEntity;
import com.courseorchard.common.BusinessRuleException;

/** A short message for one user: "You enrolled in Java from Zero". */
public final class Notification extends BaseEntity {

    private final long userId;
    private final String message;
    private boolean read;

    public Notification(long userId, String message) {
        if (message == null || message.isBlank()) {
            throw new BusinessRuleException("notification message is required");
        }
        this.userId = userId;
        this.message = message.strip();
    }

    public void markRead() {
        this.read = true;
    }

    public long getUserId() {
        return userId;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return read;
    }
}
