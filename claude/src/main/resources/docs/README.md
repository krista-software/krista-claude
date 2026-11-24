[comment]: <> (Home page)

# Claude LLM Extension

## Overview

The Claude LLM Extension enables seamless integration with Anthropic's Claude AI models, providing powerful natural language processing capabilities within the Krista platform. This extension allows you to leverage Claude's advanced language understanding and generation capabilities for various use cases including question answering, document analysis, multi-modal processing, and conversational AI.

## Key Features

✅ **Model Selection**: Choose the Claude model per connection — Claude Sonnet 5.5, Claude Opus 5.5, Claude Haiku 4.5, Claude Sonnet 4.6, or Claude Opus 4.8
✅ **Question Answering**: Ask questions with or without context to get intelligent responses
✅ **Discussion Management**: Create and manage multi-turn conversations with document context
✅ **Document Analysis**: Add documents to discussions for context-aware question answering
✅ **Multi-Modal Support**: Process and analyze Base64-encoded images with text queries
✅ **Advanced Settings**: Fine-tune model behavior with max tokens, and temperature, top-k, and top-p on Claude Sonnet 4.6 and Claude Haiku 4.5
✅ **Flexible Prompting**: Support for both user and system prompts for precise control
✅ **Model Information**: Query the current AI model being used
✅ **Automatic Retry Mechanism**: Built-in retry logic with exponential backoff for transient errors
✅ **Robust Error Handling**: Smart error detection and user-friendly error messages

## Quick Start Guide

### 1. Prerequisites
- Active Anthropic Claude account
- Valid Claude API key
- Krista platform access

### 2. Setup Steps
1. Create a Claude account and generate an API key (see [Claude Setup](pages/ClaudeSetup.md))
2. Configure the extension with your API key (see [Extension Configuration](pages/ExtensionConfiguration.md))
3. Validate your configuration
4. Start using catalog requests

### 3. First Request
Try the "Ask a question" catalog request to verify your setup:
- **Query**: "What is artificial intelligence?"
- **Context**: (optional) Provide relevant context
- **Result**: Receive an intelligent response from Claude

> **💡 Reliability Note**: The extension includes automatic retry logic that handles temporary API errors transparently. If Claude API experiences issues, your requests will be automatically retried up to 3 times with exponential backoff. Requests that time out while Claude is generating an answer, and responses without an answer (for example a declined request), are not retried. See [Error Handling Guide](pages/ErrorHandlingGuide.md) for details.

## Documentation Structure

### Getting Started
- [Extension Configuration](pages/ExtensionConfiguration.md) - Configure the Claude extension with your API key
- [Claude Setup](pages/ClaudeSetup.md) - Create a Claude account and generate API keys

### Query Operations
- [Ask a question](pages/AskAQuestion.md) - Ask questions with optional context
- [Ask LLM](pages/AskLLM.md) - Query Claude with structured JSON prompts
- [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) - Advanced querying with custom parameters
- [Get AI Model name](pages/GetAIModelName.md) - Retrieve the current AI model name

### Discussion Management
- [Create Discussion](pages/CreateDiscussion.md) - Create a new discussion session
- [Add Documents to Discussion](pages/AddDocumentsToDiscussion.md) - Add files to a discussion for context
- [Add instructions to the Discussion](pages/AddInstructionsToTheDiscussion.md) - Add custom instructions to guide responses
- [Ask a question from discussion](pages/AskAQuestionFromDiscussion.md) - Query within a discussion context
- [Delete Discussion](pages/DeleteDiscussion.md) - Remove a discussion and its associated data

### Multi-Modal Operations
- [Answer Question From Base 64 Encoded Images](pages/AnswerQuestionFromBase64EncodedImages.md) - Analyze images and answer questions

### Error Handling & Reliability
- [Error Handling Guide](pages/ErrorHandlingGuide.md) - Automatic retry mechanism and error handling

### Additional Resources
- [Release Notes](pages/releaseNotes.md) - Version history and updates

## Support & Resources

**Extension Version**: 1.2.1
**Krista API Version**: 1.0.125
**Global Catalog Version**: GC-TBD
**Claude Models**: Selectable per connection — `claude-sonnet-5-5`, `claude-opus-5-5`, `claude-haiku-4-5`, `claude-sonnet-4-6` (default), `claude-opus-4-8`

**Support Contact**:
📧 Email: support@krista.ai
📖 Documentation: This guide
🔗 Anthropic Claude API: [https://docs.anthropic.com/](https://docs.anthropic.com/)

---

We always welcome feedback. Please email us at support@krista.ai or contact your existing support channel.