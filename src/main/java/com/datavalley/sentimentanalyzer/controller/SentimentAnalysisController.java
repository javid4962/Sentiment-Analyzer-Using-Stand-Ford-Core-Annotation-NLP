package com.datavalley.sentimentanalyzer.controller;

import com.datavalley.sentimentanalyzer.domain.SentimentModelInfoResponse;
import com.datavalley.sentimentanalyzer.domain.SentimentRequest;
import com.datavalley.sentimentanalyzer.domain.SentimentResponse;
import com.datavalley.sentimentanalyzer.service.SentimentAnalysisService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/sentiment", produces = MediaType.APPLICATION_JSON_VALUE)
public class SentimentAnalysisController {

    private final SentimentAnalysisService sentimentAnalysisService;

    public SentimentAnalysisController(SentimentAnalysisService sentimentAnalysisService) {
        this.sentimentAnalysisService = sentimentAnalysisService;
    }

    @GetMapping(path = "/model")
    public SentimentModelInfoResponse modelInfo() {
        return sentimentAnalysisService.modelInfo();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public SentimentResponse analyze(@Valid @RequestBody SentimentRequest request) {
        return sentimentAnalysisService.analyze(request.text());
    }
}
