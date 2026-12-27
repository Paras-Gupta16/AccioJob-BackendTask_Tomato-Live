package com.example.Tomato_Live_AccioJob.exception;

import java.time.Instant;

public record ApiError(Instant timestamp, int status, String code, String message) {}
