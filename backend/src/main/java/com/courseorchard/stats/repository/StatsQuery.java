package com.courseorchard.stats.repository;

import com.courseorchard.stats.model.PlatformStats;

/** A read-only port: the numbers are computed by the database, nothing is loaded into memory (A7). */
public interface StatsQuery {

    PlatformStats current();
}
