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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Centralized logging utility for catalog request operations.
 * Provides consistent logging patterns across all catalog request handlers.
 */
public final class CatalogRequestLogger {

    private CatalogRequestLogger() {
        throw new UnsupportedOperationException("Utility class");
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(CatalogRequestLogger.class);
    private static final int PREVIEW_LENGTH = 500;

    /**
     * Log the start of a catalog request operation at INFO level
     * 
     * @param operationName Name of the operation
     */
    public static void logOperationStart(String operationName) {
        LOGGER.info("Starting '{}' operation", operationName);
    }

    /**
     * Log request details at DEBUG level
     * 
     * @param message Debug message with placeholders
     * @param args Arguments for the placeholders
     */
    public static void logDebug(String message, Object... args) {
        LOGGER.debug(message, args);
    }

    /**
     * Log successful completion of an operation at INFO level
     * 
     * @param operationName Name of the operation
     * @param responseLength Length of the response
     */
    public static void logOperationSuccess(String operationName, int responseLength) {
        LOGGER.info("'{}' operation completed successfully - responseLength={}", operationName, responseLength);
    }

    /**
     * Log successful completion with custom message at INFO level
     * 
     * @param message Success message with placeholders
     * @param args Arguments for the placeholders
     */
    public static void logSuccess(String message, Object... args) {
        LOGGER.info(message, args);
    }

    /**
     * Log response preview at DEBUG level (truncated to avoid logging full responses)
     * 
     * @param response The response string to preview
     */
    public static void logResponsePreview(String response) {
        if (response != null && response.length() > PREVIEW_LENGTH) {
            LOGGER.debug("Response preview: {}...", response.substring(0, PREVIEW_LENGTH));
        } else {
            LOGGER.debug("Response preview: {}", response);
        }
    }

    /**
     * Log operation failure at ERROR level with full stack trace
     * 
     * @param operationName Name of the operation
     * @param cause The exception that caused the failure
     * @param contextArgs Additional context arguments (e.g., input lengths, parameters)
     */
    public static void logOperationFailure(String operationName, Exception cause, Object... contextArgs) {
        StringBuilder context = new StringBuilder();
        for (int i = 0; i < contextArgs.length; i += 2) {
            if (i > 0) context.append(", ");
            if (i + 1 < contextArgs.length) {
                context.append(contextArgs[i]).append("=").append(contextArgs[i + 1]);
            }
        }
        
        LOGGER.error("'{}' operation failed - {} - error={}", 
            operationName, 
            context.toString(), 
            cause != null ? cause.getMessage() : "Unknown error", 
            cause);
    }

    /**
     * Log a warning message at WARN level
     * 
     * @param message Warning message with placeholders
     * @param args Arguments for the placeholders
     */
    public static void logWarn(String message, Object... args) {
        LOGGER.warn(message, args);
    }

    /**
     * Log request input parameters at DEBUG level
     * Truncates string values to PREVIEW_LENGTH characters for privacy
     *
     * @param params Key-value pairs of parameters (key1, value1, key2, value2, ...)
     */
    public static void logRequestParams(Object... params) {
        StringBuilder sb = new StringBuilder("Request parameters - ");
        for (int i = 0; i < params.length; i += 2) {
            if (i > 0) sb.append(", ");
            if (i + 1 < params.length) {
                Object value = params[i + 1];
                // Truncate string values to PREVIEW_LENGTH characters for privacy
                if (value instanceof String) {
                    String strValue = (String) value;
                    if (strValue != null && strValue.length() > PREVIEW_LENGTH) {
                        value = strValue.substring(0, PREVIEW_LENGTH) + "... [truncated]";
                    }
                }
                sb.append(params[i]).append("=").append(value);
            }
        }
        LOGGER.debug(sb.toString());
    }

    /**
     * Get the length of a string safely (returns 0 if null)
     * 
     * @param str The string to measure
     * @return Length of the string or 0 if null
     */
    public static int safeLength(String str) {
        return str != null ? str.length() : 0;
    }

    /**
     * Check if a string has content (not null and not empty)
     *
     * @param str The string to check
     * @return true if string has content, false otherwise
     */
    public static boolean hasContent(String str) {
        return str != null && !str.isEmpty();
    }

    /**
     * Safely truncate a string to preview length for logging
     * Used to prevent exposing full prompts or responses in logs
     *
     * @param str The string to truncate
     * @return Truncated string with indicator, or original if shorter than preview length
     */
    public static String truncateForLog(String str) {
        if (str == null) {
            return null;
        }
        if (str.length() > PREVIEW_LENGTH) {
            return str.substring(0, PREVIEW_LENGTH) + "... [truncated]";
        }
        return str;
    }
}

