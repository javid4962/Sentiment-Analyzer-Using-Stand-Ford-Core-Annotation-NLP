package com.datavalley.sentimentanalyzer.ml;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class Sst5ModelResources {

    public static final String MODEL_RESOURCE = "models/sst5-naive-bayes-model.bin.gz";
    public static final String TRAIN_RESOURCE = "datasets/sst5/stsa.fine.train";
    public static final String PHRASE_TRAIN_RESOURCE = "datasets/sst5/stsa.fine.phrases.train";
    public static final String VALIDATION_RESOURCE = "datasets/sst5/stsa.fine.dev";
    public static final String TEST_RESOURCE = "datasets/sst5/stsa.fine.test";
    public static final String MODEL_NAME = "SST-5 Realtime Sentiment Model";
    public static final String DATASET_NAME = "Stanford Sentiment Treebank 5-class";
    public static final String DATASET_SOURCE =
            "Stanford Sentiment Treebank fine-grained splits from Academia Sinica NLP Lab";

    private Sst5ModelResources() {
    }

    public static NaiveBayesSentimentModel trainBundledModel() throws IOException {
        NaiveBayesSentimentTrainer trainer = new NaiveBayesSentimentTrainer();
        List<TrainingExample> trainingExamples = new ArrayList<>();
        trainingExamples.addAll(readExamples(TRAIN_RESOURCE));
        trainingExamples.addAll(readExamples(PHRASE_TRAIN_RESOURCE));

        return trainer.train(
                trainingExamples,
                readExamples(VALIDATION_RESOURCE),
                readExamples(TEST_RESOURCE),
                TrainingConfig.defaultConfig(),
                MODEL_NAME,
                DATASET_NAME,
                DATASET_SOURCE
        );
    }

    public static List<TrainingExample> readExamples(String resourcePath) throws IOException {
        try (InputStream inputStream = Sst5ModelResources.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IOException("Unable to load dataset resource: " + resourcePath);
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                List<TrainingExample> examples = new ArrayList<>();
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }

                    int label = Character.digit(trimmed.charAt(0), 10);
                    if (label < 0) {
                        throw new IOException("Invalid sentiment label in dataset line: " + trimmed);
                    }

                    String text = trimmed.length() > 2 ? trimmed.substring(2).trim() : "";
                    examples.add(new TrainingExample(label, text));
                }
                return examples;
            }
        }
    }
}
