package com.traffic.repository;

import com.traffic.model.Alert;
import com.traffic.model.Alert.AlertLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for database operations on Alert entities.
 */
@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    
    // Find recent alerts (last 24 hours)
    List<Alert> findByTimestampAfterOrderByTimestampDesc(LocalDateTime timestamp);
    
    // Find alerts by location
    List<Alert> findByLocationNameOrderByTimestampDesc(String locationName);
    
    // Find alerts by alert level
    List<Alert> findByAlertLevelOrderByTimestampDesc(AlertLevel alertLevel);
    
    // Find unresolved alerts
    List<Alert> findByResolvedFalseOrderByTimestampDesc();
    
    // Find unacknowledged alerts
    List<Alert> findByAcknowledgedFalseOrderByTimestampDesc();
    
    // Find alerts by location within time range
    @Query("SELECT a FROM Alert a WHERE a.locationName = :locationName AND a.timestamp >= :since ORDER BY a.timestamp DESC")
    List<Alert> findByLocationNameSince(@Param("locationName") String locationName, @Param("since") LocalDateTime since);
    
    // Count alerts by level in last 24 hours
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.alertLevel = :level AND a.timestamp >= :since")
    long countByAlertLevelSince(@Param("level") AlertLevel level, @Param("since") LocalDateTime since);
    
    // Find latest alert for each location
    @Query("SELECT a FROM Alert a WHERE a.id IN " +
           "(SELECT MAX(a2.id) FROM Alert a2 GROUP BY a2.locationName) " +
           "ORDER BY a.timestamp DESC")
    List<Alert> findLatestAlertForEachLocation();
    
    // Find critical alerts (HIGH or CRITICAL) that are not resolved
    @Query("SELECT a FROM Alert a WHERE a.alertLevel IN ('HIGH', 'CRITICAL') AND a.resolved = false ORDER BY a.timestamp DESC")
    List<Alert> findActiveCriticalAlerts();
    
    // Get alert statistics for the last 24 hours
    @Query("SELECT a.alertLevel, COUNT(a) FROM Alert a WHERE a.timestamp >= :since GROUP BY a.alertLevel")
    List<Object[]> getAlertStatisticsSince(@Param("since") LocalDateTime since);
    
    // Check if there's an unresolved alert for the same location in the last 10 minutes
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.locationName = :locationName AND a.resolved = false AND a.timestamp >= :since")
    long countUnresolvedAlertsForLocationSince(@Param("locationName") String locationName, @Param("since") LocalDateTime since);
}
