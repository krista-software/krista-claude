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

import javax.inject.Inject;
import java.util.Map;

import static app.krista.extensions.util.Constants.API_KEY_EMPTY_ERROR;
import static app.krista.extensions.util.Constants.API_KEY;

@Java(version = Java.Version.JAVA_21)
@Extension(version = "1.1.6" , name = "Claude")
@Field.Text(value = API_KEY, isSecured = true)
@StaticResource(path = "docs", file = "docs")
public class ClaudeExtension {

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
        this.testConnection(this.attributes.getLicense());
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
        this.testConnection((String) attributes.get(API_KEY));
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
    private void testConnection(String license) {
        if(license == null || license.isEmpty()) {
            throw new IllegalArgumentException(API_KEY_EMPTY_ERROR);
        }
        ClaudeApiClient client = ClaudeApiClient.create().apiKey(license).build();
        if (!client.testConnection()) {
            throw new RuntimeException("Please provide correct credentials");
        }
    }

}
