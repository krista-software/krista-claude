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
import app.krista.extensions.model.ClaudeModel;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static app.krista.extensions.util.Constants.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies that the model selected on the connection drives the request: effort, max_tokens,
 * sampling parameters and read timeout all come from ClaudeModel, for every query method.
 */
class ClaudeApiClientModelSettingsTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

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

    private OkHttpClient redirectingClient() {
        return new OkHttpClient.Builder()
                .addInterceptor(chain -> {
                    Request req = chain.request();
                    HttpUrl url = req.url().newBuilder()
                            .scheme("http").host(server.getHostName()).port(server.getPort()).build();
                    return chain.proceed(req.newBuilder().url(url).build());
                })
                .build();
    }

    private ClaudeApiClient client(String modelId) {
        return ClaudeApiClient.create().apiKey("test-key").model(modelId).httpClient(redirectingClient()).build();
    }

    private JsonNode lastRequestBody() throws Exception {
        return MAPPER.readTree(server.takeRequest().getBody().readUtf8());
    }

    private void enqueueSuccess() {
        server.enqueue(new MockResponse().setResponseCode(200)
                .setBody("{\"content\":[{\"type\":\"text\",\"text\":\"ok\"}]}"));
    }

    private static List<Map<String, Object>> oneImage() {
        byte[] png = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        return List.of(Map.of("File Name", "a.png", "Base 64 Encoded Image String", Base64.getEncoder().encodeToString(png)));
    }

    /** Sends one request through each of the five request builders and returns the bodies. */
    private List<JsonNode> bodiesFromEveryQueryMethod(String modelId) throws Exception {
        ClaudeApiClient c = client(modelId);
        for (int i = 0; i < 5; i++) {
            enqueueSuccess();
        }
        c.query("q");
        JsonNode simple = lastRequestBody();
        c.queryWithContext("ctx", "q");
        JsonNode contextual = lastRequestBody();
        c.queryWithSettings("q", "sys", null, null, null, null);
        JsonNode settings = lastRequestBody();
        c.queryWithDocuments(List.of(), List.<Discussion.DiscussionMessage>of(), List.of("instr"), "q");
        JsonNode documents = lastRequestBody();
        c.queryWithImages(oneImage(), "q", null, null, null, null, null);
        JsonNode images = lastRequestBody();
        return List.of(simple, contextual, settings, documents, images);
    }

    private static int readTimeoutMillis(ClaudeApiClient client) throws Exception {
        Field f = ClaudeApiClient.class.getDeclaredField("httpClient");
        f.setAccessible(true);
        return ((OkHttpClient) f.get(client)).readTimeoutMillis();
    }

    // ==================== effort / max_tokens per model ====================

    @Test
    @DisplayName("Sonnet 5.5 and Opus 5.5: every query method sends effort=medium and the larger max_tokens")
    void thinkingModels_everyQueryMethod_sendsEffortAndLargerMaxTokens() throws Exception {
        for (ClaudeModel model : List.of(ClaudeModel.SONNET_5_5, ClaudeModel.OPUS_5_5)) {
            for (JsonNode body : bodiesFromEveryQueryMethod(model.apiId())) {
                assertEquals(model.apiId(), body.get("model").asText());
                assertEquals("medium", body.path("output_config").path("effort").asText());
                assertEquals(THINKING_MODEL_MAX_TOKENS, body.get("max_tokens").asInt());
            }
        }
    }

    @Test
    @DisplayName("Sonnet 4.6, Haiku 4.5, Opus 4.8: every query method is unchanged — no effort, 4096 max_tokens")
    void existingModels_everyQueryMethod_unchanged() throws Exception {
        for (ClaudeModel model : List.of(ClaudeModel.SONNET_4_6, ClaudeModel.HAIKU_4_5, ClaudeModel.OPUS_4_8)) {
            for (JsonNode body : bodiesFromEveryQueryMethod(model.apiId())) {
                assertEquals(model.apiId(), body.get("model").asText());
                assertFalse(body.has("output_config"), model + " must not send output_config");
                assertEquals(DEFAULT_MAX_TOKENS, body.get("max_tokens").asInt());
            }
        }
    }

    @Test
    @DisplayName("A model ID outside the catalog gets conservative defaults: no effort, no sampling, 4096 max_tokens")
    void unknownModelId_conservativeDefaults() throws Exception {
        enqueueSuccess();
        client("claude-3-opus-20240229").queryWithSettings("q", null, 0.5, 10.0, null, null);
        JsonNode body = lastRequestBody();
        assertEquals("claude-3-opus-20240229", body.get("model").asText());
        assertFalse(body.has("output_config"));
        assertFalse(body.has("temperature"));
        assertFalse(body.has("top_k"));
        assertEquals(DEFAULT_MAX_TOKENS, body.get("max_tokens").asInt());
    }

    @Test
    @DisplayName("A caller-supplied Max Tokens overrides the model default")
    void callerMaxTokens_overridesModelDefault() throws Exception {
        enqueueSuccess();
        enqueueSuccess();
        client(MODEL_SONNET_5_5_ID).queryWithSettings("q", null, null, null, null, 2000.0);
        assertEquals(2000, lastRequestBody().get("max_tokens").asInt());
        client(MODEL_SONNET_5_5_ID).queryWithImages(oneImage(), "q", null, null, null, null, 3000.0);
        assertEquals(3000, lastRequestBody().get("max_tokens").asInt());
    }

    // ==================== sampling parameters ====================

    @Test
    @DisplayName("Sonnet 5.5 / Opus 5.5 drop temperature, top_k and top_p")
    void thinkingModels_dropSamplingParams() throws Exception {
        for (ClaudeModel model : List.of(ClaudeModel.SONNET_5_5, ClaudeModel.OPUS_5_5)) {
            enqueueSuccess();
            enqueueSuccess();
            client(model.apiId()).queryWithSettings("q", null, 0.5, 10.0, null, null);
            JsonNode settings = lastRequestBody();
            client(model.apiId()).queryWithImages(oneImage(), "q", null, null, 5.0, 0.9, null);
            JsonNode images = lastRequestBody();
            for (JsonNode body : List.of(settings, images)) {
                assertFalse(body.has("temperature"));
                assertFalse(body.has("top_k"));
                assertFalse(body.has("top_p"));
            }
        }
    }

    @Test
    @DisplayName("Sonnet 4.6 still sends temperature and top_k")
    void sonnet46_sendsSamplingParams() throws Exception {
        enqueueSuccess();
        client(MODEL_SONNET_4_6_ID).queryWithSettings("q", null, 0.5, 10.0, null, null);
        JsonNode body = lastRequestBody();
        assertEquals(0.5, body.get("temperature").asDouble());
        assertEquals(10, body.get("top_k").asInt());
    }

    // ==================== client factory / timeouts ====================

    @Test
    @DisplayName("forSelectedModel: every model, the legacy Sonnet 5 selection and no selection wait 180 s for the response")
    void forSelectedModel_resolvesSelection() throws Exception {
        assertEquals(DEFAULT_READ_TIMEOUT_SECONDS * 1000,
                readTimeoutMillis(ClaudeApiClient.forSelectedModel("k", MODEL_SONNET_5_5_DISPLAY_NAME)));
        assertEquals(DEFAULT_READ_TIMEOUT_SECONDS * 1000,
                readTimeoutMillis(ClaudeApiClient.forSelectedModel("k", MODEL_OPUS_5_5_DISPLAY_NAME)));
        assertEquals(DEFAULT_READ_TIMEOUT_SECONDS * 1000,
                readTimeoutMillis(ClaudeApiClient.forSelectedModel("k", LEGACY_MODEL_SONNET_5_DISPLAY_NAME)));
        assertEquals(DEFAULT_READ_TIMEOUT_SECONDS * 1000,
                readTimeoutMillis(ClaudeApiClient.forSelectedModel("k", MODEL_SONNET_4_6_DISPLAY_NAME)));
        assertEquals(DEFAULT_READ_TIMEOUT_SECONDS * 1000,
                readTimeoutMillis(ClaudeApiClient.forSelectedModel("k", null)));
    }

    @Test
    @DisplayName("All models share one OkHttpClient; an explicit readTimeout still wins")
    void readTimeout_sharedPerModel_explicitOverrideWins() throws Exception {
        Field f = ClaudeApiClient.class.getDeclaredField("httpClient");
        f.setAccessible(true);
        Object first = f.get(ClaudeApiClient.forSelectedModel("k1", MODEL_OPUS_5_5_DISPLAY_NAME));
        Object second = f.get(ClaudeApiClient.forSelectedModel("k2", MODEL_SONNET_5_5_DISPLAY_NAME));
        Object third = f.get(ClaudeApiClient.forSelectedModel("k3", MODEL_SONNET_4_6_DISPLAY_NAME));
        assertSame(first, second);
        assertSame(first, third);

        ClaudeApiClient overridden = ClaudeApiClient.create().apiKey("k").model(ClaudeModel.SONNET_5_5).readTimeout(30).build();
        assertEquals(30_000, readTimeoutMillis(overridden));
    }
}
