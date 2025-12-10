package org.example.rideshare.controller;

import org.bson.Document;
import org.example.rideshare.service.AnalyticsService;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analytics;

    public AnalyticsController(AnalyticsService a) {
        this.analytics = a;
    }

    @GetMapping("/driver/{driver}/earnings")
    public Double earnings(@PathVariable String driver) {
        return analytics.totalEarnings(driver);
    }

    @GetMapping("/rides-per-day")
    public List<Document> ridesPerDay() {
        AggregationResults<Document> res = analytics.ridesPerDay();
        return res.getMappedResults();
    }

    @GetMapping("/driver/{driver}/summary")
    public Document driverSummary(@PathVariable String driver) {
        return analytics.driverSummary(driver);
    }

    // API 12: User Spending
    @GetMapping("/user/{userId}/spending")
    public Document userSpending(@PathVariable String userId) {
        return analytics.userSpending(userId);
    }

    // API 13: Status Summary
    @GetMapping("/status-summary")
    public List<Document> statusSummary() {
        return analytics.statusSummary();
    }
}
