package com.example.saurav.template.error;

import java.time.Instant;

public record ApiError(
        String message,
        String path,
        int status,
        Instant timestamp
) {}
