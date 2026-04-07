package com.datavalley.sentimentanalyzer.ml;

import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class NaiveBayesSentimentTrainer {

    public NaiveBayesSentimentModel train(
            List<TrainingExample> trainingExamples,
            List<TrainingExample> validationExamples,
            List<TrainingExample> testExamples,
            TrainingConfig config,
            String modelName,
            String datasetName,
            String datasetSource
    ) {
        if (trainingExamples == null || trainingExamples.isEmpty()) {
            throw new IllegalArgumentException("Training examples are required.");
        }

        Map<String, Integer> documentFrequencies = buildDocumentFrequencies(trainingExamples, config.includeBigrams());
        List<String> selectedFeatures = documentFrequencies.entrySet().stream()
                .filter(entry -> entry.getValue() >= config.minFeatureFrequency())
                .sorted(Comparator.<Map.Entry<String, Integer>>comparingInt(Map.Entry::getValue)
                        .reversed()
                        .thenComparing(Map.Entry::getKey))
                .limit(config.maxVocabularySize())
                .map(Map.Entry::getKey)
                .toList();

        Map<String, Integer> featureIndex = new HashMap<>(selectedFeatures.size() * 2);
        for (int index = 0; index < selectedFeatures.size(); index++) {
            featureIndex.put(selectedFeatures.get(index), index);
        }

        int classCount = SentimentLabel.values().length;
        double[] logPriors = new double[classCount];
        double[][] logLikelihoods = new double[classCount][selectedFeatures.size()];

        long[] classDocumentCounts = new long[classCount];
        long[] classTokenCounts = new long[classCount];
        long[][] featureCounts = new long[classCount][selectedFeatures.size()];

        for (TrainingExample example : trainingExamples) {
            classDocumentCounts[example.label()]++;
            List<String> features = TextFeatureExtractor.extract(example.text(), config.includeBigrams());
            for (String feature : features) {
                Integer selectedIndex = featureIndex.get(feature);
                if (selectedIndex != null) {
                    featureCounts[example.label()][selectedIndex]++;
                    classTokenCounts[example.label()]++;
                }
            }
        }

        double totalDocuments = trainingExamples.size();
        for (int classIndex = 0; classIndex < classCount; classIndex++) {
            logPriors[classIndex] = Math.log((classDocumentCounts[classIndex] + 1.0D) / (totalDocuments + classCount));
            double denominator = classTokenCounts[classIndex] + (config.smoothingAlpha() * selectedFeatures.size());

            for (int featureIndexValue = 0; featureIndexValue < selectedFeatures.size(); featureIndexValue++) {
                double numerator = featureCounts[classIndex][featureIndexValue] + config.smoothingAlpha();
                logLikelihoods[classIndex][featureIndexValue] = Math.log(numerator / denominator);
            }
        }

        SentimentModelMetadata placeholderMetadata = new SentimentModelMetadata(
                modelName,
                "Multinomial Naive Bayes",
                datasetName,
                datasetSource,
                trainingExamples.size(),
                validationExamples.size(),
                testExamples.size(),
                selectedFeatures.size(),
                0.0D,
                0.0D,
                Instant.now()
        );

        NaiveBayesSentimentModel model = new NaiveBayesSentimentModel(
                selectedFeatures.toArray(String[]::new),
                logPriors,
                logLikelihoods,
                config.includeBigrams(),
                placeholderMetadata
        );

        ModelEvaluation validationEvaluation = evaluate(model, validationExamples);
        ModelEvaluation testEvaluation = evaluate(model, testExamples);

        SentimentModelMetadata metadata = new SentimentModelMetadata(
                modelName,
                "Multinomial Naive Bayes",
                datasetName,
                datasetSource,
                trainingExamples.size(),
                validationEvaluation.exampleCount(),
                testEvaluation.exampleCount(),
                selectedFeatures.size(),
                validationEvaluation.accuracy(),
                testEvaluation.accuracy(),
                Instant.now()
        );

        return model.withMetadata(metadata);
    }

    ModelEvaluation evaluate(NaiveBayesSentimentModel model, List<TrainingExample> examples) {
        if (examples == null || examples.isEmpty()) {
            return new ModelEvaluation(0, 0.0D);
        }

        int correct = 0;
        for (TrainingExample example : examples) {
            PredictionResult prediction = model.predict(example.text());
            if (prediction.score() == example.label()) {
                correct++;
            }
        }

        return new ModelEvaluation(examples.size(), round(correct / (double) examples.size()));
    }

    private Map<String, Integer> buildDocumentFrequencies(List<TrainingExample> examples, boolean includeBigrams) {
        Map<String, Integer> documentFrequencies = new HashMap<>();
        for (TrainingExample example : examples) {
            Set<String> uniqueFeatures = new HashSet<>(TextFeatureExtractor.extract(example.text(), includeBigrams));
            for (String feature : uniqueFeatures) {
                documentFrequencies.merge(feature, 1, Integer::sum);
            }
        }
        return documentFrequencies;
    }

    private static double round(double value) {
        return Math.round(value * 10_000.0D) / 10_000.0D;
    }
}
