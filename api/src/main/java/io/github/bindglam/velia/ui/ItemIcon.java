package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.style.Modifier;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public record ItemIcon(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull ItemStack item,
        @Nullable Rgba tint
) implements Element {
    public ItemIcon {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(item, "item");
        item = item.clone();
    }

    @Override
    public @NotNull ItemStack item() {
        return item.clone();
    }

    public static @NotNull ItemIcon of(@NotNull ItemStack item) {
        return new ItemIcon(null, Modifier.empty(), item, null);
    }

    public static @NotNull Builder builder(@NotNull ItemStack item) {
        return new Builder(item);
    }

    public @NotNull ItemIcon key(@Nullable String key) {
        return new ItemIcon(key, modifier, item, tint);
    }

    public @NotNull ItemIcon modifier(@NotNull Modifier modifier) {
        return new ItemIcon(key, modifier, item, tint);
    }

    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private ItemStack item;
        private @Nullable Rgba tint;

        private Builder(@NotNull ItemStack item) {
            this.item = Objects.requireNonNull(item, "item").clone();
        }

        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }
        public @NotNull Builder item(@NotNull ItemStack item) { this.item = Objects.requireNonNull(item, "item").clone(); return this; }
        public @NotNull Builder tint(@Nullable Rgba tint) { this.tint = tint; return this; }

        public @NotNull ItemIcon build() {
            return new ItemIcon(key, modifier, item, tint);
        }
    }
}
