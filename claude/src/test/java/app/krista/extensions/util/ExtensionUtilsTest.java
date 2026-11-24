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

package app.krista.extensions.util;

import app.krista.extension.executor.ExtensionResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ExtensionUtils - createErrorResponse, handleExceptionResponse, isConfigured
 */
class ExtensionUtilsTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExtensionUtilsTest.class);

    // ==================== isConfigured Tests ====================

    @Test
    @DisplayName("isConfigured should return false for null attributes")
    void testIsConfigured_NullAttributes_ReturnsFalse() {
        assertFalse(ExtensionUtils.isConfigured(null));
    }

    @Test
    @DisplayName("isConfigured should return false for empty map")
    void testIsConfigured_EmptyMap_ReturnsFalse() {
        assertFalse(ExtensionUtils.isConfigured(new HashMap<>()));
    }

    @Test
    @DisplayName("isConfigured should return false when API Key is missing")
    void testIsConfigured_MissingApiKey_ReturnsFalse() {
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("Other Key", "value");
        assertFalse(ExtensionUtils.isConfigured(attrs));
    }

    @Test
    @DisplayName("isConfigured should return false when API Key is null")
    void testIsConfigured_NullApiKey_ReturnsFalse() {
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("API Key", null);
        assertFalse(ExtensionUtils.isConfigured(attrs));
    }

    @Test
    @DisplayName("isConfigured should return true when API Key is present")
    void testIsConfigured_WithApiKey_ReturnsTrue() {
        Map<String, Object> attrs = new HashMap<>();
        attrs.put("API Key", "sk-test-key");
        assertTrue(ExtensionUtils.isConfigured(attrs));
    }

    // ==================== createErrorResponse Tests ====================

    @Test
    @DisplayName("createErrorResponse should return FAILURE result")
    void testCreateErrorResponse_ShouldReturnFailure() {
        ExtensionResponse response = ExtensionUtils.createErrorResponse(
                "Test error", ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, null);
        assertNotNull(response);
        assertEquals(ExtensionResponse.Result.FAILURE, response.getResult());
    }

    @Test
    @DisplayName("createErrorResponse should include error details")
    void testCreateErrorResponse_ShouldIncludeError() {
        ExtensionResponse response = ExtensionUtils.createErrorResponse(
                "Error msg", ExtensionResponse.Error.ExceptionType.SYSTEM_ERROR, "stack", null);
        assertNotNull(response);
        assertNotNull(response.getError());
        assertEquals("Error msg", response.getError().getErrorMessage());
    }

    @Test
    @DisplayName("createErrorResponse with response value map")
    void testCreateErrorResponse_WithResponseValue() {
        Map<String, Object> responseValue = Map.of("key", "value");
        ExtensionResponse response = ExtensionUtils.createErrorResponse(
                "Error", ExtensionResponse.Error.ExceptionType.INPUT_ERROR, null, responseValue);
        assertNotNull(response);
        assertEquals(ExtensionResponse.Result.FAILURE, response.getResult());
    }

    @Test
    @DisplayName("createErrorResponse with null message")
    void testCreateErrorResponse_NullMessage() {
        ExtensionResponse response = ExtensionUtils.createErrorResponse(
                null, ExtensionResponse.Error.ExceptionType.SYSTEM_ERROR, null, null);
        assertNotNull(response);
        assertEquals(ExtensionResponse.Result.FAILURE, response.getResult());
    }

    // ==================== handleExceptionResponse Tests ====================

    @Test
    @DisplayName("handleExceptionResponse should return FAILURE response")
    void testHandleExceptionResponse_ShouldReturnFailure() {
        ExtensionResponse response = ExtensionUtils.handleExceptionResponse(
                LOGGER, "Test Operation", new RuntimeException("test error"));
        assertNotNull(response);
        assertEquals(ExtensionResponse.Result.FAILURE, response.getResult());
    }

    @Test
    @DisplayName("handleExceptionResponse should handle null exception")
    void testHandleExceptionResponse_NullException() {
        ExtensionResponse response = ExtensionUtils.handleExceptionResponse(
                LOGGER, "Test Operation", null);
        assertNotNull(response);
        assertEquals(ExtensionResponse.Result.FAILURE, response.getResult());
    }

    @Test
    @DisplayName("handleExceptionResponse should include user-friendly message")
    void testHandleExceptionResponse_UserFriendlyMessage() {
        ExtensionResponse response = ExtensionUtils.handleExceptionResponse(
                LOGGER, "Ask a question", new RuntimeException("API failure"));
        assertNotNull(response.getError());
        assertTrue(response.getError().getErrorMessage().contains("Ask a question"));
    }

    @Test
    @DisplayName("handleExceptionResponse should include remediation actions")
    void testHandleExceptionResponse_RemediationActions() {
        ExtensionResponse response = ExtensionUtils.handleExceptionResponse(
                LOGGER, "Test Op", new java.io.IOException("network error"));
        assertNotNull(response.getRemediationActions());
    }

    @Test
    @DisplayName("handleExceptionResponse error message should contain contact support")
    void testHandleExceptionResponse_ContactSupport() {
        ExtensionResponse response = ExtensionUtils.handleExceptionResponse(
                LOGGER, "Op", new RuntimeException("err"));
        assertTrue(response.getError().getErrorMessage().contains("contact support"));
    }
}

