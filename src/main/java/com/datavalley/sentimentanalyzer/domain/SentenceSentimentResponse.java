package com.datavalley.sentimentanalyzer.domain;

public record SentenceSentimentResponse(
        int index,
        String text,
        int score,
        String label,
        int influence,
        double confidence
) {
}
