package com.datavalley.sentimentanalyzer.service;

import com.datavalley.sentimentanalyzer.domain.SentenceSentiment;
import com.datavalley.sentimentanalyzer.domain.SentimentModelInfoResponse;
import com.datavalley.sentimentanalyzer.domain.SentimentResponse;
import com.datavalley.sentimentanalyzer.ml.NaiveBayesSentimentModel;
import com.datavalley.sentimentanalyzer.ml.PredictionResult;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.pipeline.Annotation;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.util.CoreMap;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Service;

@Service
public class SentimentAnalysisService {

    private final StanfordCoreNLP sentimentPipeline;
    private final NaiveBayesSentimentModel sentimentModel;

    public SentimentAnalysisService(StanfordCoreNLP sentimentPipeline, NaiveBayesSentimentModel sentimentModel) {
        this.sentimentPipeline = sentimentPipeline;
        this.sentimentModel = sentimentModel;
    }

    public SentimentResponse analyze(String text) {
        long startedAt = System.nanoTime();
        String normalizedText = normalize(text);
        Annotation annotation = new Annotation(normalizedText);

        // CoreNLP pipeline startup is expensive, so reuse a single instance and serialize access.
        synchronized (sentimentPipeline) {
            sentimentPipeline.annotate(annotation);
        }

        List<CoreMap> sentences = annotation.get(CoreAnnotations.SentencesAnnotation.class);
        if (sentences == null || sentences.isEmpty()) {
            throw new IllegalArgumentException("No sentences were detected in the submitted text.");
        }

        List<SentenceSentiment> sentenceSentiments = buildSentenceSentiments(sentences);
        long inferenceTimeMs = Math.max(1L, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
        return SentimentSummaryFactory.create(normalizedText, sentenceSentiments, sentimentModel.metadata(), inferenceTimeMs);
    }

    public SentimentModelInfoResponse modelInfo() {
        return sentimentModel.metadata().toResponse();
    }

    private List<SentenceSentiment> buildSentenceSentiments(List<CoreMap> sentences) {
        return java.util.stream.IntStream.range(0, sentences.size())
                .mapToObj(index -> toSentenceSentiment(index + 1, sentences.get(index)))
                .toList();
    }

    private SentenceSentiment toSentenceSentiment(int index, CoreMap sentence) {
        String text = sentence.get(CoreAnnotations.TextAnnotation.class);
        PredictionResult prediction = sentimentModel.predict(text);
        int weight = Math.max(1, text == null ? 1 : text.replaceAll("\\s+", "").length());

        return new SentenceSentiment(index, text, prediction.score(), prediction.label(), weight, prediction.confidence());
    }

    private String normalize(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text is required.");
        }

        String normalized = text.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Text is required.");
        }

        return normalized;
    }
}
