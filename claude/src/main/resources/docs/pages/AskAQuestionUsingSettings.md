# Ask A Question Using Settings

## Overview

Ask a question with advanced configuration settings including temperature, top-k, top-p, and maximum tokens. This catalog request provides fine-grained control over Claude's response generation behavior.

## Request Details

- **Area**: Query
- **Type**: QUERY_SYSTEM
- **Retry Support**: ❌ No

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Query | Text | Yes | The question you want to ask Claude | "Explain quantum computing" |
| Context | Text | No | Additional context to help Claude provide a more accurate answer | "For a high school student" |
| Temperature | Number | No | Controls randomness (0.0 to 1.0). Higher = more creative | 0.7 |
| Top K | Number | No | Limits vocabulary to top K tokens | 40 |
| Top P | Number | No | Nucleus sampling threshold (0.0 to 1.0) | 0.9 |
| Max Tokens | Number | No | Maximum tokens in the response | 1024 |

### Parameter Details

#### Query
- **Purpose**: The main question or prompt
- **Format**: Plain text string
- **Required**: Yes

#### Context
- **Purpose**: Background information for the question
- **Format**: Plain text string
- **Optional**: Yes

#### Temperature
- **Purpose**: Controls randomness and creativity in responses
- **Range**: 0.0 to 1.0
- **Default**: 1.0
- **Low (0.0-0.3)**: More focused, deterministic responses
- **Medium (0.4-0.7)**: Balanced creativity and consistency
- **High (0.8-1.0)**: More creative, varied responses

#### Top K
- **Purpose**: Limits the model to consider only the top K most likely next tokens
- **Range**: Positive integer
- **Default**: Model default
- **Lower values**: More focused responses
- **Higher values**: More diverse responses

#### Top P
- **Purpose**: Nucleus sampling - considers tokens with cumulative probability up to P
- **Range**: 0.0 to 1.0
- **Default**: Model default
- **Lower values**: More focused responses
- **Higher values**: More diverse responses

#### Max Tokens
- **Purpose**: Maximum number of tokens in the response
- **Range**: Positive integer
- **Default**: Model default (typically 4096)
- **Note**: 1 token ≈ 4 characters or 0.75 words

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Response | Text | Claude's answer configured with the specified settings |

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| User Prompt required | "User prompt cannot be empty. Please provide a question or prompt to continue." | Provide a non-empty query |
| Temperature range | "Temperature must be between 0.0 and 1.0. Lower values (0.0-0.3) are more focused, higher values (0.8-1.0) are more creative." | Provide value between 0.0 and 1.0 |
| Top P range | "Top P must be between 0.0 and 1.0. This parameter controls response diversity through nucleus sampling." | Provide value between 0.0 and 1.0 |
| Max Tokens positive | "Max Tokens must be a positive number. This controls the maximum length of the response." | Provide positive number |
| Top K positive | "Top K must be a positive number. This parameter controls vocabulary diversity." | Provide positive number |

## Error Handling

### Input Errors (INPUT_ERROR)

#### API Key Not Configured

**Message**: "Claude API Key is not configured. Please add your API key in the extension configuration and try again."

**Resolution**:
1. Navigate to [Extension Configuration](pages/ExtensionConfiguration.md)
2. Add your Claude API key
3. Validate and save the configuration
4. Retry the request

#### User Prompt Empty

**Message**: "User prompt cannot be empty. Please provide a question or prompt to continue."

**Resolution**: Provide a non-empty user prompt

#### Temperature Out of Range

**Message**: "Temperature must be between 0.0 and 1.0. Lower values (0.0-0.3) are more focused, higher values (0.8-1.0) are more creative."

**Resolution**: Set temperature between 0.0 and 1.0

#### Top P Out of Range

**Message**: "Top P must be between 0.0 and 1.0. This parameter controls response diversity through nucleus sampling."

**Resolution**: Set Top P between 0.0 and 1.0

#### Top K Invalid

**Message**: "Top K must be a positive number. This parameter controls vocabulary diversity."

**Resolution**: Set Top K to a positive number (e.g., 10, 40, 50)

#### Max Tokens Invalid

**Message**: "Max Tokens must be a positive number. This controls the maximum length of the response."

**Resolution**: Set Max Tokens to a positive number (e.g., 1024, 2048, 4096)

### System Errors (SYSTEM_ERROR)

#### Authentication Errors

**Message**: "Authentication failed. Your Claude API key is invalid, expired, or missing."

**Resolution**:
1. Verify API key is correct
2. Generate new API key if needed
3. Update extension configuration

#### Token Limit Errors

**Message**: "Request exceeds Claude's token limit..."

**Resolution**:
1. Reduce input size
2. Lower the Max Tokens parameter
3. Use shorter prompts

#### Rate Limit Errors

**Message**: "Rate limit exceeded..."

**Resolution**:
1. Wait before retrying
2. Space out requests
3. Check Anthropic account limits

## Usage Examples

### Example 1: Creative Writing (High Temperature)

**Input**:
```
Query: "Write a short story about a robot"
Context: ""
Temperature: 0.9
Top K: 50
Top P: 0.95
Max Tokens: 500
```

**Output**:
```
Response: "In the year 2157, a small maintenance robot named Chip discovered something extraordinary in the abandoned subway tunnels beneath New Tokyo. Unlike his programmed routine of checking pipes and wiring, Chip found himself drawn to the faint sound of music echoing through the darkness..."
```

### Example 2: Factual Information (Low Temperature)

**Input**:
```
Query: "What is the capital of France?"
Context: ""
Temperature: 0.1
Top K: 10
Top P: 0.5
Max Tokens: 100
```

**Output**:
```
Response: "The capital of France is Paris. It is located in the north-central part of the country and is the most populous city in France with over 2 million residents in the city proper."
```

### Example 3: Technical Explanation (Balanced Settings)

**Input**:
```
Query: "Explain how a binary search tree works"
Context: "For a computer science student"
Temperature: 0.5
Top K: 40
Top P: 0.9
Max Tokens: 1024
```

**Output**:
```
Response: "A binary search tree (BST) is a data structure where each node has at most two children, arranged so that:
1. The left subtree contains only nodes with values less than the parent node
2. The right subtree contains only nodes with values greater than the parent node
3. Both left and right subtrees are also binary search trees

This structure enables efficient searching, insertion, and deletion operations..."
```

## Business Rules

1. **Parameter Interaction**: Temperature, Top K, and Top P work together to control response generation
2. **Token Limits**: Max Tokens cannot exceed model's maximum capacity
3. **Default Values**: Omitted parameters use Claude's default values
4. **Cost Impact**: Higher Max Tokens may increase API costs
5. **Response Quality**: Extreme parameter values may reduce response quality

## Limitations

1. **Token Limit**: Max Tokens cannot exceed model's maximum (typically 4096 for output)
2. **Parameter Ranges**: Temperature and Top P must be between 0.0 and 1.0
3. **No Streaming**: Responses are returned in full, not streamed
4. **Stateless**: Each request is independent

## Best Practices

### 1. Choose Temperature Based on Use Case

**Factual/Deterministic (0.0-0.3)**:
- Technical documentation
- Data extraction
- Factual Q&A
- Code generation

**Balanced (0.4-0.7)**:
- General conversation
- Explanations
- Summaries
- Analysis

**Creative (0.8-1.0)**:
- Creative writing
- Brainstorming
- Varied responses
- Storytelling

### 2. Set Appropriate Max Tokens

**Short Responses (100-500)**:
- Simple questions
- Definitions
- Quick answers

**Medium Responses (500-1500)**:
- Explanations
- Summaries
- Code examples

**Long Responses (1500-4096)**:
- Detailed analysis
- Long-form content
- Complex explanations

### 3. Use Top K and Top P Together

**Focused Responses**:
- Top K: 10-20
- Top P: 0.5-0.7

**Balanced Responses**:
- Top K: 30-50
- Top P: 0.8-0.9

**Diverse Responses**:
- Top K: 50+
- Top P: 0.9-1.0

### 4. Test and Iterate

Start with default values and adjust based on results:
1. Run with defaults
2. Adjust one parameter at a time
3. Compare results
4. Fine-tune for your use case

## Common Use Cases

### 1. Code Generation
```
Settings:
- Temperature: 0.2 (deterministic)
- Top K: 20 (focused)
- Top P: 0.7 (controlled)
- Max Tokens: 2048 (sufficient for code)

Result: Consistent, reliable code generation
```

### 2. Creative Content
```
Settings:
- Temperature: 0.9 (creative)
- Top K: 50 (diverse)
- Top P: 0.95 (varied)
- Max Tokens: 4096 (long-form)

Result: Unique, creative content
```

### 3. Data Extraction
```
Settings:
- Temperature: 0.0 (deterministic)
- Top K: 10 (very focused)
- Top P: 0.5 (controlled)
- Max Tokens: 500 (concise)

Result: Consistent, accurate extraction
```

### 4. Conversational AI
```
Settings:
- Temperature: 0.7 (natural)
- Top K: 40 (balanced)
- Top P: 0.9 (varied)
- Max Tokens: 1024 (conversational)

Result: Natural, engaging conversation
```

## Related Catalog Requests

- [Ask a question](pages/AskAQuestion.md) - Simpler question-answer without settings
- [Ask LLM](pages/AskLLM.md) - Structured JSON prompts
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Query within discussion
- [Create Discussion](pages/CreateDiscussion.md) - Multi-turn conversations

## Technical Implementation

### Helper Class
- **Package**: `app.krista.extensions.catalog`
- **Class**: `QueryArea`
- **Method**: `askAQuestionUsingSettings(String query, String context, Double temperature, Double topK, Double topP, Double maxTokens)`

### Implementation Flow
1. Validate API key configuration
2. Validate parameter ranges
3. Create Claude API client
4. Build request with custom settings
5. Send request to Claude API
6. Return response

### Parameter Validation
- Temperature: 0.0 ≤ value ≤ 1.0
- Top P: 0.0 ≤ value ≤ 1.0
- Top K: value > 0
- Max Tokens: value > 0

## Troubleshooting

### Issue: "User prompt cannot be empty"

**Cause**: User Prompt parameter is empty or contains only whitespace

**Solution**: Provide a non-empty question or prompt in the User Prompt field

### Issue: "Temperature must be between 0.0 and 1.0"

**Cause**: Temperature value outside valid range

**Solution**:
- Set temperature between 0.0 and 1.0
- Use 0.0-0.3 for focused, deterministic responses
- Use 0.4-0.7 for balanced responses
- Use 0.8-1.0 for creative, varied responses

### Issue: "Top P must be between 0.0 and 1.0"

**Cause**: Top P value outside valid range

**Solution**: Set Top P between 0.0 and 1.0 (e.g., 0.9 for balanced diversity)

### Issue: "Top K must be a positive number"

**Cause**: Top K is zero, negative, or not a number

**Solution**: Set Top K to a positive integer (e.g., 40 for balanced responses)

### Issue: "Max Tokens must be a positive number"

**Cause**: Max Tokens is zero, negative, or not a number

**Solution**: Set Max Tokens to a positive integer (e.g., 1024, 2048, or 4096)

### Issue: Response is too short

**Cause**: Max Tokens set too low

**Solution**:
- Increase Max Tokens parameter (try 2048 or 4096)
- Check if the response was cut off mid-sentence
- Ask for more detailed responses in your prompt

### Issue: Response is too random/inconsistent

**Cause**: Temperature too high

**Solution**:
- Lower temperature to 0.2-0.5 for more consistent responses
- Reduce Top P to 0.7-0.8 for more focused outputs
- Lower Top K to 20-30 for less diversity

### Issue: Response is too repetitive or boring

**Cause**: Temperature too low or Top K/Top P too restrictive

**Solution**:
- Increase temperature to 0.6-0.9 for more variety
- Increase Top P to 0.9-0.95 for more diverse responses
- Increase Top K to 50+ for broader vocabulary

## See Also

- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure the extension
- [Ask a question](pages/AskAQuestion.md) - Simpler alternative
- [Claude API Parameters](https://docs.anthropic.com/claude/reference/messages_post) - Official parameter documentation

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Claude API Docs: [https://docs.anthropic.com/](https://docs.anthropic.com/)

