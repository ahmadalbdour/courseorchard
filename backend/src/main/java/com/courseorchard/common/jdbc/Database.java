package com.courseorchard.common.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.function.Supplier;

/**
 * Where the database is, and how to get a connection to it.
 * Inside a transaction every repository call on this thread shares ONE connection.
 */
public class Database {

    private final String url;
    private final String user;
    private final String password;
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /** Reads COURSEORCHARD_DB_URL, COURSEORCHARD_DB_USER and COURSEORCHARD_DB_PASSWORD: secrets stay out of the code. */
    public static Database fromEnvironment() {
        String url = System.getenv().getOrDefault("COURSEORCHARD_DB_URL", "jdbc:mysql://localhost:3306/courseorchard");
        String user = System.getenv().getOrDefault("COURSEORCHARD_DB_USER", "courseorchard");
        String password = System.getenv("COURSEORCHARD_DB_PASSWORD");
        if (password == null) {
            throw new IllegalStateException("set the environment variable COURSEORCHARD_DB_PASSWORD");
        }
        return new Database(url, user, password);
    }

    public String url() {
        return url;
    }

    /** Runs work with a connection: the transaction's one, or a new one that is closed afterwards. */
    public <T> T withConnection(SqlFunction<Connection, T> work) {
        Connection tx = current.get();
        try {
            if (tx != null) {
                return work.apply(tx);
            }
            Connection connection = open();
            try {
                return work.apply(connection);
            } finally {
                release(connection);
            }
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    /** How a connection is obtained. Chapter 8's SpringDatabase takes it from Spring's pool and transaction. */
    protected Connection open() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    protected void release(Connection connection) throws SQLException {
        connection.close();
    }

    /** All the work commits together, or rolls back together if anything throws. Nested calls join. */
    public <T> T inTransaction(Supplier<T> work) {
        if (current.get() != null) {
            return work.get();                              // already in a transaction: join it
        }
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            connection.setAutoCommit(false);
            current.set(connection);
            try {
                T result = work.get();
                connection.commit();
                return result;
            } catch (RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                current.remove();
            }
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    /** Like java.util.function.Function, but allowed to throw SQLException. */
    @FunctionalInterface
    public interface SqlFunction<A, R> {
        R apply(A input) throws SQLException;
    }
}
