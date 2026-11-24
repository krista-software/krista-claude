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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.concurrent.Callable;
import java.util.function.Predicate;

/**
 * Utility class for executing operations with retry logic and exponential backoff.
 * Designed for handling transient failures in API calls, particularly for Claude API.
 */
public class RetryHelper {

    private static final Logger LOGGER = LoggerFactory.getLogger(RetryHelper.class);

    private final int maxAttempts;
    private final long initialDelayMillis;
    private final long maxDelayMillis;
    private final double backoffMultiplier;
    private final Predicate<Exception> retryPredicate;

    /**
     * Builder for creating RetryHelper instances with custom configuration
     */
    public static class Builder {
        private int maxAttempts = 3;
        private long initialDelayMillis = 1000; // 1 second
        private long maxDelayMillis = 30000; // 30 seconds
        private double backoffMultiplier = 2.0;
        private Predicate<Exception> retryPredicate = RetryHelper::isRetryableException;

        public Builder maxAttempts(int maxAttempts) {
            this.maxAttempts = maxAttempts;
            return this;
        }

        public Builder initialDelay(long milliseconds) {
            this.initialDelayMillis = milliseconds;
            return this;
        }

        public Builder maxDelay(long milliseconds) {
            this.maxDelayMillis = milliseconds;
            return this;
        }

        public Builder backoffMultiplier(double multiplier) {
            this.backoffMultiplier = multiplier;
            return this;
        }

        public Builder retryPredicate(Predicate<Exception> predicate) {
            this.retryPredicate = predicate;
            return this;
        }

        public RetryHelper build() {
            if (maxAttempts < 1) {
                throw new IllegalArgumentException("maxAttempts must be >= 1, got: " + maxAttempts);
            }
            if (initialDelayMillis < 0) {
                throw new IllegalArgumentException("initialDelay must be >= 0, got: " + initialDelayMillis);
            }
            if (maxDelayMillis < initialDelayMillis) {
                throw new IllegalArgumentException("maxDelay must be >= initialDelay");
            }
            if (backoffMultiplier < 1.0) {
                throw new IllegalArgumentException("backoffMultiplier must be >= 1.0, got: " + backoffMultiplier);
            }
            return new RetryHelper(this);
        }
    }

    private RetryHelper(Builder builder) {
        this.maxAttempts = builder.maxAttempts;
        this.initialDelayMillis = builder.initialDelayMillis;
        this.maxDelayMillis = builder.maxDelayMillis;
        this.backoffMultiplier = builder.backoffMultiplier;
        this.retryPredicate = builder.retryPredicate;
    }

    /**
     * Create a new builder for RetryHelper
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Create a RetryHelper with default settings
     * - Max attempts: 3
     * - Initial delay: 1 second
     * - Max delay: 30 seconds
     * - Backoff multiplier: 2.0
     */
    public static RetryHelper withDefaults() {
        return new Builder().build();
    }

    /**
     * Executes an operation with retry logic and exponential backoff
     *
     * @param operation The operation to execute
     * @param operationName Name for logging purposes
     * @param <T> Return type
     * @return Result of the operation
     * @throws Exception if all retries fail or exception is non-retryable
     */
    public <T> T execute(Callable<T> operation, String operationName) throws Exception {
        Exception lastException = null;
        long delay = initialDelayMillis;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                LOGGER.debug("{}: Attempt {}/{}", operationName, attempt, maxAttempts);
                T result = operation.call();

                if (attempt > 1) {
                    LOGGER.info("{}: Succeeded on attempt {}/{}", operationName, attempt, maxAttempts);
                }

                return result;

            } catch (Exception cause) {
                lastException = cause;

                // Check if exception is retryable
                if (!retryPredicate.test(cause)) {
                    // Non-retryable exceptions are already logged at appropriate level in ClaudeApiClient
                    LOGGER.debug("{}: Non-retryable exception on attempt {}/{}: {}",
                        operationName, attempt, maxAttempts, cause.getMessage());
                    throw cause;
                }

                // If this was the last attempt, throw the exception
                if (attempt >= maxAttempts) {
                    // Log at ERROR level - all retries exhausted, user will see error
                    LOGGER.error("{}: All {} retry attempts exhausted - User will see error. Last error: {}",
                        operationName, maxAttempts, cause.getMessage());
                    throw cause;
                }

                // Log retry attempt at INFO level (expected behavior, not an error)
                LOGGER.info("{}: Attempt {}/{} failed with retryable error, retrying in {}ms - Error: {}",
                    operationName, attempt, maxAttempts, delay, cause.getMessage());

                // Sleep before retry
                sleepWithInterruptHandling(delay, operationName);

                // Calculate next delay with exponential backoff
                delay = calculateNextDelay(delay);
            }
        }

        throw lastException != null ? lastException : new IOException("Retry failed");
    }

    /**
     * Calculate next delay using exponential backoff
     */
    private long calculateNextDelay(long currentDelay) {
        long nextDelay = (long) (currentDelay * backoffMultiplier);
        return Math.min(nextDelay, maxDelayMillis);
    }

    /**
     * Sleep with proper interrupt handling
     */
    private void sleepWithInterruptHandling(long delayMillis, String operationName) {
        try {
            Thread.sleep(delayMillis);
        } catch (InterruptedException e) {
            LOGGER.warn("{}: Sleep interrupted during retry delay", operationName);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Determines if an exception is retryable based on its type and message.
     *
     * Retryable exceptions:
     * - Rate limiting (429)
     * - Server errors (500, 502, 503, 504)
     * - Connection timeouts
     * - Network errors
     *
     * Non-retryable exceptions:
     * - Authentication errors (401)
     * - Authorization errors (403)
     * - Invalid request errors (400)
     * - Token limit errors
     * - {@link NonRetryableIOException} (e.g. a response with no answer text)
     * - Read timeouts: the request reached Claude and the answer was being generated (and billed), so a retry
     *   would wait just as long and bill it again. Connect timeouts are still retried — nothing was sent.
     */
    private static boolean isRetryableException(Exception e) {
        if (e instanceof NonRetryableIOException) {
            return false;
        }
        if (e instanceof SocketTimeoutException) {
            return e.getMessage() != null && e.getMessage().toLowerCase().contains("connect");
        }

        String message = e.getMessage();
        if (message == null) {
            return false;
        }

        String lowerMessage = message.toLowerCase();

        // Non-retryable first (fail-fast for known permanent errors)

        // Non-retryable: Authentication/Authorization
        if (lowerMessage.contains("401") || lowerMessage.contains("unauthorized") ||
            lowerMessage.contains("403") || lowerMessage.contains("forbidden") ||
            lowerMessage.contains("authentication") || lowerMessage.contains("api key")) {
            return false;
        }

        // Non-retryable: Invalid request
        if (lowerMessage.contains("400") || lowerMessage.contains("bad request") ||
            lowerMessage.contains("invalid") || lowerMessage.contains("token limit") ||
            lowerMessage.contains("too_many_tokens") || lowerMessage.contains("maximum")) {
            return false;
        }

        // Retryable: Rate limiting
        if (lowerMessage.contains("rate limit") || lowerMessage.contains("429")) {
            return true;
        }

        // Retryable: Server errors
        if (lowerMessage.contains("500") || lowerMessage.contains("502") ||
            lowerMessage.contains("503") || lowerMessage.contains("504") ||
            lowerMessage.contains("529") || lowerMessage.contains("overloaded") ||
            lowerMessage.contains("temporarily unavailable") ||
            lowerMessage.contains("server error")) {
            return true;
        }

        // Retryable: Connection/timeout errors
        if (lowerMessage.contains("timeout") || lowerMessage.contains("timed out") ||
            lowerMessage.contains("connection") || lowerMessage.contains("network")) {
            return true;
        }

        // Default: retry for IOException
        return e instanceof IOException;
    }
}