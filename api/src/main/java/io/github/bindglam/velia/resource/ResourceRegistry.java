package io.github.bindglam.velia.resource;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

public interface ResourceRegistry {
    void registerFont(@NotNull FontAsset font);

    void registerModel(@NotNull ModelAsset model);

    void registerTexture(@NotNull TextureAsset texture);

    @Nullable FontAsset font(@NotNull Key key);

    @Nullable ModelAsset model(@NotNull Key key);

    @Nullable TextureAsset texture(@NotNull Key key);

    @NotNull Collection<FontAsset> fonts();

    @NotNull Collection<ModelAsset> models();

    @NotNull Collection<TextureAsset> textures();
}
