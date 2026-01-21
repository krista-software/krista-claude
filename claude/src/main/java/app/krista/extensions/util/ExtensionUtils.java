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

import java.util.Map;

import static app.krista.extensions.util.Constants.API_KEY;

public class ExtensionUtils {

    private ExtensionUtils() {
    }

    public static ExtensionResponse createErrorResponse(String message, ExtensionResponse.Error.ExceptionType exceptionType, String stackTrace, Map<String, Object> responseValue) {
        ExtensionResponse.Error error = new ExtensionResponse.Error(message, System.currentTimeMillis(), exceptionType, stackTrace);
        return new ExtensionResponse(ExtensionResponse.Result.FAILURE, responseValue, error, null, null);
    }

    public static boolean isConfigured(Map<String, Object> attributes) {
        return attributes != null && attributes.get(API_KEY) != null;
    }
}
