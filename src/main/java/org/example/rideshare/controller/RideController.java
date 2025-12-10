package org.example.rideshare.controller;

import org.example.rideshare.model.Ride;
import org.example.rideshare.service.RideService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rides")
public class RideController {

    private final RideService service;

    public RideController(RideService s) {
        this.service = s;
    }

    @PostMapping
    public Ride createRide(@AuthenticationPrincipal UserDetails user,
            @RequestBody Ride ride) {
        return service.createRide(user.getUsername(), ride);
    }

    @PostMapping("/accept/{id}")
    public Ride accept(@AuthenticationPrincipal UserDetails driver,
            @PathVariable String id) {
        return service.acceptRide(id, driver.getUsername());
    }

    @PostMapping("/complete/{id}")
    public Ride complete(@PathVariable String id) {
        return service.completeRide(id);
    }

    // API 1: Search
    @GetMapping("/search")
    public List<Ride> search(@RequestParam String text) {
        return service.searchRides(text);
    }

    // API 2: Filter Distance
    @GetMapping("/filter-distance")
    public List<Ride> filterDistance(@RequestParam Double min, @RequestParam Double max) {
        return service.filterByDistance(min, max);
    }

    // API 3: Filter Date Range
    @GetMapping("/filter-date-range")
    public List<Ride> filterDateRange(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return service.filterByDateRange(start, end);
    }

    // API 4: Sort
    @GetMapping("/sort")
    public List<Ride> sort(@RequestParam String order) {
        return service.sortRides(order);
    }

    // API 5: Rides for User
    @GetMapping("/user/{userId}")
    public List<Ride> ridesForUser(@PathVariable String userId) {
        return service.getRidesByUser(userId);
    }

    // API 6: Rides for User by Status
    @GetMapping("/user/{userId}/status/{status}")
    public List<Ride> ridesForUserStatus(@PathVariable String userId, @PathVariable String status) {
        return service.getRidesByUserAndStatus(userId, status);
    }

    // API 7: Driver active rides
    // Note: mapped to /api/rides/driver/... instead of /api/driver/... to keep
    // controller cohesive
    @GetMapping("/driver/{driverId}/active-rides")
    public List<Ride> driverActiveRides(@PathVariable String driverId) {
        return service.getActiveRidesForDriver(driverId);
    }

    // API 8: Filter status + keyword
    @GetMapping("/filter-status")
    public List<Ride> filterStatus(@RequestParam String status, @RequestParam String search) {
        return service.filterByStatusAndKeyword(status, search);
    }

    // API 9: Advanced search
    @GetMapping("/advanced-search")
    public List<Ride> advancedSearch(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String order,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.advancedSearch(search, status, sort, order, page, size);
    }

    // API 14: Rides by date
    @GetMapping("/date/{date}")
    public List<Ride> ridesByDate(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.getRidesByDate(date);
    }
}
