package io.github.bindglam.velia.resource;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.Objects;

public record TextureAsset(
        @NotNull Key key,
        @NotNull Path imagePath
) {
    public TextureAsset {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(imagePath, "imagePath");
    }

    public static @NotNull TextureAsset of(@NotNull Key key, @NotNull Path imagePath) {
        return new TextureAsset(key, imagePath);
    }
}
