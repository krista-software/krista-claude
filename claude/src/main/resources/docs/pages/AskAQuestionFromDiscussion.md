# Ask a question from discussion

## Overview

Asks a question within the context of an existing discussion. This catalog request leverages the discussion's accumulated context including documents, instructions, and conversation history to provide informed, context-aware responses.

## Request Details

- **Area**: Query
- **Type**: QUERY_SYSTEM
- **Retry Support**: ❌ No

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Session Id | Text | Yes | Session ID of the discussion to query (returned by [Create Discussion](pages/CreateDiscussion.md)) | "session_d334b7a6-2508-4eb6-b7a9-3a811f81c4cd" |
| Query Or Json Schema | Text | Yes | The question to ask within the discussion context, or a JSON schema describing the data to extract | "What are the payment terms in the contract?" |

### Parameter Details

#### Session Id
- **Purpose**: Identifies which discussion context to use
- **Format**: The `session_...` value returned by Create Discussion
- **Constraints**: Must match an existing discussion exactly

#### Query Or Json Schema
- **Purpose**: The question to ask Claude, or a JSON schema for structured extraction
- **Format**: Plain text string
- **Context**: Question is answered using discussion's full context (documents, instructions, history)

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Response | Paragraph | Claude's answer based on the discussion context |

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| API Key configured | "Claude API Key is not configured. Please add your API key in the extension configuration and try again." | Configure API key in extension settings |
| Session ID required | "Session ID is required" | Provide a valid Session ID |
| Discussion exists | "Discussion not found. Please verify the Session ID is correct or create a new discussion first." | Verify Session ID or create new discussion |
| Query required | "Query is required" | Provide a question |

## Error Handling

### Input Errors (INPUT_ERROR)

#### API Key Not Configured

**Message**: "Claude API Key is not configured. Please add your API key in the extension configuration and try again."

**Resolution**:
1. Navigate to [Extension Configuration](pages/ExtensionConfiguration.md)
2. Add your Claude API key
3. Validate and save the configuration
4. Retry the request

#### Discussion Not Found

**Message**: "Discussion not found. Please verify the Session ID is correct or create a new discussion first."

**Resolution**:
1. Verify the Session ID is correct (case-sensitive)
2. Check if the discussion was deleted
3. Create a new discussion using [Create Discussion](pages/CreateDiscussion.md)
4. Use the Session ID returned from creating the discussion

#### Query Required

**Message**: "Query is required"

**Resolution**: Provide a non-empty question in the Query parameter

### System Errors (SYSTEM_ERROR)

#### Token Limit Errors

**Message**: "Request exceeds Claude's token limit. The input (including context, documents, and conversation history) is too large..."

**Resolution**:
1. The discussion context (documents + conversation history) is too large
2. Create a new discussion and start fresh
3. Reduce the number of documents in the discussion
4. Summarize the conversation and create a new discussion

#### Rate Limit Errors

**Message**: "Rate limit exceeded. You've made too many requests to Claude API..."

**Resolution**:
1. Wait 30-60 seconds before retrying
2. Space out your questions in the discussion
3. Check your Anthropic account limits

#### Network Errors

**Message**: Network or connection-related errors

**Resolution**:
1. Check your internet connection
2. Verify Claude API is accessible
3. Retry after a few moments

### Response Errors (Not Retried)

These occur when the Claude API accepts the request but returns no answer. See the [Error Handling Guide](pages/ErrorHandlingGuide.md#response-errors-not-retried) for details.

| Error | Cause | Resolution |
|-------|-------|------------|
| "Claude declined to respond to this request (stop_reason: refusal, category: ...)" | Claude's safety policy declined the request | Rephrase the request, or select a different model |
| "Claude reached the max tokens limit before writing an answer ..." | Claude Sonnet 5.5 / Claude Opus 5.5 used the whole token limit on thinking | Reduce the documents or instructions in the discussion, or ask a more focused question |
| Timeout | The answer was not complete within 180 seconds | Ask a shorter or more focused question, or reduce the input size |

## Usage Examples

### Example 1: Contract Analysis

**Setup**:
```
1. Create Discussion: "Contract Analysis - Vendor ABC"
2. Add Documents: [vendor_contract.pdf]
3. Add Instructions: "Analyze from a legal perspective"
```

**Input**:
```
Discussion Name: "Contract Analysis - Vendor ABC"
Query: "What are the payment terms?"
```

**Output**:
```
Response: "Based on the contract document, the payment terms are:
- Net 30 days from invoice date
- 2% early payment discount if paid within 10 days
- Late payment penalty of 1.5% per month
- Payment method: Wire transfer or ACH
The payment terms are outlined in Section 4.2 of the contract."
```

### Example 2: Code Review

**Setup**:
```
1. Create Discussion: "Code Review - Auth Module"
2. Add Documents: [authentication.java, user_service.java]
3. Add Instructions: "Review for security vulnerabilities"
```

**Input**:
```
Discussion Name: "Code Review - Auth Module"
Query: "Are there any SQL injection vulnerabilities?"
```

**Output**:
```
Response: "Yes, I found a potential SQL injection vulnerability in the UserService.java file, line 45:

String query = "SELECT * FROM users WHERE username = '" + username + "'";

This uses string concatenation to build the SQL query, which is vulnerable to SQL injection. 

Recommendation: Use PreparedStatement instead:
PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE username = ?");
stmt.setString(1, username);"
```

### Example 3: Multi-Turn Support Conversation

**Setup**:
```
1. Create Discussion: "Support - Login Issue"
2. Add Documents: [error_log.txt]
```

**First Question**:
```
Discussion Name: "Support - Login Issue"
Query: "What error is the user experiencing?"
```

**Response**: "The user is experiencing a 'Session Expired' error when trying to log in..."

**Follow-up Question**:
```
Discussion Name: "Support - Login Issue"
Query: "What could be causing this?"
```

**Response**: "Based on the error log and our previous discussion about the 'Session Expired' error, the likely causes are..."

## Business Rules

1. **Context Awareness**: Responses use all discussion context (documents, instructions, history)
2. **Conversation Memory**: Previous questions and answers are remembered
3. **Document Reference**: Can reference specific parts of added documents
4. **Instruction Adherence**: Follows instructions added to the discussion
5. **Token Limits**: Total context (documents, instructions, and history) is limited by the selected model's context window — 1M tokens for most models, 200K for Claude Haiku 4.5

## Limitations

1. **Discussion Must Exist**: Cannot query non-existent discussions
2. **Context Window**: Very long discussions may exceed token limits
3. **No Cross-Discussion**: Cannot reference other discussions
4. **Sequential Processing**: Questions processed one at a time

## Best Practices

### 1. Build Context Before Asking

Set up the discussion properly before asking questions:
```
Step 1: Create Discussion
Step 2: Add Instructions (optional)
Step 3: Add Documents (if needed)
Step 4: Ask questions ← Now you're ready
```

### 2. Ask Follow-up Questions

Leverage conversation memory for multi-turn interactions:
```
Q1: "What are the main risks in this contract?"
Q2: "How can we mitigate the risk you mentioned about liability?"
Q3: "What specific clauses should we negotiate?"
```

### 3. Reference Previous Context

You can refer to previous exchanges:
```
"Based on your previous answer about the authentication flow, how should we handle password resets?"
```

### 4. Be Specific

Even with context, specific questions get better answers:
```
Good: "What is the termination notice period in Section 8?"
Poor: "Tell me about termination"
```

### 5. Monitor Context Size

For very long discussions:
- Consider creating a new discussion
- Summarize and start fresh
- Remove unnecessary context

## Common Use Cases

### 1. Document Q&A
```
Scenario: Answer questions about uploaded documents
Setup: Add contract PDFs to discussion
Questions: 
- "What are the payment terms?"
- "What is the liability cap?"
- "When does the contract expire?"
Result: Accurate answers extracted from documents
```

### 2. Iterative Code Review
```
Scenario: Multi-turn code review
Setup: Add source code files
Questions:
- "Review this code for security issues"
- "How can I fix the vulnerability you mentioned?"
- "Is this fix correct?" [after making changes]
Result: Guided code improvement
```

### 3. Technical Troubleshooting
```
Scenario: Debug technical issues
Setup: Add error logs, config files
Questions:
- "What's causing this error?"
- "What should I check first?"
- "I checked that, what's next?"
Result: Step-by-step troubleshooting
```

### 4. Research Analysis
```
Scenario: Analyze research papers
Setup: Add PDF papers
Questions:
- "Summarize the methodology"
- "What are the key findings?"
- "How does this compare to the other paper?"
Result: Comprehensive research analysis
```

### 5. Customer Support
```
Scenario: Multi-turn support conversation
Setup: Add user info, error logs
Questions:
- "What's the user's issue?"
- "What troubleshooting steps should we try?"
- "The user tried that, what else?"
Result: Effective support resolution
```

## Related Catalog Requests

- [Create Discussion](pages/CreateDiscussion.md) - Create discussion first
- [Add Documents to Discussion](pages/AddDocumentsToDiscussion.md) - Add context documents
- [Add instructions to the Discussion](pages/AddInstructionsToTheDiscussion.md) - Customize behavior
- [Delete Discussion](pages/DeleteDiscussion.md) - Clean up
- [Ask a question](pages/AskAQuestion.md) - Simple Q&A without discussion

## Technical Implementation

### Helper Class
- **Package**: `app.krista.extensions.catalog`
- **Class**: `QueryArea`
- **Method**: `askAQuestionFromDiscussion(String sessionId, String queryOrJsonSchema)`

### Implementation Flow
1. Validate API key configuration
2. Validate discussion exists
3. Retrieve discussion context (documents, instructions, history)
4. Build API request with full context
5. Send query to Claude API
6. Store the question and answer in the conversation history (when an answer is returned)
7. Return response

### Context Management
- Retrieves all discussion context
- Combines documents, instructions, and history
- Manages token limits
- Stores new Q&A in history

## Troubleshooting

### Issue: "Discussion not found. Please verify the Session ID is correct or create a new discussion first."

**Cause**: Discussion doesn't exist, was deleted, or Session ID is incorrect

**Solution**:
1. Verify the Session ID is exactly as returned from [Create Discussion](pages/CreateDiscussion.md)
2. Check if the discussion was deleted
3. Session IDs are case-sensitive - ensure exact match
4. Create a new discussion if the old one was deleted

### Issue: "Query is required"

**Cause**: Query parameter is empty or contains only whitespace

**Solution**: Provide a non-empty question in the Query Or Json Schema field

### Issue: "Claude API Key is not configured"

**Cause**: Extension not configured with API key

**Solution**:
1. Go to [Extension Configuration](pages/ExtensionConfiguration.md)
2. Add your Claude API key
3. Validate and save the configuration
4. Retry the request

### Issue: Response doesn't reference documents

**Cause**: Documents not added or question not specific enough

**Solution**:
1. Verify documents were added using [Add Documents to Discussion](pages/AddDocumentsToDiscussion.md)
2. Ask more specific questions that reference document content
3. Explicitly mention "based on the documents" or "according to the uploaded files" in your question
4. Reference specific sections or topics from the documents

### Issue: Response doesn't follow instructions

**Cause**: Instructions not added or too vague

**Solution**:
1. Add instructions using [Add instructions to the Discussion](pages/AddInstructionsToTheDiscussion.md)
2. Make instructions more specific and clear
3. Verify instructions were added successfully (check the Success response)
4. Rephrase instructions to be more directive

### Issue: "Request exceeds Claude's token limit"

**Cause**: Discussion context (documents + conversation history) is too large

**Solution**:
1. Create a new discussion to start fresh
2. Reduce the number of documents in the discussion
3. Use smaller documents or extract only relevant sections
4. Summarize the conversation so far and create a new discussion with the summary
5. Split your analysis across multiple discussions

### Issue: Response quality degraded over time

**Cause**: Long conversation history consuming too many tokens

**Solution**:
1. Create a new discussion
2. Summarize key points from the previous discussion
3. Add the summary as context in the new discussion
4. Continue with fresh conversation history

## See Also

- [Create Discussion](pages/CreateDiscussion.md) - Create discussion
- [Add Documents to Discussion](pages/AddDocumentsToDiscussion.md) - Add documents
- [Add instructions to the Discussion](pages/AddInstructionsToTheDiscussion.md) - Add instructions
- [Delete Discussion](pages/DeleteDiscussion.md) - Clean up
- [Ask a question](pages/AskAQuestion.md) - Simple alternative

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Claude API Docs: [https://docs.anthropic.com/](https://docs.anthropic.com/)

