package com.datavalley.sentimentanalyzer.ml;

public record PredictionResult(
        int score,
        String label,
        double confidence
) {
    public static PredictionResult from(SentimentLabel label, double confidence) {
        return new PredictionResult(label.score(), label.displayName(), confidence);
    }
}
