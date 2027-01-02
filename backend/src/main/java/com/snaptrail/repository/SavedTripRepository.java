package com.snaptrail.repository;

import com.snaptrail.entity.SavedTrip;
import com.snaptrail.entity.SavedTripId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavedTripRepository extends JpaRepository<SavedTrip, SavedTripId> {

    List<SavedTrip> findByUserIdOrderBySavedAtDesc(Long userId);

    void deleteByTripId(Long tripId);
}
