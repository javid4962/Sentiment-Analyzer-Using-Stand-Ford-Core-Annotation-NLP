package com.datavalley.sentimentanalyzer.ml;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class NaiveBayesSentimentModel {

    private static final String MAGIC = "SST5-NB-1";

    private final String[] vocabulary;
    private final Map<String, Integer> featureIndex;
    private final double[] logPriors;
    private final double[][] logLikelihoods;
    private final boolean includeBigrams;
    private final SentimentModelMetadata metadata;

    public NaiveBayesSentimentModel(
            String[] vocabulary,
            double[] logPriors,
            double[][] logLikelihoods,
            boolean includeBigrams,
            SentimentModelMetadata metadata
    ) {
        this.vocabulary = Arrays.copyOf(vocabulary, vocabulary.length);
        this.featureIndex = new HashMap<>(vocabulary.length * 2);
        for (int index = 0; index < vocabulary.length; index++) {
            this.featureIndex.put(vocabulary[index], index);
        }
        this.logPriors = Arrays.copyOf(logPriors, logPriors.length);
        this.logLikelihoods = new double[logLikelihoods.length][];
        for (int classIndex = 0; classIndex < logLikelihoods.length; classIndex++) {
            this.logLikelihoods[classIndex] = Arrays.copyOf(logLikelihoods[classIndex], logLikelihoods[classIndex].length);
        }
        this.includeBigrams = includeBigrams;
        this.metadata = metadata;
    }

    public PredictionResult predict(String text) {
        List<String> features = TextFeatureExtractor.extract(text, includeBigrams);
        double[] scores = Arrays.copyOf(logPriors, logPriors.length);

        Map<Integer, Integer> counts = new HashMap<>();
        for (String feature : features) {
            Integer index = featureIndex.get(feature);
            if (index != null) {
                counts.merge(index, 1, Integer::sum);
            }
        }

        for (Map.Entry<Integer, Integer> entry : counts.entrySet()) {
            int vocabularyIndex = entry.getKey();
            int featureCount = entry.getValue();
            for (int classIndex = 0; classIndex < scores.length; classIndex++) {
                scores[classIndex] += logLikelihoods[classIndex][vocabularyIndex] * featureCount;
            }
        }

        double[] probabilities = softmax(scores);
        int bestIndex = 0;
        for (int index = 1; index < probabilities.length; index++) {
            if (probabilities[index] > probabilities[bestIndex]) {
                bestIndex = index;
            }
        }

        return PredictionResult.from(SentimentLabel.fromScore(bestIndex), round(probabilities[bestIndex]));
    }

    public SentimentModelMetadata metadata() {
        return metadata;
    }

    public NaiveBayesSentimentModel withMetadata(SentimentModelMetadata updatedMetadata) {
        return new NaiveBayesSentimentModel(vocabulary, logPriors, logLikelihoods, includeBigrams, updatedMetadata);
    }

    public void write(OutputStream outputStream) throws IOException {
        try (DataOutputStream dataOutputStream = new DataOutputStream(
                new BufferedOutputStream(new GZIPOutputStream(outputStream)))) {
            dataOutputStream.writeUTF(MAGIC);
            dataOutputStream.writeUTF(metadata.modelName());
            dataOutputStream.writeUTF(metadata.algorithm());
            dataOutputStream.writeUTF(metadata.datasetName());
            dataOutputStream.writeUTF(metadata.datasetSource());
            dataOutputStream.writeInt(metadata.trainingExampleCount());
            dataOutputStream.writeInt(metadata.validationExampleCount());
            dataOutputStream.writeInt(metadata.testExampleCount());
            dataOutputStream.writeInt(metadata.vocabularySize());
            dataOutputStream.writeDouble(metadata.validationAccuracy());
            dataOutputStream.writeDouble(metadata.testAccuracy());
            dataOutputStream.writeLong(metadata.trainedAt().toEpochMilli());
            dataOutputStream.writeBoolean(includeBigrams);
            dataOutputStream.writeInt(logPriors.length);
            for (double logPrior : logPriors) {
                dataOutputStream.writeDouble(logPrior);
            }
            dataOutputStream.writeInt(vocabulary.length);
            for (int vocabularyIndex = 0; vocabularyIndex < vocabulary.length; vocabularyIndex++) {
                dataOutputStream.writeUTF(vocabulary[vocabularyIndex]);
                for (double[] logLikelihood : logLikelihoods) {
                    dataOutputStream.writeDouble(logLikelihood[vocabularyIndex]);
                }
            }
        }
    }

    public static NaiveBayesSentimentModel load(InputStream inputStream) throws IOException {
        try (DataInputStream dataInputStream = new DataInputStream(
                new BufferedInputStream(new GZIPInputStream(inputStream)))) {
            String magic = dataInputStream.readUTF();
            if (!MAGIC.equals(magic)) {
                throw new IOException("Unsupported model artifact format: " + magic);
            }

            String modelName = dataInputStream.readUTF();
            String algorithm = dataInputStream.readUTF();
            String datasetName = dataInputStream.readUTF();
            String datasetSource = dataInputStream.readUTF();
            int trainingExampleCount = dataInputStream.readInt();
            int validationExampleCount = dataInputStream.readInt();
            int testExampleCount = dataInputStream.readInt();
            int vocabularySize = dataInputStream.readInt();
            double validationAccuracy = dataInputStream.readDouble();
            double testAccuracy = dataInputStream.readDouble();
            Instant trainedAt = Instant.ofEpochMilli(dataInputStream.readLong());
            boolean includeBigrams = dataInputStream.readBoolean();

            int classCount = dataInputStream.readInt();
            double[] logPriors = new double[classCount];
            for (int index = 0; index < classCount; index++) {
                logPriors[index] = dataInputStream.readDouble();
            }

            int featureCount = dataInputStream.readInt();
            String[] vocabulary = new String[featureCount];
            double[][] logLikelihoods = new double[classCount][featureCount];
            for (int vocabularyIndex = 0; vocabularyIndex < featureCount; vocabularyIndex++) {
                vocabulary[vocabularyIndex] = dataInputStream.readUTF();
                for (int classIndex = 0; classIndex < classCount; classIndex++) {
                    logLikelihoods[classIndex][vocabularyIndex] = dataInputStream.readDouble();
                }
            }

            SentimentModelMetadata metadata = new SentimentModelMetadata(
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

            return new NaiveBayesSentimentModel(vocabulary, logPriors, logLikelihoods, includeBigrams, metadata);
        }
    }

    private static double[] softmax(double[] scores) {
        double maxScore = Arrays.stream(scores).max().orElse(0.0D);
        double[] exponentials = new double[scores.length];
        double denominator = 0.0D;

        for (int index = 0; index < scores.length; index++) {
            exponentials[index] = Math.exp(scores[index] - maxScore);
            denominator += exponentials[index];
        }

        for (int index = 0; index < exponentials.length; index++) {
            exponentials[index] = exponentials[index] / denominator;
        }

        return exponentials;
    }

    private static double round(double value) {
        return Math.round(value * 100.0D) / 100.0D;
    }
}
