package com.datavalley.sentimentanalyzer.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.datavalley.sentimentanalyzer.domain.SentenceSentimentResponse;
import com.datavalley.sentimentanalyzer.domain.SentimentModelInfoResponse;
import com.datavalley.sentimentanalyzer.domain.SentimentResponse;
import com.datavalley.sentimentanalyzer.exception.ApiExceptionHandler;
import com.datavalley.sentimentanalyzer.service.SentimentAnalysisService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@ExtendWith(MockitoExtension.class)
class SentimentAnalysisControllerTest {

    @Mock
    private SentimentAnalysisService sentimentAnalysisService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new SentimentAnalysisController(sentimentAnalysisService))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .setMessageConverters(new JacksonJsonHttpMessageConverter())
                .build();
    }

    @Test
    void shouldReturnSentimentAnalysis() throws Exception {
        SentimentResponse response = new SentimentResponse(
                "The experience was excellent.",
                "Very positive",
                4.0,
                1.0,
                0.94,
                1,
                "SST-5 Realtime Sentiment Model",
                8,
                Map.of("Very negative", 0L, "Negative", 0L, "Neutral", 0L, "Positive", 0L, "Very positive", 1L),
                List.of(new SentenceSentimentResponse(1, "The experience was excellent.", 4, "Very positive", 27, 0.94)),
                Instant.parse("2026-04-02T12:00:00Z")
        );

        when(sentimentAnalysisService.analyze(anyString())).thenReturn(response);

        mockMvc.perform(post("/api/sentiment")
                        .contentType("application/json")
                        .content("""
                                {
                                  "text": "The experience was excellent."
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallLabel").value("Very positive"))
                .andExpect(jsonPath("$.modelName").value("SST-5 Realtime Sentiment Model"))
                .andExpect(jsonPath("$.sentenceCount").value(1))
                .andExpect(jsonPath("$.sentences[0].score").value(4));
    }

    @Test
    void shouldReturnModelInfo() throws Exception {
        SentimentModelInfoResponse response = new SentimentModelInfoResponse(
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
                Instant.parse("2026-04-07T04:00:00Z")
        );

        when(sentimentAnalysisService.modelInfo()).thenReturn(response);

        mockMvc.perform(get("/api/sentiment/model"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modelName").value("SST-5 Realtime Sentiment Model"))
                .andExpect(jsonPath("$.testAccuracy").value(0.4344));
    }

    @Test
    void shouldRejectBlankText() throws Exception {
        mockMvc.perform(post("/api/sentiment")
                        .contentType("application/json")
                        .content("""
                                {
                                  "text": "   "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Text is required."));
    }
}
