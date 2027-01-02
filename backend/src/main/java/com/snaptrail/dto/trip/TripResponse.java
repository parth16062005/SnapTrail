package com.snaptrail.dto.trip;

import com.snaptrail.entity.enums.GroupType;
import com.snaptrail.entity.enums.TravelSeason;
import com.snaptrail.entity.enums.TripStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
@Builder
public class TripResponse {

    private Long id;
    private Long authorId;
    private String authorName;
    private String title;
    private String destination;
    private String regionOrCountry;
    private Integer days;
    private TravelSeason travelSeason;
    private GroupType groupType;
    private BigDecimal totalBudget;
    private String currency;
    private String summary;
    private String coverImageUrl;
    private TripStatus status;
    private boolean bookmarked;
    private BudgetBreakdownDto budgetBreakdown;
    private List<ItineraryDayDto> itineraryDays;
    private List<ChallengeDto> challenges;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
