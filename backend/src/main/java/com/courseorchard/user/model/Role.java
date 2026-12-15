package com.courseorchard.user.model;

/** What a user is allowed to do on CourseOrchard. */
public enum Role {
    STUDENT("Student"),
    INSTRUCTOR("Instructor"),
    ADMIN("Admin");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Instructors and admins can create courses. */
    public boolean canTeach() {
        return this == INSTRUCTOR || this == ADMIN;
    }
}
