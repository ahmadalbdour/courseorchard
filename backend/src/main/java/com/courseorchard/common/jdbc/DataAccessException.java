package com.courseorchard.common.jdbc;

/** A database problem (lost connection, broken constraint...). Unchecked, so services stay free of SQLException. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
