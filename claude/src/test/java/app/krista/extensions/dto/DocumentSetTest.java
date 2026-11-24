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

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DocumentSet DTO
 */
class DocumentSetTest {

    @Test
    @DisplayName("Constructor should store file and fileBytes")
    void testConstructor_ShouldStoreFileAndBytes() {
        File file = new File("/tmp/test.txt");
        byte[] bytes = "test content".getBytes();

        DocumentSet documentSet = new DocumentSet(file, bytes);

        assertNotNull(documentSet);
        assertEquals(file, documentSet.getFile());
        assertArrayEquals(bytes, documentSet.getFileBytes());
    }

    @Test
    @DisplayName("getFile should return the file passed to constructor")
    void testGetFile_ShouldReturnFile() {
        File file = new File("/tmp/document.pdf");
        DocumentSet documentSet = new DocumentSet(file, new byte[0]);

        assertSame(file, documentSet.getFile());
    }

    @Test
    @DisplayName("getFileBytes should return the bytes passed to constructor")
    void testGetFileBytes_ShouldReturnBytes() {
        byte[] bytes = {0x01, 0x02, 0x03, 0x04};
        DocumentSet documentSet = new DocumentSet(new File("/tmp/test.bin"), bytes);

        assertArrayEquals(bytes, documentSet.getFileBytes());
    }

    @Test
    @DisplayName("Constructor should accept null file")
    void testConstructor_WithNullFile_ShouldAccept() {
        byte[] bytes = "data".getBytes();
        DocumentSet documentSet = new DocumentSet(null, bytes);

        assertNull(documentSet.getFile());
        assertArrayEquals(bytes, documentSet.getFileBytes());
    }

    @Test
    @DisplayName("Constructor should accept null bytes")
    void testConstructor_WithNullBytes_ShouldAccept() {
        File file = new File("/tmp/test.txt");
        DocumentSet documentSet = new DocumentSet(file, null);

        assertEquals(file, documentSet.getFile());
        assertNull(documentSet.getFileBytes());
    }

    @Test
    @DisplayName("Constructor should accept empty byte array")
    void testConstructor_WithEmptyBytes_ShouldAccept() {
        File file = new File("/tmp/empty.txt");
        byte[] emptyBytes = new byte[0];
        DocumentSet documentSet = new DocumentSet(file, emptyBytes);

        assertEquals(0, documentSet.getFileBytes().length);
    }

    @Test
    @DisplayName("Constructor should accept large byte array")
    void testConstructor_WithLargeBytes_ShouldAccept() {
        byte[] largeBytes = new byte[1024 * 1024]; // 1MB
        DocumentSet documentSet = new DocumentSet(new File("/tmp/large.bin"), largeBytes);

        assertEquals(1024 * 1024, documentSet.getFileBytes().length);
    }
}

