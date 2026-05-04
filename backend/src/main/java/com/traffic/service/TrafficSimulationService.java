package com.traffic.service;

import com.traffic.model.TrafficData;
import com.traffic.repository.TrafficDataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
public class TrafficSimulationService {

    private static final Logger logger = LoggerFactory.getLogger(TrafficSimulationService.class);
    private final TrafficDataRepository repository;
    private final AlertService alertService;
    private final Random random = new Random();

    // Enhanced locations with state tracking for Random Walk algorithm
    private final List<LocationState> locations = Arrays.asList(
            new LocationState("Downtown Intersection", 40.7128, -74.0060, 40),
            new LocationState("Highway 1 Exit", 40.7306, -73.9866, 60),
            new LocationState("Main Street", 40.7589, -73.9851, 35),
            new LocationState("Airport Road", 40.6413, -73.7781, 50),
            new LocationState("Central Bridge", 40.7003, -73.9897, 45) // Added one more for visual balance
    );

    public TrafficSimulationService(TrafficDataRepository repository, AlertService alertService) {
        this.repository = repository;
        this.alertService = alertService;
    }

    // Run every 5 seconds to simulate real-time updates across ALL locations
    @Scheduled(fixedRate = 5000)
    public void generateTrafficData() {
        LocalDateTime now = LocalDateTime.now();

        for (LocationState loc : locations) {
            // Random Walk: Change vehicle count by -10 to +10 vehicles from previous state
            int change = random.nextInt(21) - 10; 
            loc.currentVehicleCount += change;

            // Enforce bounds (e.g., minimum 10, maximum 160)
            if (loc.currentVehicleCount < 10) loc.currentVehicleCount = 10;
            if (loc.currentVehicleCount > 160) loc.currentVehicleCount = 160;

            String status;
            if (loc.currentVehicleCount < 70) {
                status = "NORMAL";
            } else if (loc.currentVehicleCount < 100) {
                status = "MEDIUM";
            } else if (loc.currentVehicleCount < 130) {
                status = "HIGH";
            } else {
                status = "CRITICAL";
            }

            TrafficData data = new TrafficData(
                    loc.name,
                    loc.latitude,
                    loc.longitude,
                    loc.currentVehicleCount,
                    status,
                    now
            );

            repository.save(data);
            logger.debug("Generated Traffic Data: {} - Status: {} ({} vehicles/min)", 
                    loc.name, status, loc.currentVehicleCount);
            
            // Process through AlertService for enhanced alert logic
            alertService.processTrafficData(loc.name, loc.latitude, loc.longitude, loc.currentVehicleCount, status);
        }
        
        logger.info("Processed realistic traffic update for {} locations.", locations.size());
    }

    // Helper class to maintain state across simulation ticks
    private static class LocationState {
        String name;
        double latitude;
        double longitude;
        int currentVehicleCount;

        LocationState(String name, double latitude, double longitude, int initialCount) {
            this.name = name;
            this.latitude = latitude;
            this.longitude = longitude;
            this.currentVehicleCount = initialCount;
        }
    }
}
