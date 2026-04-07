package com.datavalley.sentimentanalyzer.domain;

import java.time.Instant;

public record SentimentModelInfoResponse(
        String modelName,
        String algorithm,
        String datasetName,
        String datasetSource,
        int trainingExampleCount,
        int validationExampleCount,
        int testExampleCount,
        int vocabularySize,
        double validationAccuracy,
        double testAccuracy,
        Instant trainedAt
) {
}
