package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Rect;
import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.style.Modifier;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record Image(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull Key texture,
        @NotNull Rect uv,
        @Nullable Rgba tint
) implements Element {
    public static final Rect FULL_UV = new Rect(0f, 0f, 1f, 1f);

    public Image {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(texture, "texture");
        Objects.requireNonNull(uv, "uv");
    }

    public static @NotNull Image of(@NotNull Key texture) {
        return new Image(null, Modifier.empty(), texture, FULL_UV, null);
    }

    public static @NotNull Builder builder(@NotNull Key texture) {
        return new Builder(texture);
    }

    public @NotNull Image key(@Nullable String key) {
        return new Image(key, modifier, texture, uv, tint);
    }

    public @NotNull Image modifier(@NotNull Modifier modifier) {
        return new Image(key, modifier, texture, uv, tint);
    }

    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private Key texture;
        private Rect uv = FULL_UV;
        private @Nullable Rgba tint;

        private Builder(@NotNull Key texture) {
            this.texture = Objects.requireNonNull(texture, "texture");
        }

        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }
        public @NotNull Builder texture(@NotNull Key texture) { this.texture = Objects.requireNonNull(texture, "texture"); return this; }
        public @NotNull Builder uv(@NotNull Rect uv) { this.uv = uv; return this; }
        public @NotNull Builder tint(@Nullable Rgba tint) { this.tint = tint; return this; }

        public @NotNull Image build() {
            return new Image(key, modifier, texture, uv, tint);
        }
    }
}
