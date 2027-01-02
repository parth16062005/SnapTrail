package com.snaptrail.dto.trip;

import com.snaptrail.entity.enums.ChallengeCategory;
import com.snaptrail.entity.enums.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class ChallengeDto {

    @NotNull(message = "Challenge category is required")
    private ChallengeCategory category;

    @NotBlank(message = "Challenge description is required")
    private String description;

    private String howToAvoid;

    private Severity severity;
}
