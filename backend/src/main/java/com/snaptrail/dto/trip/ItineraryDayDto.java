package com.snaptrail.dto.trip;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItineraryDayDto {

    @NotNull(message = "Day number is required")
    @Min(value = 1, message = "Day number must be at least 1")
    private Integer dayNumber;

    @NotBlank(message = "Day title is required")
    @Size(max = 150, message = "Day title must not exceed 150 characters")
    private String title;

    @NotBlank(message = "Day activities are required")
    private String activities;

    @Size(max = 255, message = "Location notes must not exceed 255 characters")
    private String locationNotes;
}
