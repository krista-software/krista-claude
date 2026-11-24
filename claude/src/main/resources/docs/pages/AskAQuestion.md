# Ask a question

## Overview

Ask a question based on provided context information. This catalog request allows you to query Claude with a specific question and optional context to get intelligent, context-aware responses.

## Request Details

- **Area**: Query
- **Type**: QUERY_SYSTEM
- **Retry Support**: ❌ No

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Query | Text | Yes | The question you want to ask Claude | "What is artificial intelligence?" |
| Context | Text | No | Additional context to help Claude provide a more accurate answer | "In the field of computer science..." |

### Parameter Details

#### Query
- **Purpose**: The main question or prompt you want Claude to answer
- **Format**: Plain text string
- **Constraints**: Should be clear and specific
- **Best Practice**: Frame questions clearly for better responses

#### Context
- **Purpose**: Provides background information to help Claude understand the question better
- **Format**: Plain text string
- **Optional**: Can be omitted if the question is self-contained
- **Best Practice**: Include relevant information that helps narrow down the answer

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Response | Text | Claude's answer to your question based on the provided context |

## Validation Rules

This request does not have validation rules as it accepts any text input.

## Error Handling

### Input Errors (INPUT_ERROR)

**Error**: API Key Not Configured

**Message**: "Claude API Key is not configured. Please add your API key in the extension configuration and try again."

**Resolution**:
1. Navigate to [Extension Configuration](pages/ExtensionConfiguration.md)
2. Add your Claude API key
3. Click "Validate Attributes" to verify the key
4. Save the configuration
5. Retry the request

### System Errors (SYSTEM_ERROR)

#### Authentication Errors

**Message**: "Authentication failed. Your Claude API key is invalid, expired, or missing. Please verify your API key in the extension configuration."

**Resolution**:
1. Verify your API key is correct and complete
2. Check if the API key has been revoked in Anthropic console
3. Generate a new API key if needed (see [Claude Setup](pages/ClaudeSetup.md))
4. Update the extension configuration with the new key

#### Token Limit Errors

**Message**: "Request exceeds Claude's token limit. The input (including context, documents, and conversation history) is too large. Please reduce the input size or split into smaller requests."

**Resolution**:
1. Reduce the length of your query or context
2. Break complex questions into smaller parts
3. Use shorter context text
4. Consider using [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) with a lower max tokens value

#### Rate Limit Errors

**Message**: "Rate limit exceeded. You've made too many requests to Claude API. Please wait a few moments before trying again."

**Resolution**:
1. Wait 30-60 seconds before retrying
2. Space out your requests
3. Check your Anthropic account usage limits
4. Consider upgrading your Anthropic plan if you need higher limits

#### Network Errors

**Message**: "Claude API is temporarily unavailable" or network-related errors

**Resolution**:
1. Check your internet connection
2. Verify firewall settings allow access to api.anthropic.com
3. Check Anthropic API status at [https://status.anthropic.com/](https://status.anthropic.com/)
4. Wait a few moments and retry
5. Contact support if the issue persists

### Response Errors (Not Retried)

These occur when the Claude API accepts the request but returns no answer. See the [Error Handling Guide](pages/ErrorHandlingGuide.md#response-errors-not-retried) for details.

| Error | Cause | Resolution |
|-------|-------|------------|
| "Claude declined to respond to this request (stop_reason: refusal, category: ...)" | Claude's safety policy declined the request | Rephrase the request, or select a different model |
| "Claude reached the max tokens limit before writing an answer ..." | Claude Sonnet 5.5 / Claude Opus 5.5 used the whole token limit on thinking | Shorten the input or ask a more focused question |
| Timeout | The answer was not complete within 180 seconds | Ask a shorter or more focused question, or reduce the input size |

## Usage Examples

### Example 1: Simple Question Without Context

**Input**:
```
Query: "What is machine learning?"
Context: (empty)
```

**Output**:
```
Response: "Machine learning is a subset of artificial intelligence that enables computer systems to learn and improve from experience without being explicitly programmed. It involves algorithms that can identify patterns in data and make predictions or decisions based on those patterns..."
```

### Example 2: Question With Context

**Input**:
```
Query: "What are the main benefits?"
Context: "Cloud computing has transformed how businesses operate by providing on-demand access to computing resources over the internet."
```

**Output**:
```
Response: "Based on the context about cloud computing, the main benefits include:
1. Scalability - Resources can be scaled up or down based on demand
2. Cost Efficiency - Pay only for what you use
3. Accessibility - Access from anywhere with internet
4. Reduced IT Infrastructure - No need for on-premises hardware
5. Automatic Updates - Service providers handle maintenance..."
```

### Example 3: Technical Question With Specific Context

**Input**:
```
Query: "How does this algorithm work?"
Context: "The quicksort algorithm is a divide-and-conquer sorting algorithm that works by selecting a 'pivot' element from the array and partitioning the other elements into two sub-arrays."
```

**Output**:
```
Response: "The quicksort algorithm works through these steps:
1. Select a pivot element from the array
2. Partition the array so elements smaller than the pivot are on the left, and larger elements are on the right
3. Recursively apply the same process to the left and right sub-arrays
4. Continue until the entire array is sorted..."
```

## Business Rules

1. **Context Relevance**: Providing relevant context significantly improves answer quality
2. **Question Clarity**: Clear, specific questions yield better responses than vague ones
3. **Token Limits**: Very long contexts may be truncated based on model limits
4. **Language Support**: Claude supports multiple languages for both questions and context

## Limitations

1. **Context Length**: Maximum context length is limited by the selected model's context window — 1M tokens for most models, 200K for Claude Haiku 4.5
2. **Real-time Information**: Claude's knowledge has a cutoff date and doesn't have access to real-time information
3. **No Internet Access**: Claude cannot browse the web or access external resources
4. **Stateless**: Each request is independent; previous conversations are not remembered unless using discussions

## Best Practices

### 1. Provide Clear Questions
Frame your questions clearly and specifically to get the most relevant answers.

**Good**: "What are the key differences between REST and GraphQL APIs?"  
**Poor**: "Tell me about APIs"

### 2. Use Context Effectively
Include relevant context that helps Claude understand the specific domain or scenario.

**Example**: Instead of asking "What's the best approach?", provide context like "For a high-traffic e-commerce website handling 10,000 requests per second, what's the best caching approach?"

### 3. Break Down Complex Questions
For complex topics, break them into smaller, focused questions.

**Instead of**: "Explain everything about machine learning"  
**Try**: "What is supervised learning in machine learning?"

### 4. Specify Format When Needed
If you need a specific format, mention it in your question.

**Example**: "List the top 5 programming languages for web development in bullet points"

## Common Use Cases

### 1. Knowledge Retrieval
```
Scenario: Need to understand a technical concept
Query: "What is the difference between synchronous and asynchronous programming?"
Context: "In the context of JavaScript development"
Result: Detailed explanation of sync vs async programming in JavaScript
```

### 2. Document Analysis
```
Scenario: Extract insights from provided text
Query: "What are the main conclusions?"
Context: [Paste research paper abstract or document excerpt]
Result: Summary of key conclusions from the document
```

### 3. Problem Solving
```
Scenario: Get help with a technical problem
Query: "How can I optimize this query?"
Context: "SELECT * FROM users WHERE created_at > '2024-01-01' AND status = 'active'"
Result: Suggestions for query optimization (indexing, specific columns, etc.)
```

### 4. Code Explanation
```
Scenario: Understand code functionality
Query: "What does this code do?"
Context: [Paste code snippet]
Result: Line-by-line explanation of the code's functionality
```

## Related Catalog Requests

- [Ask LLM](pages/AskLLM.md) - Query Claude with structured JSON prompts
- [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) - Advanced querying with custom parameters
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Query within a discussion context
- [Create Discussion](pages/CreateDiscussion.md) - Create multi-turn conversations

## Technical Implementation

### Helper Class
- **Package**: `app.krista.extensions.catalog`
- **Class**: `QueryArea`
- **Method**: `askAQuestion(String query, String context)`

### Implementation Flow
1. Validate API key configuration
2. Create Claude API client with configured API key
3. Call `client.queryWithContext(context, query)`
4. Return response in ExtensionResponse format

### Error Handling
- API key validation before making requests
- Exception handling for API communication failures
- Proper error response formatting

## Troubleshooting

### Issue: "Claude API Key is not configured"

**Cause**: Extension is not configured with an API key

**Solution**:
1. Go to [Extension Configuration](pages/ExtensionConfiguration.md)
2. Add your Claude API key in the "API Key" field
3. Click "Validate Attributes" to verify the key works
4. Click "Save" to persist the configuration
5. Retry the request

### Issue: "Authentication failed"

**Cause**: API key is invalid, expired, or revoked

**Solution**:
1. Verify you copied the complete API key (starts with "sk-ant-api03-")
2. Check if the key has been revoked in [Anthropic Console](https://console.anthropic.com/)
3. Generate a new API key following [Claude Setup](pages/ClaudeSetup.md) guide
4. Update the extension configuration with the new key

### Issue: "Request exceeds Claude's token limit"

**Cause**: Input (query + context) is too large

**Solution**:
1. Reduce the length of your context text
2. Break your question into smaller, focused questions
3. Remove unnecessary information from the context
4. Use [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) to control max tokens

### Issue: "Rate limit exceeded"

**Cause**: Too many requests sent in a short time

**Solution**:
1. Wait 30-60 seconds before retrying
2. Space out your requests (avoid rapid consecutive calls)
3. Check your Anthropic account tier and limits
4. Consider upgrading your plan if you need higher limits

### Issue: Empty or Irrelevant Response

**Cause**: Question is too vague or context is missing

**Solution**:
1. Rephrase your question to be more specific
2. Add relevant context to help Claude understand
3. Break complex questions into smaller parts
4. Provide examples of what you're looking for

### Issue: Response is Cut Off

**Cause**: Response exceeds maximum token limit

**Solution**:
1. Ask for a more concise answer in your query
2. Break the question into smaller parts
3. Use [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) with higher max tokens parameter

## See Also

- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure the Claude extension
- [Claude Setup](pages/ClaudeSetup.md) - Create API key
- [Ask LLM](pages/AskLLM.md) - Alternative querying method
- [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) - Advanced options

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Claude API Docs: [https://docs.anthropic.com/](https://docs.anthropic.com/)

