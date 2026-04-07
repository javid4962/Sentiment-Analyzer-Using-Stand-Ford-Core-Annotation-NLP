package com.datavalley.sentimentanalyzer.domain;

import java.time.Instant;

public record ApiErrorResponse(
        String error,
        String message,
        Instant timestamp
) {
}
