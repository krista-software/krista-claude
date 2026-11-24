# Get AI Model name

## Overview

Retrieves the name of the Claude AI model currently being used by the extension. This catalog request allows you to verify which version of Claude is processing your requests.

## Request Details

- **Area**: Query
- **Type**: QUERY_SYSTEM
- **Retry Support**: ❌ No

## Input Parameters

This catalog request does not require any input parameters.

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Model Name | Text | The name of the Claude AI model currently in use |

### Output Details

This request returns the **display name of the model selected** for this connection in the [Model](pages/ExtensionConfiguration.md#model) dropdown — one of:

- `Claude Sonnet 5.5`
- `Claude Opus 5.5`
- `Claude Haiku 4.5`
- `Claude Sonnet 4.6` (default)
- `Claude Opus 4.8`

A connection that previously selected `Claude Sonnet 5` returns `Claude Sonnet 5.5`, the model it now uses.

If the connection has not selected a model (for example, a connection configured before the Model option existed), this request returns **`Claude Sonnet 4.6`**, the default.

## Why Claude Sonnet 4.6 Is the Default

`claude-sonnet-4-6` is used when no model is selected so that connections configured before the **Model** option existed keep exactly the behavior they had (it was the extension's model before 1.2.0). It also accepts the `Temperature`, `Top K`, and `Top P` settings. Newer models — **Claude Sonnet 5.5** and **Claude Opus 5.5** — are available by selecting them in the [Model](pages/ExtensionConfiguration.md#model) dropdown; see [Claude Model Information](#claude-model-information) for a comparison.

## Validation Rules

This request does not have validation rules as it requires no input parameters.

## Error Handling

### Input Errors (INPUT_ERROR)

**Cause**: API Key is not configured

**Error Message**: "API Key is required to use this extension. Please configure the extension with a valid API Key."

**Resolution**:
1. Navigate to [Extension Configuration](pages/ExtensionConfiguration.md)
2. Add your Claude API key
3. Validate and save the configuration
4. Retry the request

### System Errors (SYSTEM_ERROR)

**Cause**: Unable to retrieve model information

**Resolution**:
1. Check network connectivity
2. Verify API key is valid
3. Retry the request

## Usage Examples

### Example 1: Get Current Model

**Input**: (No parameters required)

**Output**:
```
AI Model: "Claude Sonnet 4.6"
```

## Business Rules

1. **Reflects the selection**: Returns the model chosen in the connection's [Model](pages/ExtensionConfiguration.md#model) dropdown
2. **Default**: Returns `Claude Sonnet 4.6` when no model has been selected
3. **Consistency**: Every catalog request on the connection uses the selected model
4. **Changes with configuration**: The value changes when the connection's Model selection is updated

## Limitations

1. **Read-Only**: This request only retrieves the selected model name; it cannot change it — update the selection on the [Extension Configuration](pages/ExtensionConfiguration.md) page instead
2. **Connection-scoped**: The model applies to the whole connection, not to individual requests

## Best Practices

### 1. Verify Model Before Important Operations

Check the model version before running critical operations to ensure you're using the expected version.

```
Step 1: Get AI Model name
Step 2: Verify it's the expected version
Step 3: Proceed with your requests
```

### 2. Document Model Version

When documenting workflows or results, include the model version for reproducibility.

### 3. Monitor for Updates

Check the model version periodically to be aware of extension updates that may change the model.

### 4. Understand Model Capabilities

Capabilities differ by model — see [Claude Model Information](#claude-model-information). All selectable models support text, images, and PDF documents.

## Common Use Cases

### 1. Verification
```
Scenario: Verify which model is being used
Action: Call "Get AI Model name"
Result: Confirm model version
Use Case: Quality assurance, documentation
```

### 2. Troubleshooting
```
Scenario: Unexpected behavior in responses
Action: Check model version
Result: Verify if model change caused the issue
Use Case: Debugging, support tickets
```

### 3. Documentation
```
Scenario: Document a workflow or integration
Action: Include model version in documentation
Result: Reproducible results
Use Case: Technical documentation, training materials
```

### 4. Compliance
```
Scenario: Audit trail for AI usage
Action: Log model version with each operation
Result: Complete audit trail
Use Case: Compliance, governance
```

## Related Catalog Requests

- [Ask a question](pages/AskAQuestion.md) - Query the model
- [Ask LLM](pages/AskLLM.md) - Structured queries
- [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) - Advanced querying
- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure the extension

## Technical Implementation

### Helper Class
- **Package**: `app.krista.extensions.catalog`
- **Class**: `QueryArea`
- **Method**: `getAIModelName()`

### Implementation Flow
1. Read the connection's selected model attribute
2. Resolve it to the model's display name via `ModelResolver.getDisplayName(...)` (falling back to the default when unset)
3. Format the response in ExtensionResponse

### Model Resolution
```java
String modelDisplayName = ModelResolver.getDisplayName((String) attributes.get(MODEL));
```

## Claude Model Information

| Model | API model | Context window | Price (input / output per 1M tokens) | Thinks before answering | Temperature / Top K / Top P |
|-------|-----------|----------------|--------------------------------------|-------------------------|-----------------------------|
| Claude Sonnet 5.5 | `claude-sonnet-5-5` | 1M tokens | $2 / $10 | Yes (effort `medium`) | Ignored |
| Claude Opus 5.5 | `claude-opus-5-5` | 1M tokens | $4 / $20 | Yes (effort `medium`) | Ignored |
| Claude Haiku 4.5 | `claude-haiku-4-5` | 200K tokens | $1 / $5 | No | Applied |
| Claude Sonnet 4.6 (default) | `claude-sonnet-4-6` | 1M tokens | $3 / $15 | No | Applied |
| Claude Opus 4.8 | `claude-opus-4-8` | 1M tokens | $5 / $25 | No | Ignored |

**Notes**:
- **Thinking**: Claude Sonnet 5.5 and Claude Opus 5.5 reason before answering. This improves answers on complex questions, but the responses take longer and the thinking is billed as output tokens. The extension sends effort `medium` for these models and allows 16,000 output tokens by default (4,096 for the other models).
- **Tokens**: Claude Sonnet 5.5 and Claude Opus 5.5 use a newer tokenizer that produces roughly 30% more tokens than Claude Sonnet 4.6 for the same text, so compare cost per request rather than per token.
- **Choosing a model**: Claude Haiku 4.5 is the fastest and lowest-cost option; Claude Sonnet 5.5 is the current Sonnet; Claude Opus 5.5 is the most capable option in the list.

Prices are Anthropic's published API rates; see [Anthropic pricing](https://www.anthropic.com/pricing) for current values.

## Troubleshooting

### Issue: "API Key is required"

**Cause**: Extension not configured

**Solution**:
1. Go to [Extension Configuration](pages/ExtensionConfiguration.md)
2. Add your Claude API key
3. Validate and save
4. Retry the request

### Issue: Model name is different than expected

**Cause**: Extension has been updated

**Solution**:
1. Check [Release Notes](pages/releaseNotes.md) for updates
2. Review new model capabilities
3. Test your workflows with the new model
4. Update documentation if needed

## See Also

- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure the extension
- [Claude Setup](pages/ClaudeSetup.md) - Create API key
- [Ask a question](pages/AskAQuestion.md) - Use the model
- [Release Notes](pages/releaseNotes.md) - Version history
- [Claude Models](https://docs.anthropic.com/en/docs/about-claude/models/overview) - Official model documentation

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Claude Models: [https://docs.anthropic.com/en/docs/about-claude/models/overview](https://docs.anthropic.com/en/docs/about-claude/models/overview)
