package com.datavalley.sentimentanalyzer.training;

import com.datavalley.sentimentanalyzer.ml.NaiveBayesSentimentModel;
import com.datavalley.sentimentanalyzer.ml.Sst5ModelResources;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SentimentModelTrainingCli {

    private SentimentModelTrainingCli() {
    }

    public static void main(String[] args) throws IOException {
        NaiveBayesSentimentModel model = Sst5ModelResources.trainBundledModel();
        Path outputPath = args.length > 0
                ? Path.of(args[0])
                : Path.of("src/main/resources/" + Sst5ModelResources.MODEL_RESOURCE);

        Files.createDirectories(outputPath.getParent());
        try (OutputStream outputStream = Files.newOutputStream(outputPath)) {
            model.write(outputStream);
        }

        System.out.printf(
                "Trained %s using %d examples. Validation accuracy %.2f%%, test accuracy %.2f%%. Saved to %s%n",
                model.metadata().modelName(),
                model.metadata().trainingExampleCount(),
                model.metadata().validationAccuracy() * 100.0D,
                model.metadata().testAccuracy() * 100.0D,
                outputPath
        );
    }
}
