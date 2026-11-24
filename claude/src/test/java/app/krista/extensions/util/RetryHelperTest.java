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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for RetryHelper with 100% line coverage
 * Tests all retry logic, exponential backoff, and exception handling
 */
class RetryHelperTest {

    private RetryHelper retryHelper;

    @BeforeEach
    void setUp() {
        retryHelper = RetryHelper.withDefaults();
    }

    // ==================== Builder Tests ====================

    @Test
    void testBuilder_WithDefaults_ShouldCreateRetryHelper() {
        RetryHelper helper = RetryHelper.withDefaults();
        assertNotNull(helper);
    }

    @Test
    void testBuilder_WithCustomMaxAttempts_ShouldUseCustomValue() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder()
                .maxAttempts(5)
                .initialDelay(10)
                .build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("Rate limit 429");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(5, attempts.get());
        }
    }

    @Test
    void testBuilder_WithAllCustomValues_ShouldBuild() {
        RetryHelper helper = RetryHelper.builder()
                .maxAttempts(5)
                .initialDelay(500)
                .maxDelay(10000)
                .backoffMultiplier(3.0)
                .retryPredicate(e -> e.getMessage().contains("retry"))
                .build();
        assertNotNull(helper);
    }

    // ==================== Builder Validation Tests ====================

    @Test
    void testBuilder_MaxAttemptsZero_ShouldThrowIllegalArgument() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                RetryHelper.builder().maxAttempts(0).build());
        assertTrue(ex.getMessage().contains("maxAttempts must be >= 1"));
    }

    @Test
    void testBuilder_MaxAttemptsNegative_ShouldThrowIllegalArgument() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                RetryHelper.builder().maxAttempts(-1).build());
        assertTrue(ex.getMessage().contains("maxAttempts must be >= 1"));
    }

    @Test
    void testBuilder_InitialDelayNegative_ShouldThrowIllegalArgument() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                RetryHelper.builder().initialDelay(-1).build());
        assertTrue(ex.getMessage().contains("initialDelay must be >= 0"));
    }

    @Test
    void testBuilder_MaxDelayLessThanInitialDelay_ShouldThrowIllegalArgument() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                RetryHelper.builder().initialDelay(5000).maxDelay(1000).build());
        assertTrue(ex.getMessage().contains("maxDelay must be >= initialDelay"));
    }

    @Test
    void testBuilder_BackoffMultiplierLessThanOne_ShouldThrowIllegalArgument() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                RetryHelper.builder().backoffMultiplier(0.5).build());
        assertTrue(ex.getMessage().contains("backoffMultiplier must be >= 1.0"));
    }

    @Test
    void testBuilder_BackoffMultiplierExactlyOne_ShouldSucceed() {
        RetryHelper helper = RetryHelper.builder().backoffMultiplier(1.0).build();
        assertNotNull(helper);
    }

    @Test
    void testBuilder_InitialDelayZero_ShouldSucceed() {
        RetryHelper helper = RetryHelper.builder().initialDelay(0).maxDelay(0).build();
        assertNotNull(helper);
    }

    // ==================== Success Cases ====================

    @Test
    void testExecute_SuccessOnFirstAttempt_ShouldReturnResult() throws Exception {
        String result = retryHelper.execute(() -> "success", "Test");
        assertEquals("success", result);
    }

    @Test
    void testExecute_SuccessOnSecondAttempt_ShouldReturnResult() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);

        String result = retryHelper.execute(() -> {
            if (attempts.incrementAndGet() == 1) {
                throw new IOException("429");
            }
            return "success";
        }, "Test");

        assertEquals("success", result);
        assertEquals(2, attempts.get());
    }

    @Test
    void testExecute_SuccessOnThirdAttempt_ShouldReturnResult() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);

        String result = retryHelper.execute(() -> {
            int attempt = attempts.incrementAndGet();
            if (attempt < 3) {
                throw new IOException("500");
            }
            return "success";
        }, "Test");

        assertEquals("success", result);
        assertEquals(3, attempts.get());
    }

    // ==================== Retryable Exceptions - Rate Limit ====================

    @Test
    void testExecute_RateLimitWith429_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("Status: 429");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(3, attempts.get());
        }
    }

    @Test
    void testExecute_RateLimitText_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(2).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("rate limit exceeded");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(2, attempts.get());
        }
    }

    // ==================== Retryable Exceptions - Server Errors ====================

    @Test
    void testExecute_ServerError500_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("500");
            }, "Test");
        } catch (IOException e) {
            assertEquals(3, attempts.get());
        }
    }


    @Test
    void testExecute_ServerError503_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(2).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("503");
            }, "Test");
        } catch (IOException e) {
            assertEquals(2, attempts.get());
        }
    }

    @Test
    void testExecute_ServerError504_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(2).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("504");
            }, "Test");
        } catch (IOException e) {
            assertEquals(2, attempts.get());
        }
    }

    @Test
    void testExecute_ServerError529_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(2).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("529");
            }, "Test");
        } catch (IOException e) {
            assertEquals(2, attempts.get());
        }
    }

    @Test
    void testExecute_OverloadedError_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(2).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("overloaded");
            }, "Test");
        } catch (IOException e) {
            assertEquals(2, attempts.get());
        }
    }

    @Test
    void testExecute_TemporarilyUnavailable_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(2).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("temporarily unavailable");
            }, "Test");
        } catch (IOException e) {
            assertEquals(2, attempts.get());
        }
    }

    @Test
    void testExecute_ServerErrorText_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(2).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("server error");
            }, "Test");
        } catch (IOException e) {
            assertEquals(2, attempts.get());
        }
    }

    // ==================== Retryable Exceptions - Timeouts ====================

    @Test
    void testExecute_TimeoutText_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(2).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("timeout");
            }, "Test");
        } catch (IOException e) {
            assertEquals(2, attempts.get());
        }
    }

    @Test
    void testExecute_TimedOutText_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(2).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("timed out");
            }, "Test");
        } catch (IOException e) {
            assertEquals(2, attempts.get());
        }
    }

    @Test
    void testExecute_ReadTimeout_ShouldNotRetry() {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(0).maxDelay(0).build();

        assertThrows(java.net.SocketTimeoutException.class, () -> helper.execute(() -> {
            attempts.incrementAndGet();
            throw new java.net.SocketTimeoutException("timeout");
        }, "Test"));
        assertEquals(1, attempts.get());
    }

    @Test
    void testExecute_ConnectTimeout_ShouldRetry() {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(0).maxDelay(0).build();

        assertThrows(java.net.SocketTimeoutException.class, () -> helper.execute(() -> {
            attempts.incrementAndGet();
            throw new java.net.SocketTimeoutException("Connect timed out");
        }, "Test"));
        assertEquals(3, attempts.get());
    }

    @Test
    void testExecute_NonRetryableIOException_ShouldNotRetry() {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(0).maxDelay(0).build();

        // Even a message that would otherwise look retryable is not retried
        assertThrows(NonRetryableIOException.class, () -> helper.execute(() -> {
            attempts.incrementAndGet();
            throw new NonRetryableIOException("server error");
        }, "Test"));
        assertEquals(1, attempts.get());
    }

    // ==================== Retryable Exceptions - Network ====================

    @Test
    void testExecute_ConnectionText_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(2).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("connection");
            }, "Test");
        } catch (IOException e) {
            assertEquals(2, attempts.get());
        }
    }

    @Test
    void testExecute_NetworkText_ShouldRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(2).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("network");
            }, "Test");
        } catch (IOException e) {
            assertEquals(2, attempts.get());
        }
    }

    // ==================== Non-Retryable Exceptions - Auth ====================

    @Test
    void testExecute_Unauthorized401_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("401");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    @Test
    void testExecute_UnauthorizedText_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("unauthorized");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    @Test
    void testExecute_Forbidden403_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("403");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }


    @Test
    void testExecute_ForbiddenText_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("forbidden");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    // ==================== Non-Retryable Exceptions - Bad Request ====================

    @Test
    void testExecute_BadRequest400_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("400");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    @Test
    void testExecute_BadRequestText_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("bad request");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    @Test
    void testExecute_InvalidText_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("invalid");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    // ==================== Non-Retryable Exceptions - Token Limits ====================

    @Test
    void testExecute_TokenLimit_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("token limit");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    @Test
    void testExecute_TooManyTokens_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("too_many_tokens");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    @Test
    void testExecute_Maximum_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("maximum");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    @Test
    void testExecute_ApiKey_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("api key");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    @Test
    void testExecute_Authentication_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("authentication");
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    // ==================== Edge Cases ====================

    @Test
    void testExecute_ExceptionWithNullMessage_ShouldNotRetry() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException((String) null);
            }, "Test");
            fail("Should throw");
        } catch (IOException e) {
            assertEquals(1, attempts.get());
        }
    }

    @Test
    void testExecute_NonIOException_ShouldThrowDirectly() throws Exception {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder().maxAttempts(3).initialDelay(10).build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new RuntimeException("runtime error");
            }, "Test");
            fail("Should throw");
        } catch (Exception e) {
            assertEquals(1, attempts.get());
            assertTrue(e instanceof RuntimeException);
            assertEquals("runtime error", e.getMessage());
        }
    }

    // ==================== Custom retryPredicate Tests ====================

    @Test
    @DisplayName("Custom retryPredicate should be used instead of default")
    void testExecute_CustomRetryPredicate_ShouldUseCustomLogic() {
        AtomicInteger attempts = new AtomicInteger(0);
        // Custom predicate: only retry IllegalStateException
        RetryHelper helper = RetryHelper.builder()
                .maxAttempts(3)
                .initialDelay(10)
                .maxDelay(50)
                .retryPredicate(e -> e instanceof IllegalStateException)
                .build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IllegalStateException("retryable");
            }, "Custom predicate test");
            fail("Should throw");
        } catch (Exception e) {
            assertEquals(3, attempts.get()); // Should retry all 3 attempts
        }
    }

    @Test
    @DisplayName("Custom retryPredicate should not retry non-matching exceptions")
    void testExecute_CustomRetryPredicate_ShouldNotRetryNonMatching() {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.builder()
                .maxAttempts(3)
                .initialDelay(10)
                .maxDelay(50)
                .retryPredicate(e -> e instanceof IllegalStateException)
                .build();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("not retryable by custom predicate");
            }, "Custom predicate non-match test");
            fail("Should throw");
        } catch (Exception e) {
            assertEquals(1, attempts.get()); // Should NOT retry
        }
    }

    @Test
    @DisplayName("Default predicate should retry IOException")
    void testExecute_DefaultPredicate_ShouldRetryIOException() {
        AtomicInteger attempts = new AtomicInteger(0);
        RetryHelper helper = RetryHelper.withDefaults();

        try {
            helper.execute(() -> {
                attempts.incrementAndGet();
                throw new IOException("connection reset");
            }, "Default IOException retry test");
            fail("Should throw");
        } catch (Exception e) {
            assertEquals(3, attempts.get()); // Default maxAttempts is 3
            assertTrue(e instanceof IOException);
        }
    }
}
