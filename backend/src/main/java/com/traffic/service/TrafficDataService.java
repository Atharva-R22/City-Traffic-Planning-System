package com.traffic.service;

import com.traffic.model.TrafficData;
import com.traffic.repository.TrafficDataRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrafficDataService {

    private final TrafficDataRepository repository;

    public TrafficDataService(TrafficDataRepository repository) {
        this.repository = repository;
    }

    public List<TrafficData> getAllData() {
        return repository.findAll();
    }

    public List<TrafficData> getLatestData() {
        return repository.findTop50ByOrderByIdDesc();
    }
}
