# Delete Discussion

## Overview

Deletes an existing discussion and all its associated data including documents, instructions, and conversation history. This operation is permanent and cannot be undone.

## Request Details

- **Area**: Discussion
- **Type**: QUERY_SYSTEM
- **Retry Support**: ❌ No

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Discussion Name | Text | Yes | Name of the discussion to delete | "Customer Support - Ticket #12345" |

### Parameter Details

#### Discussion Name
- **Purpose**: Identifies which discussion to delete
- **Format**: Plain text string
- **Constraints**: Must match an existing discussion name exactly
- **Case Sensitive**: Yes
- **Warning**: This operation is permanent

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Status | Text | Status of the deletion ("Success" or error message) |

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| Discussion Name required | "Discussion Name is required" | Provide a discussion name |
| Discussion exists | "Discussion not found" | Verify discussion name |

## Error Handling

### Input Errors (INPUT_ERROR)

**Cause**: API Key not configured or discussion not found

**Error Messages**:
- "API Key is required to use this extension. Please configure the extension with a valid API Key."
- "Discussion Name is required"
- "Discussion not found"

**Resolution**:
1. Configure API key (see [Extension Configuration](pages/ExtensionConfiguration.md))
2. Verify discussion name matches exactly
3. Check discussion exists before attempting deletion

### System Errors (SYSTEM_ERROR)

**Cause**: Unable to delete discussion

**Resolution**:
1. Check network connectivity
2. Verify API key validity
3. Retry the request
4. Contact support if issue persists

## Usage Examples

### Example 1: Delete Completed Support Ticket

**Input**:
```
Discussion Name: "Customer Support - Ticket #12345"
```

**Output**:
```
Status: "Success"
```

**Result**: Discussion and all associated data permanently deleted

### Example 2: Delete Finished Code Review

**Input**:
```
Discussion Name: "Code Review - Auth Module - PR #456"
```

**Output**:
```
Status: "Success"
```

**Result**: Code review discussion removed

### Example 3: Clean Up Old Planning Session

**Input**:
```
Discussion Name: "Q3 2024 Product Planning"
```

**Output**:
```
Status: "Success"
```

**Result**: Planning discussion deleted

## Business Rules

1. **Permanent Deletion**: Cannot be undone
2. **Complete Removal**: Deletes all associated data:
   - Documents
   - Instructions
   - Conversation history
   - Metadata
3. **Name Reuse**: Discussion name becomes available for reuse after deletion
4. **No Partial Deletion**: Cannot delete individual documents or messages

## Limitations

1. **No Undo**: Deletion is permanent and irreversible
2. **No Archive**: Discussions are not archived, they are deleted
3. **No Partial Deletion**: Must delete entire discussion
4. **No Batch Deletion**: Can only delete one discussion at a time

## Best Practices

### 1. Verify Before Deleting

Double-check the discussion name before deletion:
```
Step 1: Verify discussion name is correct
Step 2: Confirm discussion is no longer needed
Step 3: Delete discussion
```

### 2. Export Important Data First

If you need to keep any information:
```
Step 1: Ask questions to extract needed information
Step 2: Save responses externally
Step 3: Delete discussion
```

### 3. Regular Cleanup

Establish a cleanup schedule:
- Delete completed support tickets
- Remove finished project discussions
- Clean up test discussions
- Archive important information before deletion

### 4. Use Descriptive Names

Descriptive names help identify which discussions to delete:
```
Good: "Support - Ticket #12345 - RESOLVED - 2024-10-30"
Poor: "Discussion 1"
```

### 5. Document Retention Policy

Establish policies for when to delete discussions:
- Support tickets: After resolution + 30 days
- Code reviews: After PR merge
- Planning sessions: After project completion
- Test discussions: Immediately after testing

## Common Use Cases

### 1. Completed Support Tickets
```
Scenario: Support ticket resolved
Action: Delete discussion after resolution
Benefit: Clean up workspace, free resources
Timing: After ticket closure + retention period
```

### 2. Finished Code Reviews
```
Scenario: Pull request merged
Action: Delete code review discussion
Benefit: Remove outdated code context
Timing: After PR merge
```

### 3. Completed Projects
```
Scenario: Project finished
Action: Delete planning discussions
Benefit: Workspace organization
Timing: After project completion
```

### 4. Test Discussions
```
Scenario: Testing extension functionality
Action: Delete test discussions
Benefit: Clean test environment
Timing: Immediately after testing
```

### 5. Outdated Information
```
Scenario: Discussion contains outdated information
Action: Delete and create new discussion
Benefit: Avoid confusion from old data
Timing: When information becomes obsolete
```

## Related Catalog Requests

- [Create Discussion](pages/CreateDiscussion.md) - Create new discussions
- [Add Documents to Discussion](pages/AddDocumentsToDiscussion.md) - Add documents
- [Add instructions to the Discussion](pages/AddInstructionsToTheDiscussion.md) - Add instructions
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Query discussion

## Technical Implementation

### Helper Class
- **Package**: `app.krista.extensions.catalog`
- **Class**: `DiscussionArea`
- **Method**: `deleteDiscussion(String discussionName)`

### Implementation Flow
1. Validate API key configuration
2. Validate discussion name provided
3. Check if discussion exists
4. Delete all associated data:
   - Document content
   - Instructions
   - Conversation history
   - Metadata
5. Remove discussion from storage
6. Return status

### Data Cleanup
- Removes all discussion data from storage
- Frees up resources
- Makes discussion name available for reuse

## Troubleshooting

### Issue: "Discussion not found"

**Cause**: Discussion doesn't exist or name doesn't match

**Solution**:
1. Verify discussion name spelling (case-sensitive)
2. Check if discussion was already deleted
3. List existing discussions to verify name

### Issue: "Discussion Name is required"

**Cause**: Discussion Name parameter is empty

**Solution**: Provide a non-empty discussion name

### Issue: Cannot delete discussion

**Cause**: System error or permission issue

**Solution**:
1. Check network connectivity
2. Verify API key is valid
3. Retry the request
4. Contact support if issue persists

### Issue: Deleted discussion still appears

**Cause**: Caching or synchronization delay

**Solution**:
1. Refresh your view
2. Wait a few moments
3. Verify deletion was successful
4. Retry deletion if needed

## Data Recovery

⚠️ **Important**: There is no way to recover a deleted discussion.

**Before Deletion**:
- Export any important information
- Save conversation history if needed
- Document key findings
- Archive documents externally

**After Deletion**:
- No recovery possible
- Must recreate discussion from scratch
- Must re-add all documents
- Must re-enter all instructions

## Security Considerations

### Data Privacy

Deleting discussions ensures:
- Sensitive data is removed
- Compliance with data retention policies
- Privacy regulations are met
- Storage is freed

### Best Practices

1. **Delete Sensitive Data**: Remove discussions containing sensitive information when no longer needed
2. **Compliance**: Follow organizational data retention policies
3. **Regular Audits**: Review and delete old discussions regularly
4. **Access Control**: Limit who can delete discussions

## See Also

- [Create Discussion](pages/CreateDiscussion.md) - Create new discussions
- [Add Documents to Discussion](pages/AddDocumentsToDiscussion.md) - Add documents
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Query discussion
- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure extension

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Claude API Docs: [https://docs.anthropic.com/](https://docs.anthropic.com/)

