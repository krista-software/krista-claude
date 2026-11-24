# Error Handling & Retry Mechanism

## Overview

The Claude LLM Extension includes a robust error handling and automatic retry mechanism designed to provide a reliable and resilient experience when communicating with the Claude API. This guide explains how errors are handled, what happens when requests fail, and how the automatic retry system works to ensure your requests succeed even when temporary issues occur.

## Automatic Retry Mechanism

### How It Works

The extension automatically retries failed requests when temporary errors occur. This happens transparently in the background, so you don't need to manually retry failed requests in most cases.

**Key Features**:
- ✅ **Automatic Retries**: Up to 3 attempts for transient errors
- ✅ **Exponential Backoff**: Increasing delays between retries (1s → 2s → 4s)
- ✅ **Smart Detection**: Only retries errors that are likely to succeed on retry
- ✅ **Transparent Operation**: Successful retries are invisible to end users
- ✅ **Detailed Logging**: All retry attempts are logged for monitoring

### Retry Configuration

| Parameter | Value | Description |
|-----------|-------|-------------|
| **Max Attempts** | 3 | Total number of attempts (1 initial + 2 retries) |
| **Initial Delay** | 1 second | Wait time before first retry |
| **Second Delay** | 2 seconds | Wait time before second retry |
| **Third Delay** | 4 seconds | Wait time before third retry (if needed) |
| **Backoff Strategy** | Exponential | Each delay is 2x the previous delay |
| **Max Delay** | 30 seconds | Maximum wait time between retries |

### Which Errors Are Retried?

The retry mechanism automatically handles these error types:

#### ✅ Retryable Errors (Automatic Retry)

| Error Type | Status Code | Description | Retry Behavior |
|------------|-------------|-------------|----------------|
| **Rate Limit** | 429 | Too many requests in a short time | Retries with backoff |
| **Internal Server Error** | 500 | Temporary Claude API issue | Retries up to 3 times |
| **Bad Gateway** | 502 | Gateway/proxy error | Retries up to 3 times |
| **Service Unavailable** | 503 | Claude API temporarily down | Retries up to 3 times |
| **Gateway Timeout** | 504 | Request took too long | Retries up to 3 times |
| **Overloaded** | 529 | Claude API experiencing high load | Retries up to 3 times |
| **Connection Timeout** | N/A | Could not connect to the Claude API (nothing was sent) | Retries up to 3 times |
| **Network Error** | N/A | Network connectivity issue | Retries up to 3 times |

#### ❌ Non-Retryable Errors (Immediate Failure)

| Error Type | Status Code | Description | Action Required |
|------------|-------------|-------------|-----------------|
| **Invalid API Key** | 401 | API key is invalid or missing | Update API key in configuration |
| **Forbidden** | 403 | API key lacks required permissions | Check Anthropic account permissions |
| **Bad Request** | 400 | Invalid input or parameters | Fix request parameters |
| **Token Limit** | 400 | Request exceeds token limit | Reduce input size or context |
| **Response Timeout** | N/A | Claude did not finish its response within the wait time (180 seconds) | Shorten the input or question, or ask for a shorter answer |
| **Request Declined** | 200 | Claude declined to respond (safety policy) | Rephrase the request, or select a different model |
| **Max Tokens Reached Before an Answer** | 200 | The Max Tokens limit was used up (by thinking) before any answer was written | Increase Max Tokens, or shorten the input |

> **Why response timeouts are not retried**: when Claude has received the request but not finished answering, it is already generating — and billing — the response. A retry would wait just as long again and be billed again, so the extension returns the error after the first attempt instead.

### Retry Timeline Example

Here's what happens when a request encounters a temporary error:

```
Time 0s:   Initial request fails (500 Internal Server Error)
           ↓ Wait 1 second
Time 1s:   Retry attempt 1/2 fails (500 Internal Server Error)
           ↓ Wait 2 seconds
Time 3s:   Retry attempt 2/2 succeeds ✅
           → User receives response (total time: ~3 seconds)
```

**User Experience**: The user waits ~3 seconds but receives a successful response without seeing any error.

### When All Retries Fail

If all 3 attempts fail, the extension will:

1. **Log Error**: Record the failure at ERROR level for monitoring
2. **Return Error**: Provide a user-friendly error message
3. **Include Details**: Explain what went wrong and suggest next steps

**Example Error Message**:
```
"Claude API is temporarily unavailable (Error 503). This is usually temporary. 
Please try again in a few moments."
```

## Error Messages & User Guidance

### User Configuration Errors

These errors indicate a configuration issue that the user needs to fix:

#### Invalid API Key (401)

**Error Message**: "Authentication failed. Your Claude API key is invalid, expired, or missing."

**What It Means**: The API key configured in the extension is not valid.

**How to Fix**:
1. Navigate to extension configuration
2. Verify your API key is correct
3. Generate a new API key if needed (see [Claude Setup](ClaudeSetup.md))
4. Update and validate the configuration

#### Insufficient Permissions (403)

**Error Message**: "Access denied. Your API key doesn't have permission to perform this operation."

**What It Means**: Your API key exists but lacks the required permissions.

**How to Fix**:
1. Check your Anthropic account permissions
2. Ensure your account has access to the Claude API
3. Verify your subscription is active
4. Contact Anthropic support if needed

### User Input Errors

These errors indicate an issue with the request parameters:

#### Token Limit Exceeded (400)

**Error Message**: "User input exceeds the maximum token limit for this model."

**What It Means**: Your input (prompt + context) is too large for the model.

**How to Fix**:
1. Reduce the length of your prompt
2. Reduce the amount of context provided
3. Split large requests into smaller chunks
4. Use a model with a larger token limit

#### Invalid Request Format (400)

**Error Message**: "Request could not be processed. Please verify your input and try again."

**What It Means**: The request format or parameters are invalid.

**How to Fix**:
1. Check that all required parameters are provided
2. Verify parameter types match expected formats
3. Review the catalog request documentation
4. Check for special characters that need escaping

### Response Errors (Not Retried)

These errors occur when the Claude API accepts the request but does not return an answer. Repeating the same request would give the same result, so they are not retried.

#### Request Declined

**Error Message**: "Claude declined to respond to this request (stop_reason: refusal, category: ...). Try rephrasing the request, or select a different model in the extension configuration."

**What It Means**: Claude's safety policy declined the request. Claude Sonnet 5.5 and Claude Opus 5.5 run safety classifiers (for example for cybersecurity or biology content) that can occasionally flag benign requests. The category names the policy area.

**How to Fix**:
1. Rephrase the request
2. Avoid asking Claude to reproduce its internal reasoning in the answer (this can be declined as `reasoning_extraction`)
3. Select a different model in the [Extension Configuration](ExtensionConfiguration.md)

#### Max Tokens Reached Before an Answer

**Error Message**: "Claude reached the max tokens limit before writing an answer (its thinking used up the limit; ...). Increase Max Tokens, or shorten the input."

**What It Means**: Claude Sonnet 5.5 and Claude Opus 5.5 think before answering, and thinking counts toward the Max Tokens limit. On a long or complex request, the limit can be used up before any answer is written.

**How to Fix**:
1. Increase **Max Tokens** (in [Ask A Question Using Settings](AskAQuestionUsingSettings.md) or [Answer Question From Base 64 Encoded Images](AnswerQuestionFromBase64EncodedImages.md)), or leave it empty to use the model's default (16,000 for Claude Sonnet 5.5 and Claude Opus 5.5)
2. Shorten the input or split it into smaller requests

> If Claude has started writing the answer when the limit is reached, the partial answer is returned instead of an error.

#### Response Timeout

**Error Message**: the request fails with a timeout after the wait time (180 seconds).

**What It Means**: Claude was still generating a long answer when the wait time ran out. The extension waits for the complete answer before returning it.

**How to Fix**:
1. Ask a shorter or more focused question, or ask for a shorter answer
2. Reduce the size of the documents or context
3. Set a lower **Max Tokens** where available

### Transient Errors (Automatically Retried)

These errors are temporary and handled automatically by the retry mechanism:

#### Rate Limit (429)

**What Happens**: The extension automatically waits and retries with exponential backoff.

**User Experience**: Slight delay (1-7 seconds) but request succeeds.

**When to Worry**: If you consistently hit rate limits, consider:
- Reducing request frequency
- Upgrading your Anthropic plan
- Implementing request queuing in your application

#### Server Errors (500, 502, 503, 504, 529)

**What Happens**: The extension automatically retries up to 3 times.

**User Experience**:
- If retry succeeds: Slight delay but request completes
- If all retries fail: Error message after ~7 seconds

**When to Worry**: If errors persist for more than a few minutes, check:
- Anthropic API status: [https://status.anthropic.com/](https://status.anthropic.com/)
- Your network connectivity
- Firewall or proxy settings

## Logging & Monitoring

### Log Levels

The extension uses different log levels to indicate severity:

| Log Level | When Used | Example | Action Needed |
|-----------|-----------|---------|---------------|
| **INFO** | User configuration issues, successful operations | "Authentication failed: Invalid API key" | User fixes configuration |
| **WARN** | Transient errors, user input errors | "Rate limit exceeded - will retry" | None (auto-handled) |
| **ERROR** | Retry exhaustion, unknown errors | "All 3 retry attempts exhausted" | Investigate issue |

### Monitoring Retry Success

**Successful Retry Example**:
```
WARN  Claude API temporarily unavailable - Status: 500, will retry
INFO  Attempt 1/3 failed with retryable error, retrying in 1000ms
INFO  Succeeded on attempt 2/3
```

**Failed Retry Example**:
```
WARN  Claude API temporarily unavailable - Status: 503, will retry
INFO  Attempt 1/3 failed, retrying in 1000ms
WARN  Claude API temporarily unavailable - Status: 503, will retry
INFO  Attempt 2/3 failed, retrying in 2000ms
WARN  Claude API temporarily unavailable - Status: 503, will retry
ERROR All 3 retry attempts exhausted - User will see error
```

## Technical Details

### RetryHelper Class

The retry mechanism is implemented in the `RetryHelper` utility class with the following features:

**Configuration**:
```java
RetryHelper.builder()
    .maxAttempts(3)              // Total attempts
    .initialDelay(1000)          // 1 second initial delay
    .maxDelay(30000)             // 30 second max delay
    .backoffMultiplier(2.0)      // Exponential backoff
    .build()
```

**Smart Retry Logic**:
- Never retries response errors (declined requests, no answer text) or response timeouts
- Analyzes exception messages to determine if retry is appropriate
- Distinguishes between transient and permanent failures
- Implements exponential backoff to avoid overwhelming the API
- Handles thread interruption gracefully

### Privacy & Security

**Logging Privacy**:
- User prompts are truncated to 500 characters in logs
- API responses are truncated to 500 characters in logs (DEBUG level only)
- Full stack traces are only logged for ERROR level issues
- API keys are never logged

**Error Message Privacy**:
- Error messages don't expose sensitive data
- API key details are never included in error messages
- User input is not echoed in error messages

## Best Practices

### For Application Developers

1. **Don't Implement Your Own Retry Logic**: The extension handles retries automatically
2. **Handle User-Facing Errors**: Catch and display user configuration errors appropriately
3. **Monitor ERROR Logs**: Set up alerts for ERROR level logs to catch issues early
4. **Respect Rate Limits**: Don't send requests faster than your plan allows

### For End Users

1. **Wait for Retries**: If a request seems slow, it may be retrying - wait a few seconds. Claude Sonnet 5.5 and Claude Opus 5.5 also take longer because they think before answering
2. **Check Configuration**: If you see authentication errors, verify your API key
3. **Reduce Input Size**: If you hit token limits, try shorter prompts or less context
4. **Check API Status**: For persistent errors, check [https://status.anthropic.com/](https://status.anthropic.com/)

## Troubleshooting

### Issue: "All retry attempts exhausted"

**Cause**: Claude API is experiencing extended downtime or issues

**Resolution**:
1. Check Anthropic API status page
2. Wait a few minutes and try again
3. Verify your network connectivity
4. Contact support if issue persists

### Issue: Requests are slow

**Cause**: Requests are being retried due to transient errors

**Resolution**:
1. Check logs to see if retries are occurring
2. If retries are frequent, check API status
3. Consider upgrading your Anthropic plan if hitting rate limits
4. Optimize request size to reduce processing time

### Issue: Frequent rate limit errors

**Cause**: Sending too many requests too quickly

**Resolution**:
1. Reduce request frequency in your application
2. Implement request queuing
3. Upgrade your Anthropic plan for higher rate limits
4. Use caching to avoid duplicate requests

## See Also

- [Extension Configuration](ExtensionConfiguration.md) - Configure your API key
- [Claude Setup](ClaudeSetup.md) - Create account and generate API keys
- [Ask a question](AskAQuestion.md) - Basic query operations
- [Release Notes](releaseNotes.md) - Version history and updates

---

**Need Help?**
📖 Anthropic Documentation: [https://docs.anthropic.com/](https://docs.anthropic.com/)
📊 API Status: [https://status.anthropic.com/](https://status.anthropic.com/)

