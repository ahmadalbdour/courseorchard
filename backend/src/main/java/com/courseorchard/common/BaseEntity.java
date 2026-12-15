package com.courseorchard.common;

import java.time.Instant;

/**
 * Parent of every CourseOrchard entity (User, Course, Enrollment...).
 * An entity is identified by its id: two objects with the same id are the same thing.
 * A new entity has no id (null) until it is saved; the repository gives it one.
 */
public abstract class BaseEntity {

    private Long id;
    private Instant createdAt;

    public Long getId() {
        return id;
    }

    public boolean isNew() {
        return id == null;
    }

    /** Called once, by the code that saves the entity. */
    public void assignId(long id) {
        if (this.id != null) {
            throw new BusinessRuleException("id is already " + this.id);
        }
        this.id = id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    /** Called once, by the service that creates the entity (the time comes from its Clock). */
    public void markCreated(Instant when) {
        if (this.createdAt != null) {
            throw new BusinessRuleException("created time is already set");
        }
        this.createdAt = when;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        BaseEntity that = (BaseEntity) other;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();   // stays the same before and after the id is assigned
    }
}
