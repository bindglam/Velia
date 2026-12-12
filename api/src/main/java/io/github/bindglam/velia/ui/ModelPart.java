package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.event.EventListenerBinding;
import io.github.bindglam.velia.event.EventPhase;
import io.github.bindglam.velia.event.UiEvent;
import io.github.bindglam.velia.event.UiEventHandler;
import io.github.bindglam.velia.geometry.Transform3D;
import io.github.bindglam.velia.geometry.Vec3;
import io.github.bindglam.velia.style.OutlineStyle;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record ModelPart(
        @NotNull String id,
        @Nullable ItemStack item,
        @Nullable Key modelKey,
        @NotNull Transform3D localTransform,
        @NotNull Vec3 hitboxSize,
        @NotNull Vec3 hitboxOffset,
        @NotNull OutlineStyle normalOutline,
        @NotNull OutlineStyle hoverOutline,
        @NotNull List<EventListenerBinding<?>> eventListeners
) {
    public ModelPart {
        Objects.requireNonNull(id, "id");
        if (item == null && modelKey == null) {
            throw new IllegalArgumentException("ModelPart requires either item or modelKey: " + id);
        }
        item = item != null ? item.clone() : null;
        Objects.requireNonNull(localTransform, "localTransform");
        Objects.requireNonNull(hitboxSize, "hitboxSize");
        Objects.requireNonNull(hitboxOffset, "hitboxOffset");
        Objects.requireNonNull(normalOutline, "normalOutline");
        Objects.requireNonNull(hoverOutline, "hoverOutline");
        eventListeners = List.copyOf(eventListeners);
    }

    @Override
    public @Nullable ItemStack item() {
        return item != null ? item.clone() : null;
    }

    public static @NotNull Builder builder(@NotNull String id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final String id;
        private @Nullable ItemStack item;
        private @Nullable Key modelKey;
        private Transform3D localTransform = Transform3D.IDENTITY;
        private Vec3 hitboxSize = Vec3.ONE;
        private Vec3 hitboxOffset = Vec3.ZERO;
        private OutlineStyle normalOutline = OutlineStyle.NONE;
        private OutlineStyle hoverOutline = OutlineStyle.NONE;
        private final List<EventListenerBinding<?>> eventListeners = new ArrayList<>();

        private Builder(@NotNull String id) {
            this.id = Objects.requireNonNull(id, "id");
        }

        public @NotNull Builder item(@NotNull ItemStack item) {
            this.item = Objects.requireNonNull(item, "item").clone();
            return this;
        }

        public @NotNull Builder model(@NotNull Key modelKey) {
            this.modelKey = Objects.requireNonNull(modelKey, "modelKey");
            return this;
        }

        public @NotNull Builder localTransform(@NotNull Transform3D localTransform) {
            this.localTransform = localTransform;
            return this;
        }

        public @NotNull Builder hitbox(@NotNull Vec3 size, @NotNull Vec3 offset) {
            this.hitboxSize = size;
            this.hitboxOffset = offset;
            return this;
        }

        public @NotNull Builder normalOutline(@NotNull OutlineStyle normalOutline) {
            this.normalOutline = normalOutline;
            return this;
        }

        public @NotNull Builder hoverOutline(@NotNull OutlineStyle hoverOutline) {
            this.hoverOutline = hoverOutline;
            return this;
        }

        public @NotNull Builder onHoverEnter(@NotNull UiEventHandler<UiEvent.PartHoverEnter> handler) {
            eventListeners.add(EventListenerBinding.of(UiEvent.PartHoverEnter.class, EventPhase.TARGET, handler));
            return this;
        }

        public @NotNull Builder onHoverExit(@NotNull UiEventHandler<UiEvent.PartHoverExit> handler) {
            eventListeners.add(EventListenerBinding.of(UiEvent.PartHoverExit.class, EventPhase.TARGET, handler));
            return this;
        }

        public @NotNull Builder onClick(@NotNull UiEventHandler<UiEvent.PartClick> handler) {
            eventListeners.add(EventListenerBinding.of(UiEvent.PartClick.class, EventPhase.TARGET, handler));
            return this;
        }

        public @NotNull ModelPart build() {
            return new ModelPart(
                    id,
                    item,
                    modelKey,
                    localTransform,
                    hitboxSize,
                    hitboxOffset,
                    normalOutline,
                    hoverOutline,
                    eventListeners
            );
        }
    }
}
