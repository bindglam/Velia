package io.github.bindglam.velia.resource;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

public interface ResourceRegistry {
    void registerTexture(@NotNull TextureAsset texture);

    boolean unregisterTexture(@NotNull Key key);

    @Nullable TextureAsset texture(@NotNull Key key);

    @NotNull Collection<TextureAsset> textures();
}
