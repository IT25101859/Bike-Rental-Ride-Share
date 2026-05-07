package com.Ride_management.service;

import com.BikeRentalMngSys.dto.RideDTO;
import com.BikeRentalMngSys.dto.RideHistoryDTO;
import com.BikeRentalMngSys.dto.SeatAvailabilityDTO;
import com.BikeRentalMngSys.model.Ride;
import com.BikeRentalMngSys.model.RideHistory;
import com.BikeRentalMngSys.model.RideStatus;
import com.BikeRentalMngSys.repo.RideHistoryRepository;
import com.BikeRentalMngSys.repo.RideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private RideHistoryRepository rideHistoryRepository;

    // ── Store ride details ──────────────────────────────────────────────────────

    @Transactional
    public RideDTO createRide(RideDTO dto) {
        Ride ride = new Ride();
        ride.setStartLocation(dto.getStartLocation());
        ride.setDestinationLocation(dto.getDestinationLocation());
        ride.setRideDate(dto.getRideDate());
        ride.setTotalSeats(dto.getTotalSeats());
        ride.setAvailableSeats(dto.getTotalSeats());
        ride.setDriverId(dto.getDriverId());
        ride.setStatus(RideStatus.SCHEDULED);

        Ride saved = rideRepository.save(ride);

        logHistory(saved.getRideId(), "CREATED",
                "Ride created: " + saved.getStartLocation() + " to " + saved.getDestinationLocation()
                + " on " + saved.getRideDate() + ", seats: " + saved.getTotalSeats());

        return toDTO(saved);
    }

    public RideDTO getRideById(Long rideId) {
        Optional<Ride> opt = rideRepository.findById(rideId);
        return opt.map(this::toDTO).orElse(null);
    }

    public List<RideDTO> getAllRides() {
        return rideRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<RideDTO> getRidesByDate(LocalDate date) {
        return rideRepository.findByRideDate(date).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<RideDTO> getRidesByStatus(String status) {
        return rideRepository.findByStatus(status).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<RideDTO> searchRides(String startLocation, String destination) {
        return rideRepository
                .findByStartLocationContainingIgnoreCaseAndDestinationLocationContainingIgnoreCase(
                        startLocation, destination)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    // ── Update ride + log to ride history ──────────────────────────────────────

    @Transactional
    public RideDTO updateRide(Long rideId, RideDTO dto) {
        Optional<Ride> opt = rideRepository.findById(rideId);
        if (opt.isEmpty()) return null;

        Ride ride = opt.get();
        List<String> changes = new ArrayList<>();

        if (dto.getStartLocation() != null && !dto.getStartLocation().equals(ride.getStartLocation())) {
            changes.add("startLocation: '" + ride.getStartLocation() + "' -> '" + dto.getStartLocation() + "'");
            ride.setStartLocation(dto.getStartLocation());
        }
        if (dto.getDestinationLocation() != null && !dto.getDestinationLocation().equals(ride.getDestinationLocation())) {
            changes.add("destinationLocation: '" + ride.getDestinationLocation() + "' -> '" + dto.getDestinationLocation() + "'");
            ride.setDestinationLocation(dto.getDestinationLocation());
        }
        if (dto.getRideDate() != null && !dto.getRideDate().equals(ride.getRideDate())) {
            changes.add("rideDate: " + ride.getRideDate() + " -> " + dto.getRideDate());
            ride.setRideDate(dto.getRideDate());
        }
        if (dto.getTotalSeats() > 0 && dto.getTotalSeats() != ride.getTotalSeats()) {
            int diff = dto.getTotalSeats() - ride.getTotalSeats();
            changes.add("totalSeats: " + ride.getTotalSeats() + " -> " + dto.getTotalSeats());
            ride.setTotalSeats(dto.getTotalSeats());
            ride.setAvailableSeats(Math.max(0, ride.getAvailableSeats() + diff));
        }
        if (dto.getStatus() != null && !dto.getStatus().equals(ride.getStatus())) {
            changes.add("status: " + ride.getStatus() + " -> " + dto.getStatus());
            ride.setStatus(dto.getStatus());
        }
        if (dto.getDriverId() != null) {
            changes.add("driverId: " + ride.getDriverId() + " -> " + dto.getDriverId());
            ride.setDriverId(dto.getDriverId());
        }

        Ride updated = rideRepository.save(ride);

        if (!changes.isEmpty()) {
            logHistory(rideId, "UPDATED", String.join("; ", changes));
        }

        return toDTO(updated);
    }

    @Transactional
    public boolean cancelRide(Long rideId) {
        Optional<Ride> opt = rideRepository.findById(rideId);
        if (opt.isEmpty()) return false;

        Ride ride = opt.get();
        ride.setStatus(RideStatus.CANCELLED);
        rideRepository.save(ride);

        logHistory(rideId, "CANCELLED", "Ride cancelled");
        return true;
    }

    // ── Check seat availability ─────────────────────────────────────────────────

    public SeatAvailabilityDTO checkSeatAvailability(Long rideId) {
        Optional<Ride> opt = rideRepository.findById(rideId);
        if (opt.isEmpty()) return null;

        Ride ride = opt.get();
        return new SeatAvailabilityDTO(
                ride.getRideId(),
                ride.getStartLocation(),
                ride.getDestinationLocation(),
                ride.getTotalSeats(),
                ride.getAvailableSeats()
        );
    }

    public List<RideDTO> getAvailableRides() {
        return rideRepository.findByAvailableSeatsGreaterThan(0).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public String bookSeat(Long rideId, int seats) {
        Optional<Ride> opt = rideRepository.findById(rideId);
        if (opt.isEmpty()) return "Ride not found";

        Ride ride = opt.get();

        if (!RideStatus.SCHEDULED.equals(ride.getStatus())) {
            return "Ride is not available for booking (status: " + ride.getStatus() + ")";
        }
        if (ride.getAvailableSeats() < seats) {
            return "Only " + ride.getAvailableSeats() + " seat(s) available";
        }

        ride.setAvailableSeats(ride.getAvailableSeats() - seats);
        rideRepository.save(ride);

        logHistory(rideId, "SEAT_BOOKED",
                seats + " seat(s) booked; remaining: " + ride.getAvailableSeats());

        return "Seat(s) booked successfully";
    }

    // ── Ride history ────────────────────────────────────────────────────────────

    public List<RideHistoryDTO> getRideHistory(Long rideId) {
        return rideHistoryRepository.findByRideIdOrderByTimestampDesc(rideId).stream()
                .map(this::toHistoryDTO)
                .collect(Collectors.toList());
    }

    // ── Helpers ─────────────────────────────────────────────────────────────────

    private void logHistory(Long rideId, String action, String details) {
        rideHistoryRepository.save(new RideHistory(rideId, action, details));
    }

    private RideDTO toDTO(Ride ride) {
        RideDTO dto = new RideDTO();
        dto.setRideId(ride.getRideId());
        dto.setStartLocation(ride.getStartLocation());
        dto.setDestinationLocation(ride.getDestinationLocation());
        dto.setRideDate(ride.getRideDate());
        dto.setTotalSeats(ride.getTotalSeats());
        dto.setAvailableSeats(ride.getAvailableSeats());
        dto.setStatus(ride.getStatus());
        dto.setDriverId(ride.getDriverId());
        return dto;
    }

    private RideHistoryDTO toHistoryDTO(RideHistory h) {
        RideHistoryDTO dto = new RideHistoryDTO();
        dto.setHistoryId(h.getHistoryId());
        dto.setRideId(h.getRideId());
        dto.setAction(h.getAction());
        dto.setChangeDetails(h.getChangeDetails());
        dto.setTimestamp(h.getTimestamp());
        return dto;
    }
}
