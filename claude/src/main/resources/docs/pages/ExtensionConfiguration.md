# Extension Configuration

## Overview

This guide explains how to configure the Claude LLM Extension in the Krista platform. Proper configuration is essential
for the extension to communicate with Anthropic's Claude API and process your requests.

## Configuration Parameters

| Parameter | Type           | Required | Description                                      | Example            |
|-----------|----------------|----------|--------------------------------------------------|--------------------|
| API Key   | Text (Secured) | Yes      | Your Anthropic Claude API key for authentication | "sk-ant-api03-..." |
| Model     | Pick One       | Yes      | The Claude model this connection sends requests to | "Claude Sonnet 4.6" |

### Parameter Details

#### API Key

- **Purpose**: Authenticates your requests to the Claude API
- **Format**: String starting with "sk-ant-api03-"
- **Security**: Stored securely and encrypted in Krista
- **Validation**: Verified during attribute validation
- **Where to get it**: See [Claude Setup](pages/ClaudeSetup.md) for instructions

#### Model

- **Purpose**: Selects which Claude model every catalog request on this connection uses
- **Type**: Single-select dropdown
- **Available options**:

  | Display name | API model | Notes |
  |--------------|-----------|-------|
  | Claude Sonnet 5.5 | `claude-sonnet-5-5` | Newest Sonnet — strong quality for everyday and agentic work at Sonnet cost. Thinks before answering. |
  | Claude Opus 5.5 | `claude-opus-5-5` | Newest Opus — most capable option in this list. Thinks before answering. |
  | Claude Haiku 4.5 | `claude-haiku-4-5` | Fastest and most cost-effective; supports temperature/top&nbsp;K/top&nbsp;P. |
  | Claude Sonnet 4.6 | `claude-sonnet-4-6` | **Default.** Balanced quality and cost; supports the temperature/top&nbsp;K/top&nbsp;P settings. |
  | Claude Opus 4.8 | `claude-opus-4-8` | Previous-generation Opus. |

  The newest models are listed first. When no model is selected, the extension uses **Claude Sonnet 4.6**.

  > **Claude Sonnet 5** is no longer offered. Connections that previously selected it now use **Claude Sonnet 5.5** automatically.

- **Default**: When no model is selected (including connections configured before this option existed), the extension uses **Claude Sonnet 4.6**.
- **Validation**: A connection test is run against the selected model during attribute validation.
- **Model comparison**: See [Claude Model Information](pages/GetAIModelName.md#claude-model-information) for context window, pricing, and capabilities.

> **ℹ️ Models that think (Claude Sonnet 5.5, Claude Opus 5.5)**: these models reason before answering, which improves answers on complex questions but makes responses slower and uses more output tokens (thinking is billed as output). For these models the extension sends effort `medium`, allows up to 16,000 output tokens by default,. The other models keep 4,096 output tokens. Every model waits up to 180 seconds for a response.

> **⚠️ Note on Temperature / Top&nbsp;K / Top&nbsp;P**: The [Ask A Question Using Settings](pages/AskAQuestionUsingSettings.md) and [Answer Question From Base 64 Encoded Images](pages/AnswerQuestionFromBase64EncodedImages.md) requests expose `Temperature`, `Top K`, and `Top P`. These parameters are only accepted by **Claude Sonnet 4.6** and **Claude Haiku 4.5**. When **Claude Sonnet 5.5**, **Claude Opus 5.5**, or **Claude Opus 4.8** is selected, the extension automatically ignores those parameters (the request still succeeds using the model's defaults).

## Step-by-Step Setup

### Step 1: Locate the Claude Extension

1. Navigate to **Catalog** → **Krista** → **LLMs** → **Extensions** → **Claude**
2. The Claude extension card will appear in the catalog

![Claude Extension in Catalog](../_media/ExtensionConfiguration_catalog_claude.png)

### Step 2: Add Extension to Workspace

1. Click on the Claude extension card
2. Click **Add to Workspace** button
3. The extension configuration page will open

### Step 3: Enter API Key

1. In the **API Key** field, paste your Claude API key
2. The API key should start with "sk-ant-api03-"
3. Ensure there are no extra spaces or characters

![Extension Setup Page](../_media/ExtensionConfiguration_setup_page.png)

> **⚠️ Security Note**: The API key is a sensitive credential. Never share it publicly or commit it to version control.

4. In the **Model** dropdown, choose the Claude model this connection should use (see the [Model](#model) options above). If left unchanged, **Claude Sonnet 4.6** is used.

### Step 4: Validate Configuration

1. Click the **Validate Attributes** button
2. A confirmation dialog will appear

![Validate Changes Alert](../_media/ExtensionConfiguration_validate_changes_alert.png)

3. Click **Yes** to proceed with validation
4. Wait for the validation to complete

### Step 5: Save Changes

1. After successful validation, a success message will appear

![Save Changes Success](../_media/ExtensionConfiguration_save_changes.png)

2. Click **Save** to persist your configuration
3. The extension is now ready to use

## Configuration Validation

The extension validates your configuration by:

1. **API Key Format Check**: Ensures the API key follows the expected format
2. **API Connectivity Test**: Attempts to connect to the Claude API
3. **Authentication Verification**: Verifies the API key is valid and active

### Validation Success

- ✅ Green checkmark appears
- ✅ Success message displayed
- ✅ Extension is ready to use

### Validation Failure

- ❌ Error message displayed
- ❌ Common causes:
    - Invalid API key format
    - Expired or revoked API key
    - Network connectivity issues
    - Insufficient API permissions

## Security Considerations

### Best Practices

1. **API Key Protection**
    - Never share your API key publicly
    - Don't commit API keys to version control
    - Rotate API keys periodically
    - Use separate API keys for different environments

2. **Access Control**
    - Limit who can configure the extension
    - Use Krista's role-based access control
    - Monitor API key usage in Anthropic console

3. **Secure Storage**
    - API keys are encrypted at rest in Krista
    - Keys are never logged or exposed in responses
    - Secure transmission over HTTPS

### API Key Rotation

To rotate your API key:

1. Generate a new API key in Anthropic console (see [Claude Setup](pages/ClaudeSetup.md))
2. Update the API Key field in extension configuration
3. Validate the new configuration
4. Save changes
5. Revoke the old API key in Anthropic console

## Troubleshooting

### Issue: "API Key is required"

**Cause**: The API Key field is empty or contains only whitespace

**Resolution**:

1. Ensure you've pasted a valid API key
2. Check for extra spaces before or after the key
3. Verify the key starts with "sk-ant-api03-"

### Issue: "Invalid API Key"

**Cause**: The API key format is incorrect or the key is invalid

**Resolution**:

1. Verify you copied the complete API key from Anthropic console
2. Generate a new API key if the current one is expired
3. Check that the API key hasn't been revoked
4. Ensure your Anthropic account is active

### Issue: "Connection Failed"

**Cause**: Unable to connect to Claude API

**Resolution**:

1. Check your network connectivity
2. Verify firewall settings allow outbound HTTPS connections
3. Confirm Anthropic API status at [https://status.anthropic.com/](https://status.anthropic.com/)
4. Try again after a few minutes

### Issue: "Validation Timeout"

**Cause**: Validation request took too long to complete

**Resolution**:

1. Check your internet connection speed
2. Retry validation
3. Contact support if issue persists

## Configuration Updates

### When to Update Configuration

- API key has been rotated
- API key has been compromised
- Switching to a different Anthropic account
- Troubleshooting connectivity issues

### How to Update Configuration

1. Navigate to the extension in your workspace
2. Click the **Configure** button
3. Update the API Key field
4. Click **Validate Attributes**
5. Save changes after successful validation

## Next Steps

After successful configuration:

1. ✅ **Test the Extension**: Try the [Ask a question](pages/AskAQuestion.md) catalog request
2. ✅ **Explore Catalog Requests**: Review available [Query Operations](pages/AskLLM.md)
3. ✅ **Create Discussions**: Learn about [Discussion Management](pages/CreateDiscussion.md)
4. ✅ **Try Multi-Modal**: Experiment with [Image Analysis](pages/AnswerQuestionFromBase64EncodedImages.md)

## See Also

- [Claude Setup](pages/ClaudeSetup.md) - How to create a Claude account and generate API keys
- [Ask a question](pages/AskAQuestion.md) - Your first catalog request
- [Release Notes](pages/releaseNotes.md) - Version history and updates

---

**Need Help?**  
📧 Email: support@krista.ai  
📖 Anthropic Documentation: [https://docs.anthropic.com/](https://docs.anthropic.com/)

