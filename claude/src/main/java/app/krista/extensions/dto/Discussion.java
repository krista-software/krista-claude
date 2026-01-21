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

package app.krista.extensions.dto;

import app.krista.extensions.client.ClaudeApiClient;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Discussion {

    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(Discussion.class);

    private final String sessionId;
    private final List<DocumentSet> documentSets;
    private final LocalDateTime creationTime;
    private final List<String> instructions;
    private final List<DiscussionMessage> messages;

    public class DiscussionMessage {
        private final String role;
        private final String content;

        public DiscussionMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public String getRole() {
            return role;
        }

        public String getContent() {
            return content;
        }
    }


    public Discussion(String sessionId, List<DocumentSet> documentSets) {
        this.sessionId = sessionId;
        this.documentSets = documentSets;
        this.creationTime = LocalDateTime.now();
        this.instructions = new ArrayList<>();
        messages = new ArrayList<>();
    }

    public Discussion(String sessionId) {
        this.sessionId = sessionId;
        this.documentSets = new ArrayList<>();
        this.creationTime = LocalDateTime.now();
        this.instructions = new ArrayList<>();
        messages = new ArrayList<>();
    }

    public String getSessionId() {
        return sessionId;
    }

    public List<DocumentSet> getDocumentSets() {
        return documentSets;
    }

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public List<DocumentSet> addDocument(DocumentSet document) {
        documentSets.add(document);
        return documentSets;
    }

    public List<DocumentSet> addDocuments(List<DocumentSet> documents) {
        documentSets.addAll(documents);
        return documentSets;
    }

    public void addInstruction(String instruction) {
        this.instructions.add(instruction);
    }

    public List<String> getInstructions() {
        return List.of(String.valueOf(instructions), getTimeInfoIfPresent());
    }

    public void addMessage(String role, String content) {
        this.messages.add(new DiscussionMessage(role, content));
    }

    public List<DiscussionMessage> getMessages() {
        return messages;
    }

    private String getTimeInfoIfPresent() {

        // Correctly escaped regex for Java
        String timezoneRegex = "\\b[A-Za-z]+/[A-Za-z_]+(?:/[A-Za-z_]+)?\\b";
        Pattern pattern = Pattern.compile(timezoneRegex);
        Matcher matcher = pattern.matcher(String.join(", ", instructions));

        List<String> timezones = new ArrayList<>();
        while (matcher.find()) {
            timezones.add(matcher.group());
        }
        LOGGER.info("Extracted timezones: " + timezones);
        if (!timezones.isEmpty()) {
            return "User has today's date as: " + LocalDateTime.now(ZoneId.of(timezones.get(0)));
        }
        return "";
    }
}
