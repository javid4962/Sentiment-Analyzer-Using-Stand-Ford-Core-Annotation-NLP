package com.datavalley.sentimentanalyzer.ml;

import com.datavalley.sentimentanalyzer.domain.SentimentModelInfoResponse;
import java.time.Instant;

public record SentimentModelMetadata(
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
    public SentimentModelInfoResponse toResponse() {
        return new SentimentModelInfoResponse(
                modelName,
                algorithm,
                datasetName,
                datasetSource,
                trainingExampleCount,
                validationExampleCount,
                testExampleCount,
                vocabularySize,
                validationAccuracy,
                testAccuracy,
                trainedAt
        );
    }
}
