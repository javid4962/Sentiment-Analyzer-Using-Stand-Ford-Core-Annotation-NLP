package com.datavalley.sentimentanalyzer.config;

import com.datavalley.sentimentanalyzer.ml.NaiveBayesSentimentModel;
import com.datavalley.sentimentanalyzer.ml.Sst5ModelResources;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

@Configuration
public class CoreNlpConfig {

    @Bean
    StanfordCoreNLP sentimentPipeline() {
        Properties properties = new Properties();
        properties.setProperty("annotators", "tokenize,ssplit");
        return new StanfordCoreNLP(properties);
    }

    @Bean
    NaiveBayesSentimentModel sentimentModel() throws IOException {
        ClassPathResource modelResource = new ClassPathResource(Sst5ModelResources.MODEL_RESOURCE);
        if (modelResource.exists()) {
            try (InputStream inputStream = modelResource.getInputStream()) {
                return NaiveBayesSentimentModel.load(inputStream);
            }
        }

        return Sst5ModelResources.trainBundledModel();
    }
}
