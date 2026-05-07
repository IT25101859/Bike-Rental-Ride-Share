package com.Ride_management.repo;

import com.Ride_management.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {

    List<Ride> findByStatus(String status);

    List<Ride> findByRideDate(LocalDate rideDate);

    List<Ride> findByAvailableSeatsGreaterThan(int seats);

    List<Ride> findByStartLocationContainingIgnoreCaseAndDestinationLocationContainingIgnoreCase(
            String startLocation, String destinationLocation);

    List<Ride> findByDriverId(Long driverId);
}
