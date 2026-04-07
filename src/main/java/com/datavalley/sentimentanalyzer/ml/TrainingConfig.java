package com.datavalley.sentimentanalyzer.ml;

public record TrainingConfig(
        int minFeatureFrequency,
        int maxVocabularySize,
        double smoothingAlpha,
        boolean includeBigrams
) {
    public static TrainingConfig defaultConfig() {
        return new TrainingConfig(2, 50_000, 0.75D, true);
    }
}
