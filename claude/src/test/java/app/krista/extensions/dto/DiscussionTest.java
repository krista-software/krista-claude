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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DiscussionTest {

    @Test
    @DisplayName("Constructor with sessionId should initialize empty collections")
    void testConstructor_WithSessionId() {
        Discussion d = new Discussion("s1");
        assertEquals("s1", d.getSessionId());
        assertTrue(d.getDocumentSets().isEmpty());
        assertTrue(d.getMessages().isEmpty());
        assertNotNull(d.getCreationTime());
    }

    @Test
    @DisplayName("Constructor with documentSets should store them")
    void testConstructor_WithDocumentSets() {
        List<DocumentSet> docs = new ArrayList<>();
        docs.add(new DocumentSet(new File("/tmp/t.txt"), "c".getBytes()));
        Discussion d = new Discussion("s2", docs);
        assertEquals(1, d.getDocumentSets().size());
    }

    @Test
    void testCreationTime_ShouldBeCloseToNow() {
        LocalDateTime before = LocalDateTime.now();
        Discussion d = new Discussion("st");
        assertFalse(d.getCreationTime().isBefore(before));
    }

    @Test
    void testAddDocument_Single() {
        Discussion d = new Discussion("sd");
        DocumentSet doc = new DocumentSet(new File("/tmp/f.txt"), "d".getBytes());
        List<DocumentSet> r = d.addDocument(doc);
        assertEquals(1, r.size());
        assertSame(doc, r.get(0));
    }

    @Test
    void testAddDocuments_Multiple() {
        Discussion d = new Discussion("sm");
        d.addDocuments(List.of(
            new DocumentSet(new File("/tmp/a"), "a".getBytes()),
            new DocumentSet(new File("/tmp/b"), "b".getBytes())));
        assertEquals(2, d.getDocumentSets().size());
    }

    @Test
    void testAddDocuments_AppendsToExisting() {
        Discussion d = new Discussion("sa");
        d.addDocument(new DocumentSet(new File("/tmp/1"), "1".getBytes()));
        d.addDocuments(List.of(new DocumentSet(new File("/tmp/2"), "2".getBytes())));
        assertEquals(2, d.getDocumentSets().size());
    }

    @Test
    void testAddInstruction_ShouldStore() {
        Discussion d = new Discussion("si");
        d.addInstruction("Be concise");
        List<String> instr = d.getInstructions();
        assertEquals(2, instr.size());
        assertTrue(instr.get(0).contains("Be concise"));
    }

    @Test
    void testGetInstructions_ReturnsTwoElements() {
        Discussion d = new Discussion("si2");
        assertEquals(2, d.getInstructions().size());
    }

    @Test
    void testMultipleInstructions_Accumulate() {
        Discussion d = new Discussion("smi");
        d.addInstruction("First");
        d.addInstruction("Second");
        assertTrue(d.getInstructions().get(0).contains("First"));
        assertTrue(d.getInstructions().get(0).contains("Second"));
    }

    @Test
    void testAddMessage_StoresRoleAndContent() {
        Discussion d = new Discussion("smsg");
        d.addMessage("user", "Hello");
        assertEquals(1, d.getMessages().size());
        assertEquals("user", d.getMessages().get(0).getRole());
        assertEquals("Hello", d.getMessages().get(0).getContent());
    }

    @Test
    void testMultipleMessages_MaintainOrder() {
        Discussion d = new Discussion("smo");
        d.addMessage("user", "Q");
        d.addMessage("assistant", "A");
        assertEquals(2, d.getMessages().size());
        assertEquals("user", d.getMessages().get(0).getRole());
        assertEquals("assistant", d.getMessages().get(1).getRole());
    }

    @Test
    void testGetTimeInfo_WithTimezone_ExtractsDate() {
        Discussion d = new Discussion("stz");
        d.addInstruction("User is in America/New_York timezone");
        assertTrue(d.getInstructions().get(1).contains("User has today's date as:"));
    }

    @Test
    void testGetTimeInfo_WithoutTimezone_ReturnsEmpty() {
        Discussion d = new Discussion("sntz");
        d.addInstruction("No timezone info here");
        assertEquals("", d.getInstructions().get(1));
    }

    @Test
    void testGetTimeInfo_EuropeLondon() {
        Discussion d = new Discussion("slon");
        d.addInstruction("User timezone is Europe/London");
        assertTrue(d.getInstructions().get(1).contains("User has today's date as:"));
    }
}

