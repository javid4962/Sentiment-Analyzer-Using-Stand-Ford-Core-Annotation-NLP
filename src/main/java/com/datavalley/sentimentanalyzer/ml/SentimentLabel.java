package com.datavalley.sentimentanalyzer.ml;

import java.util.Arrays;
import java.util.List;

public enum SentimentLabel {
    VERY_NEGATIVE(0, "Very negative"),
    NEGATIVE(1, "Negative"),
    NEUTRAL(2, "Neutral"),
    POSITIVE(3, "Positive"),
    VERY_POSITIVE(4, "Very positive");

    private final int score;
    private final String displayName;

    SentimentLabel(int score, String displayName) {
        this.score = score;
        this.displayName = displayName;
    }

    public int score() {
        return score;
    }

    public String displayName() {
        return displayName;
    }

    public static SentimentLabel fromScore(int score) {
        return Arrays.stream(values())
                .filter(label -> label.score == score)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported sentiment score: " + score));
    }

    public static List<String> orderedDisplayNames() {
        return Arrays.stream(values())
                .map(SentimentLabel::displayName)
                .toList();
    }
}
