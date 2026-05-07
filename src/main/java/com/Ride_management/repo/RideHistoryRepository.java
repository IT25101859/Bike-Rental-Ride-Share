package com.Ride_management.repo;

import com.Ride_management.model.RideHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RideHistoryRepository extends JpaRepository<RideHistory, Long> {

    List<RideHistory> findByRideIdOrderByTimestampDesc(Long rideId);
}
