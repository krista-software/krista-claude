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

import app.krista.extensions.model.ClaudeModel;

/**
 * String-based lookups over {@link ClaudeModel}, for callers that hold a dropdown value or an API model ID.
 *
 * <p>The extension exposes a "Model" dropdown (@Field.PickOne on ClaudeExtension) whose values are
 * user-friendly display names. ClaudeModel is the single source of truth for the mapping and for the
 * capabilities that vary by model; this class only adapts it to plain strings.</p>
 */
public final class ModelResolver {

    private ModelResolver() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Maps a user-selected display name to the Anthropic API model ID.
     * Falls back to {@link Constants#DEFAULT_MODEL} when the value is null, blank, or unrecognized
     * (e.g. a connection configured before the model dropdown existed).
     *
     * @param displayName the value selected in the "Model" dropdown
     * @return the Anthropic API model ID to send to the Messages API
     */
    public static String resolveApiModelId(String displayName) {
        return ClaudeModel.fromSelection(displayName).apiId();
    }

    /**
     * Returns the display name of the model actually used. Accepts either a display name
     * (as stored by the dropdown) or an API model ID, and falls back to the default display name.
     * A legacy "Claude Sonnet 5" selection reports "Claude Sonnet 5.5", the model it now uses.
     *
     * @param modelValue a display name or API model ID
     * @return the user-friendly display name (e.g. "Claude Sonnet 4.6")
     */
    public static String getDisplayName(String modelValue) {
        return ClaudeModel.fromApiId(modelValue)
                .orElseGet(() -> ClaudeModel.fromSelection(modelValue))
                .displayName();
    }

    /**
     * Whether the given Anthropic API model ID accepts the temperature / top_k / top_p sampling
     * parameters. Returns false for unknown models so callers never send parameters that would
     * trigger a 400 (the newer models reject them).
     *
     * @param apiModelId an Anthropic API model ID (as returned by {@link #resolveApiModelId})
     * @return true if sampling parameters may be included in the request
     */
    public static boolean supportsSamplingParams(String apiModelId) {
        return ClaudeModel.fromApiId(apiModelId).map(ClaudeModel::supportsSampling).orElse(false);
    }
}
