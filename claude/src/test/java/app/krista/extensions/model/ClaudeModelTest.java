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

import app.krista.extension.impl.anno.Field;
import app.krista.extensions.ClaudeExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static app.krista.extensions.util.Constants.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ClaudeModel - the model catalog behind the "Model" dropdown and the per-model request settings.
 */
class ClaudeModelTest {

    @Test
    @DisplayName("the Model dropdown lists exactly the catalog's models, in catalog order")
    void testDropdownMatchesCatalog() {
        Field.PickOne modelField = Arrays.stream(ClaudeExtension.class.getAnnotationsByType(Field.PickOne.class))
                .filter(f -> MODEL.equals(f.value()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No @Field.PickOne for " + MODEL + " on ClaudeExtension"));

        List<String> catalog = Arrays.stream(ClaudeModel.values()).map(ClaudeModel::displayName).toList();
        assertEquals(catalog, List.of(modelField.values()));
    }

    @Test
    @DisplayName("Claude Sonnet 5.5 and Claude Opus 5.5 are listed first")
    void testNewestModelsFirst() {
        assertEquals(ClaudeModel.SONNET_5_5, ClaudeModel.values()[0]);
        assertEquals(ClaudeModel.OPUS_5_5, ClaudeModel.values()[1]);
    }

    @Test
    @DisplayName("fromSelection resolves every display name to its model")
    void testFromSelection_KnownDisplayNames() {
        for (ClaudeModel model : ClaudeModel.values()) {
            assertEquals(model, ClaudeModel.fromSelection(model.displayName()));
            assertEquals(model, ClaudeModel.fromSelection("  " + model.displayName() + "  "));
        }
    }

    @Test
    @DisplayName("fromSelection upgrades the legacy 'Claude Sonnet 5' selection to Claude Sonnet 5.5")
    void testFromSelection_LegacySonnet5() {
        assertEquals(ClaudeModel.SONNET_5_5, ClaudeModel.fromSelection(LEGACY_MODEL_SONNET_5_DISPLAY_NAME));
    }

    @Test
    @DisplayName("fromSelection falls back to the default model (Claude Sonnet 4.6) for null, blank, or unknown values")
    void testFromSelection_DefaultFallback() {
        assertEquals(ClaudeModel.SONNET_4_6, ClaudeModel.DEFAULT);
        assertEquals(DEFAULT_MODEL, ClaudeModel.DEFAULT.apiId());
        assertEquals(ClaudeModel.DEFAULT, ClaudeModel.fromSelection(null));
        assertEquals(ClaudeModel.DEFAULT, ClaudeModel.fromSelection(""));
        assertEquals(ClaudeModel.DEFAULT, ClaudeModel.fromSelection("   "));
        assertEquals(ClaudeModel.DEFAULT, ClaudeModel.fromSelection("Claude 2.0"));
    }

    @Test
    @DisplayName("fromApiId finds catalog models and returns empty for unknown IDs")
    void testFromApiId() {
        for (ClaudeModel model : ClaudeModel.values()) {
            assertEquals(Optional.of(model), ClaudeModel.fromApiId(model.apiId()));
        }
        assertEquals(Optional.empty(), ClaudeModel.fromApiId(null));
        assertEquals(Optional.empty(), ClaudeModel.fromApiId("claude-sonnet-5"));
        assertEquals(Optional.empty(), ClaudeModel.fromApiId("claude-3-opus-20240229"));
    }

    @Test
    @DisplayName("models that think by default send medium effort and get a larger max_tokens")
    void testThinkingModelSettings() {
        for (ClaudeModel model : List.of(ClaudeModel.SONNET_5_5, ClaudeModel.OPUS_5_5)) {
            assertFalse(model.supportsSampling(), model + " rejects sampling parameters");
            assertEquals("medium", model.effort());
            assertEquals(THINKING_MODEL_MAX_TOKENS, model.defaultMaxTokens());
            assertEquals(DEFAULT_READ_TIMEOUT_SECONDS, model.readTimeoutSeconds());
        }
    }

    @Test
    @DisplayName("existing models keep their previous request settings, with the longer read timeout")
    void testExistingModelSettingsUnchanged() {
        for (ClaudeModel model : List.of(ClaudeModel.HAIKU_4_5, ClaudeModel.SONNET_4_6, ClaudeModel.OPUS_4_8)) {
            assertNull(model.effort(), model + " sends no effort");
            assertEquals(DEFAULT_MAX_TOKENS, model.defaultMaxTokens());
            assertEquals(DEFAULT_READ_TIMEOUT_SECONDS, model.readTimeoutSeconds());
        }
        assertTrue(ClaudeModel.HAIKU_4_5.supportsSampling());
        assertTrue(ClaudeModel.SONNET_4_6.supportsSampling());
        assertFalse(ClaudeModel.OPUS_4_8.supportsSampling());
    }
}
