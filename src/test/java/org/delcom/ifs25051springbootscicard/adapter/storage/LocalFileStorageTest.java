package org.delcom.ifs25051springbootscicard.adapter.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalFileStorageTest {
    @TempDir
    Path tempDirectory;

    @Test
    void storesSupportedImageTypesWithNormalizedExtensions() throws IOException {
        var storage = new LocalFileStorage(tempDirectory.resolve("uploads").toString());
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 1};
        byte[] jpeg = {(byte) 0xff, (byte) 0xd8, (byte) 0xff, 1};
        byte[] webp = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P', 1};

        String pngPath = storage.store(new ByteArrayInputStream(png), "image.PNG");
        String jpgPath = storage.store(new ByteArrayInputStream(jpeg), "image.jpg");
        String jpegPath = storage.store(new ByteArrayInputStream(jpeg), "image.jpeg");
        String webpPath = storage.store(new ByteArrayInputStream(webp), "image.webp");

        assertTrue(pngPath.endsWith(".png"));
        assertTrue(jpgPath.endsWith(".jpg"));
        assertTrue(jpegPath.endsWith(".jpeg"));
        assertTrue(webpPath.endsWith(".webp"));
        assertArrayEquals(png, Files.readAllBytes(tempDirectory.resolve("uploads")
                .resolve(Path.of(pngPath).getFileName())));
    }

    @Test
    void rejectsMissingOrUnsupportedNamesAndInvalidImageContents() {
        var storage = new LocalFileStorage(tempDirectory.resolve("uploads").toString());
        assertThrows(IllegalArgumentException.class, () -> storage.store(null, "image.png"));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[8]), null));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[8]), "image.png"));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[8]), "image.gif"));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[8]), "image"));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[8]), "image."));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[7]), "image.png"));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[]{1, 2, 3}), "image.jpg"));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[]{(byte) 0xff, (byte) 0xd8}), "image.jpg"));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[]{(byte) 0xff, 0, (byte) 0xff}), "image.jpg"));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[]{(byte) 0xff, (byte) 0xd8, 0}), "image.jpg"));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[12]), "image.webp"));
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[11]), "image.webp"));
        assertRejectedWebp(new byte[]{'R', 0, 0, 0, 0, 0, 0, 0, 'W', 'E', 'B', 'P'});
        assertRejectedWebp(new byte[]{'R', 'I', 0, 0, 0, 0, 0, 0, 'W', 'E', 'B', 'P'});
        assertRejectedWebp(new byte[]{'R', 'I', 'F', 0, 0, 0, 0, 0, 'W', 'E', 'B', 'P'});
        assertRejectedWebp(new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 0, 'E', 'B', 'P'});
        assertRejectedWebp(new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 0, 'B', 'P'});
        assertRejectedWebp(new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 0, 'P'});
        assertRejectedWebp(new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 0});
    }

    @Test
    void rejectsOversizedContentAndReportsStorageFailures() throws IOException {
        var storage = new LocalFileStorage(tempDirectory.resolve("uploads").toString());
        byte[] oversized = new byte[10 * 1024 * 1024 + 1];
        oversized[0] = (byte) 0x89;
        oversized[1] = 'P';
        oversized[2] = 'N';
        oversized[3] = 'G';
        oversized[4] = 13;
        oversized[5] = 10;
        oversized[6] = 26;
        oversized[7] = 10;
        assertThrows(IllegalArgumentException.class,
                () -> storage.store(new ByteArrayInputStream(oversized), "large.png"));

        Path fileInsteadOfDirectory = tempDirectory.resolve("not-a-directory");
        Files.writeString(fileInsteadOfDirectory, "file");
        var failingStorage = new LocalFileStorage(fileInsteadOfDirectory.resolve("uploads").toString());
        assertThrows(IllegalStateException.class,
                () -> failingStorage.store(new ByteArrayInputStream(new byte[]{
                        (byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10
                }), "valid.png"));

        InputStream broken = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("read failed");
            }
        };
        assertThrows(IllegalStateException.class, () -> storage.store(broken, "image.png"));
    }

    @Test
    void preventsResolvedUploadPathsFromEscapingTheUploadDirectory() {
        Path directory = tempDirectory.resolve("uploads").toAbsolutePath().normalize();

        assertEquals(directory.resolve("image.png"), LocalFileStorage.resolveTarget(directory, "image.png"));
        assertThrows(IllegalArgumentException.class,
                () -> LocalFileStorage.resolveTarget(directory, Path.of("..", "outside.png").toString()));
    }

    private void assertRejectedWebp(byte[] content) {
        assertThrows(IllegalArgumentException.class,
                () -> new LocalFileStorage(tempDirectory.resolve("webp").toString())
                        .store(new ByteArrayInputStream(content), "image.webp"));
    }
}
