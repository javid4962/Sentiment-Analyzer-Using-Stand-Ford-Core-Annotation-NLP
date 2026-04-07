const form = document.getElementById("analyzer-form");
const root = document.documentElement;
const textInput = document.getElementById("text-input");
const charCount = document.getElementById("char-count");
const wordCount = document.getElementById("word-count");
const sentenceEstimate = document.getElementById("sentence-estimate");
const readingTime = document.getElementById("reading-time");
const inputState = document.getElementById("input-state");
const statusMessage = document.getElementById("status-message");
const analyzeButton = document.getElementById("analyze-button");
const clearButton = document.getElementById("clear-button");
const surpriseButton = document.getElementById("surprise-button");
const resultBadge = document.getElementById("result-badge");
const emptyState = document.getElementById("empty-state");
const emptyTitle = document.getElementById("empty-title");
const emptyCopy = document.getElementById("empty-copy");
const resultsContent = document.getElementById("results-content");
const overallLabel = document.getElementById("overall-label");
const analysisTime = document.getElementById("analysis-time");
const analysisSummary = document.getElementById("analysis-summary");
const averageScore = document.getElementById("average-score");
const sentenceCount = document.getElementById("sentence-count");
const distributionCaption = document.getElementById("distribution-caption");
const dominantSignal = document.getElementById("dominant-signal");
const dominantSignalDetail = document.getElementById("dominant-signal-detail");
const breakdown = document.getElementById("breakdown");
const sentenceList = document.getElementById("sentence-list");
const meterRing = document.getElementById("meter-ring");
const meterScore = document.getElementById("meter-score");
const meterCaption = document.getElementById("meter-caption");
const jsonView = document.getElementById("json-view");
const historyView = document.getElementById("history-view");
const historyList = document.getElementById("history-list");
const copySummaryButton = document.getElementById("copy-summary-button");
const toggleJsonButton = document.getElementById("toggle-json-button");
const themeToggle = document.getElementById("theme-toggle");
const themeToggleLabel = document.getElementById("theme-toggle-label");
const sampleButtons = document.querySelectorAll(".sample-chip");
const viewTabs = document.querySelectorAll(".view-tab");

const HISTORY_KEY = "sentiment-analyzer-history";
const THEME_KEY = "sentiment-analyzer-theme";
const MAX_HISTORY_ITEMS = 6;
const MODEL_INFO_ENDPOINT = "/api/sentiment/model";
const themeMediaQuery = window.matchMedia ? window.matchMedia("(prefers-color-scheme: dark)") : null;

const labelClassMap = {
    "Very negative": "very-negative",
    Negative: "negative",
    Neutral: "neutral",
    Positive: "positive",
    "Very positive": "very-positive"
};

let latestPayload = null;
let activeView = "insights";
let historyItems = loadHistory();
let modelInfo = null;

initializeTheme();
updateInputMetrics();
renderHistory();
updateActionButtons(false);
loadModelInfo();

if (themeToggle) {
    themeToggle.addEventListener("click", () => {
        const nextTheme = getCurrentTheme() === "dark" ? "light" : "dark";
        applyTheme(nextTheme, true);
    });
}

if (themeMediaQuery) {
    const syncWithSystemTheme = (event) => {
        if (readStoredTheme()) {
            return;
        }

        applyTheme(event.matches ? "dark" : "light", false);
    };

    if (typeof themeMediaQuery.addEventListener === "function") {
        themeMediaQuery.addEventListener("change", syncWithSystemTheme);
    } else if (typeof themeMediaQuery.addListener === "function") {
        themeMediaQuery.addListener(syncWithSystemTheme);
    }
}

textInput.addEventListener("input", () => {
    updateInputMetrics();
    if (!textInput.value.trim()) {
        setStatus(readyMessage(), "idle");
    }
});

textInput.addEventListener("keydown", (event) => {
    if ((event.ctrlKey || event.metaKey) && event.key === "Enter") {
        event.preventDefault();
        form.requestSubmit();
    }
});

sampleButtons.forEach((button) => {
    button.addEventListener("click", () => {
        textInput.value = button.dataset.sample;
        updateInputMetrics();
        textInput.focus();
        setStatus("Sample loaded. Press Analyze to inspect its tone.", "success");
    });
});

surpriseButton.addEventListener("click", () => {
    const samples = Array.from(sampleButtons);
    const randomSample = samples[Math.floor(Math.random() * samples.length)];
    randomSample.click();
});

clearButton.addEventListener("click", () => {
    textInput.value = "";
    updateInputMetrics();
    textInput.focus();
    setStatus("Input cleared.", "idle");
});

copySummaryButton.addEventListener("click", async () => {
    if (!latestPayload) {
        return;
    }

    const summary = createCopyText(latestPayload);

    try {
        await navigator.clipboard.writeText(summary);
        setStatus("Summary copied to clipboard.", "success");
    } catch (error) {
        setStatus("Clipboard access was unavailable.", "error");
    }
});

toggleJsonButton.addEventListener("click", () => {
    switchView(activeView === "json" ? "insights" : "json");
});

viewTabs.forEach((tab) => {
    tab.addEventListener("click", () => {
        switchView(tab.dataset.view);
    });
});

historyList.addEventListener("click", (event) => {
    const card = event.target.closest("[data-history-id]");
    if (!card) {
        return;
    }

    const historyId = card.dataset.historyId;
    const item = historyItems.find((entry) => entry.id === historyId);
    if (!item) {
        return;
    }

    jsonView.textContent = JSON.stringify(item.payload, null, 2);
    switchView("json");
    setStatus("Loaded saved analysis snapshot into the JSON view.", "success");
});

form.addEventListener("submit", async (event) => {
    event.preventDefault();

    const text = textInput.value.trim();
    if (!text) {
        showError("Enter some text before running analysis.");
        return;
    }

    setLoading(true);

    try {
        const response = await fetch("/api/sentiment", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ text })
        });

        const payload = await response.json();

        if (!response.ok) {
            throw new Error(payload.message || "Sentiment analysis failed.");
        }

        renderResults(payload);
        setStatus("Analysis completed successfully.", "success");
    } catch (error) {
        showError(error.message || "Sentiment analysis failed.");
    } finally {
        setLoading(false);
    }
});

function setLoading(isLoading) {
    analyzeButton.disabled = isLoading;
    analyzeButton.textContent = isLoading ? "Analyzing..." : "Analyze Text";
    updateActionButtons(isLoading);
    setStatus(isLoading ? "Running the SST-5 trained model..." : statusMessage.textContent, isLoading ? "idle" : statusMessage.dataset.state || "idle");
}

async function loadModelInfo() {
    try {
        const response = await fetch(MODEL_INFO_ENDPOINT);
        if (!response.ok) {
            return;
        }

        modelInfo = await response.json();
        if (!textInput.value.trim()) {
            setStatus(readyMessage(), "idle");
        }
    } catch (error) {
        // Keep the interface usable even if model metadata cannot be fetched.
    }
}

function initializeTheme() {
    const savedTheme = readStoredTheme();
    const initialTheme = savedTheme || root.dataset.theme || (themeMediaQuery && themeMediaQuery.matches ? "dark" : "light");
    root.dataset.theme = initialTheme === "dark" ? "dark" : "light";
    updateThemeToggle();
}

function applyTheme(theme, persist) {
    root.dataset.theme = theme === "dark" ? "dark" : "light";

    if (persist) {
        writeStoredTheme(root.dataset.theme);
    }

    updateThemeToggle();
}

function updateThemeToggle() {
    if (!themeToggle || !themeToggleLabel) {
        return;
    }

    const currentTheme = getCurrentTheme();
    const nextTheme = currentTheme === "dark" ? "light" : "dark";
    themeToggleLabel.textContent = currentTheme === "dark" ? "Dark mode" : "Light mode";
    themeToggle.setAttribute("aria-label", `Switch to ${nextTheme} mode`);
    themeToggle.dataset.activeTheme = currentTheme;
}

function getCurrentTheme() {
    return root.dataset.theme === "dark" ? "dark" : "light";
}

function readStoredTheme() {
    try {
        const savedTheme = localStorage.getItem(THEME_KEY);
        return savedTheme === "dark" || savedTheme === "light" ? savedTheme : null;
    } catch (error) {
        return null;
    }
}

function writeStoredTheme(theme) {
    try {
        localStorage.setItem(THEME_KEY, theme);
    } catch (error) {
        // Ignore storage issues and keep the current session functional.
    }
}

function updateActionButtons(isLoading) {
    clearButton.disabled = isLoading;
    surpriseButton.disabled = isLoading;
    copySummaryButton.disabled = !latestPayload || isLoading;
    toggleJsonButton.disabled = !latestPayload || isLoading;
}

function updateInputMetrics() {
    const text = textInput.value;
    const trimmed = text.trim();
    const words = countWords(trimmed);
    const sentences = countSentences(trimmed);
    const seconds = words === 0 ? 0 : Math.max(5, Math.round((words / 200) * 60));

    charCount.textContent = `${text.length} / 4000`;
    wordCount.textContent = String(words);
    sentenceEstimate.textContent = String(sentences);
    readingTime.textContent = seconds >= 60 ? `${Math.ceil(seconds / 60)} min` : `${seconds} sec`;

    if (!trimmed) {
        inputState.textContent = "Waiting";
    } else if (words < 4) {
        inputState.textContent = "Add more";
    } else {
        inputState.textContent = "Ready";
    }
}

function renderResults(payload) {
    latestPayload = payload;
    document.body.dataset.tone = toLabelClass(payload.overallLabel);

    emptyState.classList.add("hidden");
    resultsContent.classList.remove("hidden");

    const badgeClass = toLabelClass(payload.overallLabel);
    const strongestSentence = findStrongestSentence(payload.sentences);
    const normalized = Number(payload.normalizedScore);

    resultBadge.className = `result-badge ${badgeClass}`;
    resultBadge.textContent = payload.overallLabel;

    overallLabel.textContent = payload.overallLabel;
    overallLabel.className = badgeClass;
    analysisTime.textContent = formatTimestamp(payload.analyzedAt);
    analysisSummary.textContent = buildNarrativeSummary(payload, strongestSentence);

    averageScore.textContent = Number(payload.averageScore).toFixed(2);
    sentenceCount.textContent = String(payload.sentenceCount);
    distributionCaption.textContent = `${payload.sentenceCount} sentence${payload.sentenceCount === 1 ? "" : "s"} analyzed`;

    dominantSignal.textContent = strongestSentence ? strongestSentence.label : "Neutral";
    dominantSignal.className = strongestSentence ? toLabelClass(strongestSentence.label) : "neutral";
    dominantSignalDetail.textContent = strongestSentence
        ? `Sentence ${strongestSentence.index}: "${truncate(strongestSentence.text, 96)}" with ${formatPercent(strongestSentence.confidence)} confidence`
        : "Run an analysis to identify the sentence with the strongest emotional pull.";

    meterRing.className = `meter-ring ${badgeClass}`;
    meterRing.style.setProperty("--meter-value", String(Math.max(0, Math.min(100, ((normalized + 1) / 2) * 100))));
    meterScore.textContent = normalized.toFixed(2);
    meterCaption.textContent = describeMeter(payload.overallLabel, normalized);

    jsonView.textContent = JSON.stringify(payload, null, 2);

    renderBreakdown(payload.labelBreakdown, payload.sentenceCount);
    renderSentenceList(payload.sentences);
    addHistory(payload);
    renderHistory();
    switchView("insights");
    updateActionButtons(false);
}

function renderBreakdown(labelBreakdown, totalSentences) {
    breakdown.innerHTML = "";

    Object.entries(labelBreakdown).forEach(([label, count]) => {
        const percentage = totalSentences === 0 ? 0 : Math.round((count / totalSentences) * 100);
        const card = document.createElement("article");
        card.className = "breakdown-card";
        card.innerHTML = `
            <span class="${toLabelClass(label)}">${label}</span>
            <strong>${count}</strong>
            <span class="distribution-count">${percentage}% of input</span>
            <div class="distribution-bar">
                <div class="distribution-fill" style="width: ${percentage}%;"></div>
            </div>
        `;
        breakdown.appendChild(card);
    });
}

function renderSentenceList(sentences) {
    sentenceList.innerHTML = "";

    sentences.forEach((sentence) => {
        const badgeClass = toLabelClass(sentence.label);
        const width = ((sentence.score + 1) / 5) * 100;
        const card = document.createElement("article");
        card.className = `sentence-card ${badgeClass}`;
        card.innerHTML = `
            <div class="sentence-top">
                <strong>Sentence ${sentence.index}</strong>
                <span class="result-badge ${badgeClass}">${sentence.label}</span>
            </div>
            <p class="sentence-text">${escapeHtml(sentence.text)}</p>
            <div class="sentence-track">
                <div class="sentence-fill" style="width: ${width}%;"></div>
            </div>
            <p class="sentence-meta">Score ${sentence.score} / 4 - Confidence ${formatPercent(sentence.confidence)} - Influence ${sentence.influence}</p>
        `;
        sentenceList.appendChild(card);
    });
}

function switchView(view) {
    activeView = view;

    document.getElementById("insights-view").classList.toggle("hidden", view !== "insights");
    jsonView.classList.toggle("hidden", view !== "json");
    historyView.classList.toggle("hidden", view !== "history");

    viewTabs.forEach((tab) => {
        tab.classList.toggle("active", tab.dataset.view === view);
    });

    toggleJsonButton.textContent = view === "json" ? "View Insights" : "View JSON";
}

function renderHistory() {
    historyList.innerHTML = "";

    if (historyItems.length === 0) {
        historyList.innerHTML = `
            <div class="history-placeholder">
                Your recent analyses will appear here after the first successful request.
            </div>
        `;
        return;
    }

    historyItems.forEach((item) => {
        const card = document.createElement("article");
        const badgeClass = toLabelClass(item.payload.overallLabel);
        card.className = "history-card";
        card.dataset.historyId = item.id;
        card.innerHTML = `
            <div class="sentence-top">
                <h4>${escapeHtml(item.payload.overallLabel)}</h4>
                <span class="result-badge ${badgeClass}">${Number(item.payload.normalizedScore).toFixed(2)}</span>
            </div>
            <p class="history-copy">${escapeHtml(truncate(item.payload.originalText, 140))}</p>
            <span class="history-meta">${formatTimestamp(item.payload.analyzedAt)}</span>
        `;
        historyList.appendChild(card);
    });
}

function addHistory(payload) {
    const historyEntry = {
        id: createHistoryId(),
        payload
    };

    historyItems = [historyEntry, ...historyItems]
        .slice(0, MAX_HISTORY_ITEMS)
        .filter((item, index, array) => index === array.findIndex((entry) => entry.payload.analyzedAt === item.payload.analyzedAt));

    saveHistory(historyItems);
}

function loadHistory() {
    try {
        const rawValue = localStorage.getItem(HISTORY_KEY);
        if (!rawValue) {
            return [];
        }

        const parsedValue = JSON.parse(rawValue);
        return Array.isArray(parsedValue) ? parsedValue : [];
    } catch (error) {
        return [];
    }
}

function saveHistory(items) {
    try {
        localStorage.setItem(HISTORY_KEY, JSON.stringify(items));
    } catch (error) {
        // Ignore storage issues and keep the current session functional.
    }
}

function showError(message) {
    latestPayload = null;
    document.body.dataset.tone = "neutral";
    emptyState.classList.remove("hidden");
    resultsContent.classList.add("hidden");
    emptyTitle.textContent = "Analysis failed";
    emptyCopy.textContent = message;
    resultBadge.className = "result-badge neutral";
    resultBadge.textContent = "Error";
    setStatus(message, "error");
    updateActionButtons(false);
}

function setStatus(message, state) {
    statusMessage.textContent = message;
    statusMessage.dataset.state = state;
}

function countWords(text) {
    return text ? text.split(/\s+/).filter(Boolean).length : 0;
}

function countSentences(text) {
    if (!text) {
        return 0;
    }

    const matches = text.match(/[^.!?]+[.!?]*/g) || [];
    return matches.map((item) => item.trim()).filter(Boolean).length;
}

function findStrongestSentence(sentences) {
    if (!Array.isArray(sentences) || sentences.length === 0) {
        return null;
    }

    return [...sentences].sort((left, right) => {
        const leftDistance = Math.abs(left.score - 2);
        const rightDistance = Math.abs(right.score - 2);
        return rightDistance - leftDistance;
    })[0];
}

function buildNarrativeSummary(payload, strongestSentence) {
    const base = `Overall tone is ${payload.overallLabel.toLowerCase()} with a normalized score of ${Number(payload.normalizedScore).toFixed(2)}. Confidence is ${formatPercent(payload.confidence)} using ${payload.modelName} in ${payload.inferenceTimeMs} ms.`;
    if (!strongestSentence) {
        return base;
    }

    return `${base} The strongest emotional signal appears in sentence ${strongestSentence.index}: "${truncate(strongestSentence.text, 92)}".`;
}

function describeMeter(label, normalizedScore) {
    if (normalizedScore <= -0.65) {
        return `The text lands firmly in ${label.toLowerCase()} territory with consistently harsh language.`;
    }
    if (normalizedScore < -0.15) {
        return `Negative sentiment dominates, though some sentences may soften the overall tone.`;
    }
    if (normalizedScore <= 0.15) {
        return "The writing is fairly balanced, with no strong emotional tilt overall.";
    }
    if (normalizedScore < 0.65) {
        return "Positive language leads the result, but the tone still has some variation.";
    }
    return `The text is strongly ${label.toLowerCase()} and reads as clearly enthusiastic.`;
}

function createCopyText(payload) {
    return [
        `Sentiment summary: ${payload.overallLabel}`,
        `Model: ${payload.modelName}`,
        `Average score: ${Number(payload.averageScore).toFixed(2)} / 4`,
        `Normalized score: ${Number(payload.normalizedScore).toFixed(2)}`,
        `Confidence: ${formatPercent(payload.confidence)}`,
        `Latency: ${payload.inferenceTimeMs} ms`,
        `Sentence count: ${payload.sentenceCount}`,
        `Original text: ${payload.originalText}`
    ].join("\n");
}

function readyMessage() {
    if (!modelInfo) {
        return "Ready for analysis with the SST-5 model.";
    }

    return `Ready. ${modelInfo.modelName} loaded with ${formatPercent(modelInfo.testAccuracy)} test accuracy.`;
}

function formatTimestamp(timestamp) {
    try {
        return new Date(timestamp).toLocaleString();
    } catch (error) {
        return timestamp;
    }
}

function truncate(text, limit) {
    return text.length <= limit ? text : `${text.slice(0, limit - 1)}...`;
}

function formatPercent(value) {
    return `${Math.round(Number(value) * 100)}%`;
}

function createHistoryId() {
    if (typeof crypto !== "undefined" && typeof crypto.randomUUID === "function") {
        return crypto.randomUUID();
    }

    return `history-${Date.now()}-${Math.random().toString(16).slice(2)}`;
}

function toLabelClass(label) {
    return labelClassMap[label] || "neutral";
}

function escapeHtml(text) {
    return text
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#39;");
}
