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

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.client.ClaudeApiClient;
import app.krista.extensions.util.ExtensionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.util.CatalogRequestLogger.*;
import static app.krista.extensions.util.Constants.*;
import static app.krista.extensions.util.ExtensionUtils.createErrorResponse;
import static app.krista.extensions.util.ExtensionUtils.isConfigured;

@Domain(id = "catEntryDomain_6568c455-2416-4fcf-8d7a-2f3e0bef059b",
        name = "LLMs",
        ecosystemId = "catEntryEcosystem_d3b05047-07b0-4b06-95a3-9fb8f7f608d9",
        ecosystemName = "Krista",
        ecosystemVersion = "a8c3f456-2ad2-4787-97a2-28045d59cbd7")
public class MultiModalArea {

    private static final Logger LOGGER = LoggerFactory.getLogger(MultiModalArea.class);

    private final Map<String, Object> attributes;
    private final Invoker invoker;

    @Inject
    public MultiModalArea(@Named("self") Invoker invoker) {
        this.invoker = invoker;
        this.attributes = invoker.getAttributes();
    }

    @CatalogRequest(
            id = "localDomainRequest_e938c1da-32ab-42d3-90b9-bd99be9697de",
            name = "Answer Question From Base 64 Encoded Images",
            description = "Answer user questions based on one or more Base64-encoded images and context.",
            area = "Multi Modal",
            type = CatalogRequest.Type.QUERY_SYSTEM)
    @Field.Text(name = "Answer", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    public ExtensionResponse answerQuestionFromBase64EncodedImages(
            @Field.Desc(name = "Base64 Encoded Images", type = "[ { File Name: Text, Base 64 Encoded Image String: Text } ]", required = true) List<Map<String, Object>> base64EncodedImages,
            @Field.Text(name = "Question", required = true, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String question,
            @Field.Text(name = "Context", required = false, attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {}) String context,
            @Field(name = "Temperature", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S"), @Attribute(name = "toolTip", value = "'In large language models (LLMs), temperature is a parameter that controls the randomness and creativity of the model\\'s output. It essentially adjusts how confident the model is when choosing the next word in a sequence. A lower temperature (e.g., 0.2) leads to more predictable and deterministic outputs, while a higher temperature (e.g., 0.8) introduces more randomness and creativity.'")}, options = {}) Double temperature,
            @Field(name = "Top K", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S"), @Attribute(name = "toolTip", value = "'It determines how many of the most likely tokens should be considered when generating a response'")}, options = {}) Double topK,
            @Field(name = "Top P", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S"), @Attribute(name = "toolTip", value = "'Top P means, Only consider the possibilities that equal or exceed this value. This parameter is expressed as a number between 0.0 and 1.0, with 1.0 being 100% and 0 being 0%'")}, options = {}) Double topP,
            @Field(name = "Max Tokens", type = "Number", required = false, attributes = {@Attribute(name = "visualWidth", value = "S"), @Attribute(name = "toolTip", value = "'This refers to the maximum number of tokens that can be processed in a single input or output for a given model. This is a crucial parameter for controlling the length and cost of interactions with LLMs'")}, options = {}) Double maxTokens) {

        logOperationStart("Answer Question From Base 64 Encoded Images");
        logRequestParams("imageCount", base64EncodedImages != null ? base64EncodedImages.size() : 0,
            "questionLength", safeLength(question), "hasContext", hasContent(context),
            "temperature", temperature, "topK", topK, "topP", topP, "maxTokens", maxTokens);

        try {
            if (!isConfigured(attributes)) {
                return createErrorResponse(API_KEY_EMPTY_ERROR, ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
            }

            ClaudeApiClient client = createClient();

            String responseFromClaude = client.queryWithImages(base64EncodedImages, question, context, temperature, topK, topP, maxTokens);

            logOperationSuccess("Answer Question From Base 64 Encoded Images", safeLength(responseFromClaude));
            logResponsePreview(responseFromClaude);

            return new ExtensionResponse(ExtensionResponse.Result.SUCCESS, Map.of("Answer", responseFromClaude), null, null, null);

        } catch (Exception cause) {
            logOperationFailure("Answer Question From Base 64 Encoded Images", cause,
                "imageCount", base64EncodedImages != null ? base64EncodedImages.size() : 0,
                "questionLength", safeLength(question), "hasContext", hasContent(context));
            return ExtensionUtils.handleExceptionResponse(LOGGER, "Answer Question From Base 64 Encoded Images", cause);
        }
    }

    private ClaudeApiClient createClient() {
        return ClaudeApiClient.forSelectedModel((String) attributes.get(API_KEY), (String) attributes.get(MODEL));
    }

}
