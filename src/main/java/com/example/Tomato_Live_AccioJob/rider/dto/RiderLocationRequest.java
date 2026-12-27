package com.example.Tomato_Live_AccioJob.rider.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record RiderLocationRequest(
        @Min(-180) @Max(180) double longitude,
        @Min(-90) @Max(90) double latitude) {
}
