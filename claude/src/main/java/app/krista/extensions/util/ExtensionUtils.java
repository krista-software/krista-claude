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
import app.krista.extension.executor.ExtensionResponseBuilder;
import app.krista.extension.executor.RemediationAction;
import app.krista.extension.executor.RemediationActions;
import app.krista.extension.executor.impl.InformAPersonAction;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.util.Constants.API_KEY;

public class ExtensionUtils {

    private ExtensionUtils() {
    }

    public static ExtensionResponse createErrorResponse(String message, ExtensionResponse.Error.ExceptionType exceptionType, String stackTrace, Map<String, Object> responseValue) {
        ExtensionResponse.Error error = new ExtensionResponse.Error(message, System.currentTimeMillis(), exceptionType, stackTrace);
        return new ExtensionResponse(ExtensionResponse.Result.FAILURE, responseValue, error, null, null);
    }

    /**
     * Handle exceptions and create appropriate error responses with logging.
     * Logs full stack trace for developers while returning user-friendly messages.
     *
     * @param logger    the logger instance from the calling class
     * @param operation the name of the operation that failed
     * @param cause     the exception that caused the failure
     * @return an ExtensionResponse with failure details and remediation actions
     */
    public static ExtensionResponse handleExceptionResponse(Logger logger, String operation, Exception cause) {
        // Log with full stack trace for debugging
        logger.error("Operation '{}' failed: {}", operation,
                cause != null ? cause.getMessage() : "Unknown error", cause);

        // Create user-friendly error message
        String userMessage = "Unable to complete " + operation + ". " +
                "Please check your configuration and try again. " +
                "If the issue persists, contact support.";

        List<RemediationAction> actions = new ArrayList<>();
        actions.add(InformAPersonAction.create(userMessage,
                RemediationAction.RecipientType.ALL_PARTICIPANTS, null));
        RemediationActions remediationActions = new RemediationActions(actions, null);

        ExtensionResponse.Error error = new ExtensionResponse.Error(
                userMessage,
                System.currentTimeMillis(),
                ExtensionResponse.Error.ExceptionType.SYSTEM_ERROR,
                cause != null ? cause.getMessage() : "Unknown error"
        );

        return new ExtensionResponseBuilder()
                .failure(error, remediationActions, null)
                .build();
    }

    public static boolean isConfigured(Map<String, Object> attributes) {
        return attributes != null && attributes.get(API_KEY) != null;
    }
}
