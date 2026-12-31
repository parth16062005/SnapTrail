package com.snaptrail.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "budget_breakdowns")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetBreakdown {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false, unique = true)
    private Trip trip;

    @Column(name = "stay_cost", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal stayCost = BigDecimal.ZERO;

    @Column(name = "travel_cost", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal travelCost = BigDecimal.ZERO;

    @Column(name = "food_cost", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal foodCost = BigDecimal.ZERO;

    @Column(name = "activities_cost", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal activitiesCost = BigDecimal.ZERO;

    @Column(name = "misc_cost", nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal miscCost = BigDecimal.ZERO;
}
