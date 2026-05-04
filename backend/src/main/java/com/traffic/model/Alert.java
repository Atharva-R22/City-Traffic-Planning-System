package com.traffic.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDateTime;

/**
 * Entity class representing traffic alerts for persistent storage.
 */
@Entity
@Table(name = "alerts")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String locationName;
    private double latitude;
    private double longitude;
    private int vehicleCount;
    private String trafficStatus;
    
    @Enumerated(EnumType.STRING)
    private AlertLevel alertLevel;
    
    private String message;
    private LocalDateTime timestamp;
    private boolean acknowledged;
    private boolean resolved;
    private LocalDateTime resolvedAt;

    // Alert levels enumeration
    public enum AlertLevel {
        LOW("Normal Traffic"),
        MEDIUM("Heavy Traffic"),
        HIGH("Traffic Congestion"),
        CRITICAL("Severe Congestion");

        private final String description;

        AlertLevel(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // Constructors
    public Alert() {}

    public Alert(String locationName, double latitude, double longitude, 
                int vehicleCount, String trafficStatus, AlertLevel alertLevel, String message) {
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.vehicleCount = vehicleCount;
        this.trafficStatus = trafficStatus;
        this.alertLevel = alertLevel;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.acknowledged = false;
        this.resolved = false;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public int getVehicleCount() {
        return vehicleCount;
    }

    public void setVehicleCount(int vehicleCount) {
        this.vehicleCount = vehicleCount;
    }

    public String getTrafficStatus() {
        return trafficStatus;
    }

    public void setTrafficStatus(String trafficStatus) {
        this.trafficStatus = trafficStatus;
    }

    public AlertLevel getAlertLevel() {
        return alertLevel;
    }

    public void setAlertLevel(AlertLevel alertLevel) {
        this.alertLevel = alertLevel;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isAcknowledged() {
        return acknowledged;
    }

    public void setAcknowledged(boolean acknowledged) {
        this.acknowledged = acknowledged;
    }

    public boolean isResolved() {
        return resolved;
    }

    public void setResolved(boolean resolved) {
        this.resolved = resolved;
        if (resolved && resolvedAt == null) {
            resolvedAt = LocalDateTime.now();
        }
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
