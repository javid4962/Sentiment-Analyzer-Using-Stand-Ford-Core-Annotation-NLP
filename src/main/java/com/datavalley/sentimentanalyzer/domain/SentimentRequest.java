package com.datavalley.sentimentanalyzer.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SentimentRequest(
        @NotBlank(message = "Text is required.")
        @Size(max = 4000, message = "Text must be 4000 characters or fewer.")
        String text
) {
}
