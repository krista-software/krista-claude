# Release Notes for Claude LLM Extension
# Version 1.2.1

* Krista API Version: 1.0.125
* Global Catalog Version: 2026.9.5

### New Features

* **New models** — added `Claude Sonnet 5.5` (`claude-sonnet-5-5`) and `Claude Opus 5.5` (`claude-opus-5-5`) to the **Model** dropdown. They are listed first; `Claude Sonnet 4.6` remains the default when no model is selected.
* **Claude Sonnet 5 replaced by Claude Sonnet 5.5** — `Claude Sonnet 5` is no longer offered. Connections that previously selected it now use `Claude Sonnet 5.5` automatically (no reconfiguration needed), and **Get AI Model name** reports `Claude Sonnet 5.5` for them.

### Improvements

* Claude Sonnet 5.5 and Claude Opus 5.5 think before answering. For these models the extension now sends effort `medium`, and allows up to 16,000 output tokens by default (thinking counts toward this limit). Requests on `Claude Sonnet 4.6`, `Claude Haiku 4.5`, and `Claude Opus 4.8` keep their previous settings.
* `Temperature`, `Top K`, and `Top P` are omitted for `Claude Sonnet 5.5` and `Claude Opus 5.5`, which do not accept them; the request succeeds using the model's defaults.
* The extension now waits up to 180 seconds (previously 60) for Claude to finish a response, on every model, so long answers from detailed questions or large documents no longer time out.
* Requests that time out while Claude is generating a response are no longer retried. Previously each retry waited for, and was billed for, a full new response. Connection failures are still retried.
* Clearer errors when Claude returns no answer text: when Claude declines a request (the error includes the reason category), and when the Max Tokens limit is used up before an answer is written (increase Max Tokens or shorten the input). These are not retried.

### Resolved Bugs

* KE-3547 "Ask a question from discussion" (and the other query requests) failed with a `NullPointerException` when Claude's response began with a thinking block instead of text — seen with `Claude Sonnet 5`, and with `Claude Opus 5.5`. The extension now reads every text block in the response and ignores thinking blocks.

# Version 1.2.0

* Krista API Version: 1.0.125
* Global Catalog Version: GC-2025.12.2

### New Features

* **Model selection** — added a **Model** connection attribute (dropdown) so each connection can choose which Claude model to use: `Claude Sonnet 4.6` (default), `Claude Sonnet 5`, `Claude Haiku 4.5`, or `Claude Opus 4.8`. The selected model applies to every catalog request on that connection, and the connection test now validates the chosen model.
* **Backward compatible** — existing connections that have not selected a model continue to use `claude-sonnet-4-6`, so behavior is unchanged until a different model is explicitly chosen.
* **Get AI Model name** now returns the model actually selected for the connection instead of a fixed value.

### Improvements

* `Temperature`, `Top K`, and `Top P` are now sent only to models that accept them (`Claude Sonnet 4.6`, `Claude Haiku 4.5`). When `Claude Sonnet 5` or `Claude Opus 4.8` is selected, these parameters are automatically omitted so the request succeeds instead of being rejected by the Claude API.

# Version 1.1.9

* Krista API Version: 1.0.125
* Global Catalog Version: GC-2026.5.3

### Improvements

* Upgraded default AI model from `claude-sonnet-4-5-20250929` (Legacy) to `claude-sonnet-4-6` (Current) — 5x larger context window (1M tokens), knowledge cutoff extended to August 2025, and adaptive thinking support added at no additional cost
* Upgraded Apache Log4j (`log4j-core`, `log4j-api`, `log4j-slf4j-impl`) from `2.25.3` to `2.26.0` — resolves CVE-2026-34477, CVE-2026-34478, CVE-2026-34480
* Fixed Gradle 9 compatibility: moved `sourceCompatibility`/`targetCompatibility` into `java {}` block, removed locked `implementation` configuration override, added explicit `junit-platform-launcher` dependency

# Version 1.1.8

* Krista API Version: 1.0.120
* Global Catalog Version: GC-2026.4.1

### Resolved Bugs

* KE-3124 Claude extension "Get AI Model name" request now returns the proper model display name "Claude Sonnet 4.5" instead of the generic extension name "Claude"

# Version 1.1.7

* Krista API Version: 1.0.120
* Global Catalog Version: GC-2026.2.2

* KE-2944 Claude Extension Watch ticket improvement

# Version 1.1.6

* Krista API Version: 1.0.120
* Global Catalog Version: GC-2026.1.4

* KE-2868  Claude extension taking a long time to complete step "Add Documents into Discussion"

# Version 1.1.5

* Krista API Version: 1.0.120
* Global Catalog Version: GC-2026.1.2

### Feature

* KE-2822 Claude GC extension needs request "Add QnA to a Discussion" (or create Java 21 version of private "kelly-01")
# Version 1.1.2

* Krista API Version: 1.0.115
* Global Catalog Version: GC.2025.11.1

### Resolved Bugs

* KE-2094 Please add 'Ask a Question' to Claude LLM ext


### Known Issues
Not Available

