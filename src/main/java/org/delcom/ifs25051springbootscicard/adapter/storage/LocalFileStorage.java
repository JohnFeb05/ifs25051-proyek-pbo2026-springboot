package org.delcom.ifs25051springbootscicard.adapter.storage;

import org.delcom.ifs25051springbootscicard.domain.gateway.FileStorage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

public class LocalFileStorage implements FileStorage {
    private final Path uploadDirectory;

    public LocalFileStorage(String directory) {
        this.uploadDirectory = Path.of(directory).toAbsolutePath().normalize();
    }

    @Override
    public String store(InputStream input, String originalFilename) {
        String extension = "";
        if (originalFilename != null) {
            String name = Path.of(originalFilename).getFileName().toString();
            int dot = name.lastIndexOf('.');
            if (dot >= 0 && dot < name.length() - 1) {
                String candidate = name.substring(dot).toLowerCase(Locale.ROOT);
                if (candidate.matches("\\.(png|jpe?g|webp)")) extension = candidate;
            }
        }
        if (input == null || extension.isEmpty()) {
            throw new IllegalArgumentException("Unggahan harus berupa gambar PNG, JPEG, atau WebP.");
        }
        String filename = UUID.randomUUID() + extension;
        try (InputStream source = input) {
            byte[] content = source.readNBytes(10 * 1024 * 1024 + 1);
            if (content.length > 10 * 1024 * 1024) throw new IllegalArgumentException("Ukuran gambar melebihi 10 MB.");
            if (!isSupportedImage(content, extension)) {
                throw new IllegalArgumentException("Isi file tidak sesuai dengan format gambar yang diizinkan.");
            }
            Files.createDirectories(uploadDirectory);
            Path target = resolveTarget(uploadDirectory, filename);
            Files.write(target, content);
            return "/uploads/" + filename;
        } catch (IOException exception) {
            throw new IllegalStateException("Gagal menyimpan file unggahan.", exception);
        }
    }

    static Path resolveTarget(Path directory, String filename) {
        Path target = directory.resolve(filename).normalize();
        if (!target.startsWith(directory)) throw new IllegalArgumentException("Nama file tidak valid.");
        return target;
    }

    private static boolean isSupportedImage(byte[] bytes, String extension) {
        if (extension.equals(".png")) {
            byte[] signature = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};
            return startsWith(bytes, signature);
        }
        if (extension.equals(".jpg") || extension.equals(".jpeg")) {
            return bytes.length >= 3 && (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8
                    && (bytes[2] & 0xff) == 0xff;
        }
        return bytes.length >= 12 && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F'
                && bytes[3] == 'F' && bytes[8] == 'W' && bytes[9] == 'E'
                && bytes[10] == 'B' && bytes[11] == 'P';
    }

    private static boolean startsWith(byte[] bytes, byte[] prefix) {
        if (bytes.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) if (bytes[i] != prefix[i]) return false;
        return true;
    }
}
