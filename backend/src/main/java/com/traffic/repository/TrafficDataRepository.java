package com.traffic.repository;

import com.traffic.model.TrafficData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for database operations on TrafficData.
 * Spring Data JPA provides basic CRUD operations automatically.
 */
import java.util.List;

@Repository
public interface TrafficDataRepository extends JpaRepository<TrafficData, Long> {
    
    // Fetch top N recent traffic records
    List<TrafficData> findTop50ByOrderByIdDesc();
}
