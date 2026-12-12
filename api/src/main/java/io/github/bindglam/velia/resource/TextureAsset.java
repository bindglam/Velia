package io.github.bindglam.velia.resource;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Objects;

public record TextureAsset(
        @NotNull Key key,
        @NotNull AssetSource source,
        boolean generateItemModel
) {
    public TextureAsset {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(source, "source");
    }

    public static @NotNull TextureAsset of(@NotNull Key key, @NotNull AssetSource source) {
        return new TextureAsset(key, source, true);
    }

    public static @NotNull TextureAsset of(@NotNull Key key, @NotNull AssetSource source, boolean generateItemModel) {
        return new TextureAsset(key, source, generateItemModel);
    }

    public static @NotNull TextureAsset of(@NotNull Key key, @NotNull Path imagePath) {
        return new TextureAsset(key, AssetSource.ofPath(imagePath), true);
    }

    public static @NotNull TextureAsset ofBytes(@NotNull Key key, byte @NotNull [] pngBytes) {
        return new TextureAsset(key, AssetSource.ofBytes(pngBytes), true);
    }

    public static @NotNull TextureAsset ofImage(@NotNull Key key, @NotNull BufferedImage image) {
        return new TextureAsset(key, AssetSource.ofImage(image), true);
    }

    public static @NotNull TextureAsset ofResource(
            @NotNull Key key,
            @NotNull ClassLoader classLoader,
            @NotNull String resourcePath
    ) {
        return new TextureAsset(key, AssetSource.ofResource(classLoader, resourcePath), true);
    }

    public static @NotNull TextureAsset raw(@NotNull Key key, @NotNull AssetSource source) {
        return new TextureAsset(key, source, false);
    }

    public static @NotNull TextureAsset raw(@NotNull Key key, @NotNull Path imagePath) {
        return new TextureAsset(key, AssetSource.ofPath(imagePath), false);
    }
}
