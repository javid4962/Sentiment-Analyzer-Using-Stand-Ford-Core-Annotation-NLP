package com.datavalley.sentimentanalyzer.ml;

public record TrainingExample(
        int label,
        String text
) {
}
