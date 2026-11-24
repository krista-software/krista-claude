/*
 * Claude Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package app.krista.extensions.client;

import app.krista.extensions.dto.Discussion;
import app.krista.extensions.dto.DocumentSet;
import app.krista.extensions.util.RetryHelper;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercises the full HTTP request/response path of {@link ClaudeApiClient} against a
 * {@link MockWebServer} (no real network). Covers every query method, testConnection, and each
 * status-code branch of the error handler.
 *
 * <p>The client hardcodes the Anthropic endpoint, so an OkHttp interceptor rewrites the request
 * host/port/scheme to the mock server. The client's retry helper is swapped for a zero-delay one so
 * the retryable-error paths (429/5xx/timeout) complete instantly instead of sleeping seconds.
 */
class ClaudeApiClientMockServerTest {

    private MockWebServer server;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
    }

    @AfterEach
    void tearDown() throws IOException {
        server.shutdown();
    }

    // ==================== helpers ====================

    /** An OkHttpClient that redirects every request to the running mock server. */
    private OkHttpClient redirectingClient() {
        return new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request req = chain.request();
                    HttpUrl url = req.url().newBuilder()
                            .scheme("http")
                            .host(server.getHostName())
                            .port(server.getPort())
                            .build();
                    return chain.proceed(req.newBuilder().url(url).build());
                })
                .build();
    }

    private ClaudeApiClient client() throws Exception {
        ClaudeApiClient c = ClaudeApiClient.create()
                .apiKey("test-key")
                .httpClient(redirectingClient())
                .build();
        // Zero-delay retry so retryable-error tests don't sleep between the 3 attempts.
        RetryHelper fast = RetryHelper.builder()
                .maxAttempts(3).initialDelay(0).maxDelay(0).backoffMultiplier(1.0).build();
        Field f = ClaudeApiClient.class.getDeclaredField("retryHelper");
        f.setAccessible(true);
        f.set(c, fast);
        return c;
    }

    private static String successBody(String text) {
        return "{\"content\":[{\"type\":\"text\",\"text\":\"" + text + "\"}]}";
    }

    private void enqueueSuccess(String text) {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(successBody(text)));
    }

    private void enqueueError(int code, String body, int times) {
        for (int i = 0; i < times; i++) {
            server.enqueue(new MockResponse().setResponseCode(code).setBody(body));
        }
    }

    private static String pngBase64() {
        byte[] png = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        return Base64.getEncoder().encodeToString(png);
    }

    // ==================== query() ====================

    @Test
    @DisplayName("query() posts to /v1/messages with auth headers and returns the response text")
    void query_success_sendsExpectedRequest() throws Exception {
        enqueueSuccess("Hello there");

        String result = client().query("Say hi");

        assertEquals("Hello there", result);
        RecordedRequest recorded = server.takeRequest();
        assertEquals("POST", recorded.getMethod());
        assertEquals("/v1/messages", recorded.getPath());
        assertEquals("test-key", recorded.getHeader("x-api-key"));
        assertEquals("2023-06-01", recorded.getHeader("anthropic-version"));
        assertEquals("pdfs-2024-09-25", recorded.getHeader("anthropic-beta"));
        assertTrue(recorded.getBody().readUtf8().contains("Say hi"));
    }

    @Test
    @DisplayName("query() with null prompt falls back to a default and still succeeds")
    void query_nullPrompt_usesFallback() throws Exception {
        enqueueSuccess("ok");
        assertEquals("ok", client().query(null));
    }

    @Test
    @DisplayName("A successful response without a content array yields an empty string")
    void query_missingContent_returnsEmpty() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"id\":\"msg_1\"}"));
        assertEquals("", client().query("hi"));
    }

    // ==================== queryWithContext() ====================

    @Test
    @DisplayName("queryWithContext() sends the context as a system prompt")
    void queryWithContext_withSystem() throws Exception {
        enqueueSuccess("answer");
        assertEquals("answer", client().queryWithContext("You are helpful", "Q?"));
        assertTrue(server.takeRequest().getBody().readUtf8().contains("You are helpful"));
    }

    @Test
    @DisplayName("queryWithContext() omits the system field when context is null or blank")
    void queryWithContext_withoutSystem() throws Exception {
        enqueueSuccess("a1");
        assertEquals("a1", client().queryWithContext(null, "Q?"));

        enqueueSuccess("a2");
        assertEquals("a2", client().queryWithContext("   ", "Q?"));
    }

    // ==================== queryWithSettings() ====================

    @Test
    @DisplayName("queryWithSettings() uses temperature (ignoring topP) plus topK, maxTokens and system prompt")
    void queryWithSettings_temperaturePath() throws Exception {
        enqueueSuccess("s1");
        assertEquals("s1", client().queryWithSettings("user", "system", 0.5, 10.0, 0.9, 100.0));
        String body = server.takeRequest().getBody().readUtf8();
        assertTrue(body.contains("temperature"));
        assertTrue(body.contains("top_k"));
        assertTrue(body.contains("system"));
        assertFalse(body.contains("top_p"));
    }

    @Test
    @DisplayName("queryWithSettings() falls back to top_p when temperature is absent")
    void queryWithSettings_topPPath() throws Exception {
        enqueueSuccess("s2");
        assertEquals("s2", client().queryWithSettings("user", null, null, null, 0.8, null));
        String body = server.takeRequest().getBody().readUtf8();
        assertTrue(body.contains("top_p"));
        assertFalse(body.contains("temperature"));
    }

    @Test
    @DisplayName("queryWithSettings() with all optional params null still builds a valid request")
    void queryWithSettings_defaults() throws Exception {
        enqueueSuccess("s3");
        assertEquals("s3", client().queryWithSettings(null, null, null, null, null, null));
    }

    // ==================== queryWithDocuments() ====================

    @Test
    @DisplayName("queryWithDocuments() embeds documents, prior messages and instructions")
    void queryWithDocuments_success() throws Exception {
        enqueueSuccess("doc-answer");

        Discussion discussion = new Discussion("session_1");
        discussion.addMessage("user", "earlier question");
        List<DocumentSet> docs = List.of(new DocumentSet(new File("report.pdf"), "PDFBYTES".getBytes()));

        String result = client().queryWithDocuments(
                docs, discussion.getMessages(), List.of("Be concise"), "Summarize the report");

        assertEquals("doc-answer", result);
        String body = server.takeRequest().getBody().readUtf8();
        assertTrue(body.contains("application/pdf"));
        assertTrue(body.contains("earlier question"));
    }

    // ==================== queryWithImages() ====================

    @Test
    @DisplayName("queryWithImages() sends context, images and question using temperature")
    void queryWithImages_withContextAndTemperature() throws Exception {
        enqueueSuccess("img-answer");

        List<Map<String, Object>> images = List.of(
                Map.of("File Name", "diagram.png", "Base 64 Encoded Image String", pngBase64()));

        String result = client().queryWithImages(images, "What is this?", "Some context",
                0.3, 5.0, null, 200.0);

        assertEquals("img-answer", result);
        String body = server.takeRequest().getBody().readUtf8();
        assertTrue(body.contains("image"));
        assertTrue(body.contains("Some context"));
        assertTrue(body.contains("temperature"));
    }

    @Test
    @DisplayName("queryWithImages() without context falls back to top_p")
    void queryWithImages_noContextTopP() throws Exception {
        enqueueSuccess("img2");
        List<Map<String, Object>> images = List.of(
                Map.of("File Name", "a.png", "Base 64 Encoded Image String", pngBase64()));
        assertEquals("img2", client().queryWithImages(images, "Q?", null, null, null, 0.7, null));
        assertTrue(server.takeRequest().getBody().readUtf8().contains("top_p"));
    }

    // ==================== testConnection() ====================

    @Test
    @DisplayName("testConnection() returns true on a 2xx response")
    void testConnection_success() throws Exception {
        enqueueSuccess("pong");
        assertTrue(client().testConnection());
    }

    @Test
    @DisplayName("testConnection() returns false on an error response")
    void testConnection_failure() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401).setBody("{\"error\":{\"message\":\"bad key\"}}"));
        assertFalse(client().testConnection());
    }

    // ==================== error mapping (handleResponse) ====================

    @Test
    @DisplayName("400 invalid_request_error mentioning tokens maps to a token-limit message")
    void error_400_tokenLimit() throws Exception {
        enqueueError(400,
                "{\"type\":\"invalid_request_error\",\"error\":{\"message\":\"too_many_tokens: maximum exceeded\"}}", 1);
        IOException ex = assertThrows(IOException.class, () -> client().query("x"));
        assertTrue(ex.getMessage().contains("token limit"), ex.getMessage());
    }

    @Test
    @DisplayName("400 invalid_request_error about an image maps to an invalid-image message")
    void error_400_invalidImage() throws Exception {
        enqueueError(400,
                "{\"type\":\"invalid_request_error\",\"error\":{\"message\":\"invalid_image base64 could not decode\"}}", 1);
        IOException ex = assertThrows(IOException.class, () -> client().query("x"));
        assertTrue(ex.getMessage().contains("Invalid image data"), ex.getMessage());
    }

    @Test
    @DisplayName("400 invalid_request_error (other) maps to an invalid-request-format message")
    void error_400_invalidFormat() throws Exception {
        enqueueError(400,
                "{\"type\":\"invalid_request_error\",\"error\":{\"message\":\"some field is wrong\"}}", 1);
        IOException ex = assertThrows(IOException.class, () -> client().query("x"));
        assertTrue(ex.getMessage().contains("Invalid request format"), ex.getMessage());
    }

    @Test
    @DisplayName("400 without invalid_request_error maps to a generic could-not-process message")
    void error_400_generic() throws Exception {
        enqueueError(400, "{\"error\":{\"message\":\"generic problem\"}}", 3);
        IOException ex = assertThrows(IOException.class, () -> client().query("x"));
        assertTrue(ex.getMessage().contains("could not be processed"), ex.getMessage());
    }

    @Test
    @DisplayName("401 maps to an authentication-failed message")
    void error_401() throws Exception {
        enqueueError(401, "{\"error\":{\"message\":\"unauthorized\"}}", 1);
        IOException ex = assertThrows(IOException.class, () -> client().query("x"));
        assertTrue(ex.getMessage().contains("Authentication failed"), ex.getMessage());
    }

    @Test
    @DisplayName("403 maps to an access-denied message")
    void error_403() throws Exception {
        enqueueError(403, "{\"error\":{\"message\":\"forbidden\"}}", 1);
        IOException ex = assertThrows(IOException.class, () -> client().query("x"));
        assertTrue(ex.getMessage().contains("Access denied"), ex.getMessage());
    }

    @Test
    @DisplayName("429 maps to a rate-limit message after exhausting retries")
    void error_429() throws Exception {
        enqueueError(429, "{\"error\":{\"message\":\"slow down\"}}", 3);
        IOException ex = assertThrows(IOException.class, () -> client().query("x"));
        assertTrue(ex.getMessage().contains("Rate limit exceeded"), ex.getMessage());
    }

    @Test
    @DisplayName("503 maps to a temporarily-unavailable message")
    void error_503() throws Exception {
        enqueueError(503, "{\"error\":{\"message\":\"down\"}}", 3);
        IOException ex = assertThrows(IOException.class, () -> client().query("x"));
        assertTrue(ex.getMessage().contains("temporarily unavailable"), ex.getMessage());
    }

    @Test
    @DisplayName("529 maps to an overloaded message")
    void error_529() throws Exception {
        enqueueError(529, "{\"error\":{\"message\":\"overloaded\"}}", 3);
        IOException ex = assertThrows(IOException.class, () -> client().query("x"));
        assertTrue(ex.getMessage().contains("overloaded"), ex.getMessage());
    }

    @Test
    @DisplayName("An unexpected status code maps to a generic failure message mentioning the code")
    void error_unexpectedStatus() throws Exception {
        enqueueError(418, "I'm a teapot", 3);
        IOException ex = assertThrows(IOException.class, () -> client().query("x"));
        assertTrue(ex.getMessage().contains("418"), ex.getMessage());
    }
}
