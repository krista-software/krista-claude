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
import app.krista.extensions.util.NonRetryableIOException;
import app.krista.extensions.util.RetryHelper;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.SocketTimeoutException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * KE-3547: responses whose content does not start with a text block (models that think by default),
 * responses with no answer text, and which failures are retried.
 */
class ClaudeApiClientResponseTest {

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

    private OkHttpClient redirectingClient(long readTimeoutMillis) {
        return new OkHttpClient.Builder()
                .readTimeout(readTimeoutMillis, TimeUnit.MILLISECONDS)
                .addInterceptor(chain -> {
                    Request req = chain.request();
                    HttpUrl url = req.url().newBuilder()
                            .scheme("http").host(server.getHostName()).port(server.getPort()).build();
                    return chain.proceed(req.newBuilder().url(url).build());
                })
                .build();
    }

    private ClaudeApiClient client(long readTimeoutMillis) throws Exception {
        ClaudeApiClient c = ClaudeApiClient.create()
                .apiKey("test-key")
                .model("claude-opus-5-5")
                .httpClient(redirectingClient(readTimeoutMillis))
                .build();
        // Zero-delay retry so a wrongly-retried failure shows up as extra requests, not a slow test.
        RetryHelper fast = RetryHelper.builder()
                .maxAttempts(3).initialDelay(0).maxDelay(0).backoffMultiplier(1.0).build();
        Field f = ClaudeApiClient.class.getDeclaredField("retryHelper");
        f.setAccessible(true);
        f.set(c, fast);
        return c;
    }

    private ClaudeApiClient client() throws Exception {
        return client(10_000);
    }

    private void enqueue(String body) {
        server.enqueue(new MockResponse().setResponseCode(200).setBody(body));
    }

    private String askFromDiscussion(ClaudeApiClient c) throws IOException {
        return c.queryWithDocuments(List.of(), List.<Discussion.DiscussionMessage>of(), List.of("instr"), "q");
    }

    // ==================== thinking blocks ====================

    @Test
    @DisplayName("KE-3547: a thinking block before the text block returns the answer text")
    void thinkingBlockFirst_returnsText() throws Exception {
        enqueue("{\"content\":[{\"type\":\"thinking\",\"thinking\":\"\",\"signature\":\"sig\"},"
                + "{\"type\":\"text\",\"text\":\"The answer.\"}],\"stop_reason\":\"end_turn\"}");

        assertEquals("The answer.", askFromDiscussion(client()));
    }

    @Test
    @DisplayName("Text split across several blocks around other block types is joined in order")
    void multipleTextBlocks_joinedInOrder() throws Exception {
        enqueue("{\"content\":[{\"type\":\"thinking\",\"thinking\":\"\"},{\"type\":\"text\",\"text\":\"Part one. \"},"
                + "{\"type\":\"thinking\",\"thinking\":\"\"},{\"type\":\"text\",\"text\":\"Part two.\"}],\"stop_reason\":\"end_turn\"}");

        assertEquals("Part one. Part two.", client().query("q"));
    }

    @Test
    @DisplayName("Every query method handles a thinking block first (all share extractResponseText)")
    void thinkingBlockFirst_everyQueryMethod() throws Exception {
        String body = "{\"content\":[{\"type\":\"thinking\",\"thinking\":\"\"},{\"type\":\"text\",\"text\":\"ok\"}],\"stop_reason\":\"end_turn\"}";
        for (int i = 0; i < 4; i++) {
            enqueue(body);
        }
        ClaudeApiClient c = client();
        assertEquals("ok", c.query("q"));
        assertEquals("ok", c.queryWithContext("ctx", "q"));
        assertEquals("ok", c.queryWithSettings("q", null, null, null, null, null));
        assertEquals("ok", askFromDiscussion(c));
    }

    // ==================== no answer text ====================

    @Test
    @DisplayName("Thinking used up max_tokens: clear error naming the limit, sent once (not retried)")
    void thinkingOnly_maxTokens_clearErrorNotRetried() throws Exception {
        enqueue("{\"content\":[{\"type\":\"thinking\",\"thinking\":\"\"}],\"stop_reason\":\"max_tokens\"}");

        IOException ex = assertThrows(IOException.class, () -> askFromDiscussion(client()));

        assertInstanceOf(NonRetryableIOException.class, ex);
        assertTrue(ex.getMessage().contains("max tokens limit"), ex.getMessage());
        assertTrue(ex.getMessage().contains("[thinking]"), ex.getMessage());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    @DisplayName("Refusal: clear error with the category, sent once (not retried)")
    void refusal_clearErrorNotRetried() throws Exception {
        enqueue("{\"content\":[],\"stop_reason\":\"refusal\",\"stop_details\":{\"type\":\"refusal\",\"category\":\"cyber\"}}");

        IOException ex = assertThrows(IOException.class, () -> client().query("q"));

        assertInstanceOf(NonRetryableIOException.class, ex);
        assertTrue(ex.getMessage().contains("declined"), ex.getMessage());
        assertTrue(ex.getMessage().contains("cyber"), ex.getMessage());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    @DisplayName("Refusal without stop_details still gives a clear error")
    void refusal_withoutCategory() throws Exception {
        enqueue("{\"content\":[],\"stop_reason\":\"refusal\",\"stop_details\":null}");

        IOException ex = assertThrows(IOException.class, () -> client().query("q"));

        assertTrue(ex.getMessage().contains("unspecified"), ex.getMessage());
    }

    @Test
    @DisplayName("Empty content with another stop_reason: error names the stop_reason and block types")
    void emptyContent_errorNamesStopReason() throws Exception {
        enqueue("{\"content\":[],\"stop_reason\":\"end_turn\"}");

        IOException ex = assertThrows(IOException.class, () -> client().query("q"));

        assertInstanceOf(NonRetryableIOException.class, ex);
        assertTrue(ex.getMessage().contains("end_turn"), ex.getMessage());
        assertTrue(ex.getMessage().contains("[]"), ex.getMessage());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    @DisplayName("Answer cut off at max_tokens: the partial answer is returned")
    void textCutOffAtMaxTokens_returnsPartial() throws Exception {
        enqueue("{\"content\":[{\"type\":\"thinking\",\"thinking\":\"\"},{\"type\":\"text\",\"text\":\"Partial ans\"}],\"stop_reason\":\"max_tokens\"}");

        assertEquals("Partial ans", client().query("q"));
    }

    // ==================== timeouts ====================

    @Test
    @DisplayName("Read timeout is not retried: the answer was already being generated and billed")
    void readTimeout_notRetried() throws Exception {
        for (int i = 0; i < 3; i++) {
            server.enqueue(new MockResponse().setResponseCode(200).setBody("{}")
                    .setHeadersDelay(2, TimeUnit.SECONDS));
        }

        IOException ex = assertThrows(IOException.class, () -> client(200).query("q"));

        assertInstanceOf(SocketTimeoutException.class, ex);
        assertEquals(1, server.getRequestCount());
    }
}
