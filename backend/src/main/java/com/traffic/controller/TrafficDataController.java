package com.traffic.controller;

import com.traffic.model.TrafficData;
import com.traffic.service.TrafficDataService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/traffic")
@CrossOrigin(origins = "*") // Allows the frontend to call this API
public class TrafficDataController {

    private final TrafficDataService trafficDataService;

    public TrafficDataController(TrafficDataService trafficDataService) {
        this.trafficDataService = trafficDataService;
    }

    @GetMapping
    public List<TrafficData> getAllTrafficData() {
        return trafficDataService.getAllData();
    }

    @GetMapping("/latest")
    public List<TrafficData> getLatestTrafficData() {
        return trafficDataService.getLatestData();
    }
}
