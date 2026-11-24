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
    // Connection attribute key/label for the model dropdown (@Field.PickOne on ClaudeExtension)
    public static final String MODEL = "Model";
    public static final String DEFAULT_API_URL = "https://api.anthropic.com/v1/messages";

    // User-facing model display names shown in the "Model" dropdown.
    // These are mapped to the Anthropic API model IDs below by ClaudeModel.
    public static final String MODEL_HAIKU_4_5_DISPLAY_NAME = "Claude Haiku 4.5";
    public static final String MODEL_SONNET_4_6_DISPLAY_NAME = "Claude Sonnet 4.6";
    public static final String MODEL_SONNET_5_5_DISPLAY_NAME = "Claude Sonnet 5.5";
    public static final String MODEL_OPUS_5_5_DISPLAY_NAME = "Claude Opus 5.5";
    public static final String MODEL_OPUS_4_8_DISPLAY_NAME = "Claude Opus 4.8";
    // No longer offered in the dropdown (replaced by Claude Sonnet 5.5). Kept so connections that
    // saved this value keep working — ClaudeModel.fromSelection maps it to Claude Sonnet 5.5.
    public static final String LEGACY_MODEL_SONNET_5_DISPLAY_NAME = "Claude Sonnet 5";

    // Corresponding Anthropic API model IDs.
    public static final String MODEL_HAIKU_4_5_ID = "claude-haiku-4-5";
    public static final String MODEL_SONNET_4_6_ID = "claude-sonnet-4-6";
    public static final String MODEL_SONNET_5_5_ID = "claude-sonnet-5-5";
    public static final String MODEL_OPUS_5_5_ID = "claude-opus-5-5";
    public static final String MODEL_OPUS_4_8_ID = "claude-opus-4-8";

    // Default model used when a connection has not selected one (preserves pre-1.2.0 behavior).
    // Per-model request settings (sampling support, effort, max tokens, timeout) live in ClaudeModel.
    public static final String DEFAULT_MODEL = MODEL_SONNET_4_6_ID;
    public static final String DEFAULT_MODEL_DISPLAY_NAME = MODEL_SONNET_4_6_DISPLAY_NAME;
    public static final int DEFAULT_MAX_TOKENS = 4096;
    // Connect / write timeout.
    public static final int DEFAULT_TIMEOUT_SECONDS = 60;
    // How long to wait for the complete (non-streamed) response. A long answer (up to max_tokens) can take
    // well over 60 s to generate, on every model. Read timeouts are not retried, so this is the worst case.
    public static final int DEFAULT_READ_TIMEOUT_SECONDS = 180;
    // Models that think by default (Claude Sonnet 5.5, Claude Opus 5.5): thinking counts toward max_tokens. See ClaudeModel.
    public static final int THINKING_MODEL_MAX_TOKENS = 16000;

    // User-friendly error messages
    public static final String API_KEY_EMPTY_ERROR = "Claude API Key is not configured. Please add your API key in the extension configuration and try again.";
    public static final String DISCUSSION_NOT_FOUND_ERROR = "Discussion not found. Please verify the Session ID is correct or create a new discussion first.";
    public static final String USER_PROMPT_EMPTY_ERROR = "User prompt cannot be empty. Please provide a question or prompt to continue.";
    public static final String TEMPERATURE_RANGE_ERROR = "Temperature must be between 0.0 and 1.0. Lower values (0.0-0.3) are more focused, higher values (0.8-1.0) are more creative.";
    public static final String TOP_K_POSITIVE_ERROR = "Top K must be a positive number. This parameter controls vocabulary diversity.";
    public static final String TOP_P_RANGE_ERROR = "Top P must be between 0.0 and 1.0. This parameter controls response diversity through nucleus sampling.";
    public static final String MAX_TOKENS_POSITIVE_ERROR = "Max Tokens must be a positive number. This controls the maximum length of the response.";


}
