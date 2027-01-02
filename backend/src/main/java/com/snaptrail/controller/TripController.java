package com.snaptrail.controller;

import com.snaptrail.dto.trip.BookmarkResponse;
import com.snaptrail.dto.trip.TripRequest;
import com.snaptrail.dto.trip.TripResponse;
import com.snaptrail.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping
    public ResponseEntity<TripResponse> createTrip(
            @Valid @RequestBody TripRequest request,
            Authentication authentication
    ) {
        TripResponse response = tripService.createTrip(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/saved")
    public ResponseEntity<List<TripResponse>> getSavedTrips(Authentication authentication) {
        return ResponseEntity.ok(tripService.getSavedTrips(authentication.getName()));
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<TripResponse> getTripById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        String optionalEmail = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(tripService.getTripById(id, optionalEmail));
    }

    @PutMapping("/{id:\\d+}")
    public ResponseEntity<TripResponse> updateTrip(
            @PathVariable Long id,
            @Valid @RequestBody TripRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(tripService.updateTrip(id, request, authentication.getName()));
    }

    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<Void> deleteTrip(
            @PathVariable Long id,
            Authentication authentication
    ) {
        tripService.deleteTrip(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id:\\d+}/bookmark")
    public ResponseEntity<BookmarkResponse> toggleBookmark(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(tripService.toggleBookmark(id, authentication.getName()));
    }
}
