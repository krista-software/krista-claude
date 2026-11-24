# Ask LLM

## Overview

Queries Claude with a structured JSON prompt containing messages and conversation history. This catalog request allows you to have multi-turn conversations with Claude by providing a complete message history in JSON format.

## Request Details

- **Area**: Query
- **Type**: QUERY_SYSTEM
- **Retry Support**: ❌ No

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Prompt | Text | Yes | JSON string containing messages array with role and content | See examples below |

### Parameter Details

#### Prompt
- **Purpose**: Structured conversation history in JSON format
- **Format**: JSON string with `messages` array
- **Structure**: Each message has `role` and `content` fields
- **Roles**: `system`, `user`, `assistant`

**JSON Structure**:
```json
{
  "messages": [
    {"role": "system", "content": "You are a helpful assistant."},
    {"role": "user", "content": "Hello!"},
    {"role": "assistant", "content": "Hello! How can I assist you today?"},
    {"role": "user", "content": "What is artificial intelligence?"}
  ]
}
```

**Role Descriptions**:
- **system**: Sets the behavior and context for the assistant
- **user**: Messages from the user
- **assistant**: Previous responses from Claude (for conversation history)

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| LLM Response | Text | Claude's response to the last user message in the conversation |

## Validation Rules

This request validates the JSON structure of the prompt parameter.

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| Valid JSON format | "Invalid JSON format in prompt" | Ensure the prompt is valid JSON |
| Messages array exists | "Messages array is required" | Include a messages array in the JSON |
| Each message has role and content | "Invalid message structure" | Ensure each message has role and content fields |

## Error Handling

### Input Errors (INPUT_ERROR)

**Cause**: API Key is not configured or invalid JSON format

**Error Messages**:
- "API Key is required to use this extension. Please configure the extension with a valid API Key."
- "Invalid JSON format in prompt parameter"

**Resolution**:
1. Verify API key is configured (see [Extension Configuration](pages/ExtensionConfiguration.md))
2. Validate JSON format using a JSON validator
3. Ensure messages array is properly structured

### System Errors (SYSTEM_ERROR)

**Cause**: Communication failure with Claude API

**Resolution**:
1. Check network connectivity
2. Verify API key validity
3. Check Anthropic API status
4. Retry after a few moments

### Response Errors (Not Retried)

These occur when the Claude API accepts the request but returns no answer. See the [Error Handling Guide](pages/ErrorHandlingGuide.md#response-errors-not-retried) for details.

| Error | Cause | Resolution |
|-------|-------|------------|
| "Claude declined to respond to this request (stop_reason: refusal, category: ...)" | Claude's safety policy declined the request | Rephrase the request, or select a different model |
| "Claude reached the max tokens limit before writing an answer ..." | Claude Sonnet 5.5 / Claude Opus 5.5 used the whole token limit on thinking | Shorten the input or ask a more focused question |
| Timeout | The answer was not complete within 180 seconds | Ask a shorter or more focused question, or reduce the input size |

## Usage Examples

### Example 1: Simple Single-Turn Conversation

**Input**:
```json
{
  "messages": [
    {"role": "user", "content": "What is artificial intelligence?"}
  ]
}
```

**Output**:
```
LLM Response: "Artificial intelligence (AI) is the simulation of human intelligence processes by machines, especially computer systems. These processes include learning, reasoning, and self-correction..."
```

### Example 2: Conversation with System Prompt

**Input**:
```json
{
  "messages": [
    {"role": "system", "content": "You are a helpful assistant specializing in Python programming."},
    {"role": "user", "content": "How do I read a file in Python?"}
  ]
}
```

**Output**:
```
LLM Response: "In Python, you can read a file using the built-in open() function. Here's the most common approach:

with open('filename.txt', 'r') as file:
    content = file.read()

This uses a context manager (with statement) which automatically closes the file..."
```

### Example 3: Multi-Turn Conversation

**Input**:
```json
{
  "messages": [
    {"role": "system", "content": "You are a helpful assistant."},
    {"role": "user", "content": "Hello!"},
    {"role": "assistant", "content": "Hello! How can I assist you today?"},
    {"role": "user", "content": "What is machine learning?"},
    {"role": "assistant", "content": "Machine learning is a subset of AI that enables systems to learn from data..."},
    {"role": "user", "content": "Can you give me an example?"}
  ]
}
```

**Output**:
```
LLM Response: "Certainly! A common example of machine learning is email spam filtering. The system learns from thousands of examples of spam and legitimate emails..."
```

## Business Rules

1. **Message Order**: Messages should be in chronological order
2. **Role Alternation**: Best practice is to alternate between user and assistant roles
3. **System Message**: System message should be the first message if included
4. **Conversation Context**: Include previous messages to maintain conversation context
5. **Token Limits**: Total conversation length is limited by model's token limit

## Limitations

1. **Token Limit**: Total tokens (all messages combined) are limited by the selected model's context window — 1M tokens for most models, 200K for Claude Haiku 4.5
2. **JSON Format**: Must be valid JSON; syntax errors will cause failures
3. **Message Structure**: Each message must have both role and content fields
4. **No Streaming**: Responses are returned in full, not streamed
5. **Stateless**: Conversation history must be explicitly provided in each request

## Best Practices

### 1. Use System Messages Effectively
Set clear instructions for Claude's behavior using system messages.

**Example**:
```json
{"role": "system", "content": "You are a technical support specialist. Provide clear, step-by-step solutions."}
```

### 2. Maintain Conversation History
Include relevant previous messages to maintain context.

**Good Practice**: Include last 5-10 message exchanges  
**Avoid**: Sending entire conversation history if very long (token limits)

### 3. Structure JSON Properly
Use proper JSON formatting to avoid parsing errors.

**Tip**: Use a JSON validator before sending requests

### 4. Optimize Token Usage
For long conversations, summarize older messages or remove less relevant ones.

### 5. Handle Special Characters
Properly escape special characters in JSON strings.

**Example**:
```json
{"role": "user", "content": "What does \"AI\" stand for?"}
```

## Common Use Cases

### 1. Chatbot Implementation
```
Scenario: Build a conversational chatbot
Approach: Maintain conversation history and send with each request
Result: Context-aware responses that reference previous exchanges
```

### 2. Technical Support
```
Scenario: Multi-step troubleshooting
System Message: "You are a technical support specialist"
Conversation: User describes issue, assistant asks clarifying questions
Result: Guided problem resolution
```

### 3. Educational Tutoring
```
Scenario: Interactive learning session
System Message: "You are a patient tutor explaining concepts step-by-step"
Conversation: Student asks questions, tutor provides explanations
Result: Personalized learning experience
```

### 4. Code Review
```
Scenario: Iterative code improvement
Messages: User shares code, assistant suggests improvements, user asks follow-ups
Result: Refined code with explanations
```

## Related Catalog Requests

- [Ask a question](pages/AskAQuestion.md) - Simpler question-answer format
- [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) - Advanced querying with custom parameters
- [Create Discussion](pages/CreateDiscussion.md) - Managed conversation sessions
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Query within discussion context

## Technical Implementation

### Helper Class
- **Package**: `app.krista.extensions.catalog`
- **Class**: `QueryArea`
- **Method**: `askLLM(String prompt)`

### Implementation Flow
1. Validate API key configuration
2. Parse JSON prompt to extract messages
3. Create Claude API client
4. Send messages to Claude API
5. Return response in ExtensionResponse format

### JSON Processing
- Uses Gson for JSON parsing
- Validates message structure
- Handles JSON parsing exceptions

## Troubleshooting

### Issue: "Invalid JSON format"

**Cause**: Malformed JSON in prompt parameter

**Solution**:
1. Validate JSON using online JSON validator
2. Check for missing commas, brackets, or quotes
3. Ensure proper escaping of special characters
4. Use a JSON formatter to identify issues

### Issue: "Messages array is required"

**Cause**: JSON doesn't contain a messages array

**Solution**:
1. Ensure JSON has a top-level "messages" key
2. Verify messages is an array, not an object
3. Check JSON structure matches examples

### Issue: Response doesn't maintain context

**Cause**: Previous conversation history not included

**Solution**:
1. Include previous user and assistant messages
2. Maintain message order chronologically
3. Include system message if context is important

### Issue: Token limit exceeded

**Cause**: Conversation history too long

**Solution**:
1. Summarize older messages
2. Remove less relevant messages
3. Keep only recent conversation context
4. Use [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) with max tokens parameter

## See Also

- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure the Claude extension
- [Ask a question](pages/AskAQuestion.md) - Simpler alternative
- [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) - Advanced options
- [Create Discussion](pages/CreateDiscussion.md) - Managed conversations

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Claude API Docs: [https://docs.anthropic.com/](https://docs.anthropic.com/)  
🔧 JSON Validator: [https://jsonlint.com/](https://jsonlint.com/)

