package com.traffic.service;

import com.traffic.model.TrafficData;
import com.traffic.repository.TrafficDataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
public class TrafficSimulationService {

    private static final Logger logger = LoggerFactory.getLogger(TrafficSimulationService.class);
    private final TrafficDataRepository repository;
    private final Random random = new Random();

    // List of dummy locations for the simulation
    private final List<Location> locations = Arrays.asList(
            new Location("Downtown Intersection", 40.7128, -74.0060),
            new Location("Highway 1 Exit", 40.7306, -73.9866),
            new Location("Main Street", 40.7589, -73.9851),
            new Location("Airport Road", 40.6413, -73.7781)
    );

    public TrafficSimulationService(TrafficDataRepository repository) {
        this.repository = repository;
    }

    // Run every 5 seconds
    @Scheduled(fixedRate = 5000)
    public void generateTrafficData() {
        Location loc = locations.get(random.nextInt(locations.size()));
        
        // Generate random vehicle count between 10 and 150
        int vehicleCount = 10 + random.nextInt(141);
        
        String status;
        if (vehicleCount < 50) {
            status = "NORMAL";
        } else if (vehicleCount < 100) {
            status = "HEAVY";
        } else {
            status = "CONGESTION";
        }

        TrafficData data = new TrafficData(
                loc.name,
                loc.latitude,
                loc.longitude,
                vehicleCount,
                status,
                java.time.LocalDateTime.now()
        );

        repository.save(data);
        logger.info("Generated Traffic Data: {} - Status: {} ({} vehicles/min)", 
                loc.name, status, vehicleCount);
    }

    // Simple helper class for locations
    private static class Location {
        String name;
        double latitude;
        double longitude;

        Location(String name, double latitude, double longitude) {
            this.name = name;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }
}
