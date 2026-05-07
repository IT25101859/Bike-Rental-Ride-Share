package com.Ride_management.controller;

import com.BikeRentalMngSys.dto.RideDTO;
import com.BikeRentalMngSys.dto.RideHistoryDTO;
import com.BikeRentalMngSys.dto.SeatAvailabilityDTO;
import com.BikeRentalMngSys.service.RideService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rides")
@CrossOrigin(origins = "*")
public class RideController {

    @Autowired
    private RideService rideService;

    // ── Store ride details ──────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<RideDTO> createRide(@RequestBody RideDTO rideDTO) {
        RideDTO created = rideService.createRide(rideDTO);
        return ResponseEntity.ok(created);
    }

    // ── Get rides ───────────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<RideDTO>> getAllRides() {
        return ResponseEntity.ok(rideService.getAllRides());
    }

    @GetMapping("/{rideId}")
    public ResponseEntity<RideDTO> getRideById(@PathVariable Long rideId) {
        RideDTO ride = rideService.getRideById(rideId);
        return ride != null ? ResponseEntity.ok(ride) : ResponseEntity.notFound().build();
    }

    @GetMapping("/available")
    public ResponseEntity<List<RideDTO>> getAvailableRides() {
        return ResponseEntity.ok(rideService.getAvailableRides());
    }

    @GetMapping("/by-date")
    public ResponseEntity<List<RideDTO>> getRidesByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(rideService.getRidesByDate(date));
    }

    @GetMapping("/by-status")
    public ResponseEntity<List<RideDTO>> getRidesByStatus(@RequestParam String status) {
        return ResponseEntity.ok(rideService.getRidesByStatus(status));
    }

    @GetMapping("/search")
    public ResponseEntity<List<RideDTO>> searchRides(
            @RequestParam String startLocation,
            @RequestParam String destination) {
        return ResponseEntity.ok(rideService.searchRides(startLocation, destination));
    }

    // ── Update ride (logs to history automatically) ─────────────────────────────

    @PutMapping("/{rideId}")
    public ResponseEntity<RideDTO> updateRide(@PathVariable Long rideId, @RequestBody RideDTO rideDTO) {
        RideDTO updated = rideService.updateRide(rideId, rideDTO);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @PatchMapping("/{rideId}/cancel")
    public ResponseEntity<String> cancelRide(@PathVariable Long rideId) {
        boolean cancelled = rideService.cancelRide(rideId);
        return cancelled
                ? ResponseEntity.ok("Ride cancelled successfully")
                : ResponseEntity.notFound().build();
    }

    // ── Check seat availability ─────────────────────────────────────────────────

    @GetMapping("/{rideId}/availability")
    public ResponseEntity<SeatAvailabilityDTO> checkSeatAvailability(@PathVariable Long rideId) {
        SeatAvailabilityDTO availability = rideService.checkSeatAvailability(rideId);
        return availability != null ? ResponseEntity.ok(availability) : ResponseEntity.notFound().build();
    }

    @PostMapping("/{rideId}/book")
    public ResponseEntity<String> bookSeat(
            @PathVariable Long rideId,
            @RequestParam(defaultValue = "1") int seats) {
        String result = rideService.bookSeat(rideId, seats);
        if (result.equals("Seat(s) booked successfully")) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.badRequest().body(result);
    }

    // ── Ride history ────────────────────────────────────────────────────────────

    @GetMapping("/{rideId}/history")
    public ResponseEntity<List<RideHistoryDTO>> getRideHistory(@PathVariable Long rideId) {
        return ResponseEntity.ok(rideService.getRideHistory(rideId));
    }
}
