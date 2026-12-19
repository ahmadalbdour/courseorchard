package com.courseorchard.stats.service;

import com.courseorchard.stats.model.PlatformStats;
import com.courseorchard.stats.repository.StatsQuery;

/** Counts for the home page: only published courses, only students. The database does the counting. */
public class StatsService {

    private final StatsQuery query;

    public StatsService(StatsQuery query) {
        this.query = query;
    }

    public PlatformStats current() {
        return query.current();
    }
}
