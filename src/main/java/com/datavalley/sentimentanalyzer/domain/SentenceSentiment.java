package com.datavalley.sentimentanalyzer.domain;

public record SentenceSentiment(
        int index,
        String text,
        int score,
        String label,
        int weight,
        double confidence
) {
}
