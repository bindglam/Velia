package io.github.bindglam.velia.resource;

import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Objects;

public record ResourcePackInfo(
        @NotNull Path zipPath,
        @NotNull String sha1Hex,
        int entryCount,
        @NotNull Instant builtAt
) {
    public ResourcePackInfo {
        Objects.requireNonNull(zipPath, "zipPath");
        Objects.requireNonNull(sha1Hex, "sha1Hex");
        Objects.requireNonNull(builtAt, "builtAt");
        if (entryCount < 0) {
            throw new IllegalArgumentException("entryCount must be >= 0: " + entryCount);
        }
    }
}
