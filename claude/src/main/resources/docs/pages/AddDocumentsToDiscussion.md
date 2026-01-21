# Add Documents to Discussion

## Overview

Adds one or more documents to an existing discussion to provide context for subsequent questions. Documents are processed and their content becomes part of the discussion's knowledge base.

## Request Details

- **Area**: Discussion
- **Type**: QUERY_SYSTEM
- **Retry Support**: ❌ No

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Discussion Name | Text | Yes | Name of the discussion to add documents to | "Customer Support - Ticket #12345" |
| Documents | File Collection | Yes | One or more files to add to the discussion | PDF, TXT, DOCX, etc. |

### Parameter Details

#### Discussion Name
- **Purpose**: Identifies which discussion to add documents to
- **Format**: Plain text string
- **Constraints**: Must match an existing discussion name exactly
- **Case Sensitive**: Yes

#### Documents
- **Purpose**: Files to add as context to the discussion
- **Format**: File collection (one or more files)
- **Supported Types**: PDF, TXT, DOCX, MD, CSV, JSON, XML, and other text-based formats
- **Size Limits**: Subject to Claude API limits
- **Multiple Files**: Can add multiple documents in a single request

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Status | Text | Status of the document addition ("Success" or error message) |
| Documents Added | Number | Count of documents successfully added |

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| Discussion Name required | "Discussion Name is required" | Provide a discussion name |
| Discussion exists | "Discussion not found" | Create discussion first or verify name |
| Documents provided | "At least one document is required" | Provide one or more files |

## Error Handling

### Input Errors (INPUT_ERROR)

**Cause**: API Key not configured, discussion not found, or no documents provided

**Error Messages**:
- "API Key is required to use this extension. Please configure the extension with a valid API Key."
- "Discussion Name is required"
- "Discussion not found"
- "At least one document is required"

**Resolution**:
1. Configure API key (see [Extension Configuration](pages/ExtensionConfiguration.md))
2. Verify discussion exists (create with [Create Discussion](pages/CreateDiscussion.md))
3. Ensure discussion name matches exactly
4. Provide at least one document

### System Errors (SYSTEM_ERROR)

**Cause**: Unable to process documents or add to discussion

**Resolution**:
1. Check file format is supported
2. Verify file is not corrupted
3. Check file size is within limits
4. Retry the request

## Usage Examples

### Example 1: Add Single PDF Document

**Input**:
```
Discussion Name: "Contract Analysis - Vendor ABC"
Documents: [contract.pdf]
```

**Output**:
```
Status: "Success"
Documents Added: 1
```

### Example 2: Add Multiple Documents

**Input**:
```
Discussion Name: "Code Review - Auth Module"
Documents: [authentication.java, user_service.java, auth_tests.java]
```

**Output**:
```
Status: "Success"
Documents Added: 3
```

### Example 3: Add Support Documentation

**Input**:
```
Discussion Name: "Customer Support - Login Issue"
Documents: [error_log.txt, user_profile.json, system_config.xml]
```

**Output**:
```
Status: "Success"
Documents Added: 3
```

## Business Rules

1. **Discussion Must Exist**: Cannot add documents to non-existent discussions
2. **Document Processing**: Documents are parsed and content extracted
3. **Context Accumulation**: Documents add to existing discussion context
4. **Token Limits**: Total context (documents + conversation) limited by model capacity
5. **Persistent Context**: Documents remain in discussion until discussion is deleted

## Limitations

1. **File Format Support**: Limited to text-extractable formats
2. **File Size**: Large files may exceed token limits
3. **Image Extraction**: Images in documents may not be processed (use multi-modal requests)
4. **Token Limit**: Combined document content limited to ~200,000 tokens
5. **No Document Removal**: Cannot remove individual documents (must delete entire discussion)

## Best Practices

### 1. Add Documents Before Asking Questions

Add all relevant documents to the discussion before starting to ask questions for best context.

```
Step 1: Create Discussion
Step 2: Add Documents ← Do this early
Step 3: Ask questions
```

### 2. Group Related Documents

Add related documents together in a single request when possible.

### 3. Use Appropriate File Formats

**Best Formats**:
- Plain text (.txt)
- Markdown (.md)
- PDF (.pdf)
- JSON (.json)
- CSV (.csv)

**Avoid**:
- Binary formats without text
- Heavily formatted documents
- Very large files

### 4. Monitor Token Usage

Be mindful of total context size:
- Large documents consume many tokens
- Multiple large documents may exceed limits
- Consider summarizing very large documents first

### 5. Organize Documents Logically

Name files descriptively and organize by topic:
```
contract_main.pdf
contract_appendix_a.pdf
contract_terms.pdf
```

## Common Use Cases

### 1. Contract Analysis
```
Scenario: Analyze legal contracts
Documents: Contract PDFs, terms documents, amendments
Questions: "What are the payment terms?", "Identify any liability clauses"
Result: Context-aware analysis of contract terms
```

### 2. Code Review
```
Scenario: Review source code
Documents: .java, .py, .js files
Questions: "Are there any security vulnerabilities?", "Suggest improvements"
Result: Code analysis with full context
```

### 3. Technical Support
```
Scenario: Troubleshoot technical issues
Documents: Error logs, configuration files, system info
Questions: "What caused this error?", "How can we fix it?"
Result: Informed troubleshooting guidance
```

### 4. Research Analysis
```
Scenario: Analyze research papers
Documents: PDF papers, data files, notes
Questions: "Summarize key findings", "Compare methodologies"
Result: Comprehensive research analysis
```

### 5. Documentation Review
```
Scenario: Review technical documentation
Documents: README files, API docs, guides
Questions: "Is the documentation complete?", "What's missing?"
Result: Documentation quality assessment
```

## Related Catalog Requests

- [Create Discussion](pages/CreateDiscussion.md) - Create discussion first
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Query with document context
- [Add instructions to the Discussion](pages/AddInstructionsToTheDiscussion.md) - Customize behavior
- [Delete Discussion](pages/DeleteDiscussion.md) - Remove discussion and documents

## Technical Implementation

### Helper Class
- **Package**: `app.krista.extensions.catalog`
- **Class**: `DiscussionArea`
- **Method**: `addDocumentsToDiscussion(String discussionName, List<File> documents)`

### Implementation Flow
1. Validate API key configuration
2. Validate discussion exists
3. Validate documents are provided
4. Extract text content from each document
5. Add document content to discussion context
6. Update discussion metadata
7. Return status and count

### Document Processing
- Text extraction from various formats
- Content encoding and storage
- Token counting for context management

## Troubleshooting

### Issue: "Discussion not found"

**Cause**: Discussion doesn't exist or name doesn't match

**Solution**:
1. Verify discussion was created using [Create Discussion](pages/CreateDiscussion.md)
2. Check discussion name spelling (case-sensitive)
3. List existing discussions to verify name

### Issue: "At least one document is required"

**Cause**: No documents provided in request

**Solution**: Provide one or more files in the Documents parameter

### Issue: Document content not appearing in responses

**Cause**: Document format not supported or content not extracted

**Solution**:
1. Verify file format is text-extractable
2. Try converting to plain text or PDF
3. Check file is not corrupted
4. Verify file size is reasonable

### Issue: "Token limit exceeded"

**Cause**: Documents too large for context window

**Solution**:
1. Reduce number of documents
2. Summarize large documents first
3. Split into multiple discussions
4. Remove unnecessary content from documents

### Issue: File upload fails

**Cause**: File format not supported or file corrupted

**Solution**:
1. Check file format is supported
2. Verify file is not corrupted
3. Try re-saving file in a different format
4. Check file permissions

## See Also

- [Create Discussion](pages/CreateDiscussion.md) - Create discussion first
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Query documents
- [Add instructions to the Discussion](pages/AddInstructionsToTheDiscussion.md) - Add custom instructions
- [Delete Discussion](pages/DeleteDiscussion.md) - Clean up
- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure extension

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Claude API Docs: [https://docs.anthropic.com/](https://docs.anthropic.com/)

