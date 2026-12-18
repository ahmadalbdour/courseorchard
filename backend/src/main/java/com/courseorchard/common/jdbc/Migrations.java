package com.courseorchard.common.jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Statement;
import java.util.List;

/**
 * Brings the database schema up to date: runs every db/migration/V*.sql file once, in order,
 * and records it in the table schema_history. (Chapter 8 hands the same files to Flyway.)
 */
public final class Migrations {

    public static final List<String> SCRIPTS = List.of(
            "V1__core.sql", "V2__quiz.sql", "V3__practice.sql", "V4__rating_notification.sql",
            "V5__security.sql");

    private Migrations() {
    }

    /** Returns the names of the scripts it ran now (empty when the schema was already up to date). */
    public static List<String> migrate(Database database) {
        Jdbc jdbc = new Jdbc(database);
        jdbc.update("CREATE TABLE IF NOT EXISTS schema_history (version INT NOT NULL PRIMARY KEY, "
                + "script VARCHAR(100) NOT NULL, applied_at TIMESTAMP(6) NOT NULL)");
        int current = jdbc.queryOne("SELECT COALESCE(MAX(version), 0) FROM schema_history",
                rs -> rs.getInt(1)).orElse(0);
        List<String> pending = SCRIPTS.subList(current, SCRIPTS.size());
        for (String script : pending) {
            int version = SCRIPTS.indexOf(script) + 1;
            database.inTransaction(() -> {
                for (String sql : statementsOf(read(script))) {
                    jdbc.withConnection(c -> {
                        try (Statement st = c.createStatement()) {
                            return st.execute(sql);
                        }
                    });
                }
                jdbc.update("INSERT INTO schema_history (version, script, applied_at) VALUES (?, ?, ?)",
                        version, script, java.time.Instant.now());
                return null;
            });
        }
        return pending;
    }

    private static String read(String script) {
        try (InputStream in = Migrations.class.getResourceAsStream("/db/migration/" + script)) {
            if (in == null) {
                throw new IllegalStateException("missing migration " + script);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Splits a file into statements at ';' and drops "--" comment lines. Enough for our simple scripts. */
    static List<String> statementsOf(String text) {
        StringBuilder clean = new StringBuilder();
        for (String line : text.split("\n")) {
            if (!line.strip().startsWith("--")) {
                clean.append(line).append('\n');
            }
        }
        return java.util.Arrays.stream(clean.toString().split(";"))
                .map(String::strip).filter(s -> !s.isEmpty()).toList();
    }
}
