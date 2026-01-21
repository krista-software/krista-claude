# Create Discussion

## Overview

Creates a new discussion session with Claude. Discussions allow you to maintain conversation context across multiple requests, enabling multi-turn conversations with persistent memory.

## Request Details

- **Area**: Discussion
- **Type**: QUERY_SYSTEM
- **Retry Support**: ❌ No

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Discussion Name | Text | Yes | Unique name to identify this discussion | "Customer Support Chat 2024-10-30" |

### Parameter Details

#### Discussion Name
- **Purpose**: Unique identifier for the discussion session
- **Format**: Plain text string
- **Constraints**: Must be unique across all discussions
- **Best Practice**: Use descriptive names with dates or identifiers
- **Examples**:
  - "Project Planning - Q4 2024"
  - "Code Review - Feature XYZ"
  - "Customer Support - Ticket #12345"

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Discussion ID | Text | Unique identifier for the created discussion |
| Status | Text | Status of the discussion creation ("Success" or error message) |

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| Discussion Name required | "Discussion Name is required" | Provide a discussion name |
| Discussion Name unique | "Discussion with this name already exists" | Use a different name or delete existing discussion |

## Error Handling

### Input Errors (INPUT_ERROR)

**Cause**: API Key not configured or invalid discussion name

**Error Messages**:
- "API Key is required to use this extension. Please configure the extension with a valid API Key."
- "Discussion Name is required"
- "Discussion with this name already exists"

**Resolution**:
1. Configure API key (see [Extension Configuration](pages/ExtensionConfiguration.md))
2. Provide a valid discussion name
3. Use unique discussion names
4. Delete existing discussion if needed

### System Errors (SYSTEM_ERROR)

**Cause**: Unable to create discussion

**Resolution**:
1. Check network connectivity
2. Verify API key validity
3. Retry the request
4. Contact support if issue persists

## Usage Examples

### Example 1: Create Customer Support Discussion

**Input**:
```
Discussion Name: "Customer Support - Ticket #12345"
```

**Output**:
```
Discussion ID: "disc_abc123xyz789"
Status: "Success"
```

### Example 2: Create Project Planning Discussion

**Input**:
```
Discussion Name: "Q4 2024 Product Roadmap Planning"
```

**Output**:
```
Discussion ID: "disc_def456uvw012"
Status: "Success"
```

### Example 3: Create Code Review Discussion

**Input**:
```
Discussion Name: "Code Review - Authentication Module - 2024-10-30"
```

**Output**:
```
Discussion ID: "disc_ghi789rst345"
Status: "Success"
```

## Business Rules

1. **Unique Names**: Each discussion must have a unique name
2. **Persistent Context**: Discussions maintain conversation history
3. **Document Support**: Documents can be added to discussions for context
4. **Lifecycle Management**: Discussions persist until explicitly deleted
5. **Isolation**: Each discussion is independent with its own context

## Limitations

1. **Name Uniqueness**: Cannot create multiple discussions with the same name
2. **No Automatic Cleanup**: Discussions must be manually deleted
3. **Storage Limits**: May have limits on number of active discussions
4. **Context Window**: Discussion context limited by model's token limit (200,000 tokens)

## Best Practices

### 1. Use Descriptive Names

Include relevant information in discussion names:
- **Purpose**: What is the discussion about?
- **Date**: When was it created?
- **Identifier**: Ticket number, project name, etc.

**Good Examples**:
- "Customer Support - User Login Issue - 2024-10-30"
- "Code Review - Payment Gateway - Sprint 23"
- "Product Planning - Mobile App Features - Q4"

**Poor Examples**:
- "Discussion 1"
- "Test"
- "Chat"

### 2. Create Discussions for Related Conversations

Group related questions and conversations in a single discussion:
- Customer support tickets
- Code review sessions
- Project planning meetings
- Document analysis tasks

### 3. Clean Up Old Discussions

Regularly delete discussions that are no longer needed:
- Completed support tickets
- Finished projects
- Outdated planning sessions

### 4. Add Documents Early

Add relevant documents to the discussion right after creation for better context.

### 5. Use Consistent Naming Conventions

Establish naming patterns for your organization:
```
[Category] - [Topic] - [Date]
[Project] - [Feature] - [Identifier]
[Department] - [Purpose] - [Timestamp]
```

## Common Use Cases

### 1. Customer Support
```
Scenario: Multi-turn customer support conversation
Steps:
1. Create Discussion: "Support - User Login Issue - Ticket #12345"
2. Add Documents: Error logs, user information
3. Ask questions: Troubleshoot the issue
4. Maintain context: Reference previous exchanges
5. Delete Discussion: After ticket resolution
```

### 2. Code Review
```
Scenario: Iterative code review process
Steps:
1. Create Discussion: "Code Review - Auth Module - PR #456"
2. Add Documents: Source code files
3. Ask questions: Request review, ask for improvements
4. Iterate: Make changes, ask follow-up questions
5. Delete Discussion: After PR is merged
```

### 3. Document Analysis
```
Scenario: Analyze multiple related documents
Steps:
1. Create Discussion: "Contract Analysis - Vendor ABC"
2. Add Documents: Contract PDFs, terms documents
3. Ask questions: Extract key terms, identify risks
4. Compare: Ask comparative questions across documents
5. Delete Discussion: After analysis complete
```

### 4. Project Planning
```
Scenario: Collaborative planning session
Steps:
1. Create Discussion: "Q4 Planning - Mobile App"
2. Add Documents: Requirements, specifications
3. Ask questions: Brainstorm features, identify risks
4. Iterate: Refine plans based on responses
5. Keep Discussion: For future reference
```

## Related Catalog Requests

- [Add Documents to Discussion](pages/AddDocumentsToDiscussion.md) - Add files to discussion
- [Add instructions to the Discussion](pages/AddInstructionsToTheDiscussion.md) - Add custom instructions
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Query within discussion
- [Delete Discussion](pages/DeleteDiscussion.md) - Remove discussion

## Technical Implementation

### Helper Class
- **Package**: `app.krista.extensions.catalog`
- **Class**: `DiscussionArea`
- **Method**: `createDiscussion(String discussionName)`

### Implementation Flow
1. Validate API key configuration
2. Validate discussion name is provided
3. Check if discussion name already exists
4. Create new discussion object
5. Store discussion in memory/database
6. Return discussion ID and status

### Data Storage
- Discussions are stored in-memory or persistent storage
- Each discussion has a unique ID
- Discussion name is used as a key for lookups

## Troubleshooting

### Issue: "Discussion Name is required"

**Cause**: Discussion Name parameter is empty

**Solution**: Provide a non-empty discussion name

### Issue: "Discussion with this name already exists"

**Cause**: A discussion with the same name already exists

**Solution**:
1. Use a different discussion name
2. Or delete the existing discussion first using [Delete Discussion](pages/DeleteDiscussion.md)
3. Or append a timestamp/identifier to make it unique

### Issue: Cannot find discussion after creation

**Cause**: Discussion ID not saved or incorrect name used

**Solution**:
1. Save the Discussion ID returned from creation
2. Use exact discussion name in subsequent requests
3. Names are case-sensitive

### Issue: "API Key is required"

**Cause**: Extension not configured

**Solution**:
1. Go to [Extension Configuration](pages/ExtensionConfiguration.md)
2. Add your Claude API key
3. Validate and save
4. Retry the request

## See Also

- [Add Documents to Discussion](pages/AddDocumentsToDiscussion.md) - Add context documents
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Query the discussion
- [Add instructions to the Discussion](pages/AddInstructionsToTheDiscussion.md) - Customize behavior
- [Delete Discussion](pages/DeleteDiscussion.md) - Clean up discussions
- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure the extension

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Claude API Docs: [https://docs.anthropic.com/](https://docs.anthropic.com/)

