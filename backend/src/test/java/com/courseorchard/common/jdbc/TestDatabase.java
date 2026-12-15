package com.courseorchard.common.jdbc;

import java.util.concurrent.atomic.AtomicInteger;

/** A fresh, empty H2 database in MySQL mode for each test, with all migrations applied. No server needed. */
public final class TestDatabase {

    private static final AtomicInteger COUNTER = new AtomicInteger();

    private TestDatabase() {
    }

    public static Database create() {
        String url = "jdbc:h2:mem:courseorchard" + COUNTER.incrementAndGet()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        Database database = new Database(url, "sa", "");
        Migrations.migrate(database);
        return database;
    }
}
