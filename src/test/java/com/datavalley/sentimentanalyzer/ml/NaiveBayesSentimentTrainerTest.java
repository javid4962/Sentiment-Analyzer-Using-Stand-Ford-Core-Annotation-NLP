package com.datavalley.sentimentanalyzer.ml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class NaiveBayesSentimentTrainerTest {

    @Test
    void shouldTrainAndScoreSimpleExamples() {
        NaiveBayesSentimentTrainer trainer = new NaiveBayesSentimentTrainer();
        NaiveBayesSentimentModel model = trainer.train(
                List.of(
                        new TrainingExample(4, "amazing joyful experience"),
                        new TrainingExample(4, "excellent support and great value"),
                        new TrainingExample(0, "horrible broken product"),
                        new TrainingExample(0, "terrible crash and awful service"),
                        new TrainingExample(2, "average okay experience")),
                List.of(
                        new TrainingExample(4, "great joyful support"),
                        new TrainingExample(0, "awful broken crash")),
                List.of(
                        new TrainingExample(4, "excellent joyful value"),
                        new TrainingExample(0, "terrible horrible service")),
                new TrainingConfig(1, 1_000, 1.0D, true),
                "Toy Model",
                "Toy Dataset",
                "Local test fixture"
        );

        PredictionResult positivePrediction = model.predict("great value and joyful support");
        PredictionResult negativePrediction = model.predict("awful broken crash");

        assertEquals("Toy Model", model.metadata().modelName());
        assertEquals(5, model.metadata().trainingExampleCount());
        assertEquals(4, positivePrediction.score());
        assertEquals(0, negativePrediction.score());
        assertTrue(positivePrediction.confidence() >= 0.5D);
        assertTrue(negativePrediction.confidence() >= 0.5D);
    }
}
