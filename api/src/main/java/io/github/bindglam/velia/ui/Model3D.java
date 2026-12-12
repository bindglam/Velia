package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Transform3D;
import io.github.bindglam.velia.geometry.Vec3;
import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record Model3D(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull List<ModelPart> parts,
        @NotNull Transform3D baseTransform,
        @NotNull Vec3 spinVelocity,
        boolean dragToRotate,
        @Nullable Rgba ambientGlow,
        float ambientGlowRadius
) implements Element {
    public Model3D {
        Objects.requireNonNull(modifier, "modifier");
        parts = List.copyOf(parts);
        Objects.requireNonNull(baseTransform, "baseTransform");
        Objects.requireNonNull(spinVelocity, "spinVelocity");
        if (!Float.isFinite(ambientGlowRadius) || ambientGlowRadius < 0f) {
            throw new IllegalArgumentException("ambientGlowRadius must be finite and >= 0: " + ambientGlowRadius);
        }
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public @NotNull Model3D key(@Nullable String key) {
        return new Model3D(key, modifier, parts, baseTransform, spinVelocity, dragToRotate, ambientGlow, ambientGlowRadius);
    }

    public @NotNull Model3D modifier(@NotNull Modifier modifier) {
        return new Model3D(key, modifier, parts, baseTransform, spinVelocity, dragToRotate, ambientGlow, ambientGlowRadius);
    }

    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private final List<ModelPart> parts = new ArrayList<>();
        private Transform3D baseTransform = Transform3D.IDENTITY;
        private Vec3 spinVelocity = Vec3.ZERO;
        private boolean dragToRotate = false;
        private @Nullable Rgba ambientGlow;
        private float ambientGlowRadius = 0f;

        private Builder() {}

        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }
        public @NotNull Builder part(@NotNull ModelPart part) { this.parts.add(Objects.requireNonNull(part, "part")); return this; }
        public @NotNull Builder parts(@NotNull List<ModelPart> parts) { this.parts.addAll(parts); return this; }
        public @NotNull Builder baseTransform(@NotNull Transform3D baseTransform) { this.baseTransform = baseTransform; return this; }
        public @NotNull Builder spinVelocity(@NotNull Vec3 spinVelocity) { this.spinVelocity = spinVelocity; return this; }
        public @NotNull Builder dragToRotate(boolean dragToRotate) { this.dragToRotate = dragToRotate; return this; }
        public @NotNull Builder ambientGlow(@Nullable Rgba color, float radius) { this.ambientGlow = color; this.ambientGlowRadius = radius; return this; }

        public @NotNull Model3D build() {
            return new Model3D(key, modifier, parts, baseTransform, spinVelocity, dragToRotate, ambientGlow, ambientGlowRadius);
        }
    }
}
