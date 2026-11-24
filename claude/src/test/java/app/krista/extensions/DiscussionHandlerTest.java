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

package app.krista.extensions;

import app.krista.extensions.dto.Discussion;
import app.krista.extensions.dto.DocumentSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DiscussionHandler - session management logic
 */
class DiscussionHandlerTest {

    @BeforeEach
    @AfterEach
    void clearCache() throws Exception {
        Field cacheField = DiscussionHandler.class.getDeclaredField("ALL_CACHE");
        cacheField.setAccessible(true);
        Map<String, Discussion> cache = (Map<String, Discussion>) cacheField.get(null);
        cache.clear();
    }

    @Test
    void testCreateDocumentSet_ShouldGenerateUniqueSessionId() {
        String sessionId1 = DiscussionHandler.createDocumentSet();
        String sessionId2 = DiscussionHandler.createDocumentSet();
        
        assertNotNull(sessionId1);
        assertNotNull(sessionId2);
        assertTrue(sessionId1.startsWith("session_"));
        assertTrue(sessionId2.startsWith("session_"));
        assertNotEquals(sessionId1, sessionId2);
    }

    @Test
    void testGetDiscussion_WithValidSessionId_ShouldReturnDiscussion() {
        String sessionId = DiscussionHandler.createDocumentSet();
        Discussion discussion = DiscussionHandler.getDiscussion(sessionId);
        
        assertNotNull(discussion);
        assertEquals(sessionId, discussion.getSessionId());
    }

    @Test
    void testGetDiscussion_WithInvalidSessionId_ShouldReturnNull() {
        Discussion discussion = DiscussionHandler.getDiscussion("non-existent");
        assertNull(discussion);
    }

    @Test
    void testGetOrCreateDocumentSet_WithNewSessionId_ShouldCreateNew() {
        String sessionId = "session_test_123";
        Discussion discussion = DiscussionHandler.getOrCreateDocumentSet(sessionId);
        
        assertNotNull(discussion);
        assertEquals(sessionId, discussion.getSessionId());
    }

    @Test
    void testGetOrCreateDocumentSet_WithExistingSessionId_ShouldReturnExisting() {
        String sessionId = DiscussionHandler.createDocumentSet();
        Discussion original = DiscussionHandler.getDiscussion(sessionId);
        Discussion retrieved = DiscussionHandler.getOrCreateDocumentSet(sessionId);
        
        assertSame(original, retrieved);
    }

    @Test
    void testDeleteDocumentSet_ShouldRemoveSession() {
        String sessionId = DiscussionHandler.createDocumentSet();
        assertNotNull(DiscussionHandler.getDiscussion(sessionId));
        
        boolean result = DiscussionHandler.deleteDocumentSet(sessionId);
        
        assertTrue(result);
        assertNull(DiscussionHandler.getDiscussion(sessionId));
    }

    @Test
    void testAddInstruction_ShouldAddToDiscussion() {
        String sessionId = DiscussionHandler.createDocumentSet();
        boolean result = DiscussionHandler.addInstruction(sessionId, "Test instruction");
        
        assertTrue(result);
    }

    @Test
    void testAddMessage_ShouldAddToDiscussion() {
        String sessionId = DiscussionHandler.createDocumentSet();
        boolean result = DiscussionHandler.addMessage(sessionId, "user", "Hello");
        
        assertTrue(result);
        Discussion discussion = DiscussionHandler.getDiscussion(sessionId);
        assertEquals(1, discussion.getMessages().size());
        assertEquals("user", discussion.getMessages().get(0).getRole());
        assertEquals("Hello", discussion.getMessages().get(0).getContent());
    }

    @Test
    void testMultipleSessions_ShouldBeIndependent() {
        String sessionId1 = DiscussionHandler.createDocumentSet();
        String sessionId2 = DiscussionHandler.createDocumentSet();

        DiscussionHandler.addMessage(sessionId1, "user", "Message 1");
        DiscussionHandler.addMessage(sessionId2, "user", "Message 2");

        Discussion discussion1 = DiscussionHandler.getDiscussion(sessionId1);
        Discussion discussion2 = DiscussionHandler.getDiscussion(sessionId2);

        assertNotSame(discussion1, discussion2);
        assertEquals("Message 1", discussion1.getMessages().get(0).getContent());
        assertEquals("Message 2", discussion2.getMessages().get(0).getContent());
    }

    @Test
    @DisplayName("addDocuments should store documents in discussion")
    void testAddDocuments_ShouldStoreDocuments() {
        String sessionId = DiscussionHandler.createDocumentSet();
        List<DocumentSet> docs = List.of(
                new DocumentSet(new File("/tmp/test.txt"), "content".getBytes()));
        boolean result = DiscussionHandler.addDocuments(sessionId, docs);

        assertTrue(result);
        Discussion discussion = DiscussionHandler.getDiscussion(sessionId);
        assertNotNull(discussion);
        assertEquals(1, discussion.getDocumentSets().size());
    }

    @Test
    @DisplayName("deleteDocumentSet with non-existent session should still return true")
    void testDeleteDocumentSet_NonExistentSession_ShouldReturnTrue() {
        boolean result = DiscussionHandler.deleteDocumentSet("non-existent-session");
        assertTrue(result);
    }

    @Test
    @DisplayName("addInstruction should store instruction in discussion")
    void testAddInstruction_ShouldStoreInstructionInDiscussion() {
        String sessionId = DiscussionHandler.createDocumentSet();
        DiscussionHandler.addInstruction(sessionId, "Be concise and accurate");

        Discussion discussion = DiscussionHandler.getDiscussion(sessionId);
        assertNotNull(discussion);
        List<String> instructions = discussion.getInstructions();
        assertTrue(instructions.get(0).contains("Be concise and accurate"));
    }
}

