package com.courseorchard.common;

import java.util.function.Supplier;

/**
 * Runs a piece of work as one transaction: everything inside succeeds together or fails together.
 * Services depend on this interface, never on JDBC (Dependency Inversion, 4.7).
 */
public interface TransactionRunner {

    <T> T inTransaction(Supplier<T> work);

    default void inTransaction(Runnable work) {
        inTransaction(() -> {
            work.run();
            return null;
        });
    }

    /** For storage without transactions (memory, files): just runs the work. */
    static TransactionRunner none() {
        return new TransactionRunner() {
            @Override
            public <T> T inTransaction(Supplier<T> work) {
                return work.get();
            }
        };
    }
}
