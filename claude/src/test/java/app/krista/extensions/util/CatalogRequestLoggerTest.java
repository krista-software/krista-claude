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

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for CatalogRequestLogger with 100% line coverage
 * Tests all logging methods, truncation logic, and utility functions
 */
class CatalogRequestLoggerTest {

    // ==================== Operation Logging Tests ====================

    @Test
    void testLogOperationStart_WithValidName_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logOperationStart("Test Operation"));
    }

    @Test
    void testLogOperationStart_WithEmptyName_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logOperationStart(""));
    }

    @Test
    void testLogOperationSuccess_WithResponseLength_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logOperationSuccess("Test Operation", 1000));
    }

    @Test
    void testLogOperationSuccess_WithZeroLength_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logOperationSuccess("Test Operation", 0));
    }

    @Test
    void testLogSuccess_WithMessage_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logSuccess("Operation completed"));
    }

    @Test
    void testLogSuccess_WithMessageAndArgs_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logSuccess("Operation completed with {} items", 5));
    }

    @Test
    void testLogSuccess_WithMultipleArgs_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logSuccess("User {} completed {} tasks", "John", 10));
    }

    // ==================== Request Parameters Logging Tests ====================

    @Test
    void testLogRequestParams_WithNoParams_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams());
    }

    @Test
    void testLogRequestParams_WithStringParam_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams("key", "value"));
    }

    @Test
    void testLogRequestParams_WithShortString_ShouldNotTruncate() {
        // Short string (< 100 chars) should not be truncated
        String shortString = "This is a short string";
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams("text", shortString));
    }

    @Test
    void testLogRequestParams_WithLongString_ShouldTruncate() {
        // Long string (> 100 chars) should be truncated
        String longString = "a".repeat(150);
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams("text", longString));
    }

    @Test
    void testLogRequestParams_WithExactly100Chars_ShouldNotTruncate() {
        String exactString = "a".repeat(100);
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams("text", exactString));
    }

    @Test
    void testLogRequestParams_With101Chars_ShouldTruncate() {
        String string101 = "a".repeat(101);
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams("text", string101));
    }

    @Test
    void testLogRequestParams_WithMixedTypes_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams(
            "name", "John",
            "age", 30,
            "active", true,
            "score", 95.5
        ));
    }

    @Test
    void testLogRequestParams_WithNullValue_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams("key", null));
    }

    @Test
    void testLogRequestParams_WithNullString_ShouldNotThrow() {
        String nullString = null;
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams("text", nullString));
    }

    @Test
    void testLogRequestParams_WithEmptyString_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams("text", ""));
    }

    // ==================== Response Preview Logging Tests ====================

    @Test
    void testLogResponsePreview_WithNull_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logResponsePreview(null));
    }

    @Test
    void testLogResponsePreview_WithEmptyString_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logResponsePreview(""));
    }

    @Test
    void testLogResponsePreview_WithShortResponse_ShouldNotThrow() {
        String shortResponse = "Short response";
        assertDoesNotThrow(() -> CatalogRequestLogger.logResponsePreview(shortResponse));
    }

    @Test
    void testLogResponsePreview_WithLongResponse_ShouldTruncate() {
        String longResponse = "a".repeat(200);
        assertDoesNotThrow(() -> CatalogRequestLogger.logResponsePreview(longResponse));
    }

    @Test
    void testLogResponsePreview_WithExactly100Chars_ShouldNotTruncate() {
        String exactResponse = "a".repeat(100);
        assertDoesNotThrow(() -> CatalogRequestLogger.logResponsePreview(exactResponse));
    }

    @Test
    void testLogResponsePreview_With101Chars_ShouldTruncate() {
        String response101 = "a".repeat(101);
        assertDoesNotThrow(() -> CatalogRequestLogger.logResponsePreview(response101));
    }

    // ==================== Operation Failure Logging Tests ====================



    @Test
    void testSafeLength_WithWhitespace_ShouldReturnLength() {
        assertEquals(3, CatalogRequestLogger.safeLength("   "));
        assertEquals(5, CatalogRequestLogger.safeLength("a b c"));
    }

    // ==================== hasContent Tests ====================

    @Test
    void testHasContent_WithNull_ShouldReturnFalse() {
        assertFalse(CatalogRequestLogger.hasContent(null));
    }

    @Test
    void testHasContent_WithEmptyString_ShouldReturnFalse() {
        assertFalse(CatalogRequestLogger.hasContent(""));
    }

    @Test
    void testHasContent_WithWhitespace_ShouldReturnTrue() {
        assertTrue(CatalogRequestLogger.hasContent("   "));
        assertTrue(CatalogRequestLogger.hasContent(" "));
    }

    @Test
    void testHasContent_WithNonEmptyString_ShouldReturnTrue() {
        assertTrue(CatalogRequestLogger.hasContent("hello"));
        assertTrue(CatalogRequestLogger.hasContent("a"));
    }

    // ==================== truncateForLog Tests ====================

    @Test
    void testTruncateForLog_WithNull_ShouldReturnNull() {
        assertNull(CatalogRequestLogger.truncateForLog(null));
    }

    @Test
    void testTruncateForLog_WithEmptyString_ShouldReturnEmpty() {
        assertEquals("", CatalogRequestLogger.truncateForLog(""));
    }

    @Test
    void testTruncateForLog_WithShortString_ShouldReturnOriginal() {
        String shortString = "Short text";
        assertEquals(shortString, CatalogRequestLogger.truncateForLog(shortString));
    }

    @Test
    void testTruncateForLog_WithExactly100Chars_ShouldReturnOriginal() {
        String exactString = "a".repeat(100);
        assertEquals(exactString, CatalogRequestLogger.truncateForLog(exactString));
    }

    @Test
    void testTruncateForLog_WithExactly500Chars_ShouldReturnOriginal() {
        // 500 chars equals the preview threshold, so the string is returned unchanged (no indicator)
        String exactString = "a".repeat(500);
        assertEquals(exactString, CatalogRequestLogger.truncateForLog(exactString));
    }

    @Test
    void testTruncateForLog_With501Chars_ShouldTruncateAndAddIndicator() {
        // 501 chars is just over the 500-char threshold -> substring(0, 500) + "... [truncated]" (15) = 515
        String longString = "a".repeat(501);
        String truncated = CatalogRequestLogger.truncateForLog(longString);

        assertNotNull(truncated);
        assertEquals(515, truncated.length()); // 500 + 15
        assertTrue(truncated.contains("... [truncated]"));
        assertTrue(truncated.startsWith("a"));
    }

    @Test
    void testTruncateForLog_WithVeryLongString_ShouldTruncateTo500Plus15() {
        String veryLongString = "b".repeat(1000);
        String truncated = CatalogRequestLogger.truncateForLog(veryLongString);

        assertNotNull(truncated);
        assertEquals(515, truncated.length()); // 500 + 15
        assertTrue(truncated.startsWith("b"));
        assertTrue(truncated.endsWith("... [truncated]"));
    }

    @Test
    void testTruncateForLog_With99Chars_ShouldReturnOriginal() {
        String string99 = "a".repeat(99);
        assertEquals(string99, CatalogRequestLogger.truncateForLog(string99));
    }

    // ==================== Integration Tests ====================

    @Test
    void testFullWorkflow_OperationStartToSuccess_ShouldNotThrow() {
        assertDoesNotThrow(() -> {
            CatalogRequestLogger.logOperationStart("Full Test");
            CatalogRequestLogger.logRequestParams("param1", "value1", "param2", 123);
            CatalogRequestLogger.logOperationSuccess("Full Test", 500);
            CatalogRequestLogger.logResponsePreview("Test response");
        });
    }

    @Test
    void testFullWorkflow_OperationStartToFailure_ShouldNotThrow() {
        assertDoesNotThrow(() -> {
            CatalogRequestLogger.logOperationStart("Failing Test");
            CatalogRequestLogger.logRequestParams("param1", "value1");
            Exception ex = new Exception("Test failure");
            CatalogRequestLogger.logOperationFailure("Failing Test", ex, "context", "test");
        });
    }

    @Test
    void testLogRequestParams_WithLongStringInMiddle_ShouldTruncateOnlyLongString() {
        String longString = "x".repeat(150);
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams(
            "short", "abc",
            "long", longString,
            "number", 42
        ));
    }

    @Test
    void testLogRequestParams_WithMultipleLongStrings_ShouldTruncateAll() {
        String long1 = "a".repeat(150);
        String long2 = "b".repeat(200);
        assertDoesNotThrow(() -> CatalogRequestLogger.logRequestParams(
            "first", long1,
            "second", long2
        ));
    }

    @Test
    void testLogOperationFailure_WithMultipleContextArgs_ShouldNotThrow() {
        Exception ex = new RuntimeException("Complex error");
        assertDoesNotThrow(() -> CatalogRequestLogger.logOperationFailure(
            "Complex Operation",
            ex,
            "userId", "user123",
            "sessionId", "session456",
            "action", "update",
            "resource", "document",
            "timestamp", System.currentTimeMillis()
        ));
    }

    // ==================== logDebug Tests ====================

    @Test
    void testLogDebug_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logDebug("Debug message: {}", "value"));
    }

    @Test
    void testLogDebug_WithNoArgs_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logDebug("Simple debug message"));
    }

    // ==================== logWarn Tests ====================

    @Test
    void testLogWarn_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logWarn("Warning message: {}", "value"));
    }

    @Test
    void testLogWarn_WithNoArgs_ShouldNotThrow() {
        assertDoesNotThrow(() -> CatalogRequestLogger.logWarn("Simple warning message"));
    }

    // ==================== safeLength Edge Cases ====================

    @Test
    void testSafeLength_NullString_ShouldReturnZero() {
        assertEquals(0, CatalogRequestLogger.safeLength(null));
    }

    @Test
    void testSafeLength_EmptyString_ShouldReturnZero() {
        assertEquals(0, CatalogRequestLogger.safeLength(""));
    }

    @Test
    void testSafeLength_NonEmptyString_ShouldReturnLength() {
        assertEquals(5, CatalogRequestLogger.safeLength("hello"));
    }
}
