# Answer Question From Base 64 Encoded Images

## Overview

Analyzes Base64-encoded images and answers questions about their content. This multi-modal catalog request leverages Claude's vision capabilities to understand and describe images, extract text, identify objects, and answer specific questions about visual content.

## Request Details

- **Area**: MultiModal
- **Type**: QUERY_SYSTEM
- **Retry Support**: ❌ No

## Input Parameters

| Parameter Name | Type | Required | Description | Example |
|----------------|------|----------|-------------|---------|
| Base64 Encoded Images | List of { File Name: Text, Base 64 Encoded Image String: Text } | Yes | One or more images, each with a file name and its Base64-encoded data | `[{ "File Name": "chart.png", "Base 64 Encoded Image String": "data:image/png;base64,iVBORw0KGgo..." }]` |
| Question | Text | Yes | The question to ask about the image(s) | "What objects are in this image?" |
| Context | Text | No | Additional context sent before the images | "These are screenshots of a sales dashboard" |
| Temperature | Number | No | Controls randomness (0.0 to 1.0) | 0.2 |
| Top K | Number | No | Limits vocabulary to the top K tokens | 40 |
| Top P | Number | No | Nucleus sampling threshold (0.0 to 1.0) | 0.9 |
| Max Tokens | Number | No | Maximum tokens in the response | 1024 |

> **⚠️ Model support**: `Temperature`, `Top K`, and `Top P` are applied only when the connection uses **Claude Sonnet 4.6** or **Claude Haiku 4.5**; for **Claude Sonnet 5.5**, **Claude Opus 5.5**, and **Claude Opus 4.8** they are ignored. When both Temperature and Top P are provided, only Temperature is sent. `Max Tokens` defaults to 4,096 (16,000 for Claude Sonnet 5.5 and Claude Opus 5.5, whose thinking counts toward the limit). See [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md#parameter-details) for parameter guidance.

### Parameter Details

#### Question
- **Purpose**: The question or instruction about the image(s)
- **Format**: Plain text string
- **Examples**:
  - "What is shown in this image?"
  - "Extract all text from this image"
  - "Describe the layout of this diagram"
  - "What colors are present?"

#### Base64 Encoded Images
- **Purpose**: The images to analyze, each with a `File Name` and a `Base 64 Encoded Image String`
- **Format**: Base64 string, with or without a data URI prefix (the prefix is stripped; the image type is detected from the data)
- **Supported Formats**: PNG, JPEG, GIF, WebP
- **Multiple Images**: Provide one list entry per image; each is labelled "Image 1: <file name>", "Image 2: ..." in the request
- **Size Limits**: Subject to Claude API limits (typically 5MB per image)
- **Data URI Format**: `data:image/[format];base64,[encoded-data]`

**Example Base64 Format**:
```
data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAUA...
```

## Output Parameters

| Parameter Name | Type | Description |
|----------------|------|-------------|
| Answer | Text | Claude's answer about the image(s) based on the question |

## Validation Rules

| Validation | Error Message | Resolution |
|------------|---------------|------------|
| Query required | "Query is required" | Provide a question |
| Images required | "Images are required" | Provide Base64-encoded image data |
| Valid Base64 format | "Invalid image format" | Ensure proper Base64 encoding |

## Error Handling

### Input Errors (INPUT_ERROR)

#### API Key Not Configured

**Message**: "Claude API Key is not configured. Please add your API key in the extension configuration and try again."

**Resolution**:
1. Navigate to [Extension Configuration](pages/ExtensionConfiguration.md)
2. Add your Claude API key
3. Validate and save the configuration
4. Retry the request

#### Invalid Image Data

**Message**: "Invalid image data detected. Please ensure all images are properly Base64-encoded and in supported formats (PNG, JPEG, GIF, WebP)."

**Resolution**:
1. Verify images are properly Base64-encoded
2. Ensure images are in supported formats:
   - PNG (.png)
   - JPEG (.jpg, .jpeg)
   - GIF (.gif)
   - WebP (.webp)
3. Check that Base64 string doesn't include data URI prefix (remove `data:image/png;base64,` if present)
4. Validate Base64 encoding using online validators
5. Ensure images are not corrupted

#### Query Required

**Message**: "Query is required"

**Resolution**: Provide a non-empty question about the images

#### Images Required

**Message**: "Images are required"

**Resolution**: Provide at least one Base64-encoded image

### System Errors (SYSTEM_ERROR)

#### Token Limit Errors

**Message**: "Request exceeds Claude's token limit. Try using smaller images or reducing the number of images."

**Resolution**:
1. Reduce image file sizes (compress images before encoding)
2. Reduce number of images in a single request
3. Use lower resolution images
4. Split analysis across multiple requests
5. Crop images to show only relevant portions

#### Authentication Errors

**Message**: "Authentication failed. Your Claude API key is invalid, expired, or missing..."

**Resolution**:
1. Verify API key is correct and complete
2. Generate new API key if needed (see [Claude Setup](pages/ClaudeSetup.md))
3. Update extension configuration

#### Rate Limit Errors

**Message**: "Rate limit exceeded. Please wait a few moments before trying again."

**Resolution**:
1. Wait 30-60 seconds before retrying
2. Space out image analysis requests
3. Check Anthropic account limits
4. Consider upgrading your plan for higher limits

#### Network Errors

**Message**: Network or connection-related errors

**Resolution**:
1. Check your internet connection
2. Verify firewall allows access to api.anthropic.com
3. Check Claude API status
4. Retry after a few moments

### Response Errors (Not Retried)

These occur when the Claude API accepts the request but returns no answer. See the [Error Handling Guide](pages/ErrorHandlingGuide.md#response-errors-not-retried) for details.

| Error | Cause | Resolution |
|-------|-------|------------|
| "Claude declined to respond to this request (stop_reason: refusal, category: ...)" | Claude's safety policy declined the request | Rephrase the request, or select a different model |
| "Claude reached the max tokens limit before writing an answer ..." | Claude Sonnet 5.5 / Claude Opus 5.5 used the whole token limit on thinking | Increase Max Tokens (or leave it empty for the model default), or shorten the input |
| Timeout | The answer was not complete within 180 seconds | Ask a shorter or more focused question, or reduce the input size |

## Usage Examples

### Example 1: Describe Image Content

**Input**:
```
Question: "What is shown in this image?"
Base64 Encoded Images: [{ File Name: "image-1", Base 64 Encoded Image String: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA..." }] (screenshot of a dashboard)
```

**Output**:
```
Answer: "This image shows a business analytics dashboard with several key components:
- A line graph showing revenue trends over 6 months
- Three KPI cards displaying: Total Revenue ($125K), Active Users (1,234), and Conversion Rate (3.2%)
- A pie chart breaking down revenue by product category
- A data table listing top-performing products
The dashboard uses a blue and white color scheme with clear data visualization."
```

### Example 2: Extract Text from Image

**Input**:
```
Question: "Extract all text from this image"
Base64 Encoded Images: [{ File Name: "image-1", Base 64 Encoded Image String: "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAA..." }] (photo of a document)
```

**Output**:
```
Answer: "The text in the image reads:

INVOICE #12345
Date: October 30, 2024

Bill To:
Acme Corporation
123 Main Street
New York, NY 10001

Items:
1. Software License - $500.00
2. Support Services - $200.00

Total: $700.00

Payment Due: November 30, 2024"
```

### Example 3: Analyze Diagram

**Input**:
```
Question: "Explain the architecture shown in this diagram"
Base64 Encoded Images: [{ File Name: "image-1", Base 64 Encoded Image String: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAA..." }] (system architecture diagram)
```

**Output**:
```
Answer: "This diagram shows a three-tier web application architecture:

1. Frontend Layer:
   - React web application
   - Mobile apps (iOS/Android)
   
2. Backend Layer:
   - API Gateway for routing
   - Microservices: Auth Service, User Service, Payment Service
   - Load balancer for distribution
   
3. Data Layer:
   - PostgreSQL database for transactional data
   - Redis cache for session management
   - S3 for file storage

The components communicate via REST APIs, with the API Gateway handling authentication and routing to appropriate microservices."
```

## Business Rules

1. **Image Format Support**: PNG, JPEG, GIF, WebP
2. **Size Limits**: Images must be within API size limits (~5MB per image)
3. **Base64 Encoding**: Images must be properly Base64-encoded
4. **Multiple Images**: Can analyze multiple images in one request
5. **Vision Capabilities**: Leverages Claude's vision model capabilities

## Limitations

1. **Image Size**: Maximum ~5MB per image
2. **Image Quality**: Very low-resolution images may not be analyzed accurately
3. **No Video**: Only static images supported, not videos
4. **OCR Accuracy**: Text extraction accuracy depends on image quality
5. **Color Accuracy**: Color descriptions may vary
6. **No Image Generation**: Can only analyze images, not create them

## Best Practices

### 1. Use High-Quality Images

**Good**:
- Clear, high-resolution images
- Good lighting and contrast
- Readable text

**Avoid**:
- Blurry or pixelated images
- Poor lighting
- Very small text

### 2. Ask Specific Questions

**Good Questions**:
- "What text is visible in the top-left corner?"
- "How many people are in this image?"
- "What is the color of the car?"

**Poor Questions**:
- "Tell me everything"
- "What do you see?"

### 3. Proper Base64 Encoding

Ensure images are correctly encoded:
```javascript
// JavaScript example
const base64Image = `data:image/png;base64,${btoa(imageData)}`;
```

```python
# Python example
import base64
with open('image.png', 'rb') as f:
    base64_image = f"data:image/png;base64,{base64.b64encode(f.read()).decode()}"
```

### 4. Optimize Image Size

Before encoding:
- Resize large images
- Compress if possible
- Use appropriate format (JPEG for photos, PNG for diagrams)

### 5. Multiple Images

When analyzing multiple images:
- Reference specific images in your query ("In the first image...")
- Ask comparative questions ("How do these two images differ?")

## Common Use Cases

### 1. Document OCR
```
Scenario: Extract text from scanned documents
Question: "Extract all text from this document"
Image: Scanned invoice, receipt, or form
Result: Structured text extraction
```

### 2. Image Description
```
Scenario: Generate alt text for accessibility
Question: "Describe this image for visually impaired users"
Image: Website images, photos
Result: Detailed image descriptions
```

### 3. Diagram Analysis
```
Scenario: Understand technical diagrams
Question: "Explain the workflow shown in this diagram"
Image: Flowcharts, architecture diagrams
Result: Step-by-step explanation
```

### 4. Data Extraction
```
Scenario: Extract data from charts and graphs
Question: "What are the values shown in this bar chart?"
Image: Charts, graphs, infographics
Result: Numerical data extraction
```

### 5. Visual Inspection
```
Scenario: Identify objects or issues
Question: "Are there any defects visible in this product image?"
Image: Product photos, inspection images
Result: Quality assessment
```

### 6. Screenshot Analysis
```
Scenario: Analyze UI/UX
Question: "What UI elements are present in this screenshot?"
Image: Application screenshots
Result: UI component identification
```

## Related Catalog Requests

- [Ask a question](pages/AskAQuestion.md) - Text-only questions
- [Ask LLM](pages/AskLLM.md) - Structured queries
- [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) - Advanced text queries
- [Create Discussion](pages/CreateDiscussion.md) - Multi-turn conversations

## Technical Implementation

### Helper Class
- **Package**: `app.krista.extensions.catalog`
- **Class**: `MultiModalArea`
- **Method**: `answerQuestionFromBase64EncodedImages(List<Map<String, Object>> base64EncodedImages, String question, String context, Double temperature, Double topK, Double topP, Double maxTokens)`

### Implementation Flow
1. Validate API key configuration
2. Create a Claude API client for the connection's selected model
3. Build a multi-modal request: optional context, then each image with its file name, then the question
4. Apply the model's settings (Max Tokens; Temperature / Top K / Top P only for models that accept them)
5. Send the request to the Claude API
6. Return the answer text

### Image Processing
- Decodes Base64 data
- Validates image format
- Sends to Claude vision API
- Handles multiple images

## Troubleshooting

### Issue: "Claude API Key is not configured"

**Cause**: Extension not configured with API key

**Solution**:
1. Go to [Extension Configuration](pages/ExtensionConfiguration.md)
2. Add your Claude API key
3. Validate and save the configuration
4. Retry the request

### Issue: "Images are required"

**Cause**: Images parameter is empty or null

**Solution**:
1. Provide at least one Base64-encoded image
2. Ensure the images parameter is not empty
3. Verify the Base64 string is not null

### Issue: "Invalid image data detected"

**Cause**: Image data is not properly Base64-encoded or format is unsupported

**Solution**:
1. Verify Base64 encoding is correct (use online validators)
2. Remove data URI prefix if present (e.g., `data:image/png;base64,`)
3. Ensure image format is supported:
   - ✅ PNG (.png)
   - ✅ JPEG (.jpg, .jpeg)
   - ✅ GIF (.gif)
   - ✅ WebP (.webp)
   - ❌ BMP, TIFF, SVG (not supported)
4. Test encoding with a simple image first
5. Check that the image file is not corrupted

### Issue: "Request exceeds Claude's token limit"

**Cause**: Images are too large or too many images

**Solution**:
1. Compress images before encoding (reduce file size)
2. Reduce image dimensions (e.g., 1024x1024 instead of 4096x4096)
3. Reduce number of images per request (try 1-3 images max)
4. Convert to JPEG format for photos (more efficient than PNG)
5. Crop images to show only relevant portions
6. Split analysis across multiple requests

### Issue: "Authentication failed"

**Cause**: API key is invalid, expired, or revoked

**Solution**:
1. Verify API key is correct and complete
2. Check if key has been revoked in [Anthropic Console](https://console.anthropic.com/)
3. Generate a new API key (see [Claude Setup](pages/ClaudeSetup.md))
4. Update extension configuration with new key

### Issue: Poor text extraction accuracy

**Cause**: Low image quality or unclear text

**Solution**:
1. Use higher resolution images (at least 300 DPI for text)
2. Ensure good contrast between text and background
3. Avoid skewed or rotated text (straighten images first)
4. Use clear, readable fonts
5. Ensure text is not blurry or pixelated
6. Ask Claude to "extract all visible text" explicitly

### Issue: Poor object detection accuracy

**Cause**: Image quality or unclear objects

**Solution**:
1. Use well-lit, clear images
2. Ensure objects are in focus
3. Provide multiple angles if needed
4. Ask specific questions about what you want to detect
5. Mention colors, shapes, or other distinguishing features

### Issue: Response doesn't answer question

**Cause**: Question too vague or image doesn't contain relevant information

**Solution**:
1. Ask more specific questions (e.g., "What is the text in the top-left corner?" instead of "What's in this image?")
2. Verify image contains the information you're asking about
3. Provide clearer, higher-quality images
4. Break complex questions into simpler parts
5. Explicitly mention what you want Claude to focus on

### Issue: "Rate limit exceeded"

**Cause**: Too many image analysis requests in short time

**Solution**:
1. Wait 30-60 seconds before retrying
2. Space out image analysis requests (they consume more tokens)
3. Check your Anthropic account usage limits
4. Consider upgrading your plan for higher limits

## See Also

- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure the extension
- [Ask a question](pages/AskAQuestion.md) - Text-only alternative
- [Claude Vision](https://docs.anthropic.com/claude/docs/vision) - Official vision documentation
- [Base64 Encoding](https://developer.mozilla.org/en-US/docs/Glossary/Base64) - Base64 reference

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Claude Vision Docs: [https://docs.anthropic.com/claude/docs/vision](https://docs.anthropic.com/claude/docs/vision)

