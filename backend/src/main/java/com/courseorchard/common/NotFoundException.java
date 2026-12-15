package com.courseorchard.common;

/** Thrown when something is looked up by its id (or slug, or email) and does not exist. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String what, Object key) {
        super(what + " " + key + " not found");
    }
}
