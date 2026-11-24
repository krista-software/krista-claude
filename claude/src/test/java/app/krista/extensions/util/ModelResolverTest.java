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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static app.krista.extensions.util.Constants.DEFAULT_MODEL;
import static app.krista.extensions.util.Constants.DEFAULT_MODEL_DISPLAY_NAME;
import static app.krista.extensions.util.Constants.LEGACY_MODEL_SONNET_5_DISPLAY_NAME;
import static app.krista.extensions.util.Constants.MODEL_HAIKU_4_5_DISPLAY_NAME;
import static app.krista.extensions.util.Constants.MODEL_HAIKU_4_5_ID;
import static app.krista.extensions.util.Constants.MODEL_OPUS_4_8_DISPLAY_NAME;
import static app.krista.extensions.util.Constants.MODEL_OPUS_4_8_ID;
import static app.krista.extensions.util.Constants.MODEL_OPUS_5_5_DISPLAY_NAME;
import static app.krista.extensions.util.Constants.MODEL_OPUS_5_5_ID;
import static app.krista.extensions.util.Constants.MODEL_SONNET_4_6_DISPLAY_NAME;
import static app.krista.extensions.util.Constants.MODEL_SONNET_4_6_ID;
import static app.krista.extensions.util.Constants.MODEL_SONNET_5_5_DISPLAY_NAME;
import static app.krista.extensions.util.Constants.MODEL_SONNET_5_5_ID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for ModelResolver - display-name -> API-id mapping, reverse lookup,
 * default fallbacks, and the sampling-parameter capability check.
 */
class ModelResolverTest {

    // ==================== resolveApiModelId ====================

    @Test
    @DisplayName("resolveApiModelId maps each display name to its API model ID")
    void testResolve_KnownDisplayNames() {
        assertEquals(MODEL_HAIKU_4_5_ID, ModelResolver.resolveApiModelId(MODEL_HAIKU_4_5_DISPLAY_NAME));
        assertEquals(MODEL_SONNET_4_6_ID, ModelResolver.resolveApiModelId(MODEL_SONNET_4_6_DISPLAY_NAME));
        assertEquals(MODEL_SONNET_5_5_ID, ModelResolver.resolveApiModelId(MODEL_SONNET_5_5_DISPLAY_NAME));
        assertEquals(MODEL_OPUS_5_5_ID, ModelResolver.resolveApiModelId(MODEL_OPUS_5_5_DISPLAY_NAME));
        assertEquals(MODEL_OPUS_4_8_ID, ModelResolver.resolveApiModelId(MODEL_OPUS_4_8_DISPLAY_NAME));
    }

    @Test
    @DisplayName("legacy 'Claude Sonnet 5' selection is upgraded to Claude Sonnet 5.5, not the default")
    void testResolve_LegacySonnet5UpgradesToSonnet55() {
        assertEquals(MODEL_SONNET_5_5_ID, ModelResolver.resolveApiModelId(LEGACY_MODEL_SONNET_5_DISPLAY_NAME));
        assertEquals(MODEL_SONNET_5_5_DISPLAY_NAME, ModelResolver.getDisplayName(LEGACY_MODEL_SONNET_5_DISPLAY_NAME));
    }

    @Test
    @DisplayName("resolveApiModelId trims surrounding whitespace")
    void testResolve_TrimsWhitespace() {
        assertEquals(MODEL_OPUS_4_8_ID, ModelResolver.resolveApiModelId("  " + MODEL_OPUS_4_8_DISPLAY_NAME + "  "));
    }

    @Test
    @DisplayName("resolveApiModelId falls back to default for null, blank, or unknown values")
    void testResolve_DefaultFallback() {
        assertEquals(DEFAULT_MODEL, ModelResolver.resolveApiModelId(null));
        assertEquals(DEFAULT_MODEL, ModelResolver.resolveApiModelId(""));
        assertEquals(DEFAULT_MODEL, ModelResolver.resolveApiModelId("   "));
        assertEquals(DEFAULT_MODEL, ModelResolver.resolveApiModelId("Claude 2.0"));
    }

    @Test
    @DisplayName("default model is Claude Sonnet 4.6 (preserves pre-1.2.0 behavior)")
    void testResolve_DefaultIsSonnet46() {
        assertEquals(MODEL_SONNET_4_6_ID, DEFAULT_MODEL);
    }

    // ==================== getDisplayName ====================

    @Test
    @DisplayName("getDisplayName returns the display name unchanged when already a display name")
    void testGetDisplayName_FromDisplayName() {
        assertEquals(MODEL_SONNET_5_5_DISPLAY_NAME, ModelResolver.getDisplayName(MODEL_SONNET_5_5_DISPLAY_NAME));
        assertEquals(MODEL_OPUS_5_5_DISPLAY_NAME, ModelResolver.getDisplayName(MODEL_OPUS_5_5_DISPLAY_NAME));
    }

    @Test
    @DisplayName("getDisplayName reverse-maps every API model ID to its display name")
    void testGetDisplayName_FromApiId() {
        assertEquals(MODEL_SONNET_4_6_DISPLAY_NAME, ModelResolver.getDisplayName(MODEL_SONNET_4_6_ID));
        assertEquals(MODEL_SONNET_5_5_DISPLAY_NAME, ModelResolver.getDisplayName(MODEL_SONNET_5_5_ID));
        assertEquals(MODEL_OPUS_5_5_DISPLAY_NAME, ModelResolver.getDisplayName(MODEL_OPUS_5_5_ID));
        assertEquals(MODEL_HAIKU_4_5_DISPLAY_NAME, ModelResolver.getDisplayName(MODEL_HAIKU_4_5_ID));
        assertEquals(MODEL_OPUS_4_8_DISPLAY_NAME, ModelResolver.getDisplayName(MODEL_OPUS_4_8_ID));
    }

    @Test
    @DisplayName("getDisplayName falls back to the default display name for null/unknown values")
    void testGetDisplayName_DefaultFallback() {
        assertEquals(DEFAULT_MODEL_DISPLAY_NAME, ModelResolver.getDisplayName(null));
        assertEquals(DEFAULT_MODEL_DISPLAY_NAME, ModelResolver.getDisplayName(""));
        assertEquals(DEFAULT_MODEL_DISPLAY_NAME, ModelResolver.getDisplayName("something-else"));
    }

    // ==================== supportsSamplingParams ====================

    @Test
    @DisplayName("Sonnet 4.6 and Haiku 4.5 accept temperature/top_p/top_k")
    void testSupportsSampling_OlderModels() {
        assertTrue(ModelResolver.supportsSamplingParams(MODEL_SONNET_4_6_ID));
        assertTrue(ModelResolver.supportsSamplingParams(MODEL_HAIKU_4_5_ID));
    }

    @Test
    @DisplayName("Sonnet 5.5, Opus 5.5 and Opus 4.8 reject sampling params, so they must be omitted")
    void testSupportsSampling_NewerModels() {
        assertFalse(ModelResolver.supportsSamplingParams(MODEL_SONNET_5_5_ID));
        assertFalse(ModelResolver.supportsSamplingParams(MODEL_OPUS_5_5_ID));
        assertFalse(ModelResolver.supportsSamplingParams(MODEL_OPUS_4_8_ID));
    }

    @Test
    @DisplayName("supportsSamplingParams returns false for null/unknown models (fail-safe)")
    void testSupportsSampling_UnknownIsFalse() {
        assertFalse(ModelResolver.supportsSamplingParams(null));
        assertFalse(ModelResolver.supportsSamplingParams("claude-3-opus-20240229"));
    }
}
