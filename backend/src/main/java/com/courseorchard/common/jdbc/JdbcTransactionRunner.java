package com.courseorchard.common.jdbc;

import com.courseorchard.common.TransactionRunner;
import java.util.function.Supplier;

/** The JDBC version of TransactionRunner: one connection, commit or rollback. */
public class JdbcTransactionRunner implements TransactionRunner {

    private final Database database;

    public JdbcTransactionRunner(Database database) {
        this.database = database;
    }

    @Override
    public <T> T inTransaction(Supplier<T> work) {
        return database.inTransaction(work);
    }
}
