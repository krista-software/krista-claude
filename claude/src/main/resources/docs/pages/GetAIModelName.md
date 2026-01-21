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

**Current Model**: `claude-3-5-sonnet-20241022`

This is the latest Claude 3.5 Sonnet model released on October 22, 2024, offering:
- Enhanced reasoning capabilities
- Improved code generation
- Better instruction following
- Extended context window (200,000 tokens)
- Multi-modal support (text and images)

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
Model Name: "claude-3-5-sonnet-20241022"
```

## Business Rules

1. **Fixed Model**: The extension uses a specific Claude model version
2. **No Selection**: Users cannot choose different models through this extension
3. **Version Updates**: Model version may change with extension updates
4. **Consistency**: All requests use the same model version

## Limitations

1. **Read-Only**: This request only retrieves the model name; it cannot change it
2. **No Model Selection**: The extension is configured to use a specific model
3. **Version Fixed**: Model version is determined by the extension implementation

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

Different Claude models have different capabilities:
- **Claude 3.5 Sonnet**: Best balance of intelligence and speed
- **Context Window**: 200,000 tokens
- **Multi-modal**: Supports text and images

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
1. Validate API key configuration
2. Return hardcoded model name constant
3. Format response in ExtensionResponse

### Model Constant
```java
private static final String MODEL_NAME = "claude-3-5-sonnet-20241022";
```

## Claude Model Information

### Claude 3.5 Sonnet (20241022)

**Release Date**: October 22, 2024

**Key Features**:
- ✅ Advanced reasoning and analysis
- ✅ Superior code generation
- ✅ Enhanced instruction following
- ✅ 200,000 token context window
- ✅ Multi-modal capabilities (text + images)
- ✅ Improved accuracy and reliability

**Best For**:
- Complex reasoning tasks
- Code generation and review
- Document analysis
- Multi-turn conversations
- Technical writing
- Data extraction

**Performance**:
- Speed: Fast (balanced)
- Intelligence: Very High
- Context: 200K tokens
- Cost: Moderate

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
- [Claude Models](https://docs.anthropic.com/claude/docs/models-overview) - Official model documentation

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Claude Models: [https://docs.anthropic.com/claude/docs/models-overview](https://docs.anthropic.com/claude/docs/models-overview)

