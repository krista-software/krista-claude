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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the framework-free zip/filename helpers of {@link KristaMediaClient}. The Krista
 * media-transfer methods ({@code toKristaFile}/{@code toJavaFile}) need the runtime FileRepository
 * and are validated by integration testing instead.
 */
class KristaMediaClientTest {

    @Test
    @DisplayName("compressFile() produces a zip containing the source file as an entry")
    void compressFile_createsZipWithEntry(@TempDir Path tmp) throws Exception {
        Path source = tmp.resolve("data.txt");
        Files.writeString(source, "hello world contents");
        Path zip = tmp.resolve("out.zip");

        KristaMediaClient.compressFile(zip.toString(), source.toString());

        assertTrue(Files.exists(zip));
        assertTrue(Files.size(zip) > 0);
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zip))) {
            ZipEntry entry = zis.getNextEntry();
            assertNotNull(entry);
            assertEquals("data.txt", entry.getName());
        }
    }

    @Test
    @DisplayName("getFileExtension() returns the extension after the last dot")
    void getFileExtension_returnsExtension() throws Exception {
        KristaMediaClient client = new KristaMediaClient();
        Method method = KristaMediaClient.class.getDeclaredMethod("getFileExtension", String.class);
        method.setAccessible(true);

        assertEquals("pdf", method.invoke(client, "report.pdf"));
        assertEquals("gz", method.invoke(client, "archive.tar.gz"));
    }

    @Test
    @DisplayName("getFileExtension() rejects a name without an extension")
    void getFileExtension_noDot_throws() throws Exception {
        KristaMediaClient client = new KristaMediaClient();
        Method method = KristaMediaClient.class.getDeclaredMethod("getFileExtension", String.class);
        method.setAccessible(true);

        InvocationTargetException wrapper =
                assertThrows(InvocationTargetException.class, () -> method.invoke(client, "noextension"));
        assertInstanceOf(IllegalArgumentException.class, wrapper.getCause());
    }

    @Test
    @DisplayName("isUnsupportedFileFormat() flags blocked extensions and passes safe ones")
    void isUnsupportedFileFormat_classifiesExtensions() throws Exception {
        KristaMediaClient client = new KristaMediaClient();
        Method method = KristaMediaClient.class.getDeclaredMethod("isUnsupportedFileFormat", String.class);
        method.setAccessible(true);

        assertTrue((boolean) method.invoke(client, "malware.exe"));
        assertTrue((boolean) method.invoke(client, "page.jsp"));
        assertFalse((boolean) method.invoke(client, "document.pdf"));
        assertFalse((boolean) method.invoke(client, "image.png"));
    }
}
