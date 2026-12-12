package io.github.bindglam.velia.resource;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.Objects;

public record ModelAsset(
        @NotNull Key key,
        @NotNull Path modelJsonPath
) {
    public ModelAsset {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(modelJsonPath, "modelJsonPath");
    }

    public static @NotNull ModelAsset of(@NotNull Key key, @NotNull Path modelJsonPath) {
        return new ModelAsset(key, modelJsonPath);
    }
}
