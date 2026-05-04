package com.traffic.controller;

import com.traffic.model.Alert;
import com.traffic.service.AlertService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for managing traffic alerts.
 */
@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "*")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Get all recent alerts (last 24 hours by default)
     */
    @GetMapping
    public List<Alert> getRecentAlerts(@RequestParam(defaultValue = "24") int hours) {
        return alertService.getRecentAlerts(hours);
    }

    /**
     * Get all unresolved alerts
     */
    @GetMapping("/unresolved")
    public List<Alert> getUnresolvedAlerts() {
        return alertService.getUnresolvedAlerts();
    }

    /**
     * Get active critical alerts (HIGH or CRITICAL level, not resolved)
     */
    @GetMapping("/critical")
    public List<Alert> getActiveCriticalAlerts() {
        return alertService.getActiveCriticalAlerts();
    }

    /**
     * Get latest alert for each location
     */
    @GetMapping("/latest-per-location")
    public List<Alert> getLatestAlertsForEachLocation() {
        return alertService.getLatestAlertsForEachLocation();
    }

    /**
     * Get alert statistics for the last N hours
     */
    @GetMapping("/statistics")
    public Map<Alert.AlertLevel, Long> getAlertStatistics(@RequestParam(defaultValue = "24") int hours) {
        return alertService.getAlertStatistics(hours);
    }

    /**
     * Acknowledge an alert
     */
    @PostMapping("/{alertId}/acknowledge")
    public Alert acknowledgeAlert(@PathVariable Long alertId) {
        return alertService.acknowledgeAlert(alertId);
    }

    /**
     * Resolve an alert
     */
    @PostMapping("/{alertId}/resolve")
    public Alert resolveAlert(@PathVariable Long alertId) {
        return alertService.resolveAlert(alertId);
    }

    /**
     * Get alerts by location
     */
    @GetMapping("/location/{locationName}")
    public List<Alert> getAlertsByLocation(@PathVariable String locationName) {
        return alertService.getAlertsByLocation(locationName);
    }

    /**
     * Get alerts by severity level
     */
    @GetMapping("/level/{alertLevel}")
    public List<Alert> getAlertsByLevel(@PathVariable Alert.AlertLevel alertLevel) {
        return alertService.getAlertsByLevel(alertLevel);
    }
}
