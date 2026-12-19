package com.courseorchard.stats.web;

import com.courseorchard.stats.model.PlatformStats;
import com.courseorchard.stats.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stats")
public class StatsController {

    private final StatsService stats;

    public StatsController(StatsService stats) {
        this.stats = stats;
    }

    @GetMapping
    public PlatformStats current() {
        return stats.current();
    }
}
