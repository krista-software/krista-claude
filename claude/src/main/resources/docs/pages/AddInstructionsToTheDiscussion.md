# Add instructions to the Discussion

## Overview

Adds custom instructions to an existing discussion to guide Claude's behavior and responses. Instructions act as a system prompt that influences how Claude responds to all questions within the discussion.

## Request Details

- **Area**: Discussion
- **Type**: QUERY_SYSTEM
- **Retry Support**: ❌ No

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Discussion Name | Text | Yes | Name of the discussion to add instructions to | "Customer Support - Ticket #12345" |
| Instructions | Text | Yes | Custom instructions to guide Claude's behavior | "You are a helpful technical support specialist..." |

### Parameter Details

#### Discussion Name
- **Purpose**: Identifies which discussion to add instructions to
- **Format**: Plain text string
- **Constraints**: Must match an existing discussion name exactly
- **Case Sensitive**: Yes

#### Instructions
- **Purpose**: System-level instructions that guide Claude's responses
- **Format**: Plain text string
- **Best Practice**: Be clear, specific, and concise
- **Examples**:
  - "You are a senior software engineer reviewing code for security vulnerabilities"
  - "You are a helpful customer support agent. Be friendly and concise"
  - "Analyze documents from a legal perspective, focusing on risks and obligations"

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Status | Text | Status of the instruction addition ("Success" or error message) |

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| Discussion Name required | "Discussion Name is required" | Provide a discussion name |
| Discussion exists | "Discussion not found" | Create discussion first or verify name |
| Instructions required | "Instructions are required" | Provide instruction text |

## Error Handling

### Input Errors (INPUT_ERROR)

**Cause**: API Key not configured, discussion not found, or no instructions provided

**Error Messages**:
- "API Key is required to use this extension. Please configure the extension with a valid API Key."
- "Discussion Name is required"
- "Discussion not found"
- "Instructions are required"

**Resolution**:
1. Configure API key (see [Extension Configuration](pages/ExtensionConfiguration.md))
2. Verify discussion exists (create with [Create Discussion](pages/CreateDiscussion.md))
3. Ensure discussion name matches exactly
4. Provide instruction text

### System Errors (SYSTEM_ERROR)

**Cause**: Unable to add instructions to discussion

**Resolution**:
1. Check network connectivity
2. Verify API key validity
3. Retry the request

## Usage Examples

### Example 1: Technical Support Instructions

**Input**:
```
Discussion Name: "Customer Support - Login Issue"
Instructions: "You are a helpful technical support specialist. Provide clear, step-by-step solutions. Be patient and friendly. Ask clarifying questions when needed."
```

**Output**:
```
Status: "Success"
```

**Effect**: All subsequent questions in this discussion will receive responses in a technical support style.

### Example 2: Code Review Instructions

**Input**:
```
Discussion Name: "Code Review - Auth Module"
Instructions: "You are a senior software engineer conducting a security-focused code review. Identify potential vulnerabilities, suggest best practices, and explain your reasoning. Focus on authentication and authorization security."
```

**Output**:
```
Status: "Success"
```

**Effect**: Responses will focus on security aspects of the code.

### Example 3: Legal Analysis Instructions

**Input**:
```
Discussion Name: "Contract Analysis - Vendor ABC"
Instructions: "You are a legal analyst reviewing contracts. Identify key terms, potential risks, obligations, and liabilities. Highlight any unusual or concerning clauses. Use clear, professional language."
```

**Output**:
```
Status: "Success"
```

**Effect**: Responses will analyze documents from a legal perspective.

## Business Rules

1. **Discussion Must Exist**: Cannot add instructions to non-existent discussions
2. **Persistent Instructions**: Instructions apply to all subsequent questions in the discussion
3. **Overwrite Behavior**: New instructions replace previous instructions
4. **System Prompt**: Instructions function as a system-level prompt
5. **Context Combination**: Instructions combine with documents and conversation history

## Limitations

1. **Single Instruction Set**: Only one set of instructions per discussion
2. **No Removal**: Cannot remove instructions without deleting discussion
3. **Token Usage**: Instructions consume tokens from context window
4. **Overwrite Only**: Adding new instructions replaces old ones completely

## Best Practices

### 1. Add Instructions Early

Add instructions right after creating the discussion, before adding documents or asking questions.

```
Step 1: Create Discussion
Step 2: Add Instructions ← Do this early
Step 3: Add Documents
Step 4: Ask questions
```

### 2. Be Specific and Clear

**Good Instructions**:
```
"You are a Python expert. Provide code examples with explanations. 
Focus on best practices and PEP 8 compliance. Explain complex concepts 
in simple terms."
```

**Poor Instructions**:
```
"Help with Python"
```

### 3. Define the Role

Clearly define what role Claude should take:
- "You are a [role]..."
- "Act as a [profession]..."
- "You are an expert in [domain]..."

### 4. Specify Output Format

If you need specific formatting, include it in instructions:
```
"Provide responses in bullet points. Start with a brief summary, 
then list detailed findings. End with recommendations."
```

### 5. Set Tone and Style

Define the communication style:
- "Be concise and technical"
- "Use friendly, conversational language"
- "Provide detailed, academic explanations"

## Common Use Cases

### 1. Customer Support
```
Instructions: "You are a friendly customer support agent for a SaaS product. 
Be empathetic, provide clear solutions, and ask clarifying questions. 
Keep responses concise but helpful."

Result: Consistent, helpful support responses
```

### 2. Code Review
```
Instructions: "You are a senior software engineer. Review code for:
- Security vulnerabilities
- Performance issues
- Best practices violations
- Code maintainability
Provide specific suggestions with examples."

Result: Thorough, actionable code reviews
```

### 3. Document Analysis
```
Instructions: "You are a business analyst. Analyze documents for:
- Key insights and findings
- Risks and opportunities
- Action items and recommendations
Present findings in executive summary format."

Result: Business-focused document analysis
```

### 4. Educational Tutoring
```
Instructions: "You are a patient tutor. Explain concepts step-by-step. 
Use analogies and examples. Check for understanding. Encourage questions. 
Adapt explanations based on the student's level."

Result: Effective, personalized tutoring
```

### 5. Technical Writing
```
Instructions: "You are a technical writer. Create clear, concise documentation. 
Use active voice. Include examples. Structure content with headings. 
Target audience: developers with intermediate experience."

Result: Professional technical documentation
```

## Related Catalog Requests

- [Create Discussion](pages/CreateDiscussion.md) - Create discussion first
- [Add Documents to Discussion](pages/AddDocumentsToDiscussion.md) - Add context documents
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Query with instructions
- [Delete Discussion](pages/DeleteDiscussion.md) - Remove discussion

## Technical Implementation

### Helper Class
- **Package**: `app.krista.extensions.catalog`
- **Class**: `DiscussionArea`
- **Method**: `addInstructionsToTheDiscussion(String discussionName, String instructions)`

### Implementation Flow
1. Validate API key configuration
2. Validate discussion exists
3. Validate instructions are provided
4. Store instructions in discussion context
5. Instructions applied as system prompt in subsequent queries
6. Return status

### Instruction Storage
- Stored as part of discussion metadata
- Applied as system message in API calls
- Persists until discussion is deleted or instructions are updated

## Troubleshooting

### Issue: "Discussion not found"

**Cause**: Discussion doesn't exist or name doesn't match

**Solution**:
1. Verify discussion was created using [Create Discussion](pages/CreateDiscussion.md)
2. Check discussion name spelling (case-sensitive)
3. Verify exact discussion name

### Issue: "Instructions are required"

**Cause**: Instructions parameter is empty

**Solution**: Provide non-empty instruction text

### Issue: Instructions not affecting responses

**Cause**: Instructions may be too vague or conflicting with other context

**Solution**:
1. Make instructions more specific and clear
2. Ensure instructions don't conflict with document content
3. Verify instructions were added successfully
4. Try rephrasing instructions

### Issue: Responses are inconsistent

**Cause**: Instructions may be ambiguous or too complex

**Solution**:
1. Simplify instructions
2. Be more specific about desired behavior
3. Test with sample questions
4. Refine instructions based on results

## See Also

- [Create Discussion](pages/CreateDiscussion.md) - Create discussion first
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Use instructions
- [Add Documents to Discussion](pages/AddDocumentsToDiscussion.md) - Add context
- [Delete Discussion](pages/DeleteDiscussion.md) - Clean up
- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure extension

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Claude API Docs: [https://docs.anthropic.com/](https://docs.anthropic.com/)

