package com.traffic.service;

import com.traffic.model.TrafficData;
import com.traffic.repository.TrafficDataRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.util.ArrayList;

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

    public List<TrafficData> getCurrentTrafficSummary() {
        List<String> locations = repository.findDistinctLocationNames();
        List<TrafficData> summary = new ArrayList<>();
        for (String loc : locations) {
            TrafficData data = repository.findFirstByLocationNameOrderByTimestampDesc(loc);
            if (data != null) {
                summary.add(data);
            }
        }
        return summary;
    }

    public Map<String, Double> getAverageTrafficPastHour() {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        List<TrafficData> recentData = repository.findByTimestampAfter(oneHourAgo);
        
        return recentData.stream()
                .collect(Collectors.groupingBy(
                        TrafficData::getLocationName,
                        Collectors.averagingInt(TrafficData::getVehicleCount)
                ));
    }
}
