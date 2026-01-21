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
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import okhttp3.*;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static app.krista.extensions.util.Constants.*;

public class ClaudeApiClient {
    private static final String ANTHROPIC_VERSION = "2023-06-01";
    private static final String ANTHROPIC_BETA = "pdfs-2024-09-25";
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(ClaudeApiClient.class);


    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;

    // Builder pattern for flexible configuration
    public static class Builder {
        private String apiKey;
        private String model = DEFAULT_MODEL;
        private int connectTimeout = DEFAULT_TIMEOUT_SECONDS;
        private int readTimeout = DEFAULT_TIMEOUT_SECONDS;
        private int writeTimeout = DEFAULT_TIMEOUT_SECONDS;

        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder connectTimeout(int seconds) {
            this.connectTimeout = seconds;
            return this;
        }

        public Builder readTimeout(int seconds) {
            this.readTimeout = seconds;
            return this;
        }

        public Builder writeTimeout(int seconds) {
            this.writeTimeout = seconds;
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

        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(builder.connectTimeout, TimeUnit.SECONDS)
                .readTimeout(builder.readTimeout, TimeUnit.SECONDS)
                .writeTimeout(builder.writeTimeout, TimeUnit.SECONDS)
                .build();

        this.objectMapper = new ObjectMapper();
        this.apiKey = builder.apiKey;
        this.model = builder.model;
    }

    // Static factory method for easy instantiation
    public static Builder create() {
        return new Builder();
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
                    LOGGER.info("Test connection successful: " + response.body().string());
                    return true;
                } else {
                    LOGGER.error("Test connection failed: Status Code " + response.code());
                    if (response.body() != null) {
                        LOGGER.error("Response Body: " + response.body().string());
                    }
                    return false;
                }
            }
        } catch (IOException cause) {
            LOGGER.error("Test connection failed", cause);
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
        try {
            String requestBody = createRequestBody(files, messages, instructions, query);
            Request request = buildRequest(requestBody);

            try (Response response = httpClient.newCall(request).execute()) {
                return handleResponse(response);
            }
        } catch (IOException cause) {
            LOGGER.error("API request failed", cause);
            throw cause;
        }
    }

    /**
     * Send a simple text query
     *
     * @param prompt User's query
     * @return Response from Claude API
     */
    public String query(String prompt) throws IOException {
        try {
            String requestBody = createSimpleRequestBody(prompt);
            Request request = buildRequest(requestBody);

            try (Response response = httpClient.newCall(request).execute()) {
                return handleResponse(response);
            }
        } catch (IOException cause) {
            LOGGER.error("API request failed", cause);
            throw cause;
        }
    }

    public String queryWithContext(String contextInstruction, String query) throws IOException {
        try {
            String requestBody = createContextualRequestBody(contextInstruction, query);
            Request request = buildRequest(requestBody);

            try (Response response = httpClient.newCall(request).execute()) {
                return handleResponse(response);
            }
        } catch (IOException cause) {
            LOGGER.error("API request failed", cause);
            throw cause;
        }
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
        try {
            String requestBody = createCustomSettingsRequestBody(userPrompt, systemPrompt, temperature, topK, topP, maxTokens);
            Request request = buildRequest(requestBody);

            try (Response response = httpClient.newCall(request).execute()) {
                return handleResponse(response);
            }
        } catch (IOException cause) {
            LOGGER.error("API request failed", cause);
            throw cause;
        }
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
        rootNode.put("model", model);
        rootNode.put("max_tokens", DEFAULT_MAX_TOKENS);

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
        rootNode.put("model", model);

        // Set max_tokens - use provided value or default
        int maxTokensValue = (maxTokens != null && maxTokens > 0) ? maxTokens.intValue() : DEFAULT_MAX_TOKENS;
        rootNode.put("max_tokens", maxTokensValue);

        // Log received parameters
        LOGGER.info("Received LLM parameters - temperature: {}, topK: {}, topP: {}, maxTokens: {}",
                temperature, topK, topP, maxTokens);

        // Set temperature or top_p (Claude supports only one, temperature takes priority)
        if (temperature != null && temperature >= 0.0 && temperature <= 1.0) {
            LOGGER.info("Using temperature: {}", temperature);
            rootNode.put("temperature", temperature);
            if (topP != null) {
                LOGGER.info("Ignoring topP: {} (temperature takes priority, Claude supports only one)", topP);
            }
        } else if(topP != null && topP >= 0.0 && topP <= 1.0) {
            LOGGER.info("Using top_p: {} (temperature not provided)", topP);
            rootNode.put("top_p", topP);
        }

        // Set top_k if provided (Claude accepts positive integers)
        if (topK != null && topK > 0) {
            LOGGER.info("Using top_k: {}", topK.intValue());
            rootNode.put("top_k", topK.intValue());
        }


        LOGGER.info("Final LLM request parameters - max_tokens: {}, temperature: {}, top_k: {}, top_p: {}",
                rootNode.has("max_tokens") ? rootNode.get("max_tokens") : "default",
                rootNode.has("temperature") ? rootNode.get("temperature") : "not set",
                rootNode.has("top_k") ? rootNode.get("top_k") : "not set",
                rootNode.has("top_p") ? rootNode.get("top_p") : "not set");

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
     * Provides detailed, user-friendly error messages for different HTTP status codes including
     * authentication failures, rate limits, token limits, and server errors.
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
            LOGGER.error("Request failed: Status Code {}", response.code());
            ResponseBody responseBody = response.body();
            String errorBody = responseBody != null ? responseBody.string() : "No response body";
            switch (response.code()) {
                case 400:
                    String specificError = parseClaudeError(errorBody);
                    LOGGER.error("Bad Request (400) - errorBody: {}", errorBody);
                    LOGGER.error("Parsed error: {}", specificError);

                    if (errorBody.contains("invalid_request_error")) {
                        if (errorBody.contains("too_many_tokens") || errorBody.contains("token") || errorBody.contains("maximum")) {
                            throw new IOException("Request exceeds Claude's token limit. The input (including context, documents, and conversation history) is too large. Please reduce the input size or split into smaller requests. Details: " + specificError);
                        } else if (errorBody.contains("invalid_image") || errorBody.contains("base64") || errorBody.contains("image")) {
                            throw new IOException("Invalid image data. Please ensure images are properly Base64-encoded and in a supported format (PNG, JPEG, GIF, WebP). Details: " + specificError);
                        } else {
                            throw new IOException("Invalid request format. Please check your input parameters. Details: " + specificError);
                        }
                    } else {
                        throw new IOException("Request could not be processed. Please verify your input and try again. Details: " + specificError);
                    }
                case 401:
                    LOGGER.error("Unauthorized (401): Invalid or missing API key");
                    throw new IOException("Authentication failed. Your Claude API key is invalid, expired, or missing. Please verify your API key in the extension configuration.");
                case 403:
                    LOGGER.error("Forbidden (403): {}", errorBody);
                    throw new IOException("Access denied. Your API key doesn't have permission to perform this operation. Please check your Anthropic account permissions.");
                case 429:
                    LOGGER.error("Rate Limited (429): {}", errorBody);
                    String rateLimitError = parseClaudeError(errorBody);
                    throw new IOException("Rate limit exceeded. You've made too many requests to Claude API. Please wait a few moments before trying again. Details: " + rateLimitError);
                case 500:
                case 502:
                case 503:
                case 504:
                    LOGGER.error("Server Error ({}): {}", response.code(), errorBody);
                    throw new IOException("Claude API is temporarily unavailable (Error " + response.code() + "). This is usually temporary. Please try again in a few moments.");
                default:
                    LOGGER.error("Request failed: Status Code {} - Response Body: {}", response.code(), errorBody);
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
     * Extracts the text content from a successful Claude API response.
     * Navigates the JSON structure to retrieve the actual response text from the content array.
     *
     * @param responseBody the raw JSON response body from Claude API
     * @return the extracted text content, or empty string if not found
     * @throws RuntimeException if JSON parsing fails
     */
    private String extractResponseText(String responseBody) {
        try {
            ObjectNode responseJson = (ObjectNode) objectMapper.readTree(responseBody);
            if (responseJson.has("content")) {
                return responseJson.get("content")
                        .get(0)
                        .get("text")
                        .asText();
            }
            return "";
        } catch (JsonProcessingException cause) {
            LOGGER.error("Failed to parse response", cause);
            throw new RuntimeException("Failed to parse JSON response", cause);
        }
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
        rootNode.put("model", model);
        rootNode.put("max_tokens", DEFAULT_MAX_TOKENS);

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
        rootNode.put("model", model);
        rootNode.put("max_tokens", DEFAULT_MAX_TOKENS);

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
    public String queryWithImages(List<Map<String, Object>> base64Images, String question, String context, Double temperature, Double topK, Double topP, Double maxTokens) {
        ObjectNode rootNode = objectMapper.createObjectNode();
        rootNode.put("model", model);
        rootNode.put("max_tokens", DEFAULT_MAX_TOKENS);

        // Set max_tokens - use provided value or default
        int maxTokensValue = (maxTokens != null && maxTokens > 0) ? maxTokens.intValue() : DEFAULT_MAX_TOKENS;
        LOGGER.info("Setting max_tokens to {}", maxTokensValue);
        rootNode.put("max_tokens", maxTokensValue);

        // Log received parameters
        LOGGER.info("Received LLM parameters - temperature: {}, topK: {}, topP: {}, maxTokens: {}",
                temperature, topK, topP, maxTokens);

        // Set temperature or top_p (Claude supports only one, temperature takes priority)
        if (temperature != null && temperature >= 0.0 && temperature <= 1.0) {
            LOGGER.info("Using temperature: {}", temperature);
            rootNode.put("temperature", temperature);
            if (topP != null) {
                LOGGER.info("Ignoring topP: {} (temperature takes priority, Claude supports only one)", topP);
            }
        } else if(topP != null && topP >= 0.0 && topP <= 1.0) {
            LOGGER.info("Using top_p: {} (temperature not provided)", topP);
            rootNode.put("top_p", topP);
        }

        // Set top_k if provided (Claude accepts positive integers)
        if (topK != null && topK > 0) {
            LOGGER.info("Using top_k: {}", topK.intValue());
            rootNode.put("top_k", topK.intValue());
        }

        LOGGER.info("Final LLM request parameters - max_tokens: {}, temperature: {}, top_k: {}, top_p: {}",
                rootNode.has("max_tokens") ? rootNode.get("max_tokens") : "default",
                rootNode.has("temperature") ? rootNode.get("temperature") : "not set",
                rootNode.has("top_k") ? rootNode.get("top_k") : "not set",
                rootNode.has("top_p") ? rootNode.get("top_p") : "not set");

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

        try {
            String requestBody = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);
            Request request = buildRequest(requestBody);
            try (Response response = httpClient.newCall(request).execute()) {
                return handleResponse(response);
            }
        } catch (IOException cause) {
            LOGGER.error("Failed to query Claude with images: {}", cause.getMessage(), cause);
            throw new RuntimeException("Unable to process image query: " + cause.getMessage(), cause);
        } catch (Exception cause) {
            LOGGER.error("Unexpected error while querying Claude with images: {}", cause.getMessage(), cause);
            throw new RuntimeException("An unexpected error occurred while processing your image query. Please try again or contact support if the issue persists.", cause);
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