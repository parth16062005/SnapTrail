package com.snaptrail.dto.trip;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetBreakdownDto {

    @NotNull(message = "Stay cost is required")
    @DecimalMin(value = "0.0", message = "Stay cost cannot be negative")
    private BigDecimal stayCost;

    @NotNull(message = "Travel cost is required")
    @DecimalMin(value = "0.0", message = "Travel cost cannot be negative")
    private BigDecimal travelCost;

    @NotNull(message = "Food cost is required")
    @DecimalMin(value = "0.0", message = "Food cost cannot be negative")
    private BigDecimal foodCost;

    @NotNull(message = "Activities cost is required")
    @DecimalMin(value = "0.0", message = "Activities cost cannot be negative")
    private BigDecimal activitiesCost;

    @NotNull(message = "Misc cost is required")
    @DecimalMin(value = "0.0", message = "Misc cost cannot be negative")
    private BigDecimal miscCost;
}
