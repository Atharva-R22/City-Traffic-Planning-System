package com.traffic.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Kafka Consumer Service for handling traffic alerts
 */
@Service
public class KafkaConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);

    /**
     * Listen to traffic alerts topic and process them
     * This method will be called automatically when new messages arrive
     */
    @KafkaListener(topics = "traffic-alerts", groupId = "traffic-platform-group")
    public void handleTrafficAlert(String message) {
        try {
            logger.info("📥 Received Traffic Alert: {}", message);
            
            // Parse and process the alert
            processAlert(message);
            
        } catch (Exception e) {
            logger.error("Error processing traffic alert: {}", message, e);
        }
    }

    /**
     * Process the received alert message
     * In a real system, this would trigger actions like:
     * - Sending notifications to traffic control
     * - Adjusting traffic light timings
     * - Dispatching emergency services
     */
    private void processAlert(String alertMessage) {
        // Simple parsing for demonstration
        if (alertMessage.contains("CONGESTION")) {
            logger.warn("🚨 HIGH PRIORITY: Traffic congestion detected!");
            logger.info("🚦 Action: Suggesting traffic light adjustment...");
            logger.info("📱 Action: Notifying traffic control room...");
            logger.info("🚌 Action: Alerting public transport dispatch...");
        } else if (alertMessage.contains("HEAVY")) {
            logger.info("⚠️ MEDIUM PRIORITY: Heavy traffic flow detected");
            logger.info("🚦 Action: Monitoring for potential congestion...");
        } else {
            logger.info("ℹ️ LOW PRIORITY: Normal traffic conditions");
        }

        // In a real implementation, you would:
        // 1. Store alerts in a separate alerts table
        // 2. Send SMS/email notifications
        // 3. Integrate with traffic management systems
        // 4. Update real-time dashboards
        logger.info("✅ Alert processed successfully");
    }

    /**
     * Alternative listener for system status messages
     */
    @KafkaListener(topics = "traffic-alerts", groupId = "system-monitor-group")
    public void handleSystemStatus(String message) {
        if (message.contains("SYSTEM_STATUS")) {
            logger.info("🔧 System Status Update: {}", message);
        }
    }
}
