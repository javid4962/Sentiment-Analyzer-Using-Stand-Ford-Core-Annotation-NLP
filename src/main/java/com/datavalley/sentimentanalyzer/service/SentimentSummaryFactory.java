package com.datavalley.sentimentanalyzer.service;

import com.datavalley.sentimentanalyzer.domain.SentenceSentiment;
import com.datavalley.sentimentanalyzer.domain.SentenceSentimentResponse;
import com.datavalley.sentimentanalyzer.domain.SentimentResponse;
import com.datavalley.sentimentanalyzer.ml.SentimentLabel;
import com.datavalley.sentimentanalyzer.ml.SentimentModelMetadata;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class SentimentSummaryFactory {

    private static final List<String> LABEL_ORDER = SentimentLabel.orderedDisplayNames();

    private SentimentSummaryFactory() {
    }

    static SentimentResponse create(
            String originalText,
            List<SentenceSentiment> sentences,
            SentimentModelMetadata metadata,
            long inferenceTimeMs
    ) {
        if (sentences == null || sentences.isEmpty()) {
            throw new IllegalArgumentException("At least one sentence is required for sentiment analysis.");
        }

        int totalInfluence = sentences.stream()
                .mapToInt(SentenceSentiment::weight)
                .sum();

        double averageScore = sentences.stream()
                .mapToDouble(sentence -> sentence.score() * sentence.weight())
                .sum() / totalInfluence;
        double confidence = sentences.stream()
                .mapToDouble(sentence -> sentence.confidence() * sentence.weight())
                .sum() / totalInfluence;

        Map<String, Long> labelBreakdown = new LinkedHashMap<>();
        for (String label : LABEL_ORDER) {
            labelBreakdown.put(label, 0L);
        }

        sentences.stream()
                .map(SentenceSentiment::label)
                .forEach(label -> labelBreakdown.computeIfPresent(label, (key, count) -> count + 1));

        List<SentenceSentimentResponse> sentenceResponses = sentences.stream()
                .map(sentence -> new SentenceSentimentResponse(
                        sentence.index(),
                        sentence.text(),
                        sentence.score(),
                        sentence.label(),
                        sentence.weight(),
                        round(sentence.confidence())))
                .toList();

        double roundedAverageScore = round(averageScore);
        double normalizedScore = round((averageScore - 2.0D) / 2.0D);

        return new SentimentResponse(
                originalText,
                labelFor(averageScore),
                roundedAverageScore,
                normalizedScore,
                round(confidence),
                sentences.size(),
                metadata.modelName(),
                inferenceTimeMs,
                labelBreakdown,
                sentenceResponses,
                Instant.now()
        );
    }

    private static String labelFor(double averageScore) {
        if (averageScore < 0.75D) {
            return "Very negative";
        }
        if (averageScore < 1.75D) {
            return "Negative";
        }
        if (averageScore < 2.75D) {
            return "Neutral";
        }
        if (averageScore < 3.75D) {
            return "Positive";
        }
        return "Very positive";
    }

    private static double round(double value) {
        return Math.round(value * 100.0D) / 100.0D;
    }
}
