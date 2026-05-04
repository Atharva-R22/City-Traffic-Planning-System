package com.traffic.service;

import com.traffic.model.Alert;
import com.traffic.model.Alert.AlertLevel;
import com.traffic.repository.AlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for managing traffic alerts with enhanced logic including
 * aggregation, deduplication, and persistence.
 */
@Service
public class AlertService {

    private static final Logger logger = LoggerFactory.getLogger(AlertService.class);
    private static final int ALERT_DEDUPLICATION_WINDOW_MINUTES = 10;
    
    private final AlertRepository alertRepository;
    private final KafkaProducerService kafkaProducerService;

    public AlertService(AlertRepository alertRepository, KafkaProducerService kafkaProducerService) {
        this.alertRepository = alertRepository;
        this.kafkaProducerService = kafkaProducerService;
    }

    /**
     * Process traffic data and generate alerts if necessary.
     * Includes deduplication logic to avoid spam alerts.
     */
    public void processTrafficData(String locationName, double latitude, double longitude, 
                                 int vehicleCount, String trafficStatus) {
        
        AlertLevel alertLevel = determineAlertLevel(vehicleCount, trafficStatus);
        
        // Only generate alerts for MEDIUM level and above
        if (alertLevel == AlertLevel.LOW) {
            return;
        }

        // Check for deduplication - don't create multiple alerts for same location within window
        if (shouldSkipAlert(locationName, alertLevel)) {
            logger.debug("Skipping duplicate alert for location: {} with level: {}", locationName, alertLevel);
            return;
        }

        // Create and save alert
        Alert alert = createAlert(locationName, latitude, longitude, vehicleCount, trafficStatus, alertLevel);
        Alert savedAlert = alertRepository.save(alert);
        
        logger.info("🚨 Alert Created: {} - {} (ID: {})", locationName, alertLevel, savedAlert.getId());
        
        // Send to Kafka for real-time processing
        kafkaProducerService.sendTrafficAlert(locationName, trafficStatus, vehicleCount, latitude, longitude);
        
        // Additional actions for critical alerts
        if (alertLevel == AlertLevel.CRITICAL) {
            handleCriticalAlert(savedAlert);
        }
    }

    /**
     * Determine alert level based on vehicle count and traffic status
     */
    private AlertLevel determineAlertLevel(int vehicleCount, String trafficStatus) {
        if (vehicleCount >= 130 || "CRITICAL".equals(trafficStatus)) {
            return AlertLevel.CRITICAL;
        } else if (vehicleCount >= 100 || "CONGESTION".equals(trafficStatus)) {
            return AlertLevel.HIGH;
        } else if (vehicleCount >= 70 || "HEAVY".equals(trafficStatus)) {
            return AlertLevel.MEDIUM;
        } else {
            return AlertLevel.LOW;
        }
    }

    /**
     * Check if alert should be skipped due to deduplication rules
     */
    private boolean shouldSkipAlert(String locationName, AlertLevel alertLevel) {
        LocalDateTime deduplicationWindow = LocalDateTime.now().minusMinutes(ALERT_DEDUPLICATION_WINDOW_MINUTES);
        
        long existingAlerts = alertRepository.countUnresolvedAlertsForLocationSince(locationName, deduplicationWindow);
        
        // Skip if there's already an unresolved alert for the same location within the window
        // unless this is a higher severity alert
        if (existingAlerts > 0) {
            List<Alert> recentAlerts = alertRepository.findByLocationNameSince(locationName, deduplicationWindow);
            for (Alert existingAlert : recentAlerts) {
                if (!existingAlert.isResolved() && existingAlert.getAlertLevel().ordinal() >= alertLevel.ordinal()) {
                    return true;
                }
            }
        }
        
        return false;
    }

    /**
     * Create a new alert with appropriate message
     */
    private Alert createAlert(String locationName, double latitude, double longitude, 
                            int vehicleCount, String trafficStatus, AlertLevel alertLevel) {
        
        String message = generateAlertMessage(locationName, vehicleCount, alertLevel);
        
        return new Alert(locationName, latitude, longitude, vehicleCount, trafficStatus, alertLevel, message);
    }

    /**
     * Generate human-readable alert message
     */
    private String generateAlertMessage(String locationName, int vehicleCount, AlertLevel alertLevel) {
        switch (alertLevel) {
            case CRITICAL:
                return String.format("CRITICAL: Severe traffic congestion at %s with %d vehicles/min. Immediate action required!", 
                                   locationName, vehicleCount);
            case HIGH:
                return String.format("HIGH: Traffic congestion detected at %s with %d vehicles/min. Traffic control advised.", 
                                   locationName, vehicleCount);
            case MEDIUM:
                return String.format("MEDIUM: Heavy traffic flow at %s with %d vehicles/min. Monitor situation.", 
                                   locationName, vehicleCount);
            default:
                return String.format("Traffic update for %s: %d vehicles/min.", locationName, vehicleCount);
        }
    }

    /**
     * Handle critical alerts with additional actions
     */
    private void handleCriticalAlert(Alert alert) {
        logger.warn("🚨🚨 CRITICAL ALERT HANDLER: {}", alert.getMessage());
        
        // In a real system, this would trigger:
        // - Emergency service notifications
        // - Traffic light override
        // - Public broadcast systems
        // - SMS alerts to traffic management
        
        kafkaProducerService.sendSystemStatus("CRITICAL_ALERT: " + alert.getLocationName() + " - " + alert.getMessage());
    }

    // Repository query methods for controllers
    public List<Alert> getRecentAlerts(int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        return alertRepository.findByTimestampAfterOrderByTimestampDesc(since);
    }

    public List<Alert> getUnresolvedAlerts() {
        return alertRepository.findByResolvedFalseOrderByTimestampDesc();
    }

    public List<Alert> getActiveCriticalAlerts() {
        return alertRepository.findActiveCriticalAlerts();
    }

    public List<Alert> getLatestAlertsForEachLocation() {
        return alertRepository.findLatestAlertForEachLocation();
    }

    public Map<AlertLevel, Long> getAlertStatistics(int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        List<Object[]> stats = alertRepository.getAlertStatisticsSince(since);
        
        return stats.stream()
                .collect(Collectors.toMap(
                        row -> (AlertLevel) row[0],
                        row -> (Long) row[1]
                ));
    }

    /**
     * Acknowledge an alert
     */
    public Alert acknowledgeAlert(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found: " + alertId));
        
        alert.setAcknowledged(true);
        return alertRepository.save(alert);
    }

    /**
     * Resolve an alert
     */
    public Alert resolveAlert(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found: " + alertId));
        
        alert.setResolved(true);
        return alertRepository.save(alert);
    }

    /**
     * Get alerts by location name
     */
    public List<Alert> getAlertsByLocation(String locationName) {
        return alertRepository.findByLocationNameOrderByTimestampDesc(locationName);
    }

    /**
     * Get alerts by alert level
     */
    public List<Alert> getAlertsByLevel(AlertLevel alertLevel) {
        return alertRepository.findByAlertLevelOrderByTimestampDesc(alertLevel);
    }
}
