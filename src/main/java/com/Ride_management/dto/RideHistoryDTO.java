package com.Ride_management.dto;

import java.time.LocalDateTime;

public class RideHistoryDTO {

    private Long historyId;
    private Long rideId;
    private String action;
    private String changeDetails;
    private LocalDateTime timestamp;

    public RideHistoryDTO() {}

    public Long getHistoryId() { return historyId; }
    public void setHistoryId(Long historyId) { this.historyId = historyId; }

    public Long getRideId() { return rideId; }
    public void setRideId(Long rideId) { this.rideId = rideId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getChangeDetails() { return changeDetails; }
    public void setChangeDetails(String changeDetails) { this.changeDetails = changeDetails; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
