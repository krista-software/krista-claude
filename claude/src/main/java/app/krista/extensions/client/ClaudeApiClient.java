/*
 * Claude Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package app.krista.extensions.client;

import app.krista.extensions.dto.Discussion;
import app.krista.extensions.dto.DocumentSet;
import app.krista.extensions.model.ClaudeModel;
import app.krista.extensions.util.NonRetryableIOException;
import app.krista.extensions.util.RetryHelper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import okhttp3.*;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import static app.krista.extensions.util.Constants.*;

public class ClaudeApiClient {
    private static final String ANTHROPIC_VERSION = "2023-06-01";
    private static final String ANTHROPIC_BETA = "pdfs-2024-09-25";
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(ClaudeApiClient.class);


    // Shared default OkHttpClient — reuses connection pool and thread pool across all instances
    // OkHttp recommends sharing a single instance for efficiency
    private static final OkHttpClient DEFAULT_HTTP_CLIENT = new OkHttpClient.Builder()
            .connectTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(DEFAULT_READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build();

    // Variants of the shared client for models that need a longer read timeout (see ClaudeModel).
    // newBuilder() shares the connection pool and dispatcher with DEFAULT_HTTP_CLIENT.
    private static final Map<Integer, OkHttpClient> READ_TIMEOUT_CLIENTS = new ConcurrentHashMap<>();

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;
    // Empty for a model ID outside the ClaudeModel catalog; such requests get conservative defaults.
    private final Optional<ClaudeModel> modelProfile;
    private final RetryHelper retryHelper;

    // Builder pattern for flexible configuration
    public static class Builder {
        private String apiKey;
        private String model = DEFAULT_MODEL;
        private int connectTimeout = DEFAULT_TIMEOUT_SECONDS;
        private int readTimeout = DEFAULT_READ_TIMEOUT_SECONDS;
        private int writeTimeout = DEFAULT_TIMEOUT_SECONDS;
        private boolean readTimeoutSet;
        private OkHttpClient httpClient;

        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder model(ClaudeModel model) {
            this.model = model.apiId();
            return this;
        }

        public Builder connectTimeout(int seconds) {
            this.connectTimeout = seconds;
            return this;
        }

        /**
         * Overrides the read timeout. When not set, the selected model's read timeout is used.
         */
        public Builder readTimeout(int seconds) {
            this.readTimeout = seconds;
            this.readTimeoutSet = true;
            return this;
        }

        public Builder writeTimeout(int seconds) {
            this.writeTimeout = seconds;
            return this;
        }

        /**
         * Provide a custom OkHttpClient instance. When set, timeout settings on this builder are ignored.
         * Use this to share a single OkHttpClient across multiple ClaudeApiClient instances.
         *
         * @param httpClient the OkHttpClient to use
         * @return this builder
         */
        public Builder httpClient(OkHttpClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }

        public ClaudeApiClient build() {
            return new ClaudeApiClient(this);
        }
    }

    // Private constructor using builder
    private ClaudeApiClient(Builder builder) {
        if (builder.apiKey == null || builder.apiKey.isEmpty()) {
            throw new IllegalArgumentException(API_KEY_EMPTY_ERROR);
        }

        this.modelProfile = ClaudeModel.fromApiId(builder.model);

        if (builder.httpClient != null) {
            // Use explicitly provided OkHttpClient
            this.httpClient = builder.httpClient;
        } else if (!builder.readTimeoutSet
                && builder.connectTimeout == DEFAULT_TIMEOUT_SECONDS
                && builder.writeTimeout == DEFAULT_TIMEOUT_SECONDS) {
            // No timeout overrides — reuse the shared client, with the selected model's read timeout
            this.httpClient = sharedClientWithReadTimeout(
                    modelProfile.map(ClaudeModel::readTimeoutSeconds).orElse(DEFAULT_READ_TIMEOUT_SECONDS));
        } else {
            // Custom timeouts — create a dedicated client
            this.httpClient = new OkHttpClient.Builder()
                    .connectTimeout(builder.connectTimeout, TimeUnit.SECONDS)
                    .readTimeout(builder.readTimeout, TimeUnit.SECONDS)
                    .writeTimeout(builder.writeTimeout, TimeUnit.SECONDS)
                    .build();
        }

        this.objectMapper = new ObjectMapper();
        this.apiKey = builder.apiKey;
        this.model = builder.model;

        // Initialize retry helper with defaults
        this.retryHelper = RetryHelper.builder()
                .maxAttempts(3)
                .initialDelay(1000)      // 1 second
                .maxDelay(30000)         // 30 seconds
                .backoffMultiplier(2.0)
                .build();
    }

    // Static factory method for easy instantiation
    public static Builder create() {
        return new Builder();
    }

    /**
     * Creates a client for the model the connection selected in the "Model" dropdown.
     *
     * @param apiKey         the Claude API key
     * @param modelSelection the dropdown value (display name); null/blank/unknown resolves to the default model
     * @return a client configured for the selected model
     */
    public static ClaudeApiClient forSelectedModel(String apiKey, String modelSelection) {
        return create().apiKey(apiKey).model(ClaudeModel.fromSelection(modelSelection)).build();
    }

    private static OkHttpClient sharedClientWithReadTimeout(int readTimeoutSeconds) {
        if (readTimeoutSeconds == DEFAULT_READ_TIMEOUT_SECONDS) {
            return DEFAULT_HTTP_CLIENT;
        }
        return READ_TIMEOUT_CLIENTS.computeIfAbsent(readTimeoutSeconds, seconds ->
                DEFAULT_HTTP_CLIENT.newBuilder().readTimeout(seconds, TimeUnit.SECONDS).build());
    }

    /**
     * Applies everything that depends on the selected model: model ID, max_tokens, sampling parameters
     * and effort. Every request builder calls this, so no other code branches on the model.
     *
     * @param rootNode    the request body being built
     * @param temperature optional temperature (sent only to models that accept sampling parameters)
     * @param topK        optional top_k (same)
     * @param topP        optional top_p (same; ignored when temperature is set)
     * @param maxTokens   optional max tokens; the model's default is used when null or not positive
     */
    private void applyModelSettings(ObjectNode rootNode, Double temperature, Double topK, Double topP, Double maxTokens) {
        rootNode.put("model", model);

        int maxTokensValue = (maxTokens != null && maxTokens > 0)
                ? maxTokens.intValue()
                : modelProfile.map(ClaudeModel::defaultMaxTokens).orElse(DEFAULT_MAX_TOKENS);
        rootNode.put("max_tokens", maxTokensValue);

        boolean samplingRequested = temperature != null || topP != null || topK != null;
        if (samplingRequested) {
            LOGGER.info("Received LLM parameters - temperature: {}, topK: {}, topP: {}, maxTokens: {}",
                    temperature, topK, topP, maxTokens);
        }

        // Sampling parameters (temperature/top_p/top_k) are only accepted by some models.
        // Newer models reject them with HTTP 400, so omit them there (see ClaudeModel).
        if (modelProfile.map(ClaudeModel::supportsSampling).orElse(false)) {
            // Set temperature or top_p (Claude supports only one, temperature takes priority)
            if (temperature != null && temperature >= 0.0 && temperature <= 1.0) {
                LOGGER.info("Using temperature: {}", temperature);
                rootNode.put("temperature", temperature);
                if (topP != null) {
                    LOGGER.info("Ignoring topP: {} (temperature takes priority, Claude supports only one)", topP);
                }
            } else if (topP != null && topP >= 0.0 && topP <= 1.0) {
                LOGGER.info("Using top_p: {} (temperature not provided)", topP);
                rootNode.put("top_p", topP);
            }

            // Set top_k if provided (Claude accepts positive integers)
            if (topK != null && topK > 0) {
                LOGGER.info("Using top_k: {}", topK.intValue());
                rootNode.put("top_k", topK.intValue());
            }
        } else if (samplingRequested) {
            LOGGER.info("Model '{}' does not accept temperature/top_p/top_k; ignoring these parameters", model);
        }

        modelProfile.map(ClaudeModel::effort)
                .ifPresent(effort -> rootNode.putObject("output_config").put("effort", effort));

        LOGGER.info("Final LLM request parameters - model: {}, max_tokens: {}, effort: {}, temperature: {}, top_k: {}, top_p: {}",
                model,
                rootNode.get("max_tokens"),
                rootNode.has("output_config") ? rootNode.get("output_config").get("effort") : "not set",
                rootNode.has("temperature") ? rootNode.get("temperature") : "not set",
                rootNode.has("top_k") ? rootNode.get("top_k") : "not set",
                rootNode.has("top_p") ? rootNode.get("top_p") : "not set");
    }

    /**
     * Test the API connection to verify the API key and endpoint.
     *
     * @return true if the connection is successful, false otherwise.
     */
    public boolean testConnection() {
        String testPrompt = "Test connection";
        try {
            // Create a simple test request
            String requestBody = createSimpleRequestBody(testPrompt);
            Request request = buildRequest(requestBody);

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    LOGGER.info("Test connection successful");
                    return true;
                } else {
                    LOGGER.warn("Test connection failed: Status Code {}", response.code());
                    if (response.body() != null) {
                        LOGGER.warn("Response Body: {}", response.body().string());
                    }
                    return false;
                }
            }
        } catch (IOException cause) {
            LOGGER.warn("Test connection failed: {}", cause.getMessage());
            return false;
        }
    }

    /**
     * Send a query with documents and context
     *
     * @param files        List of document sets to include
     * @param messages     Previous discussion messages
     * @param instructions Additional context instructions
     * @param query        User's current query
     * @return Response from Claude API
     */
    public String queryWithDocuments(
            List<DocumentSet> files,
            List<Discussion.DiscussionMessage> messages,
            List<String> instructions,
            String query
    ) throws IOException {
        return executeWithRetry(() -> {
            String requestBody = createRequestBody(files, messages, instructions, query);
            Request request = buildRequest(requestBody);

            try (Response response = httpClient.newCall(request).execute()) {
                return handleResponse(response);
            }
        }, "Claude API Query With Documents");
    }

    /**
     * Send a simple text query
     *
     * @param prompt User's query
     * @return Response from Claude API
     */
    public String query(String prompt) throws IOException {
        return executeWithRetry(() -> {
            String requestBody = createSimpleRequestBody(prompt);
            Request request = buildRequest(requestBody);

            try (Response response = httpClient.newCall(request).execute()) {
                return handleResponse(response);
            }
        }, "Claude API Query");
    }

    public String queryWithContext(String contextInstruction, String query) throws IOException {
        return executeWithRetry(() -> {
            String requestBody = createContextualRequestBody(contextInstruction, query);
            Request request = buildRequest(requestBody);

            try (Response response = httpClient.newCall(request).execute()) {
                return handleResponse(response);
            }
        }, "Claude API Query With Context");
    }

    /**
     * Send a query with custom settings like temperature, topK, topP, and maxTokens
     *
     * @param userPrompt User's query
     * @param systemPrompt System prompt (optional)
     * @param temperature Controls randomness (0.0 to 1.0)
     * @param topK Number of top tokens to consider
     * @param topP Cumulative probability threshold
     * @param maxTokens Maximum tokens in response
     * @return Response from Claude API
     */
    public String queryWithSettings(String userPrompt, String systemPrompt, Double temperature,
                                   Double topK, Double topP, Double maxTokens) throws IOException {
        return executeWithRetry(() -> {
            String requestBody = createCustomSettingsRequestBody(userPrompt, systemPrompt, temperature, topK, topP, maxTokens);
            Request request = buildRequest(requestBody);

            try (Response response = httpClient.newCall(request).execute()) {
                return handleResponse(response);
            }
        }, "Claude API Query With Settings");
    }

    /**
     * Creates a JSON request body for contextual queries.
     * Builds a Claude API request with optional system-level context instructions.
     *
     * @param contextInstruction optional system-level instructions to guide Claude's behavior
     * @param query the user's query text
     * @return JSON string formatted for Claude API
     * @throws RuntimeException if JSON serialization fails
     */
    private String createContextualRequestBody(String contextInstruction, String query) {
        ObjectNode rootNode = objectMapper.createObjectNode();
        applyModelSettings(rootNode, null, null, null, null);

        if (contextInstruction != null && !contextInstruction.trim().isEmpty()) {
            rootNode.put("system", contextInstruction);
        }

        ArrayNode messagesArray = rootNode.putArray("messages");
        ObjectNode messageObject = objectMapper.createObjectNode();
        messageObject.put("role", "user");
        messageObject.put("content", query != null ? query : "");
        messagesArray.add(messageObject);

        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);
        } catch (JsonProcessingException cause) {
            LOGGER.error("Failed to create contextual request body:{}", cause.getMessage());
            throw new RuntimeException("Failed to create contextual request body", cause);
        }
    }

    /**
     * Creates a JSON request body with custom model settings.
     * Allows fine-tuning of Claude's behavior through temperature, top-k, top-p, and max tokens parameters.
     *
     * @param userPrompt the user's query text
     * @param systemPrompt optional system-level instructions
     * @param temperature controls randomness (0.0-1.0, lower is more deterministic)
     * @param topK limits vocabulary to top K tokens
     * @param topP nucleus sampling threshold (0.0-1.0)
     * @param maxTokens maximum tokens in the response
     * @return JSON string formatted for Claude API
     * @throws RuntimeException if JSON serialization fails
     */
    private String createCustomSettingsRequestBody(String userPrompt, String systemPrompt,
                                                  Double temperature, Double topK, Double topP, Double maxTokens) {
        ObjectNode rootNode = objectMapper.createObjectNode();
        applyModelSettings(rootNode, temperature, topK, topP, maxTokens);

        // Set system prompt if provided
        if (systemPrompt != null && !systemPrompt.trim().isEmpty()) {
            rootNode.put("system", systemPrompt);
        }

        // Create messages array with user prompt
        ArrayNode messagesArray = rootNode.putArray("messages");
        ObjectNode messageObject = objectMapper.createObjectNode();
        messageObject.put("role", "user");
        messageObject.put("content", userPrompt != null ? userPrompt : "");
        messagesArray.add(messageObject);

        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);
        } catch (JsonProcessingException cause) {
            LOGGER.error("Failed to create custom settings request body:{}", cause.getMessage());
            throw new RuntimeException("Failed to create custom settings request body", cause);
        }
    }

    private Request buildRequest(String requestBody) {
        LOGGER.info("Sending request to Claude API using model '{}'", model);
        return new Request.Builder()
                .url(DEFAULT_API_URL)
                .addHeader("x-api-key", apiKey)
                .addHeader("Content-Type", "application/json")
                .addHeader("anthropic-version", ANTHROPIC_VERSION)
                .addHeader("anthropic-beta", ANTHROPIC_BETA)
                .post(RequestBody.create(
                        MediaType.parse("application/json"),
                        requestBody
                ))
                .build();
    }

    /**
     * Handles HTTP responses from Claude API and extracts the response text or throws appropriate errors.
     * Provides detailed, user-friendly error messages for different HTTP status codes.
     *
     * Logging Strategy:
     * - ERROR: Only for genuine system/developer issues (401, 403, 500-504)
     * - WARN: For user input issues and rate limits (400, 429)
     * - INFO: For retryable transient issues
     *
     * @param response the HTTP response from Claude API
     * @return the extracted response text from Claude
     * @throws IOException with user-friendly error messages for various failure scenarios
     */
    private String handleResponse(Response response) throws IOException {
        if (response.isSuccessful() && response.body() != null) {
            String responseBody = response.body().string();
            return extractResponseText(responseBody);
        } else {
            ResponseBody responseBody = response.body();
            String errorBody = responseBody != null ? responseBody.string() : "No response body";

            switch (response.code()) {
                case 400:
                    // USER INPUT ERROR - Log at WARN level (not developer's fault)
                    String specificError = parseClaudeError(errorBody);

                    if (errorBody.contains("invalid_request_error")) {
                        if (errorBody.contains("too_many_tokens") || errorBody.contains("token") || errorBody.contains("maximum")) {
                            LOGGER.warn("User input exceeds token limit - Status: 400, Error: {}", specificError);
                            throw new IOException("Request exceeds Claude's token limit. The input (including context, documents, and conversation history) is too large. Please reduce the input size or split into smaller requests. Details: " + specificError);
                        } else if (errorBody.contains("invalid_image") || errorBody.contains("base64") || errorBody.contains("image")) {
                            LOGGER.warn("Invalid image data provided by user - Status: 400, Error: {}", specificError);
                            throw new IOException("Invalid image data. Please ensure images are properly Base64-encoded and in a supported format (PNG, JPEG, GIF, WebP). Details: " + specificError);
                        } else {
                            LOGGER.warn("Invalid request format from user - Status: 400, Error: {}", specificError);
                            throw new IOException("Invalid request format. Please check your input parameters. Details: " + specificError);
                        }
                    } else {
                        LOGGER.warn("Bad request from user - Status: 400, Error: {}", specificError);
                        throw new IOException("Request could not be processed. Please verify your input and try again. Details: " + specificError);
                    }

                case 401:
                    // USER CONFIGURATION ERROR - Log at INFO level (user needs to configure correct API key)
                    LOGGER.info("Authentication failed: Invalid or missing Claude API key - Status: 401. User needs to verify API key configuration.");
                    throw new IOException("Authentication failed. Your Claude API key is invalid, expired, or missing. Please verify your API key in the extension configuration.");

                case 403:
                    // USER CONFIGURATION ERROR - Log at INFO level (user's API key lacks permissions)
                    LOGGER.info("Access denied: API key lacks required permissions - Status: 403. Details: {}", parseClaudeError(errorBody));
                    throw new IOException("Access denied. Your API key doesn't have permission to perform this operation. Please check your Anthropic account permissions.");

                case 429:
                    // RATE LIMIT - Log at WARN level (expected in production, will retry)
                    String rateLimitError = parseClaudeError(errorBody);
                    LOGGER.warn("Rate limit exceeded - Status: 429, will retry with backoff. Details: {}", rateLimitError);
                    throw new IOException("Rate limit exceeded. You've made too many requests to Claude API. Please wait a few moments before trying again. Details: " + rateLimitError);

                case 500:
                case 502:
                case 503:
                case 504:
                case 529:
                    // TRANSIENT SERVER ERROR - Log at WARN level (temporary, will retry)
                    // 529 = Overloaded (Claude API is experiencing high load)
                    String serverErrorType = response.code() == 529 ? "overloaded" : "temporarily unavailable";
                    LOGGER.warn("Claude API {} - Status: {}, will retry. Details: {}", serverErrorType, response.code(), parseClaudeError(errorBody));
                    throw new IOException("Claude API is " + serverErrorType + " (Error " + response.code() + "). This is usually temporary. Please try again in a few moments.");

                default:
                    // UNKNOWN ERROR - Log at ERROR level (developer should investigate)
                    LOGGER.error("UNEXPECTED ERROR: Unknown status code - Status: {}, Response: {}", response.code(), errorBody);
                    throw new IOException("Request failed with status code " + response.code() + ". Please try again or contact support if the issue persists.");
            }
        }
    }

    /**
     * Parses error messages from Claude API error responses.
     * Attempts to extract the error message from the JSON error structure.
     *
     * @param errorBody the raw error response body from Claude API
     * @return the parsed error message, or the original error body if parsing fails
     */
    private String parseClaudeError(String errorBody) {
        try {
            JsonNode errorJson = objectMapper.readTree(errorBody);
            if (errorJson.has("error") && errorJson.get("error").has("message")) {
                return errorJson.get("error").get("message").asText();
            }
            if (errorJson.has("message")) {
                return errorJson.get("message").asText();
            }
            return errorBody;

        } catch (JsonProcessingException e) {
            LOGGER.debug("Could not parse error JSON from: {}", errorBody);
            return errorBody;
        }
    }

    /**
     * Extracts the answer text from a successful Claude API response.
     *
     * <p>The response's content array is not guaranteed to start with a text block: models that think by
     * default (Claude Sonnet 5.5, Claude Opus 5.5) return a {@code thinking} block first, and a long answer
     * can be split across several text blocks. All text blocks are joined in order; other block types are
     * skipped.</p>
     *
     * @param responseBody the raw JSON response body from Claude API
     * @return the answer text, or empty string if the response has no content array
     * @throws NonRetryableIOException if Claude declined the request, or produced no answer text
     *                                 (e.g. its thinking used up max_tokens)
     * @throws RuntimeException if JSON parsing fails
     */
    private String extractResponseText(String responseBody) throws NonRetryableIOException {
        JsonNode responseJson;
        try {
            responseJson = objectMapper.readTree(responseBody);
        } catch (JsonProcessingException cause) {
            LOGGER.error("Failed to parse response", cause);
            throw new RuntimeException("Failed to parse JSON response", cause);
        }

        String stopReason = responseJson.path("stop_reason").asText(null);
        if ("refusal".equals(stopReason)) {
            String category = responseJson.path("stop_details").path("category").asText("unspecified");
            LOGGER.warn("Claude declined the request - stop_reason: refusal, category: {}", category);
            throw new NonRetryableIOException("Claude declined to respond to this request (stop_reason: refusal, category: "
                    + category + "). Try rephrasing the request, or select a different model in the extension configuration.");
        }

        if (!responseJson.has("content")) {
            return "";
        }

        StringBuilder text = new StringBuilder();
        List<String> blockTypes = new ArrayList<>();
        boolean hasTextBlock = false;
        for (JsonNode block : responseJson.path("content")) {
            String type = block.path("type").asText();
            blockTypes.add(type);
            if ("text".equals(type) && block.hasNonNull("text")) {
                hasTextBlock = true;
                text.append(block.get("text").asText());
            }
        }

        if (!hasTextBlock) {
            LOGGER.warn("Claude returned no answer text - stop_reason: {}, content block types: {}", stopReason, blockTypes);
            LOGGER.debug("Response body without text (first 500 chars): {}",
                    responseBody.length() > 500 ? responseBody.substring(0, 500) : responseBody);
            if ("max_tokens".equals(stopReason)) {
                throw new NonRetryableIOException("Claude reached the max tokens limit before writing an answer "
                        + "(its thinking used up the limit; content block types: " + blockTypes
                        + "). Increase Max Tokens, or shorten the input.");
            }
            throw new NonRetryableIOException("Claude returned no answer text (stop_reason: " + stopReason
                    + ", content block types: " + blockTypes + ").");
        }

        if ("max_tokens".equals(stopReason)) {
            LOGGER.warn("Claude's answer was cut off at the max tokens limit - returning the partial answer");
        }
        return text.toString();
    }

    /**
     * Creates a comprehensive request body for document-based Q&A queries.
     * Combines documents, conversation history, instructions, and the current query into a single request.
     * This method builds a multi-part message structure that includes system prompts, previous messages,
     * and document attachments.
     *
     * @param files the list of documents to include in the request
     * @param messages the conversation history from the discussion
     * @param instructions contextual instructions to guide Claude's responses
     * @param query the current user query
     * @return JSON string formatted for Claude API with all contextual information
     * @throws RuntimeException if JSON serialization fails
     */
    private String createRequestBody(
            List<DocumentSet> files,
            List<Discussion.DiscussionMessage> messages,
            List<String> instructions,
            String query
    ) {
        ObjectNode rootNode = objectMapper.createObjectNode();
        applyModelSettings(rootNode, null, null, null, null);

        // Create system prompt
        String systemPrompt = "You are an AI assistant replying to user queries by referring to given documents. " +
                "Consider the following additional context: " + String.join(", ", instructions);
        rootNode.put("system", systemPrompt);

        // Create messages array
        ArrayNode messagesArray = rootNode.putArray("messages");

        // Add instruction messages
        ObjectNode instructionMessage = objectMapper.createObjectNode();
        instructionMessage.put("role", "user");
        instructionMessage.put("content", String.join(", ", instructions));
        messagesArray.add(instructionMessage);

        // Add previous discussion messages
        messages.forEach(entry -> {
            ObjectNode messageObject = objectMapper.createObjectNode();
            messageObject.put("role", entry.getRole());
            messageObject.put("content", entry.getContent());
            messagesArray.add(messageObject);
        });

        // Add files and query
        ObjectNode fileMessageObject = createFileMessageObject(files, query);
        messagesArray.add(fileMessageObject);

        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);
        } catch (JsonProcessingException cause) {
            LOGGER.error("Failed to create request body: {}", cause.getMessage(), cause);
            throw new RuntimeException("Unable to format the request for Claude API. This is an internal error. Please contact support if this persists.", cause);
        }
    }

    private String createSimpleRequestBody(String prompt) {
        ObjectNode rootNode = objectMapper.createObjectNode();
        applyModelSettings(rootNode, null, null, null, null);

        ArrayNode messagesArray = rootNode.putArray("messages");
        ObjectNode messageObject = objectMapper.createObjectNode();
        messageObject.put("role", "user");
        messageObject.put("content", prompt != null && !prompt.trim().isEmpty() ? prompt : "Hello");
        messagesArray.add(messageObject);

        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);
        } catch (JsonProcessingException cause) {
            LOGGER.error("Failed to create simple request body:{}", cause.getMessage());
            throw new RuntimeException("Failed to create simple request body", cause);
        }
    }

    /**
     * Creates a message object containing both document files and query text.
     * Constructs a multi-part content array with Base64-encoded PDF documents followed by the query text.
     * This format is required by Claude API for document-based queries.
     *
     * @param files the list of documents to include as Base64-encoded PDFs
     * @param query the user's query text
     * @return a JSON object node representing the complete message with documents and query
     */
    private ObjectNode createFileMessageObject(List<DocumentSet> files, String query) {
        ObjectNode messageObject = objectMapper.createObjectNode();
        messageObject.put("role", "user");

        ArrayNode contentArray = messageObject.putArray("content");

        // Add document files
        for (DocumentSet doc : files) {
            ObjectNode documentObject = objectMapper.createObjectNode();
            documentObject.put("type", "document");

            ObjectNode sourceObject = documentObject.putObject("source");
            sourceObject.put("type", "base64");
            sourceObject.put("media_type", "application/pdf");
            sourceObject.put("data", doc.getFileBytes());

            contentArray.add(documentObject);
        }

        // Add query text
        ObjectNode textObject = objectMapper.createObjectNode();
        textObject.put("type", "text");
        textObject.put("text", query);
        contentArray.add(textObject);
        return messageObject;
    }

    /**
     * Builds and sends a request to Claude API with provided images and a question.
     *
     * @param base64Images A list of maps, each containing:
     *                     - "File Name": the name of the image
     *                     - "Base 64 Encoded Image String": base64 representation of the image
     * @param question     The question to ask Claude about the images.
     * @param context      Optional text context to provide additional information.
     * @return The response from Claude API as a string.
     */
    public String queryWithImages(List<Map<String, Object>> base64Images, String question, String context, Double temperature, Double topK, Double topP, Double maxTokens) throws IOException {
        ObjectNode rootNode = objectMapper.createObjectNode();
        applyModelSettings(rootNode, temperature, topK, topP, maxTokens);

        ArrayNode messagesArray = rootNode.putArray("messages");
        ObjectNode userMessage = objectMapper.createObjectNode().put("role", "user");
        ArrayNode contentArray = userMessage.putArray("content");

        // Add context if present
        if (context != null && !context.isBlank()) {
            contentArray.add(createTextNode("Context:\n" + context.trim()));
        }

        //  Add each image
        int index = 1;
        for (Map<String, Object> imageEntry : base64Images) {
            String fileName = (String) imageEntry.get("File Name");
            String base64 = (String) imageEntry.get("Base 64 Encoded Image String");

            contentArray.add(createTextNode("Image " + index + ": " + fileName));
            contentArray.add(createImageNode(base64));

            index++;
        }

        // Add user question
        contentArray.add(createTextNode(question));
        messagesArray.add(userMessage);

        return executeWithRetry(() -> {
            String requestBody = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);
            Request request = buildRequest(requestBody);

            try (Response response = httpClient.newCall(request).execute()) {
                return handleResponse(response);
            }
        }, "Claude API Query With Images");
    }

    /**
     * Executes an operation with retry logic, converting checked exceptions to IOException.
     * Centralizes the retry-and-rethrow pattern used by all query methods.
     *
     * @param operation The operation to execute with retry
     * @param operationName Name for logging purposes
     * @return Result of the operation
     * @throws IOException if the operation fails after all retries
     */
    private String executeWithRetry(Callable<String> operation, String operationName) throws IOException {
        try {
            return retryHelper.execute(operation, operationName);
        } catch (Exception cause) {
            if (cause instanceof IOException) {
                throw (IOException) cause;
            }
            throw new IOException("API request failed: " + cause.getMessage(), cause);
        }
    }

    public static String stripBase64Prefix(String base64WithPrefix) {
        if (base64WithPrefix == null) {
            return null;
        }
        int base64StartIndex = base64WithPrefix.indexOf("base64,");
        if (base64StartIndex != -1) {
            return base64WithPrefix.substring(base64StartIndex + 7);
        }
        return base64WithPrefix;
    }

    /**
     * Creates a JSON node for an image attachment in Claude API format.
     * Detects the MIME type from the Base64 data and validates it's supported by Claude.
     *
     * @param base64Data the Base64-encoded image data (with or without data URI prefix)
     * @return a JSON object node representing the image in Claude API format
     */
    private ObjectNode createImageNode(String base64Data) {
        String cleanBase64 = stripBase64Prefix(base64Data);
        String mediaType = getClaudeCompatibleMimeType(cleanBase64);

        ObjectNode imageNode = objectMapper.createObjectNode();
        imageNode.put("type", "image");

        ObjectNode source = imageNode.putObject("source");
        source.put("type", "base64");
        source.put("media_type", mediaType);
        source.put("data", cleanBase64);
        return imageNode;
    }

    private ObjectNode createTextNode(String text) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("type", "text");
        node.put("text", text);
        return node;
    }

    /**
     * Detects MIME type from image byte array by examining file signature (magic numbers).
     * Supports PNG, JPEG, GIF, and WebP formats. Defaults to JPEG if format cannot be determined.
     *
     * @param bytes the decoded image byte array
     * @return the detected MIME type (e.g., "image/png", "image/jpeg")
     */
    private static String detectMimeType(byte[] bytes) {
        if (bytes == null || bytes.length < 4) return "image/jpeg";

        if (bytes[0] == (byte) 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47) return "image/png";
        if (bytes[0] == (byte) 0xFF && bytes[1] == (byte) 0xD8) return "image/jpeg";
        if (bytes[0] == 0x47 && bytes[1] == 0x49 && bytes[2] == 0x46 && bytes[3] == 0x38) return "image/gif";
        if (bytes.length >= 12 && bytes[0] == 0x52 && bytes[1] == 0x49 && bytes[2] == 0x46 && bytes[3] == 0x46 &&
                bytes[8] == 0x57 && bytes[9] == 0x45 && bytes[10] == 0x42 && bytes[11] == 0x50) return "image/webp";

        return "image/jpeg";
    }

    /**
     * Detects MIME type from Base64-encoded image string.
     * Decodes the Base64 string and examines the byte signature to determine the image format.
     *
     * @param base64Data the Base64-encoded image string
     * @return the detected MIME type, or "image/jpeg" if detection fails
     */
    private String detectMimeType(String base64Data) {
        try {
            String cleanBase64 = stripBase64Prefix(base64Data);
            byte[] decodedBytes = Base64.getDecoder().decode(cleanBase64);
            return detectMimeType(decodedBytes);
        } catch (Exception e) {
            return "image/jpeg";
        }
    }

    /**
     * Validates if a MIME type is supported by Claude API.
     * Claude supports PNG, JPEG, GIF, and WebP image formats.
     *
     * @param mimeType the MIME type to validate
     * @return true if the MIME type is supported by Claude API, false otherwise
     */
    private boolean isSupportedByClaudeAPI(String mimeType) {
        return Set.of("image/jpeg", "image/png", "image/gif", "image/webp").contains(mimeType);
    }

    /**
     * Gets a Claude-compatible MIME type from Base64 image data.
     * Detects the actual MIME type and validates it against Claude's supported formats.
     * Falls back to "image/jpeg" for unsupported formats.
     *
     * @param base64Data the Base64-encoded image string
     * @return a Claude-compatible MIME type
     */
    private String getClaudeCompatibleMimeType(String base64Data) {
        String detected = detectMimeType(base64Data);
        return isSupportedByClaudeAPI(detected) ? detected : "image/jpeg";
    }

}