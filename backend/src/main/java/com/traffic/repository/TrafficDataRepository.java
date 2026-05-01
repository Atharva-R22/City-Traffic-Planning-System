package com.traffic.repository;

import com.traffic.model.TrafficData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for database operations on TrafficData.
 * Spring Data JPA provides basic CRUD operations automatically.
 */
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface TrafficDataRepository extends JpaRepository<TrafficData, Long> {
    
    // Fetch top N recent traffic records
    List<TrafficData> findTop50ByOrderByIdDesc();

    // Fetch traffic data after a certain timestamp
    List<TrafficData> findByTimestampAfter(LocalDateTime timestamp);

    // Fetch distinct locations
    @Query("SELECT DISTINCT t.locationName FROM TrafficData t")
    List<String> findDistinctLocationNames();

    // Fetch latest reading for a specific location
    TrafficData findFirstByLocationNameOrderByTimestampDesc(String locationName);
}
