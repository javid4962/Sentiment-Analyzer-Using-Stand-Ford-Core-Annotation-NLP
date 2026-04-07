package com.datavalley.sentimentanalyzer.domain;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record SentimentResponse(
        String originalText,
        String overallLabel,
        double averageScore,
        double normalizedScore,
        double confidence,
        int sentenceCount,
        String modelName,
        long inferenceTimeMs,
        Map<String, Long> labelBreakdown,
        List<SentenceSentimentResponse> sentences,
        Instant analyzedAt
) {
}
