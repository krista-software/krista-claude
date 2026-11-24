# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

The **Claude** extension for the Krista Global Catalog: a Java 21 plugin that exposes Anthropic's Messages API (`https://api.anthropic.com/v1/messages`) as Krista catalog requests. This directory is one extension inside the `krista-global-catalog` monorepo; each release branch (`release/<extension>`, here `release/claude`) carries one extension. PRs target `develop-1.0`.

## Commands

There is no Gradle wrapper checked in; use a locally installed `gradle` (the build is Gradle 9 compatible). Dependencies resolve from `mavenLocal()`, Krista's Artifactory (`packages.cicd.in.antbrains.com`), then Maven Central — the `app.krista:*` and `com.kristasoft.common:*` artifacts need Artifactory access.

```bash
gradle build                     # compile, test, fat jar
gradle test                      # JUnit 5; jacocoTestReport runs automatically after
gradle test --tests 'app.krista.extensions.model.ClaudeModelTest'
gradle test --tests '*ClaudeApiClientMockServerTest.someMethodName'
gradle jar                       # build/libs/Claude-<version>.jar (fat jar of runtimeClasspath)
gradle sonar                     # depends on jacocoTestReport (XML at build/reports/jacoco/test/)
```

`release.properties` is **generated** (and git-ignored) by `generateReleaseProperties`, which regex-parses `@Extension(name, version)` in `ClaudeExtension.java` and `@Domain(name, ecosystemName)` in `catalog/DiscussionArea.java`. The jar name/version come from that file, so the version lives only in the `@Extension` annotation — bump it there, and keep those annotations on the same line-shape the parser expects (`key = "value"`, closing `)`).

## Architecture

Annotation-driven Krista SDK (`app.krista:krista-apis` + `extension-impl-anno-processors`), wired with HK2 DI (`@Inject`, `@Named`, `@Service`).

- **`ClaudeExtension`** — the `@Extension` entry point. Declares the connection attributes (`API Key` secured text, `Model` pick-one dropdown), the docs static resource/change log, and `@InvokerRequest` hooks: `TEST_CONNECTION`, `VALIDATE_ATTRIBUTES` (both call `ClaudeApiClient.testConnection()` with the chosen model), and `CUSTOM_TABS` (Documentation tab).
- **`catalog/*Area`** — each class is a `@Domain` ("LLMs" / Krista ecosystem) whose `@CatalogRequest` methods are the user-facing operations: `QueryArea` (Ask a question, Ask LLM, Ask A Question Using Settings, Get AI Model name, Ask a question from discussion), `DiscussionArea` (create/delete discussion, add documents/instructions/QnA), `MultiModalArea` (base64 images). Areas read connection attributes from the injected `@Named("self") Invoker`, build a fresh `ClaudeApiClient` per call, and always return an `ExtensionResponse` — exceptions go through `ExtensionUtils.handleExceptionResponse` (SYSTEM_ERROR + `InformAPersonAction` remediation); config/validation problems use `createErrorResponse` with `INPUT_ERROR` and messages from `Constants`.
- **Catalog request `id`s and `@Field` names are the public contract** with Krista — the `Map.of("Answer", ...)`-style output keys must match the output `@Field` names on the method. Don't rename or regenerate ids.
- **`client/ClaudeApiClient`** — created with `ClaudeApiClient.forSelectedModel(apiKey, dropdownValue)` (or the builder `ClaudeApiClient.create().apiKey(..).model(..).build()`), OkHttp + Jackson. Sends `anthropic-version: 2023-06-01` and `anthropic-beta: pdfs-2024-09-25`. Methods: `query`, `queryWithContext`, `queryWithSettings`, `queryWithDocuments` (PDF/doc Q&A with discussion history), `queryWithImages`. Callers create it with `ClaudeApiClient.forSelectedModel(apiKey, dropdownValue)`. All calls run through `RetryHelper` (3 attempts, exponential backoff 1s→30s); retryability is decided by **matching the exception message text** produced by the client's status-code handler (429/5xx/timeouts retry; 400/401/403/token-limit don't) — changing those error messages can change retry behavior. A shared static `OkHttpClient` is reused (per-model read-timeout variants via `newBuilder()`) unless custom timeouts are set.
- **`model/ClaudeModel`** — enum and single source of truth for models. The dropdown stores *display names*; `ClaudeModel.fromSelection` maps them to a model (blank/unknown → `DEFAULT` = Sonnet 4.6, preserving pre-1.2.0 connections; legacy "Claude Sonnet 5" → Sonnet 5.5). Each entry carries everything model-specific: `supportsSampling` (temperature/top_k/top_p — newer models 400 on them), `effort` (`output_config.effort`, set for the models that think by default), `defaultMaxTokens` (thinking counts toward it) and `readTimeoutSeconds`. `ClaudeApiClient.applyModelSettings` is the only place these are applied — every request builder calls it, so no other code branches on a model ID. `util/ModelResolver` is just a string-based wrapper over it. Adding a model: `Constants` display-name/ID, one enum entry, and the `@Field.PickOne` value in `ClaudeExtension` (`ClaudeModelTest` fails if the dropdown and enum drift), plus docs and release notes.
- **`DiscussionHandler`** — static in-memory `HashMap<String, Discussion>` keyed by `session_<uuid>`. Discussions (documents as `DocumentSet` bytes, instructions, Q&A history) live only in process memory and are lost on restart. `service/QnAService` passes a discussion's documents, instructions and messages plus the query to `queryWithDocuments`. It doesn't record history itself; the calling areas append the user/assistant turn via `DiscussionHandler.addMessage` ("Ask a question from discussion" only when the answer is non-blank; "Add QnA to the Discussion" also records a turn).
- **`client/KristaMediaClient` / `util/KristaMediaClientUtil`** — download Krista `File` attachments to local `java.io.File` for document upload.
- **`api/` + `store/` + `model/`** — a small JAX-RS endpoint (`POST /api/claude/api/register`) that records callback URLs by `ServiceType` in a `KeyValueStore`-backed `ServiceStore`. Separate from the catalog request path.
- **`util/CatalogRequestLogger`** — static helpers (`logOperationStart`, `logRequestParams`, `logOperationSuccess`, `logResponsePreview`, `logOperationFailure`) used uniformly by every catalog method; follow the same pattern in new requests. Log lengths/flags (`safeLength`, `hasContent`), not prompt content or keys.

## Docs and release notes

User docs are a docsify site in `src/main/resources/docs/` (served as the Documentation tab): one page per catalog request under `pages/`, navigation in `_sidebar.md`, and `pages/releaseNotes.md` (newest version first, with Krista API and Global Catalog versions). New or changed catalog requests should get a page + sidebar entry and a release-notes entry. `docs/ARCHITECTURE.md` at the extension root is a design overview but is partly stale (e.g. it cites version 1.1.2 and 8192 default max tokens; the code uses `DEFAULT_MAX_TOKENS = 4096`) — trust the code.

## Tests

JUnit 5 + Mockito under `src/test/java`, mirroring main packages. `ClaudeApiClientMockServerTest` exercises the real HTTP path against OkHttp `MockWebServer`: since the API URL is hardcoded, it rewrites the host via an interceptor on an injected `OkHttpClient` and swaps the retry helper (via reflection) for a zero-delay one. Reuse that setup for new client tests instead of hitting the network.
