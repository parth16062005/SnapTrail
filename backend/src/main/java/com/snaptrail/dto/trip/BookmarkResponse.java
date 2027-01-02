package com.snaptrail.dto.trip;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookmarkResponse {

    private Long tripId;
    private boolean bookmarked;
}
