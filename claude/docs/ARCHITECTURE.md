# Claude Extension - Architecture Documentation

## Table of Contents
1. [Overview](#overview)
2. [Architecture Layers](#architecture-layers)
3. [Component Diagram](#component-diagram)
4. [Data Flow](#data-flow)
5. [Performance Limitations](#performance-limitations)
6. [Error Scenarios](#error-scenarios)
7. [Scalability Considerations](#scalability-considerations)

---

## Overview

The Claude Extension is a Java-based integration that enables Krista platform users to interact with Anthropic's Claude AI through a well-structured, layered architecture. The extension supports multiple interaction modes including simple queries, contextual conversations, document-based Q&A, and multi-modal (image) analysis.

**Version:** 1.2.1  
**Java Version:** 21  
**Primary Dependencies:** OkHttp, Jackson, HK2, Log4j2

---

## Architecture Layers

The extension follows a **5-layer architecture** pattern:

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                        │
│              (Catalog Areas - API Endpoints)                 │
│   QueryArea │ DiscussionArea │ MultiModalArea               │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                     SERVICE LAYER                            │
│         QnAService │ DiscussionHandler │ PromptBuilder      │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                     CLIENT LAYER                             │
│         ClaudeApiClient │ KristaMediaClient                  │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                   PERSISTENCE LAYER                          │
│              ServiceStore │ KeyValueStore                    │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│                   EXTERNAL SERVICES                          │
│         Claude API │ Krista Media Service                    │
└─────────────────────────────────────────────────────────────┘
```

### 1. Presentation Layer (Catalog Areas)

**Purpose:** Expose extension capabilities as catalog requests to Krista platform users.

**Components:**
- **QueryArea** - Handles text-based queries and Q&A operations
- **DiscussionArea** - Manages discussion sessions and document uploads
- **MultiModalArea** - Processes image-based queries

**Responsibilities:**
- Input validation (temperature, topK, topP, maxTokens ranges)
- API key configuration verification
- Request routing to appropriate services
- Error handling and user-friendly error message generation
- Remediation action creation

**Key Features:**
- Dependency injection via HK2 (`@Inject`, `@Named`)
- Annotation-based catalog request definitions (`@CatalogRequest`)
- Comprehensive parameter validation
- Structured error responses with remediation actions

---

### 2. Service Layer

**Purpose:** Implement business logic and orchestrate operations.

**Components:**

#### **QnAService**
- Processes document-based Q&A requests
- Integrates discussion context with Claude API
- Manages document sets and conversation history

#### **DiscussionHandler** (Singleton Pattern)
- Manages in-memory discussion sessions
- Session lifecycle: create, retrieve, update, delete
- Static in-memory cache for session storage (a plain `HashMap` — see Concurrency Limitations)
- Generates unique session IDs with `session_` prefix

#### **PromptBuilder**
- Constructs formatted prompts for Claude API
- Wraps user queries in structured XML-like format
- Provides context and instruction templates

**Design Patterns:**
- **Singleton:** DiscussionHandler uses static cache
- **Builder:** ClaudeApiClient configuration
- **Service Locator:** HK2 dependency injection

---

### 3. Client Layer

**Purpose:** Handle external API communication and data transformation.

**Components:**

#### **ClaudeApiClient**
- **Builder Pattern** for flexible configuration
- HTTP client using OkHttp with configurable timeouts
- JSON request/response handling via Jackson
- Multiple query methods:
  - `query(prompt)` - Simple text query
  - `queryWithContext(context, query)` - Contextual query
  - `queryWithDocuments(files, messages, instructions, query)` - Document-based Q&A
  - `queryWithSettings(...)` - Advanced query with custom parameters
  - `queryWithImages(...)` - Multi-modal image analysis

- Created per request with `ClaudeApiClient.forSelectedModel(apiKey, dropdownValue)`
- `applyModelSettings()` applies the selected model's settings (model ID, `max_tokens`, sampling parameters, `output_config.effort`) — every request builder calls it
- `extractResponseText()` joins all `text` content blocks and skips `thinking` blocks; a refusal or a response without text raises a `NonRetryableIOException` with a clear message

**Configuration:**
- Default model: `claude-sonnet-4-6` (when the connection has not selected one)
- Connect / write timeout: 60 seconds
- Read timeout and default max tokens: per model (see **ClaudeModel** below)
- API version: `2023-06-01`
- Beta features: `pdfs-2024-09-25`

#### **ClaudeModel** (model catalog)
Enum holding everything that differs between the selectable models; the "Model" dropdown (`@Field.PickOne` on `ClaudeExtension`) lists the same display names, and `ClaudeModelTest` fails if the two drift apart.

| Model | API ID | Sampling params | Effort | Default max tokens | Read timeout |
|-------|--------|-----------------|--------|--------------------|--------------|
| Claude Sonnet 5.5 | `claude-sonnet-5-5` | No | `medium` | 16,000 | 180 s |
| Claude Opus 5.5 | `claude-opus-5-5` | No | `medium` | 16,000 | 180 s |
| Claude Haiku 4.5 | `claude-haiku-4-5` | Yes | — | 4,096 | 180 s |
| Claude Sonnet 4.6 (default) | `claude-sonnet-4-6` | Yes | — | 4,096 | 180 s |
| Claude Opus 4.8 | `claude-opus-4-8` | No | — | 4,096 | 180 s |

The legacy selection "Claude Sonnet 5" resolves to Claude Sonnet 5.5. `util/ModelResolver` is a string-based wrapper over this enum.

#### **KristaMediaClient**
- Downloads files from Krista Media Service
- Converts Krista File objects to Java File objects
- Handles file I/O operations

---

### 4. Persistence Layer

**Purpose:** Manage data storage and retrieval.

**Components:**

#### **ServiceStore**
- Stores service configuration using KeyValueStore
- JSON serialization/deserialization via Gson
- Operations: `put()`, `get()`, `remove()`
- Registry key: `"registry"`

#### **In-Memory Cache (DiscussionHandler)**
- Static HashMap for session storage
- No persistence across restarts
- Fast access for active discussions

**Data Models:**
- **Discussion** - Session metadata, documents, messages, instructions
- **DocumentSet** - File reference and byte array
- **ServiceConfig** - Service configuration
- **ServiceMap** - Collection of service configurations

---

### 5. External Services

**Claude API (api.anthropic.com)**
- RESTful API for AI model interactions
- Authentication via `x-api-key` header
- Supports text, document, and image inputs
- Rate limiting and token limits apply

**Krista Media Service**
- File storage and retrieval
- Handles file uploads from users
- Provides file download URLs

---

## Component Diagram

```mermaid
graph TB
    subgraph "Presentation Layer"
        QA[QueryArea]
        DA[DiscussionArea]
        MA[MultiModalArea]
    end
    
    subgraph "Service Layer"
        QnAS[QnAService]
        DH[DiscussionHandler]
        PB[PromptBuilder]
    end
    
    subgraph "Client Layer"
        CAC[ClaudeApiClient]
        KMC[KristaMediaClient]
    end
    
    subgraph "Persistence Layer"
        SS[ServiceStore]
        KVS[KeyValueStore]
        Cache[(In-Memory Cache)]
    end
    
    subgraph "External Services"
        Claude[Claude API]
        Media[Krista Media]
    end
    
    QA --> QnAS
    QA --> CAC
    DA --> DH
    DA --> KMC
    MA --> CAC
    
    QnAS --> CAC
    QnAS --> DH
    
    DH --> Cache
    
    CAC --> Claude
    KMC --> Media
    
    SS --> KVS
    
    style QA fill:#e1f5ff
    style DA fill:#e1f5ff
    style MA fill:#e1f5ff
    style QnAS fill:#fff4e1
    style DH fill:#fff4e1
    style PB fill:#fff4e1
    style CAC fill:#e8f5e9
    style KMC fill:#e8f5e9
    style SS fill:#f3e5f5
    style Cache fill:#f3e5f5
    style Claude fill:#ffebee
    style Media fill:#ffebee
```

---

## Data Flow

### 1. Simple Query Flow

```
User Request
    ↓
QueryArea.askLLM(prompt)
    ↓
Validate API Key
    ↓
ClaudeApiClient.query(prompt)
    ↓
Build HTTP Request
    ↓
Claude API
    ↓
Parse Response
    ↓
Return to User
```

### 2. Document-Based Q&A Flow

```
User Request (files + query)
    ↓
DiscussionArea.createDiscussion()
    ↓
DiscussionHandler.createDocumentSet()
    ↓
Generate Session ID → Store in Cache
    ↓
DiscussionArea.addDocumentsToDiscussion(files, sessionId)
    ↓
KristaMediaClient.downloadFileHandler(file)
    ↓
Read file bytes → Create DocumentSet
    ↓
DiscussionHandler.addDocuments(sessionId, documents)
    ↓
QueryArea.askAQuestionFromDiscussion(sessionId, query)
    ↓
QnAService.answer(discussion, query, apiKey)
    ↓
ClaudeApiClient.queryWithDocuments(...)
    ↓
Build multi-part request with documents
    ↓
Claude API (with PDF beta feature)
    ↓
Parse response → Add to discussion history
    ↓
Return answer to user
```

### 3. Multi-Modal (Image) Query Flow

```
User Request (base64Images + question)
    ↓
MultiModalArea.answerQuestionFromBase64EncodedImages(...)
    ↓
Validate API Key
    ↓
ClaudeApiClient.queryWithImages(...)
    ↓
Detect MIME type from base64 data
    ↓
Validate supported formats (PNG, JPEG, GIF, WebP)
    ↓
Build multi-modal request
    ↓
Claude API
    ↓
Parse response
    ↓
Return answer to user
```

---

## Performance Limitations

### 1. **API Rate Limits**

| Limit Type | Value | Impact |
|------------|-------|--------|
| Requests per minute | Varies by Claude tier | 429 errors if exceeded |
| Tokens per request | Model-dependent (default max tokens: 4,096; 16,000 for Claude Sonnet 5.5 / Opus 5.5) | 400 errors for oversized requests |
| Concurrent requests | Not enforced by extension | Limited by OkHttp connection pool |

**Mitigation:**
- Implement exponential backoff for 429 errors
- Monitor token usage before sending requests
- Queue requests during high load

---

### 2. **Memory Constraints**

| Component | Memory Usage | Risk |
|-----------|--------------|------|
| Discussion Cache | O(n) sessions × documents | Memory leak if sessions not deleted |
| Document Storage | File size × count | Large PDFs can cause OOM |
| HTTP Response Buffer | Response size | Large responses may exhaust heap |

**Mitigation:**
- Implement session TTL (time-to-live)
- Add cache eviction policy (LRU)
- Limit document size (e.g., 10MB per file)
- Stream large responses instead of buffering

---

### 3. **Network Timeouts**

| Timeout Type | Default Value | Scenario |
|--------------|---------------|----------|
| Connect Timeout | 60 seconds | Slow network or DNS issues (retried) |
| Read Timeout | 180 seconds (all models) | Long answers or document processing — the full (non-streamed) response must arrive in time (not retried: the answer was already being generated and billed) |
| Write Timeout | 60 seconds | Large request uploads |

**Mitigation:**
- Stream responses instead of waiting for the complete answer
- Lower `max_tokens` / effort for latency-sensitive requests

---

### 4. **Concurrency Limitations**

| Issue | Impact | Solution |
|-------|--------|----------|
| Static cache not thread-safe | Race conditions in DiscussionHandler | Use ConcurrentHashMap |
| No connection pooling limits | Resource exhaustion | Configure OkHttp connection pool |
| Blocking I/O operations | Thread starvation | Use async/non-blocking I/O |

---

### 5. **Token Limits**

| Model | Context Window | Default Max Output Tokens (extension) |
|-------|----------------|---------------------------------------|
| Claude Sonnet 5.5 / Claude Opus 5.5 | 1,000,000 | 16,000 (includes thinking) |
| Claude Sonnet 4.6 / Claude Opus 4.8 | 1,000,000 | 4,096 |
| Claude Haiku 4.5 | 200,000 | 4,096 |

**Challenges:**
- Large documents + conversation history can exceed limits
- No pre-request token counting
- Error only occurs after API call

**Mitigation:**
- Implement token estimation before API calls
- Chunk large documents
- Summarize conversation history for long discussions

---

## Error Scenarios

### 1. **Authentication Errors (401)**

**Cause:** Invalid, expired, or missing API key

**Error Flow:**
```
ClaudeApiClient.handleResponse()
    ↓
Detect 401 status code
    ↓
Throw IOException with user-friendly message
    ↓
QueryArea.handleExceptionResponse()
    ↓
Create ExtensionResponse with INPUT_ERROR type
    ↓
Add remediation action: "Verify API key in settings"
    ↓
Return to user
```

**User Message:**
> "Authentication failed. Your Claude API key is invalid, expired, or missing. Please verify your API key in the extension configuration."

---

### 2. **Rate Limit Errors (429)**

**Cause:** Too many requests in short time period

**Error Flow:**
```
ClaudeApiClient.handleResponse()
    ↓
Detect 429 status code
    ↓
Parse error message from response
    ↓
Throw IOException with rate limit details
    ↓
Return SYSTEM_ERROR with retry guidance
```

**User Message:**
> "Rate limit exceeded. You've made too many requests to Claude API. Please wait a few moments before trying again."

---

### 3. **Token Limit Errors (400)**

**Cause:** Request exceeds model's token capacity

**Error Detection:**
```java
if (errorBody.contains("too_many_tokens") || 
    errorBody.contains("token") || 
    errorBody.contains("maximum")) {
    throw new IOException("Request exceeds Claude's token limit...");
}
```

**User Message:**
> "Request exceeds Claude's token limit. The input (including context, documents, and conversation history) is too large. Please reduce the input size or split into smaller requests."

---

### 4. **Invalid Image Errors (400)**

**Cause:** Malformed base64 data or unsupported image format

**Error Detection:**
```java
if (errorBody.contains("invalid_image") || 
    errorBody.contains("base64") || 
    errorBody.contains("image")) {
    throw new IOException("Invalid image data...");
}
```

**User Message:**
> "Invalid image data. Please ensure images are properly Base64-encoded and in a supported format (PNG, JPEG, GIF, WebP)."

---

### 5. **Discussion Not Found Errors**

**Cause:** Invalid session ID or deleted discussion

**Error Flow:**
```
QueryArea.askAQuestionFromDiscussion()
    ↓
DiscussionHandler.getDiscussion(sessionId)
    ↓
Returns null
    ↓
Create INPUT_ERROR response
```

**User Message:**
> "We couldn't find a discussion with the provided Session ID. The discussion may have been deleted or the ID may be incorrect. Please verify the Session ID or create a new discussion."

---

### 6. **Network Errors (Timeout, Connection)**

**Cause:** Network connectivity issues, DNS failures, firewall blocks

**Error Flow:**
```
ClaudeApiClient.query()
    ↓
httpClient.newCall(request).execute()
    ↓
Throws IOException (SocketTimeoutException, UnknownHostException, etc.)
    ↓
Catch in catalog area
    ↓
Return SYSTEM_ERROR with network guidance
```

**User Message:**
> "Network connection issue detected. Please check your internet connection and try again. If the problem persists, verify that Claude API (api.anthropic.com) is accessible."

---

### 7. **Response Without Answer Text (refusal, thinking-only)**

**Cause:** HTTP 200, but Claude returned no text: `stop_reason: "refusal"` (safety policy), or thinking used up `max_tokens` on Claude Sonnet 5.5 / Opus 5.5.

**Error Handling:** `extractResponseText()` raises `NonRetryableIOException` naming the refusal category, or the `stop_reason` and content block types; `RetryHelper` never retries it. A partial answer cut off at `max_tokens` is returned as-is.

---

### 8. **Server Errors (500, 502, 503, 504)**

**Cause:** Claude API service issues

**Error Handling:**
```java
case 500:
case 502:
case 503:
case 504:
    throw new IOException("Claude API is temporarily unavailable (Error " + 
        response.code() + "). This is usually temporary. Please try again in a few moments.");
```

---

## Error Handling Architecture

```mermaid
graph TD
    A[API Call] --> B{Response Code}
    B -->|200-299| C[Success Path]
    B -->|400| D[Parse Error Type]
    B -->|401| E[Authentication Error]
    B -->|403| F[Permission Error]
    B -->|429| G[Rate Limit Error]
    B -->|500-504| H[Server Error]
    
    D --> D1{Error Contains?}
    D1 -->|token/maximum| D2[Token Limit Error]
    D1 -->|image/base64| D3[Invalid Image Error]
    D1 -->|other| D4[Generic Bad Request]
    
    C --> I[Extract Response Text]
    D2 --> J[Create Error Response]
    D3 --> J
    D4 --> J
    E --> J
    F --> J
    G --> J
    H --> J
    
    J --> K[Add Remediation Actions]
    K --> L[Return to User]
    
    style C fill:#c8e6c9
    style J fill:#ffcdd2
    style K fill:#fff9c4
```

---

## Scalability Considerations

### 1. **Horizontal Scaling**

**Current Limitations:**
- In-memory session cache doesn't scale across instances
- No distributed session management

**Solutions:**
- Replace static cache with Redis/Hazelcast
- Implement session affinity (sticky sessions)
- Use distributed cache with TTL

---

### 2. **Vertical Scaling**

**Resource Requirements:**
| Component | CPU | Memory | Disk |
|-----------|-----|--------|------|
| Base Extension | Low | 256MB | Minimal |
| With 100 sessions | Low | 512MB-1GB | Minimal |
| With large documents | Medium | 2GB+ | Temporary storage |

---

### 3. **Caching Strategy**

**Current State:** No response caching

**Recommendations:**
- Cache identical queries (with TTL)
- Cache document embeddings
- Implement LRU eviction policy

---

### 4. **Async Processing**

**Current State:** Synchronous blocking calls

**Improvements:**
- Use CompletableFuture for async API calls
- Implement request queuing for rate limit management
- Add webhook support for long-running operations

---

## Security Considerations

### 1. **API Key Management**
- Stored as secured field (`@Field.Text(isSecured = true)`)
- Never logged or exposed in error messages
- Validated on every request

### 2. **Input Validation**
- Parameter range validation (temperature, topK, topP)
- File size limits (recommended: 10MB)
- Base64 validation for images

### 3. **Error Message Sanitization**
- Stack traces not exposed to users
- Sensitive data filtered from logs
- Generic error messages for security issues

---

## Monitoring and Observability

### Recommended Metrics

| Metric | Purpose |
|--------|---------|
| Request latency (p50, p95, p99) | Performance monitoring |
| Error rate by type (401, 429, 500) | Health monitoring |
| Active session count | Memory usage tracking |
| Token usage per request | Cost monitoring |
| Cache hit/miss ratio | Optimization opportunities |

### Logging Strategy

| Level | Use Case |
|-------|----------|
| ERROR | API failures, exceptions |
| WARN | Rate limits, validation failures |
| INFO | Request/response logging |
| DEBUG | Detailed request bodies |

---

## Future Enhancements

1. **Streaming Responses** - Support Server-Sent Events (SSE) for real-time responses
2. **Batch Processing** - Process multiple queries in parallel
3. **Response Caching** - Cache identical queries to reduce API calls
4. **Token Estimation** - Pre-calculate token usage before API calls
5. **Circuit Breaker** - Prevent cascading failures during API outages
6. **Metrics Dashboard** - Real-time monitoring of extension health
7. **Session Persistence** - Store discussions in database for durability
8. **Webhook Support** - Async notifications for long-running operations

---

## Conclusion

The Claude Extension provides a robust, layered architecture for integrating Claude AI into the Krista platform. While the current implementation handles most use cases effectively, attention should be paid to:

- **Memory management** for long-running instances
- **Rate limit handling** for high-volume scenarios
- **Session persistence** for production deployments
- **Monitoring and alerting** for operational visibility

By addressing the identified performance limitations and implementing recommended enhancements, the extension can scale to support enterprise-level workloads.

