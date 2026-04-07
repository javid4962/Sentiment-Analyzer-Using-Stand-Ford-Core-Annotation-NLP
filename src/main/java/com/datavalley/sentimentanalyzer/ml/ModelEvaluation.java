package com.datavalley.sentimentanalyzer.ml;

public record ModelEvaluation(
        int exampleCount,
        double accuracy
) {
}
