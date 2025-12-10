# Rideshare (Mini-Uber) Spring Boot Project

This project contains a minimal backend for a ridesharing system using Spring Boot + MongoDB + JWT auth.

Endpoints:
- POST /api/auth/register
- POST /api/auth/login
- POST /api/rides
- POST /api/rides/accept/{id}
- POST /api/rides/complete/{id}
- GET  /api/analytics/driver/{driver}/earnings
- Many /api/v1/rides endpoints for search/filters/analytics

To run:
1. Make sure MongoDB is running locally at mongodb://localhost:27017
2. Build: mvn clean package
3. Run: mvn spring-boot:run
