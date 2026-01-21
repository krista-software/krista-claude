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

package app.krista.extensions.prompt;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PromptBuilder class.
 * Tests prompt generation with different inputs.
 */
class PromptBuilderTest {

    @Test
    void testGet_WithValidJsonSchema_ShouldReturnFormattedPrompt() {
        // Arrange
        String jsonSchema = "{\"name\": \"string\", \"age\": \"number\"}";

        // Act
        String result = PromptBuilder.get(jsonSchema);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains(jsonSchema));
        assertTrue(result.contains("Context:"));
        assertTrue(result.contains("Instructions:"));
        assertTrue(result.contains("Answer:"));
    }

    @Test
    void testGet_WithSimpleQuestion_ShouldReturnFormattedPrompt() {
        // Arrange
        String question = "What is the total revenue?";

        // Act
        String result = PromptBuilder.get(question);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains(question));
        assertTrue(result.contains("<question>"));
        assertTrue(result.contains("</question>"));
    }

    @Test
    void testGet_WithEmptyString_ShouldReturnPromptWithEmptyQuestion() {
        // Arrange
        String emptyString = "";

        // Act
        String result = PromptBuilder.get(emptyString);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("<question></question>"));
    }

    @Test
    void testGet_WithNullInput_ShouldHandleGracefully() {
        // Act
        String result = PromptBuilder.get(null);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("<question>null</question>"));
    }

    @Test
    void testGet_WithComplexJsonSchema_ShouldPreserveStructure() {
        // Arrange
        String complexSchema = "{\n" +
                "  \"customer\": {\n" +
                "    \"name\": \"string\",\n" +
                "    \"address\": {\n" +
                "      \"street\": \"string\",\n" +
                "      \"city\": \"string\"\n" +
                "    }\n" +
                "  }\n" +
                "}";

        // Act
        String result = PromptBuilder.get(complexSchema);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains(complexSchema));
        assertTrue(result.contains("customer"));
        assertTrue(result.contains("address"));
    }

    @Test
    void testGet_WithSpecialCharacters_ShouldIncludeSpecialCharacters() {
        // Arrange
        String schemaWithSpecialChars = "{\"field\": \"value with @#$%^&*() special chars\"}";

        // Act
        String result = PromptBuilder.get(schemaWithSpecialChars);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains(schemaWithSpecialChars));
        assertTrue(result.contains("@#$%^&*()"));
    }

    @Test
    void testGet_WithLongString_ShouldHandleLongInput() {
        // Arrange
        StringBuilder longSchema = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longSchema.append("field").append(i).append(": value").append(i).append(", ");
        }
        String longInput = longSchema.toString();

        // Act
        String result = PromptBuilder.get(longInput);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains(longInput));
        assertTrue(result.length() > longInput.length());
    }

    @Test
    void testGet_WithXmlTags_ShouldPreserveXmlTags() {
        // Arrange
        String schemaWithXml = "<data><item>value</item></data>";

        // Act
        String result = PromptBuilder.get(schemaWithXml);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains(schemaWithXml));
        assertTrue(result.contains("<data>"));
        assertTrue(result.contains("</item>"));
    }

    @Test
    void testGet_WithNewlines_ShouldPreserveNewlines() {
        // Arrange
        String schemaWithNewlines = "Line 1\nLine 2\nLine 3";

        // Act
        String result = PromptBuilder.get(schemaWithNewlines);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains(schemaWithNewlines));
        assertTrue(result.contains("\n"));
    }

    @Test
    void testGet_WithUnicodeCharacters_ShouldPreserveUnicode() {
        // Arrange
        String schemaWithUnicode = "{\"name\": \"José\", \"city\": \"São Paulo\", \"emoji\": \"😀\"}";

        // Act
        String result = PromptBuilder.get(schemaWithUnicode);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains(schemaWithUnicode));
        assertTrue(result.contains("José"));
        assertTrue(result.contains("São Paulo"));
        assertTrue(result.contains("😀"));
    }

    @Test
    void testGet_MultipleInvocations_ShouldReturnConsistentFormat() {
        // Arrange
        String schema = "{\"field\": \"value\"}";

        // Act
        String result1 = PromptBuilder.get(schema);
        String result2 = PromptBuilder.get(schema);

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(result1, result2);
    }

    @Test
    void testGet_ShouldContainAllRequiredSections() {
        // Arrange
        String schema = "test schema";

        // Act
        String result = PromptBuilder.get(schema);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("Context:"));
        assertTrue(result.contains("Here is a question/json schema for a given document"));
        assertTrue(result.contains("Instructions:"));
        assertTrue(result.contains("Below is a question/json schema"));
        assertTrue(result.contains("<question>"));
        assertTrue(result.contains("</question>"));
        assertTrue(result.contains("Answer:"));
    }

    @Test
    void testGet_WithWhitespaceOnly_ShouldReturnPromptWithWhitespace() {
        // Arrange
        String whitespace = "   \t\n   ";

        // Act
        String result = PromptBuilder.get(whitespace);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("<question>"));
        assertTrue(result.contains("</question>"));
    }

    @Test
    void testGet_WithQuotes_ShouldPreserveQuotes() {
        // Arrange
        String schemaWithQuotes = "{\"field\": \"value with 'single' and \\\"double\\\" quotes\"}";

        // Act
        String result = PromptBuilder.get(schemaWithQuotes);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains(schemaWithQuotes));
    }

    @Test
    void testGet_WithNumericInput_ShouldConvertToString() {
        // Arrange - Testing with string representation of number
        String numericSchema = "12345";

        // Act
        String result = PromptBuilder.get(numericSchema);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("12345"));
        assertTrue(result.contains("<question>12345</question>"));
    }

    @Test
    void testGet_PromptStructure_ShouldMatchExpectedFormat() {
        // Arrange
        String schema = "test";

        // Act
        String result = PromptBuilder.get(schema);

        // Assert
        assertNotNull(result);
        // Verify the prompt follows the expected structure
        int contextIndex = result.indexOf("Context:");
        int instructionsIndex = result.indexOf("Instructions:");
        int questionStartIndex = result.indexOf("<question>");
        int questionEndIndex = result.indexOf("</question>");
        int answerIndex = result.indexOf("Answer:");

        assertTrue(contextIndex >= 0);
        assertTrue(instructionsIndex > contextIndex);
        assertTrue(questionStartIndex > instructionsIndex);
        assertTrue(questionEndIndex > questionStartIndex);
        assertTrue(answerIndex > questionEndIndex);
    }
}

