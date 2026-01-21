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

public class Constants {

    public static final String API_KEY = "API Key";
    public static final String MODEL = "Claude";
    public static final String DEFAULT_API_URL = "https://api.anthropic.com/v1/messages";
    public static final String DEFAULT_MODEL = "claude-sonnet-4-5-20250929"; // check before change if the current model supports both temperature and topP parameter. accordingly change in ClaudeApiClient's createCustomSettingsRequestBody and queryWithImages methods
    public static final int DEFAULT_MAX_TOKENS = 4096;
    public static final int DEFAULT_TIMEOUT_SECONDS = 60;

    // User-friendly error messages
    public static final String API_KEY_EMPTY_ERROR = "Claude API Key is not configured. Please add your API key in the extension configuration and try again.";
    public static final String DISCUSSION_NOT_FOUND_ERROR = "Discussion not found. Please verify the Session ID is correct or create a new discussion first.";
    public static final String USER_PROMPT_EMPTY_ERROR = "User prompt cannot be empty. Please provide a question or prompt to continue.";
    public static final String TEMPERATURE_RANGE_ERROR = "Temperature must be between 0.0 and 1.0. Lower values (0.0-0.3) are more focused, higher values (0.8-1.0) are more creative.";
    public static final String TOP_K_POSITIVE_ERROR = "Top K must be a positive number. This parameter controls vocabulary diversity.";
    public static final String TOP_P_RANGE_ERROR = "Top P must be between 0.0 and 1.0. This parameter controls response diversity through nucleus sampling.";
    public static final String MAX_TOKENS_POSITIVE_ERROR = "Max Tokens must be a positive number. This controls the maximum length of the response.";


}
