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

package app.krista.extensions;

import app.krista.extension.impl.anno.*;
import app.krista.extensions.client.ClaudeApiClient;
import app.krista.extensions.util.ModelResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.util.Map;

import static app.krista.extensions.util.Constants.API_KEY_EMPTY_ERROR;
import static app.krista.extensions.util.Constants.API_KEY;
import static app.krista.extensions.util.Constants.MODEL;
import static app.krista.extensions.util.Constants.MODEL_HAIKU_4_5_DISPLAY_NAME;
import static app.krista.extensions.util.Constants.MODEL_OPUS_4_8_DISPLAY_NAME;
import static app.krista.extensions.util.Constants.MODEL_OPUS_5_5_DISPLAY_NAME;
import static app.krista.extensions.util.Constants.MODEL_SONNET_4_6_DISPLAY_NAME;
import static app.krista.extensions.util.Constants.MODEL_SONNET_5_5_DISPLAY_NAME;

@Java(version = Java.Version.JAVA_21)
@Extension(version = "1.2.1" , name = "Claude")
@Field.Text(value = API_KEY, isSecured = true)
@Field.PickOne(value = MODEL, values = {
        MODEL_SONNET_5_5_DISPLAY_NAME,
        MODEL_OPUS_5_5_DISPLAY_NAME,
        MODEL_HAIKU_4_5_DISPLAY_NAME,
        MODEL_SONNET_4_6_DISPLAY_NAME,
        MODEL_OPUS_4_8_DISPLAY_NAME
})
@StaticResource(path = "docs", file = "docs")
@ChangeLog(file = "claude/src/main/resources/docs")
public class ClaudeExtension {

    private static final Logger LOGGER = LoggerFactory.getLogger(ClaudeExtension.class);

    private final Attributes attributes;

    @Inject
    public ClaudeExtension(Attributes attributes) {
        this.attributes = attributes;
    }

    /**
     * Tests the connection to Claude API using the configured API key.
     * This method is invoked by the Krista platform to verify extension connectivity.
     *
     * @throws IllegalArgumentException if the API key is null or empty
     * @throws RuntimeException if the connection test fails
     */
    @InvokerRequest(InvokerRequest.Type.TEST_CONNECTION)
    public void testConnection() {
        LOGGER.info("TEST_CONNECTION triggered by Krista platform");
        this.testConnection(this.attributes.getLicense(), this.attributes.getModel());
    }

    /**
     * Validates the extension attributes during configuration.
     * This method tests the connection using the provided API key to ensure it's valid.
     *
     * @param attributes the map of extension attributes to validate
     * @throws IllegalArgumentException if the API key is null or empty
     * @throws RuntimeException if the connection test fails
     */
    @InvokerRequest(InvokerRequest.Type.VALIDATE_ATTRIBUTES)
    public void validateAttributes(Map<String, Object> attributes) {
        LOGGER.info("VALIDATE_ATTRIBUTES triggered — validating API key and selected model from configuration form");
        String model = ModelResolver.resolveApiModelId((String) attributes.get(MODEL));
        this.testConnection((String) attributes.get(API_KEY), model);
    }

    /**
     * Provides custom tabs for the extension UI.
     * Returns a map of tab names to their corresponding resource paths.
     *
     * @return a map containing custom tab configurations
     */
    @InvokerRequest(InvokerRequest.Type.CUSTOM_TABS)
    public Map<String, String> customTabs() {
        return Map.of("Documentation", "static/docs");
    }

    /**
     * Tests the connection to Claude API using the provided API key.
     * Validates that the API key is not empty and can successfully authenticate with Claude API.
     *
     * @param license the Claude API key to test
     * @throws IllegalArgumentException if the API key is null or empty
     * @throws RuntimeException if the API connection test fails
     */
    private void testConnection(String license, String model) {
        if (license == null || license.isEmpty()) {
            LOGGER.warn("API key validation failed — key is null or empty");
            throw new IllegalArgumentException(API_KEY_EMPTY_ERROR);
        }
        LOGGER.info("Initiating Claude API connection test (key length: {}, model: {})", license.length(), model);
        ClaudeApiClient client = ClaudeApiClient.create().apiKey(license).model(model).build();
        if (!client.testConnection()) {
            LOGGER.warn("Claude API connection test failed — invalid or unauthorized API key, or the selected model is unavailable");
            throw new RuntimeException("Please provide correct credentials");
        }
        LOGGER.info("Claude API connection test passed — API key is valid for model {}", model);
    }

}
