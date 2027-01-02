package com.snaptrail.dto.trip;

import com.snaptrail.entity.enums.GroupType;
import com.snaptrail.entity.enums.TravelSeason;
import com.snaptrail.entity.enums.TripStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class TripRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 160, message = "Title must be between 3 and 160 characters")
    private String title;

    @NotBlank(message = "Destination is required")
    @Size(max = 100, message = "Destination must not exceed 100 characters")
    private String destination;

    @NotBlank(message = "Region or country is required")
    @Size(max = 100, message = "Region or country must not exceed 100 characters")
    private String regionOrCountry;

    @NotNull(message = "Number of days is required")
    @Min(value = 1, message = "Trip must be at least 1 day")
    @Max(value = 60, message = "Trip duration cannot exceed 60 days")
    private Integer days;

    @NotNull(message = "Travel season is required")
    private TravelSeason travelSeason;

    @NotNull(message = "Group type is required")
    private GroupType groupType;

    // Optional: if omitted, TripService computes totalBudget from budgetBreakdown
    @DecimalMin(value = "0.0", message = "Total budget cannot be negative")
    private BigDecimal totalBudget;

    @Size(max = 10, message = "Currency code must not exceed 10 characters")
    private String currency;

    private String summary;

    @Size(max = 500, message = "Cover image URL must not exceed 500 characters")
    private String coverImageUrl;

    private TripStatus status;

    @Valid
    @NotNull(message = "Budget breakdown is required")
    private BudgetBreakdownDto budgetBreakdown;

    @Valid
    private List<ItineraryDayDto> itineraryDays;

    @Valid
    private List<ChallengeDto> challenges;
}
