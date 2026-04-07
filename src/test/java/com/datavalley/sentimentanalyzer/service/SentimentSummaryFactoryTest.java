package com.datavalley.sentimentanalyzer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.datavalley.sentimentanalyzer.domain.SentenceSentiment;
import com.datavalley.sentimentanalyzer.domain.SentimentResponse;
import com.datavalley.sentimentanalyzer.ml.SentimentModelMetadata;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class SentimentSummaryFactoryTest {

    @Test
    void shouldCreateWeightedSentimentSummary() {
        SentimentResponse response = SentimentSummaryFactory.create(
                "Great release. Checkout is frustrating.",
                List.of(
                        new SentenceSentiment(1, "Great release.", 4, "Very positive", 13, 0.91),
                        new SentenceSentiment(2, "Checkout is frustrating.", 1, "Negative", 22, 0.76)),
                new SentimentModelMetadata(
                        "SST-5 Realtime Sentiment Model",
                        "Multinomial Naive Bayes",
                        "Stanford Sentiment Treebank 5-class",
                        "Stanford Sentiment Treebank fine-grained splits from Academia Sinica NLP Lab",
                        165_361,
                        1_101,
                        2_210,
                        50_000,
                        0.4142,
                        0.4344,
                        Instant.parse("2026-04-07T04:00:00Z")),
                12
        );

        assertEquals("Neutral", response.overallLabel());
        assertEquals(2, response.sentenceCount());
        assertEquals("SST-5 Realtime Sentiment Model", response.modelName());
        assertEquals(1L, response.labelBreakdown().get("Very positive"));
        assertEquals(1L, response.labelBreakdown().get("Negative"));
        assertEquals(2.11, response.averageScore());
        assertEquals(0.06, response.normalizedScore());
        assertEquals(0.82, response.confidence());
    }
}
