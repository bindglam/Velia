package io.github.bindglam.velia.resource;

import org.jetbrains.annotations.NotNull;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

@FunctionalInterface
public interface AssetSource {

    byte @NotNull [] readBytes() throws IOException;

    static @NotNull AssetSource ofBytes(byte @NotNull [] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        byte[] copy = bytes.clone();
        return copy::clone;
    }

    static @NotNull AssetSource ofPath(@NotNull Path path) {
        Objects.requireNonNull(path, "path");
        return () -> Files.readAllBytes(path);
    }

    static @NotNull AssetSource ofResource(@NotNull ClassLoader classLoader, @NotNull String resourcePath) {
        Objects.requireNonNull(classLoader, "classLoader");
        Objects.requireNonNull(resourcePath, "resourcePath");
        String normalized = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("resourcePath must not be blank");
        }
        return () -> {
            try (InputStream stream = classLoader.getResourceAsStream(normalized)) {
                if (stream == null) {
                    throw new IOException("Classpath resource not found: " + normalized);
                }
                return stream.readAllBytes();
            }
        };
    }

    static @NotNull AssetSource ofImage(@NotNull BufferedImage image) {
        Objects.requireNonNull(image, "image");
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            if (!ImageIO.write(image, "png", baos)) {
                throw new IllegalStateException("No PNG ImageIO writer available");
            }
            return ofBytes(baos.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to encode image as PNG", e);
        }
    }
}
