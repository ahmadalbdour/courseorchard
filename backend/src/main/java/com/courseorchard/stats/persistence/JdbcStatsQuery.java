package com.courseorchard.stats.persistence;

import com.courseorchard.common.jdbc.Jdbc;
import com.courseorchard.stats.model.PlatformStats;
import com.courseorchard.stats.repository.StatsQuery;

/** One statement, one row: the database counts. */
public class JdbcStatsQuery implements StatsQuery {

    private static final String SQL = """
            SELECT (SELECT COUNT(*) FROM courses WHERE status = 'PUBLISHED')            AS published_courses,
                   (SELECT COUNT(*) FROM lessons l JOIN courses c ON c.id = l.course_id
                     WHERE c.status = 'PUBLISHED')                                     AS lessons,
                   (SELECT COALESCE(SUM(l.duration_minutes), 0) FROM lessons l JOIN courses c ON c.id = l.course_id
                     WHERE c.status = 'PUBLISHED')                                     AS learning_minutes,
                   (SELECT COUNT(*) FROM users WHERE role = 'STUDENT')                  AS students
            """;

    private final Jdbc jdbc;

    public JdbcStatsQuery(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public PlatformStats current() {
        return jdbc.queryOne(SQL, rs -> new PlatformStats(rs.getInt("published_courses"), rs.getInt("lessons"),
                rs.getInt("learning_minutes"), rs.getLong("students"))).orElseThrow();
    }
}
