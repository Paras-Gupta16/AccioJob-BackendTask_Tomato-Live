package com.example.Tomato_Live_AccioJob.support.dto;

import jakarta.validation.constraints.NotBlank;

public record SupportRequest(@NotBlank String orderId, @NotBlank String question) {}
