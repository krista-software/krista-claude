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

package app.krista.extensions.catalog;


import app.krista.extension.executor.*;
import app.krista.extension.executor.impl.InformAPersonAction;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.DiscussionHandler;
import app.krista.extensions.client.ClaudeApiClient;
import app.krista.extensions.dto.Discussion;
import app.krista.extensions.service.QnAService;
import app.krista.extensions.util.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.util.Constants.*;
import static app.krista.extensions.util.ExtensionUtils.createErrorResponse;
import static app.krista.extensions.util.ExtensionUtils.isConfigured;

@Domain(id = "catEntryDomain_6568c455-2416-4fcf-8d7a-2f3e0bef059b",
        name = "LLMs",
        ecosystemId = "catEntryEcosystem_d3b05047-07b0-4b06-95a3-9fb8f7f608d9",
        ecosystemName = "Krista",
        ecosystemVersion = "bca90016-bd2f-4b07-aec2-c97d8b3c4e08")
public class QueryArea {

    private static final Logger LOGGER = LoggerFactory.getLogger(QueryArea.class);

    private final Map<String, Object> attributes;
    private final Invoker invoker;

    @Inject
    public QueryArea(@Named("self") Invoker invoker) {
        this.invoker = invoker;
        this.attributes = invoker.getAttributes();
    }

    @CatalogRequest(
            id = "localDomainRequest_e9833c97-1337-4666-afbf-314444f03f27",
            name = "Ask a question",
            description = "Ask a question based on provided context information.",
            area = "Query",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field.Text(name = "Response", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse askAQuestion(
            @Field.Text(name = "Query", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String query,
            @Field.Text(name = "Context", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String context) {
        try {
            if (!isConfigured(attributes)) {
                return createErrorResponse(API_KEY_EMPTY_ERROR, ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
            }
            String licenseKey = (String) attributes.get(API_KEY);
            ClaudeApiClient client = ClaudeApiClient.create()
                    .apiKey(licenseKey)
                    .build();
            String responseFromClaude = client.queryWithContext(context, query);
            return new ExtensionResponseBuilder().success(Map.of("Response", responseFromClaude)).build();
        } catch (Exception cause) {
            return handleExceptionResponse("processing Ask a question request", cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_1059f8f1-ee8a-4183-a0cb-e94e40f47a57",
            name = "Get AI Model name",
            description = "Returns the name of the AI model that is being queried",
            area = "Query",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field.Text(name = "AI Model", required = false, attributes = {
            @Attribute(name = "visualWidth", value = "S")}, options = {})
    public String getAIModelName() {
        return Constants.MODEL;
    }

    @CatalogRequest(
            id = "localDomainRequest_ead52dea-aabc-4d65-abab-8f23284dece2",
            name = "Ask LLM",
            description = "Queries a LLM with the given prompt",
            area = "Query",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field.Text(name = "LLM Response", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse askLLM(
            @Field.Text(name = "Prompt", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String prompt) {
        try {
            if (!isConfigured(attributes)) {
                return createErrorResponse(API_KEY_EMPTY_ERROR, ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
            }
            String licenseKey = (String) attributes.get(API_KEY);
            ClaudeApiClient client = ClaudeApiClient.create()
                    .apiKey(licenseKey)
                    .build();
            String responseFromClaude = client.query(prompt);
            return new ExtensionResponse(ExtensionResponse.Result.SUCCESS, Map.of("LLM Response", responseFromClaude), null, null, null);
        } catch (Exception cause) {
            return handleExceptionResponse("querying the LLM", cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_2f936e7b-c926-457e-97f1-89c3ab5872aa",
            name = "Ask A Question Using Settings",
            description = "This request takes in parameters like user prompt, system prompt, both being simple plain text strings along with temperature, top k and top p as well as max tokens. To be used by more technical users who know what they are doing.",
            area = "Query",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field(name = "LLM Response", type = "Paragraph", required = false, attributes = {@Attribute(name = "visualWidth", value = "L")}, options = {})
    public ExtensionResponse askAQuestionUsingSettings(
            @Field.Text(name = "User Prompt", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String userPrompt,
            @Field.Text(name = "System Prompt", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String systemPrompt,
            @Field(name = "Temperature", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S"), @Attribute(name = "toolTip", value = "'In large language models (LLMs), temperature is a parameter that controls the randomness and creativity of the model\\'s output. It essentially adjusts how confident the model is when choosing the next word in a sequence. A lower temperature (e.g., 0.2) leads to more predictable and deterministic outputs, while a higher temperature (e.g., 0.8) introduces more randomness and creativity.'")}, options = {}) Double temperature,
            @Field(name = "Top K", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S"), @Attribute(name = "toolTip", value = "'It determines how many of the most likely tokens should be considered when generating a response'")}, options = {}) Double topK,
            @Field(name = "Top P", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S"), @Attribute(name = "toolTip", value = "'Top P means, Only consider the possibilities that equal or exceed this value. This parameter is expressed as a number between 0.0 and 1.0, with 1.0 being 100% and 0 being 0%'")}, options = {}) Double topP,
            @Field(name = "Max Tokens", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S"), @Attribute(name = "toolTip", value = "'This refers to the maximum number of tokens that can be processed in a single input or output for a given model. This is a crucial parameter for controlling the length and cost of interactions with LLMs'")}, options = {}) Double maxTokens) {
        try {
            LOGGER.info("initializing askAQuestionUsingSettings");
            // Check if API key is configured
            if (!isConfigured(attributes)) {
                return createErrorResponse(API_KEY_EMPTY_ERROR, ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
            }

            // Validate user prompt is not empty
            if (userPrompt == null || userPrompt.trim().isEmpty()) {
                return createErrorResponse(USER_PROMPT_EMPTY_ERROR, ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
            }

            // Validate parameter ranges
            if (temperature != null && (temperature < 0.0 || temperature > 1.0)) {
                return createErrorResponse(TEMPERATURE_RANGE_ERROR, ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
            }

            if (topK != null && topK <= 0) {
                return createErrorResponse(TOP_K_POSITIVE_ERROR, ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
            }

            if (topP != null && (topP < 0.0 || topP > 1.0)) {
                return createErrorResponse(TOP_P_RANGE_ERROR, ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
            }

            if (maxTokens != null && maxTokens <= 0) {
                return createErrorResponse(MAX_TOKENS_POSITIVE_ERROR, ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
            }

            // Get API key and create client
            String licenseKey = (String) attributes.get(API_KEY);
            ClaudeApiClient client = ClaudeApiClient.create()
                    .apiKey(licenseKey)
                    .build();

            // Query Claude with custom settings
            String responseFromClaude = client.queryWithSettings(userPrompt, systemPrompt, temperature, topK, topP, maxTokens);
            LOGGER.info("response from Claude: {}", responseFromClaude);
            return new ExtensionResponseBuilder().success(Map.of("LLM Response", responseFromClaude)).build();
        } catch (Exception cause) {
            return handleExceptionResponse("processing Ask a question using settings request", cause);
        }
    }

    @CatalogRequest(
            id = "localDomainRequest_45a669a7-4ff2-41c2-8b10-4a4fac6f47b1",
            name = "Ask a question from discussion",
            description = "This request takes a question and session id of discussion. Then query this question on the corresponding discussion.",
            area = "Query",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field(name = "Response", type = "Paragraph", required = false, attributes = {@Attribute(name = "visualWidth", value = "L")}, options = {})
    public ExtensionResponse askAQuestionFromDiscussion(
            @Field.Text(name = "Session Id", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String sessionId,
            @Field.Text(name = "Query Or Json Schema", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String queryOrJsonSchema) {
        try {
            if (!isConfigured(attributes)) {
                return createErrorResponse(API_KEY_EMPTY_ERROR, ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
            }

            Discussion discussion = DiscussionHandler.getDiscussion(sessionId);
            if (discussion == null) {
                return createErrorResponse(DISCUSSION_NOT_FOUND_ERROR, ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
            }
            String answer = QnAService.answer(discussion, queryOrJsonSchema, (String) invoker.getAttributes().get(API_KEY));
            if (!answer.isBlank()) {
                DiscussionHandler.addMessage(sessionId, "user", queryOrJsonSchema);
                DiscussionHandler.addMessage(sessionId, "assistant", answer);
            }
            return new ExtensionResponse(ExtensionResponse.Result.SUCCESS, Map.of("Response", answer), null, null, null);
        } catch (Exception cause) {
            return handleExceptionResponse("processing Ask a question from discussion request", cause);
        }
    }

    /**
     * Handle exceptions and create appropriate error responses with logging
     */
    private ExtensionResponse handleExceptionResponse(String operation, Exception cause) {

        String errorMessage = operation + ": " + (cause != null ? cause.getMessage() : "Unknown error");
        LOGGER.error("{}:{}", operation, cause != null ? cause.getMessage() : "Unknown error");
        List<RemediationAction> actions = new ArrayList<>();
        actions.add(InformAPersonAction.create("Please check the API key configuration and try again. If the issue persists, contact support.",
                RemediationAction.RecipientType.ALL_PARTICIPANTS, null));
        RemediationActions remediationActions = new RemediationActions(actions, null);
        long timestamp = System.currentTimeMillis();
        ExtensionResponse.Error error = new ExtensionResponse.Error(
                errorMessage, timestamp,
                ExtensionResponse.Error.ExceptionType.INPUT_ERROR,
                cause != null ? cause.getMessage() : "Unknown error"
        );
        return new ExtensionResponseBuilder()
                .failure(error, remediationActions, null)
                .build();

    }
}