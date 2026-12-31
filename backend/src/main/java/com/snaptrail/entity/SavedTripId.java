package com.snaptrail.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class SavedTripId implements Serializable {

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "trip_id")
    private Long tripId;
}
