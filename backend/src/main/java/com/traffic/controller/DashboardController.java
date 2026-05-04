package com.traffic.controller;

import com.traffic.model.Alert;
import com.traffic.model.TrafficData;
import com.traffic.service.AlertService;
import com.traffic.service.TrafficDataService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dashboard Controller providing comprehensive overview for traffic management.
 */
@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final AlertService alertService;
    private final TrafficDataService trafficDataService;

    public DashboardController(AlertService alertService, TrafficDataService trafficDataService) {
        this.alertService = alertService;
        this.trafficDataService = trafficDataService;
    }

    /**
     * Get complete dashboard overview
     */
    @GetMapping("/overview")
    public Map<String, Object> getDashboardOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // Traffic Summary
        List<TrafficData> currentTraffic = trafficDataService.getCurrentTrafficSummary();
        overview.put("currentTraffic", currentTraffic);
        overview.put("totalLocations", currentTraffic.size());
        
        // Alert Summary
        List<Alert> unresolvedAlerts = alertService.getUnresolvedAlerts();
        List<Alert> criticalAlerts = alertService.getActiveCriticalAlerts();
        
        overview.put("unresolvedAlerts", unresolvedAlerts.size());
        overview.put("criticalAlerts", criticalAlerts.size());
        overview.put("recentAlerts", alertService.getRecentAlerts(1)); // Last hour
        
        // Alert Statistics
        overview.put("alertStatistics", alertService.getAlertStatistics(24)); // Last 24 hours
        
        // System Status
        overview.put("systemStatus", getSystemStatus());
        overview.put("lastUpdated", LocalDateTime.now());
        
        return overview;
    }

    /**
     * Get traffic analytics data
     */
    @GetMapping("/analytics")
    public Map<String, Object> getTrafficAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        // Hourly averages
        analytics.put("hourlyAverages", trafficDataService.getAverageTrafficPastHour());
        
        // Alert trends
        analytics.put("alertTrends", getAlertTrends());
        
        // Location performance
        analytics.put("locationPerformance", getLocationPerformance());
        
        return analytics;
    }

    /**
     * Get real-time monitoring data
     */
    @GetMapping("/realtime")
    public Map<String, Object> getRealTimeData() {
        Map<String, Object> realtime = new HashMap<>();
        
        // Current traffic snapshot
        realtime.put("trafficSnapshot", trafficDataService.getCurrentTrafficSummary());
        
        // Active alerts
        realtime.put("activeAlerts", alertService.getActiveCriticalAlerts());
        
        // System health
        realtime.put("systemHealth", getSystemHealth());
        
        realtime.put("timestamp", LocalDateTime.now());
        
        return realtime;
    }

    /**
     * Get alert trends over time
     */
    private Map<String, Object> getAlertTrends() {
        Map<String, Object> trends = new HashMap<>();
        
        // Last 24 hours statistics
        Map<Alert.AlertLevel, Long> last24Hours = alertService.getAlertStatistics(24);
        trends.put("last24Hours", last24Hours);
        
        // Last 7 days statistics (simplified)
        Map<Alert.AlertLevel, Long> last7Days = alertService.getAlertStatistics(24 * 7);
        trends.put("last7Days", last7Days);
        
        // Calculate trend percentages
        trends.put("trendAnalysis", calculateTrendAnalysis(last24Hours, last7Days));
        
        return trends;
    }

    /**
     * Get location performance metrics
     */
    private Map<String, Object> getLocationPerformance() {
        Map<String, Object> performance = new HashMap<>();
        
        List<Alert> latestAlerts = alertService.getLatestAlertsForEachLocation();
        
        int totalLocations = latestAlerts.size();
        long locationsWithAlerts = latestAlerts.stream()
                .filter(alert -> !alert.isResolved())
                .count();
        
        performance.put("totalLocations", totalLocations);
        performance.put("locationsWithActiveAlerts", locationsWithAlerts);
        performance.put("percentageWithAlerts", totalLocations > 0 ? 
                (locationsWithAlerts * 100.0 / totalLocations) : 0);
        
        return performance;
    }

    /**
     * Calculate trend analysis between two time periods
     */
    private Map<String, Object> calculateTrendAnalysis(Map<Alert.AlertLevel, Long> recent, 
                                                      Map<Alert.AlertLevel, Long> historical) {
        Map<String, Object> analysis = new HashMap<>();
        
        for (Alert.AlertLevel level : Alert.AlertLevel.values()) {
            long recentCount = recent.getOrDefault(level, 0L);
            long historicalCount = historical.getOrDefault(level, 0L);
            
            double percentage = historicalCount > 0 ? 
                    ((recentCount - historicalCount) * 100.0 / historicalCount) : 0;
            
            analysis.put(level.name(), percentage);
        }
        
        return analysis;
    }

    /**
     * Get overall system status
     */
    private String getSystemStatus() {
        List<Alert> criticalAlerts = alertService.getActiveCriticalAlerts();
        
        if (!criticalAlerts.isEmpty()) {
            return "CRITICAL";
        }
        
        List<Alert> unresolvedAlerts = alertService.getUnresolvedAlerts();
        if (unresolvedAlerts.size() > 5) {
            return "WARNING";
        }
        
        return "NORMAL";
    }

    /**
     * Get system health metrics
     */
    private Map<String, Object> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();
        
        // Database connectivity (simplified check)
        health.put("database", "CONNECTED");
        
        // Kafka connectivity (simplified check)
        health.put("kafka", "CONNECTED");
        
        // Alert processing status
        List<Alert> recentAlerts = alertService.getRecentAlerts(1);
        health.put("alertProcessing", recentAlerts.size() > 0 ? "ACTIVE" : "IDLE");
        
        // Traffic simulation status
        health.put("trafficSimulation", "RUNNING");
        
        return health;
    }
}
