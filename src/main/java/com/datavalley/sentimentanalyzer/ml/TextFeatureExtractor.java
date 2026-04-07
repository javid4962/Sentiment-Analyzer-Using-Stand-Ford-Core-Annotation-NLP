package com.datavalley.sentimentanalyzer.ml;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

final class TextFeatureExtractor {

    private TextFeatureExtractor() {
    }

    static List<String> extract(String text, boolean includeBigrams) {
        List<String> tokens = tokenize(text);
        if (tokens.isEmpty()) {
            return List.of();
        }

        List<String> features = new ArrayList<>(includeBigrams ? (tokens.size() * 2) - 1 : tokens.size());
        features.addAll(tokens);

        if (includeBigrams) {
            for (int index = 0; index < tokens.size() - 1; index++) {
                features.add(tokens.get(index) + "__" + tokens.get(index + 1));
            }
        }

        return features;
    }

    private static List<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        String normalized = Normalizer.normalize(text, Normalizer.Form.NFKC)
                .toLowerCase(Locale.ROOT)
                .replace('`', '\'')
                .replaceAll("([!?,.;:()])", " $1 ")
                .replaceAll("\\s+", " ")
                .trim();

        if (normalized.isEmpty()) {
            return List.of();
        }

        return Arrays.stream(normalized.split(" "))
                .filter(token -> !token.isBlank())
                .toList();
    }
}
