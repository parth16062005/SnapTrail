package com.snaptrail.service;

import com.snaptrail.dto.trip.BookmarkResponse;
import com.snaptrail.dto.trip.BudgetBreakdownDto;
import com.snaptrail.dto.trip.ChallengeDto;
import com.snaptrail.dto.trip.ItineraryDayDto;
import com.snaptrail.dto.trip.TripRequest;
import com.snaptrail.dto.trip.TripResponse;
import com.snaptrail.entity.BudgetBreakdown;
import com.snaptrail.entity.Challenge;
import com.snaptrail.entity.ItineraryDay;
import com.snaptrail.entity.SavedTrip;
import com.snaptrail.entity.SavedTripId;
import com.snaptrail.entity.Trip;
import com.snaptrail.entity.User;
import com.snaptrail.entity.enums.Severity;
import com.snaptrail.entity.enums.TripStatus;
import com.snaptrail.repository.SavedTripRepository;
import com.snaptrail.repository.TripRepository;
import com.snaptrail.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final SavedTripRepository savedTripRepository;

    @Transactional
    public TripResponse createTrip(TripRequest request, String userEmail) {
        User author = findUserByEmail(userEmail);

        Trip trip = Trip.builder()
                .user(author)
                .title(request.getTitle().trim())
                .destination(request.getDestination().trim())
                .regionOrCountry(request.getRegionOrCountry().trim())
                .days(request.getDays())
                .travelSeason(request.getTravelSeason())
                .groupType(request.getGroupType())
                .totalBudget(resolveTotalBudget(request))
                .currency(resolveCurrency(request.getCurrency()))
                .summary(trimOrNull(request.getSummary()))
                .coverImageUrl(trimOrNull(request.getCoverImageUrl()))
                .status(request.getStatus() != null ? request.getStatus() : TripStatus.PUBLISHED)
                .build();

        // Bidirectional linking: owning side MUST hold reference to parent Trip
        BudgetBreakdown budget = buildBudget(request.getBudgetBreakdown(), trip);
        trip.setBudgetBreakdown(budget);

        attachItineraryDays(request.getItineraryDays(), trip);
        attachChallenges(request.getChallenges(), trip);

        Trip saved = tripRepository.save(trip);
        return toResponse(saved, false);
    }

    @Transactional(readOnly = true)
    public TripResponse getTripById(Long tripId, String optionalUserEmail) {
        Trip trip = findTripOrThrow(tripId);

        boolean bookmarked = false;
        if (optionalUserEmail != null) {
            User viewer = findUserByEmail(optionalUserEmail);
            bookmarked = savedTripRepository.existsById(new SavedTripId(viewer.getId(), trip.getId()));
        }

        return toResponse(trip, bookmarked);
    }

    @Transactional
    public TripResponse updateTrip(Long tripId, TripRequest request, String userEmail) {
        Trip trip = findTripOrThrow(tripId);
        User requester = findUserByEmail(userEmail);
        verifyOwnership(trip, requester);

        trip.setTitle(request.getTitle().trim());
        trip.setDestination(request.getDestination().trim());
        trip.setRegionOrCountry(request.getRegionOrCountry().trim());
        trip.setDays(request.getDays());
        trip.setTravelSeason(request.getTravelSeason());
        trip.setGroupType(request.getGroupType());
        trip.setTotalBudget(resolveTotalBudget(request));
        trip.setCurrency(resolveCurrency(request.getCurrency()));
        trip.setSummary(trimOrNull(request.getSummary()));
        trip.setCoverImageUrl(trimOrNull(request.getCoverImageUrl()));
        if (request.getStatus() != null) {
            trip.setStatus(request.getStatus());
        }

        // Update 1:1 budget row in-place to avoid unique constraint conflict on trip_id
        BudgetBreakdownDto budgetDto = request.getBudgetBreakdown();
        BudgetBreakdown existingBudget = trip.getBudgetBreakdown();
        if (existingBudget == null) {
            trip.setBudgetBreakdown(buildBudget(budgetDto, trip));
        } else {
            existingBudget.setStayCost(budgetDto.getStayCost());
            existingBudget.setTravelCost(budgetDto.getTravelCost());
            existingBudget.setFoodCost(budgetDto.getFoodCost());
            existingBudget.setActivitiesCost(budgetDto.getActivitiesCost());
            existingBudget.setMiscCost(budgetDto.getMiscCost());
        }

        // Replace child lists cleanly (orphanRemoval deletes removed rows)
        trip.getItineraryDays().clear();
        attachItineraryDays(request.getItineraryDays(), trip);

        trip.getChallenges().clear();
        attachChallenges(request.getChallenges(), trip);

        Trip updated = tripRepository.save(trip);
        boolean bookmarked = savedTripRepository.existsById(new SavedTripId(requester.getId(), updated.getId()));
        return toResponse(updated, bookmarked);
    }

    @Transactional
    public void deleteTrip(Long tripId, String userEmail) {
        Trip trip = findTripOrThrow(tripId);
        User requester = findUserByEmail(userEmail);
        verifyOwnership(trip, requester);

        // Remove any saved_trips bookmarks referencing this trip first
        savedTripRepository.deleteByTripId(trip.getId());
        tripRepository.delete(trip);
    }

    @Transactional
    public BookmarkResponse toggleBookmark(Long tripId, String userEmail) {
        Trip trip = findTripOrThrow(tripId);
        User user = findUserByEmail(userEmail);
        SavedTripId id = new SavedTripId(user.getId(), trip.getId());

        if (savedTripRepository.existsById(id)) {
            savedTripRepository.deleteById(id);
            return new BookmarkResponse(trip.getId(), false);
        }

        SavedTrip savedTrip = SavedTrip.builder()
                .id(id)
                .user(user)
                .trip(trip)
                .build();
        savedTripRepository.save(savedTrip);
        return new BookmarkResponse(trip.getId(), true);
    }

    @Transactional(readOnly = true)
    public List<TripResponse> getSavedTrips(String userEmail) {
        User user = findUserByEmail(userEmail);
        return savedTripRepository.findByUserIdOrderBySavedAtDesc(user.getId())
                .stream()
                .map(saved -> toResponse(saved.getTrip(), true))
                .toList();
    }

    private Trip findTripOrThrow(Long tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private void verifyOwnership(Trip trip, User requester) {
        if (!trip.getUser().getId().equals(requester.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only modify your own trips");
        }
    }

    private BigDecimal resolveTotalBudget(TripRequest request) {
        if (request.getTotalBudget() != null) {
            return request.getTotalBudget();
        }
        BudgetBreakdownDto b = request.getBudgetBreakdown();
        return b.getStayCost()
                .add(b.getTravelCost())
                .add(b.getFoodCost())
                .add(b.getActivitiesCost())
                .add(b.getMiscCost());
    }

    private String resolveCurrency(String currency) {
        return (currency == null || currency.isBlank()) ? "INR" : currency.trim().toUpperCase();
    }

    private String trimOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private BudgetBreakdown buildBudget(BudgetBreakdownDto dto, Trip trip) {
        return BudgetBreakdown.builder()
                .trip(trip)
                .stayCost(dto.getStayCost())
                .travelCost(dto.getTravelCost())
                .foodCost(dto.getFoodCost())
                .activitiesCost(dto.getActivitiesCost())
                .miscCost(dto.getMiscCost())
                .build();
    }

    private void attachItineraryDays(List<ItineraryDayDto> dayDtos, Trip trip) {
        if (dayDtos == null) {
            return;
        }
        for (ItineraryDayDto dto : dayDtos) {
            ItineraryDay day = ItineraryDay.builder()
                    .trip(trip)
                    .dayNumber(dto.getDayNumber())
                    .title(dto.getTitle().trim())
                    .activities(dto.getActivities().trim())
                    .locationNotes(trimOrNull(dto.getLocationNotes()))
                    .build();
            trip.getItineraryDays().add(day);
        }
    }

    private void attachChallenges(List<ChallengeDto> challengeDtos, Trip trip) {
        if (challengeDtos == null) {
            return;
        }
        for (ChallengeDto dto : challengeDtos) {
            Challenge challenge = Challenge.builder()
                    .trip(trip)
                    .category(dto.getCategory())
                    .description(dto.getDescription().trim())
                    .howToAvoid(trimOrNull(dto.getHowToAvoid()))
                    .severity(dto.getSeverity() != null ? dto.getSeverity() : Severity.MEDIUM)
                    .build();
            trip.getChallenges().add(challenge);
        }
    }

    private TripResponse toResponse(Trip trip, boolean bookmarked) {
        BudgetBreakdownDto budgetDto = null;
        if (trip.getBudgetBreakdown() != null) {
            BudgetBreakdown b = trip.getBudgetBreakdown();
            budgetDto = BudgetBreakdownDto.builder()
                    .stayCost(b.getStayCost())
                    .travelCost(b.getTravelCost())
                    .foodCost(b.getFoodCost())
                    .activitiesCost(b.getActivitiesCost())
                    .miscCost(b.getMiscCost())
                    .build();
        }

        List<ItineraryDayDto> days = trip.getItineraryDays() == null
                ? Collections.emptyList()
                : trip.getItineraryDays().stream()
                .sorted(java.util.Comparator.comparing(ItineraryDay::getDayNumber))
                .map(d -> ItineraryDayDto.builder()
                        .dayNumber(d.getDayNumber())
                        .title(d.getTitle())
                        .activities(d.getActivities())
                        .locationNotes(d.getLocationNotes())
                        .build())
                .toList();

        List<ChallengeDto> challenges = trip.getChallenges() == null
                ? Collections.emptyList()
                : trip.getChallenges().stream()
                .map(c -> ChallengeDto.builder()
                        .category(c.getCategory())
                        .description(c.getDescription())
                        .howToAvoid(c.getHowToAvoid())
                        .severity(c.getSeverity())
                        .build())
                .toList();

        return TripResponse.builder()
                .id(trip.getId())
                .authorId(trip.getUser().getId())
                .authorName(trip.getUser().getName())
                .title(trip.getTitle())
                .destination(trip.getDestination())
                .regionOrCountry(trip.getRegionOrCountry())
                .days(trip.getDays())
                .travelSeason(trip.getTravelSeason())
                .groupType(trip.getGroupType())
                .totalBudget(trip.getTotalBudget())
                .currency(trip.getCurrency())
                .summary(trip.getSummary())
                .coverImageUrl(trip.getCoverImageUrl())
                .status(trip.getStatus())
                .bookmarked(bookmarked)
                .budgetBreakdown(budgetDto)
                .itineraryDays(days)
                .challenges(challenges)
                .createdAt(trip.getCreatedAt())
                .updatedAt(trip.getUpdatedAt())
                .build();
    }
}
