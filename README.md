# Sentiment Analyzer Using Stanford CoreNLP + SST-5

Sentiment Analyzer Using Stanford CoreNLP + SST-5 is an updated Java full-stack NLP project built with Spring Boot, Stanford CoreNLP, a trained Multinomial Naive Bayes classifier, and a bundled static frontend. It supports real-time sentiment analysis, sentence-level scoring, weighted document summaries, model metadata inspection, dark and light UI themes, and a reproducible training workflow powered by the Stanford Sentiment Treebank 5-class dataset.

The UI is bundled inside the Spring Boot application, so there is no separate frontend server required for normal local usage.

## Quick Navigation

| Section | Link |
| --- | --- |
| Updated Highlights | [Go to section](#updated-highlights) |
| Architecture | [Go to section](#architecture) |
| Tech Stack | [Go to section](#tech-stack) |
| Quick Start | [Go to section](#quick-start) |
| Typical Flow | [Go to section](#typical-flow) |
| REST API Overview | [Go to section](#rest-api-overview) |
| Project Layout | [Go to section](#project-layout) |
| Updated Output Screenshots | [Go to section](#updated-output-screenshots) |
| Troubleshooting | [Go to section](#troubleshooting) |

## Updated Highlights

- Replaced CoreNLP sentiment scoring with a trained SST-5 sentiment classifier
- Kept Stanford CoreNLP for fast sentence segmentation in the request path
- Packaged model artifact for local real-time inference without external ML services
- Sentence-level label, score, confidence, and influence analysis
- Weighted document-level summary with normalized score and runtime latency
- Model metadata endpoint for dataset, vocabulary, and evaluation details
- Bundled interactive frontend with JSON view, history view, and sample inputs
- Light and dark theme screenshots included directly in this README

## Architecture

```mermaid
flowchart LR
    A["Browser UI / API Client"] --> B["Spring Boot REST App"]
    B --> C["Request Validation"]
    C --> D["Stanford CoreNLP Sentence Splitter"]
    D --> E["Sentence-Level SST-5 Predictor"]
    E --> F["Weighted Summary Builder"]
    F --> G["/api/sentiment response"]

    B --> H["/api/sentiment/model"]

    I[("Bundled Model Artifact")]
    J[("Bundled SST-5 Dataset Splits")]
    K["Training CLI"]

    J --> K
    K --> I
    I --> E
```

## Tech Stack

| Layer | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 4.0.5 |
| NLP | Stanford CoreNLP 4.5.10 |
| Model | Multinomial Naive Bayes, SST-5 trained |
| Validation | Spring Validation |
| Frontend | HTML, CSS, Vanilla JavaScript |
| Build | Maven |
| Testing | JUnit 5, MockMvc, Mockito |

## Quick Start

### 1. Prerequisites

- Java 21+
- Maven 3.9+ recommended

### 2. Run the application

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

If `8080` is already in use:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### 3. Open the bundled UI and APIs

| Screen | URL |
| --- | --- |
| Main UI | `http://localhost:8080/` |
| Main UI explicit file | `http://localhost:8080/index.html` |
| Sentiment API | `http://localhost:8080/api/sentiment` |
| Model metadata API | `http://localhost:8080/api/sentiment/model` |

### 4. Build the project jar

```bash
mvn clean package
```

Generated artifact:

- `target/sentiment-analyzer-0.0.1-SNAPSHOT.jar`

### 5. Retrain the model artifact

```bash
mvn -q -DskipTests exec:java \
  -Dexec.mainClass=com.datavalley.sentimentanalyzer.training.SentimentModelTrainingCli
```

This rebuilds:

- `src/main/resources/models/sst5-naive-bayes-model.bin.gz`

## Typical Flow

1. Open the main UI in the browser.
2. Paste your own text or load one of the built-in samples.
3. Submit the text with the Analyze button or `Ctrl/Cmd + Enter`.
4. The backend splits the text into sentences with Stanford CoreNLP.
5. The trained SST-5 model predicts sentiment for each sentence.
6. The service computes the weighted overall score, normalized score, confidence, and latency.
7. The frontend updates the meter, summary cards, sentence list, JSON view, and history view.
8. Use the model endpoint to inspect the active model artifact and evaluation metrics.

## Analysis Model

### Runtime analysis

- Sentence segmentation is done with Stanford CoreNLP
- Sentiment prediction is done with a trained Naive Bayes classifier
- Each sentence produces:
  - score from `0` to `4`
  - sentiment label
  - confidence
  - influence value
- Document sentiment is computed as a weighted average of sentence scores

### Dataset

Bundled SST-5 resources:

- `src/main/resources/datasets/sst5/stsa.fine.train`
- `src/main/resources/datasets/sst5/stsa.fine.phrases.train`
- `src/main/resources/datasets/sst5/stsa.fine.dev`
- `src/main/resources/datasets/sst5/stsa.fine.test`

### Current packaged model metrics

| Metric | Value |
| --- | --- |
| Training examples | `165,361` |
| Validation examples | `1,101` |
| Test examples | `2,210` |
| Vocabulary size | `50,000` |
| Validation accuracy | `0.4142` |
| Test accuracy | `0.4344` |

### Label mapping

| Score | Label |
| --- | --- |
| `0` | Very negative |
| `1` | Negative |
| `2` | Neutral |
| `3` | Positive |
| `4` | Very positive |

## REST API Overview

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/api/sentiment` | Analyze text and return sentence-level plus overall sentiment |
| `GET` | `/api/sentiment/model` | Return model metadata and evaluation summary |

### Request rules

- `text` is required
- `text` must not be blank
- `text` must be `4000` characters or fewer

### Example: sentiment request

<details open>
<summary>View example request and response</summary>

Request:

```json
{
  "text": "The design looks great, but checkout was slow."
}
```

Response:

```json
{
  "originalText": "The design looks great, but checkout was slow.",
  "overallLabel": "Neutral",
  "averageScore": 2.0,
  "normalizedScore": 0.0,
  "confidence": 0.41,
  "sentenceCount": 1,
  "modelName": "SST-5 Realtime Sentiment Model",
  "inferenceTimeMs": 160,
  "labelBreakdown": {
    "Very negative": 0,
    "Negative": 0,
    "Neutral": 1,
    "Positive": 0,
    "Very positive": 0
  },
  "sentences": [
    {
      "index": 1,
      "text": "The design looks great, but checkout was slow.",
      "score": 2,
      "label": "Neutral",
      "influence": 39,
      "confidence": 0.41
    }
  ],
  "analyzedAt": "2026-04-07T05:23:43.125328316Z"
}
```

</details>

### Example: model metadata response

<details>
<summary>View model metadata response</summary>

```json
{
  "modelName": "SST-5 Realtime Sentiment Model",
  "algorithm": "Multinomial Naive Bayes",
  "datasetName": "Stanford Sentiment Treebank 5-class",
  "datasetSource": "Stanford Sentiment Treebank fine-grained splits from Academia Sinica NLP Lab",
  "trainingExampleCount": 165361,
  "validationExampleCount": 1101,
  "testExampleCount": 2210,
  "vocabularySize": 50000,
  "validationAccuracy": 0.4142,
  "testAccuracy": 0.4344,
  "trainedAt": "2026-04-07T05:23:03.841Z"
}
```

</details>

### Example cURL commands

Analyze text:

```bash
curl -X POST http://localhost:8080/api/sentiment \
  -H "Content-Type: application/json" \
  -d '{"text":"The design looks great, but checkout was slow."}'
```

Load model metadata:

```bash
curl http://localhost:8080/api/sentiment/model
```

### Error response format

```json
{
  "error": "Bad Request",
  "message": "Text is required.",
  "timestamp": "2026-04-07T05:30:00Z"
}
```

## Configuration Notes

- The active app name is `sentiment-analyzer`
- Spring MVC problem details are disabled in `application.properties`
- Input length is capped at `4000` characters
- The model artifact is loaded from packaged resources at startup
- If the model artifact is missing, the app can rebuild it from bundled SST-5 resources

## Project Layout

```text
src/main/java/com/datavalley/sentimentanalyzer
|- config/                  CoreNLP and model loading configuration
|- controller/              REST controller endpoints
|- domain/                  Request and response records
|- exception/               API error handling
|- ml/                      Feature extraction, model, trainer, metadata
|- service/                 Sentence analysis and summary logic
|- training/                Model retraining CLI

src/main/resources
|- application.properties   Runtime configuration
|- datasets/sst5/           Bundled SST-5 training, dev, and test splits
|- models/                  Packaged trained model artifact
|- static/                  Frontend HTML, CSS, and JavaScript

src/test/java/com/datavalley/sentimentanalyzer
|- controller/              API tests
|- ml/                      Training and model sanity tests
|- service/                 Summary calculation tests
```

## Updated Output Screenshots

All screenshots below are sourced from `Screenshots/`.

### Empty State and Theme Variants

<details open>
<summary>View empty-state screenshots</summary>

<p align="center">
  <img src="Screenshots/img01.png" width="49%" alt="Dark mode landing page and empty sentiment analyzer state" />
  <img src="Screenshots/img02.png" width="49%" alt="Light mode landing page and empty sentiment analyzer state" />
</p>
<p align="center"><em>Dark theme empty-state dashboard | Light theme empty-state dashboard</em></p>

</details>

### Positive Analysis Example

<details>
<summary>View positive sample analysis</summary>

<p align="center">
  <img src="Screenshots/img03.png" width="49%" alt="Dark mode positive sentiment analysis result" />
  <img src="Screenshots/img04.png" width="49%" alt="Light mode positive sentiment analysis result" />
</p>
<p align="center"><em>Positive multi-sentence example in dark mode | Positive multi-sentence example in light mode</em></p>

</details>

### Mixed or Neutral Analysis Example

<details>
<summary>View mixed-sentiment analysis</summary>

<p align="center">
  <img src="Screenshots/img05.png" width="49%" alt="Dark mode mixed or neutral sentiment analysis result" />
  <img src="Screenshots/img06.png" width="49%" alt="Light mode mixed or neutral sentiment analysis result" />
</p>
<p align="center"><em>Mixed input producing a balanced or neutral summary in dark mode | The same analysis view in light mode</em></p>

</details>

### Negative Analysis Example

<details>
<summary>View negative sample analysis</summary>

<p align="center">
  <img src="Screenshots/img07.png" width="49%" alt="Dark mode negative sentiment analysis result" />
  <img src="Screenshots/img08.png" width="49%" alt="Light mode negative sentiment analysis result" />
</p>
<p align="center"><em>Negative sample with strong sentence-level signals in dark mode | The same negative analysis in light mode</em></p>

</details>

## Strengths of the Current Design

- Runs fully inside a standard Spring Boot application
- Uses a real dataset instead of hardcoded sentiment rules
- Keeps inference lightweight and fast for local demos
- Exposes model information for transparency
- Gives both developer-focused JSON output and business-friendly UI cards
- Bundles the model, dataset resources, frontend, and API in one project

## Limitations

- Accuracy is lower than transformer-based sentiment models
- The dataset is movie-review-oriented, so domain shift can affect product or support text
- The model is English-focused
- Confidence values are model confidence, not fully calibrated probabilities
- Longer sentences have more influence because the summary is length-weighted

## Troubleshooting

### Port `8080` is already in use

Run the app on another port:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### The model artifact is missing

Regenerate it with:

```bash
mvn -q -DskipTests exec:java \
  -Dexec.mainClass=com.datavalley.sentimentanalyzer.training.SentimentModelTrainingCli
```

### The API returns validation errors

Check that:

- the request body is valid JSON
- the `text` field is present
- the `text` field is not blank
- the text length is within `4000` characters

### The UI loads but nothing changes after analysis

- Confirm the backend is running on the expected port
- Check the browser console for failed `fetch` requests
- Verify the API returns JSON from `/api/sentiment`

## References

- Stanford Sentiment Treebank: https://nlp.stanford.edu/sentiment/
- Stanford CoreNLP: https://stanfordnlp.github.io/CoreNLP/
- SST-5 split source used in this project: https://github.com/AcademiaSinicaNLPLab/sentiment_dataset/tree/master/data
- Hugging Face dataset card referencing the same splits: https://huggingface.co/datasets/SetFit/sst5
