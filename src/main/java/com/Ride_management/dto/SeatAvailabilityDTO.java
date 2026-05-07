package com.Ride_management.dto;

public class SeatAvailabilityDTO {

    private Long rideId;
    private String startLocation;
    private String destinationLocation;
    private int totalSeats;
    private int availableSeats;
    private int bookedSeats;
    private boolean available;

    public SeatAvailabilityDTO() {}

    public SeatAvailabilityDTO(Long rideId, String startLocation, String destinationLocation,
                               int totalSeats, int availableSeats) {
        this.rideId = rideId;
        this.startLocation = startLocation;
        this.destinationLocation = destinationLocation;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.bookedSeats = totalSeats - availableSeats;
        this.available = availableSeats > 0;
    }

    public Long getRideId() { return rideId; }
    public void setRideId(Long rideId) { this.rideId = rideId; }

    public String getStartLocation() { return startLocation; }
    public void setStartLocation(String startLocation) { this.startLocation = startLocation; }

    public String getDestinationLocation() { return destinationLocation; }
    public void setDestinationLocation(String destinationLocation) { this.destinationLocation = destinationLocation; }

    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }

    public int getBookedSeats() { return bookedSeats; }
    public void setBookedSeats(int bookedSeats) { this.bookedSeats = bookedSeats; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
