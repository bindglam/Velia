package io.github.bindglam.velia.resource;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.Objects;

public record FontAsset(
        @NotNull Key key,
        @NotNull Path sourcePath,
        float size,
        float oversample,
        float shiftX,
        float shiftY
) {
    public FontAsset {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(sourcePath, "sourcePath");
        if (!Float.isFinite(size) || size <= 0f) {
            throw new IllegalArgumentException("size must be finite and > 0: " + size);
        }
        if (!Float.isFinite(oversample) || oversample <= 0f) {
            throw new IllegalArgumentException("oversample must be finite and > 0: " + oversample);
        }
        if (!Float.isFinite(shiftX) || !Float.isFinite(shiftY)) {
            throw new IllegalArgumentException("shift must be finite");
        }
    }

    public static @NotNull FontAsset of(@NotNull Key key, @NotNull Path sourcePath) {
        return new FontAsset(key, sourcePath, 11f, 8f, 0f, 0f);
    }

    public static @NotNull FontAsset of(@NotNull Key key, @NotNull Path sourcePath, float size, float oversample) {
        return new FontAsset(key, sourcePath, size, oversample, 0f, 0f);
    }
}
