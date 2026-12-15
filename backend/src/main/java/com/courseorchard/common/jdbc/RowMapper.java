package com.courseorchard.common.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Turns the current row of a ResultSet into one object. */
@FunctionalInterface
public interface RowMapper<T> {

    T map(ResultSet row) throws SQLException;
}
