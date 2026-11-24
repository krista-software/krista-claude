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

package app.krista.extensions.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Optional;

import static app.krista.extensions.util.Constants.*;

/**
 * Catalog of the Claude models a connection can select, and everything that differs between them.
 *
 * <p>The user picks a model by display name in the "Model" dropdown (@Field.PickOne on ClaudeExtension,
 * whose values must stay in sync with {@link #values()} — enforced by ClaudeModelTest). Everything
 * model-specific about building a request lives here, so ClaudeApiClient never branches on a model ID:</p>
 * <ul>
 *   <li>{@code supportsSampling} — whether temperature / top_k / top_p may be sent. Newer models reject
 *       them with HTTP 400.</li>
 *   <li>{@code effort} — {@code output_config.effort} to send, or null to send none (keeps the model's
 *       own behavior). Set for the models that think by default, where it bounds thinking, cost and latency.</li>
 *   <li>{@code defaultMaxTokens} — used when the caller gives no max tokens. Models that think need room
 *       for the thinking as well as the reply, since thinking counts toward max_tokens.</li>
 *   <li>{@code readTimeoutSeconds} — how long to wait for the complete (non-streamed) response.</li>
 * </ul>
 *
 * <p>Adding a model: add its display-name/ID constants to Constants, one entry here, and the display name
 * to the dropdown.</p>
 */
public enum ClaudeModel {

    SONNET_5_5(MODEL_SONNET_5_5_DISPLAY_NAME, MODEL_SONNET_5_5_ID, false, "medium", THINKING_MODEL_MAX_TOKENS, DEFAULT_READ_TIMEOUT_SECONDS),
    OPUS_5_5(MODEL_OPUS_5_5_DISPLAY_NAME, MODEL_OPUS_5_5_ID, false, "medium", THINKING_MODEL_MAX_TOKENS, DEFAULT_READ_TIMEOUT_SECONDS),
    HAIKU_4_5(MODEL_HAIKU_4_5_DISPLAY_NAME, MODEL_HAIKU_4_5_ID, true, null, DEFAULT_MAX_TOKENS, DEFAULT_READ_TIMEOUT_SECONDS),
    SONNET_4_6(MODEL_SONNET_4_6_DISPLAY_NAME, MODEL_SONNET_4_6_ID, true, null, DEFAULT_MAX_TOKENS, DEFAULT_READ_TIMEOUT_SECONDS),
    OPUS_4_8(MODEL_OPUS_4_8_DISPLAY_NAME, MODEL_OPUS_4_8_ID, false, null, DEFAULT_MAX_TOKENS, DEFAULT_READ_TIMEOUT_SECONDS);

    /** Used when a connection has not selected a model (preserves pre-1.2.0 behavior). */
    public static final ClaudeModel DEFAULT = SONNET_4_6;

    private static final Logger LOGGER = LoggerFactory.getLogger(ClaudeModel.class);

    private final String displayName;
    private final String apiId;
    private final boolean supportsSampling;
    private final String effort;
    private final int defaultMaxTokens;
    private final int readTimeoutSeconds;

    ClaudeModel(String displayName, String apiId, boolean supportsSampling, String effort,
                int defaultMaxTokens, int readTimeoutSeconds) {
        this.displayName = displayName;
        this.apiId = apiId;
        this.supportsSampling = supportsSampling;
        this.effort = effort;
        this.defaultMaxTokens = defaultMaxTokens;
        this.readTimeoutSeconds = readTimeoutSeconds;
    }

    public String displayName() {
        return displayName;
    }

    public String apiId() {
        return apiId;
    }

    public boolean supportsSampling() {
        return supportsSampling;
    }

    /** The output_config.effort value to send, or null to leave it unset. */
    public String effort() {
        return effort;
    }

    public int defaultMaxTokens() {
        return defaultMaxTokens;
    }

    public int readTimeoutSeconds() {
        return readTimeoutSeconds;
    }

    /**
     * Resolves the value stored by the "Model" dropdown. Falls back to {@link #DEFAULT} when the value is
     * null, blank, or unrecognized (e.g. a connection configured before the dropdown existed).
     * "Claude Sonnet 5" is no longer offered; connections that saved it are upgraded to Claude Sonnet 5.5
     * rather than silently falling back to the default.
     *
     * @param displayName the value selected in the "Model" dropdown
     * @return the selected model, never null
     */
    public static ClaudeModel fromSelection(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            return DEFAULT;
        }
        String trimmed = displayName.trim();
        if (LEGACY_MODEL_SONNET_5_DISPLAY_NAME.equals(trimmed)) {
            return SONNET_5_5;
        }
        return Arrays.stream(values())
                .filter(m -> m.displayName.equals(trimmed))
                .findFirst()
                .orElseGet(() -> {
                    LOGGER.warn("Unrecognized model selection '{}'; falling back to default model '{}'", displayName, DEFAULT.apiId);
                    return DEFAULT;
                });
    }

    /**
     * Looks up a model by its Anthropic API model ID.
     *
     * @param apiId an Anthropic API model ID
     * @return the model, or empty when the ID is not in this catalog
     */
    public static Optional<ClaudeModel> fromApiId(String apiId) {
        if (apiId == null) {
            return Optional.empty();
        }
        String trimmed = apiId.trim();
        return Arrays.stream(values()).filter(m -> m.apiId.equals(trimmed)).findFirst();
    }
}
