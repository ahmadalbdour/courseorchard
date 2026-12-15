package com.courseorchard.common;

/** Thrown when an action breaks a CourseOrchard rule, for example "a title cannot be empty". */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
