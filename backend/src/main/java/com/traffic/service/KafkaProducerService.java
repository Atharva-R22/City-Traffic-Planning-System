package com.traffic.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Kafka Producer Service for sending traffic alerts
 */
@Service
public class KafkaProducerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);
    private static final String TOPIC = "traffic-alerts";
    
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Send traffic alert to Kafka topic
     * @param locationName Name of the location
     * @param status Traffic status (CONGESTION, HEAVY, etc.)
     * @param vehicleCount Number of vehicles
     * @param latitude Location latitude
     * @param longitude Location longitude
     */
    public void sendTrafficAlert(String locationName, String status, int vehicleCount, 
                                double latitude, double longitude) {
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        
        // Create alert message
        String alertMessage = String.format(
            "{\"timestamp\":\"%s\",\"location\":\"%s\",\"status\":\"%s\",\"vehicleCount\":%d,\"coordinates\":{\"lat\":%f,\"lng\":%f},\"alertLevel\":\"%s\"}",
            timestamp, locationName, status, vehicleCount, latitude, longitude, determineAlertLevel(status)
        );

        try {
            kafkaTemplate.send(TOPIC, locationName, alertMessage);
            logger.info("🚨 Traffic Alert Sent: {} - {} ({} vehicles)", locationName, status, vehicleCount);
        } catch (Exception e) {
            logger.error("Failed to send traffic alert for location: {}", locationName, e);
        }
    }

    /**
     * Determine alert level based on traffic status
     */
    private String determineAlertLevel(String status) {
        switch (status) {
            case "CONGESTION":
                return "HIGH";
            case "HEAVY":
                return "MEDIUM";
            case "NORMAL":
                return "LOW";
            default:
                return "UNKNOWN";
        }
    }

    /**
     * Send system status message
     */
    public void sendSystemStatus(String message) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String statusMessage = String.format(
            "{\"timestamp\":\"%s\",\"type\":\"SYSTEM_STATUS\",\"message\":\"%s\"}",
            timestamp, message
        );

        try {
            kafkaTemplate.send(TOPIC, "system", statusMessage);
            logger.info("System Status Sent: {}", message);
        } catch (Exception e) {
            logger.error("Failed to send system status", e);
        }
    }
}
