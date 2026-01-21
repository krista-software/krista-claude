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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DiscussionHandler {

    private static final String ID_PREFIX = "session_";

    private static final Map<String, Discussion> ALL_CACHE = new HashMap<>();

    private DiscussionHandler() {}

    /**
     * Retrieves a discussion session by its session ID.
     *
     * @param sessionId the unique identifier of the discussion session
     * @return the Discussion object if found, null otherwise
     */
    public static Discussion getDiscussion(String sessionId) {
        return ALL_CACHE.get(sessionId);
    }

    /**
     * Retrieves an existing discussion or creates a new one if it doesn't exist.
     * This method ensures that a discussion always exists for the given session ID.
     *
     * @param sessionId the unique identifier of the discussion session
     * @return the existing or newly created Discussion object
     */
    public static Discussion getOrCreateDocumentSet(String sessionId) {
        ALL_CACHE.computeIfAbsent(sessionId, k -> new Discussion(sessionId));
        return ALL_CACHE.get(sessionId);
    }

    /**
     * Creates a new discussion session with a unique session ID.
     * The session ID is generated using a UUID prefixed with "session_".
     *
     * @return the unique session ID of the newly created discussion
     */
    public static String createDocumentSet() {
        String sessionId = ID_PREFIX + UUID.randomUUID();
        ALL_CACHE.put(sessionId, new Discussion(sessionId));
        return sessionId;
    }

    /**
     * Deletes a discussion session and all its associated data from the cache.
     *
     * @param sessionId the unique identifier of the discussion session to delete
     * @return true if the operation completes successfully
     */
    public static boolean deleteDocumentSet(String sessionId) {
        ALL_CACHE.remove(sessionId);
        return true;
    }

    /**
     * Adds documents to an existing discussion session or creates a new session if it doesn't exist.
     * The documents are appended to the discussion's document list.
     *
     * @param sessionId the unique identifier of the discussion session
     * @param documents the list of documents to add to the discussion
     * @return true if the operation completes successfully
     */
    public static boolean addDocuments(String sessionId, List<DocumentSet> documents) {
        Discussion discussion = ALL_CACHE.getOrDefault(sessionId, new Discussion(sessionId));
        discussion.addDocuments(documents);
        ALL_CACHE.putIfAbsent(sessionId, discussion);
        return true;
    }

    /**
     * Adds an instruction to an existing discussion session or creates a new session if it doesn't exist.
     * Instructions provide context and guidance for how Claude should process queries.
     *
     * @param sessionId the unique identifier of the discussion session
     * @param instruction the instruction text to add to the discussion
     * @return true if the operation completes successfully
     */
    public static boolean addInstruction(String sessionId, String instruction) {
        Discussion discussion = ALL_CACHE.getOrDefault(sessionId, new Discussion(sessionId));
        discussion.addInstruction(instruction);
        return true;
    }

    /**
     * Adds a message to the discussion history.
     * Messages maintain the conversation context between the user and Claude.
     *
     * @param sessionId the unique identifier of the discussion session
     * @param role the role of the message sender ("user" or "assistant")
     * @param content the content of the message
     * @return true if the operation completes successfully
     */
    public static boolean addMessage(String sessionId, String role, String content) {
        Discussion discussion = ALL_CACHE.getOrDefault(sessionId, new Discussion(sessionId));
        discussion.addMessage(role, content);
        return true;
    }
}
