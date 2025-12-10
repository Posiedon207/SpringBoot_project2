package org.example.rideshare.service;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
public class AnalyticsService {

    private final MongoTemplate template;

    public AnalyticsService(MongoTemplate template) {
        this.template = template;
    }

    public Double totalEarnings(String driver) {
        MatchOperation match = match(
                org.springframework.data.mongodb.core.query.Criteria.where("driverUsername").is(driver));
        GroupOperation group = group().sum("fare").as("total");
        Aggregation agg = newAggregation(match, group);

        Document result = template.aggregate(agg, "rides", Document.class)
                .getUniqueMappedResult();

        return result != null ? result.getDouble("total") : 0.0;
    }

    // Rides per day (count)
    public AggregationResults<Document> ridesPerDay() {
        ProjectionOperation projectDate = project()
                .andExpression("dateToString('%Y-%m-%d', $createdAt)").as("date");
        GroupOperation group = group("date").count().as("count");
        SortOperation sort = sort(org.springframework.data.domain.Sort.Direction.DESC, "_id");
        Aggregation agg = newAggregation(projectDate, group, sort);
        return template.aggregate(agg, "rides", Document.class);
    }

    // Driver summary: total rides, avg distance, total fare
    public Document driverSummary(String driverId) {
        MatchOperation match = match(
                org.springframework.data.mongodb.core.query.Criteria.where("driverUsername").is(driverId));
        GroupOperation group = group("driverUsername")
                .count().as("totalRides")
                .avg("distanceKm").as("avgDistance")
                .sum("fare").as("totalFare")
                .sum(ConditionalOperators
                        .when(org.springframework.data.mongodb.core.query.Criteria.where("status").is("COMPLETED"))
                        .then(1).otherwise(0))
                .as("completedRides");

        Aggregation agg = newAggregation(match, group);
        return template.aggregate(agg, "rides", Document.class)
                .getUniqueMappedResult();
    }

    // API 12: User spending
    public Document userSpending(String userId) {
        MatchOperation match = match(org.springframework.data.mongodb.core.query.Criteria.where("passengerUsername")
                .is(userId).and("status").is("COMPLETED"));
        GroupOperation group = group().sum("fare").as("totalSpent").count().as("totalRides");
        Aggregation agg = newAggregation(match, group);
        Document result = template.aggregate(agg, "rides", Document.class).getUniqueMappedResult();
        return result != null ? result : new Document("totalSpent", 0.0).append("totalRides", 0);
    }

    // API 13: Status summary
    public List<Document> statusSummary() {
        GroupOperation group = group("status").count().as("count");
        Aggregation agg = newAggregation(group);
        return template.aggregate(agg, "rides", Document.class).getMappedResults();
    }
}
