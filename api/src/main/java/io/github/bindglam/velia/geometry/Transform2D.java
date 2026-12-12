package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

public record Transform2D(
        @NotNull Vec2 translation,
        @NotNull Vec2 scale,
        float rotationDegrees,
        @NotNull Vec2 origin
) {
    public static final Transform2D IDENTITY = new Transform2D(Vec2.ZERO, Vec2.ONE, 0f, new Vec2(0.5f, 0.5f));

    public Transform2D {
        if (!Float.isFinite(rotationDegrees)) {
            throw new IllegalArgumentException("rotationDegrees must be finite");
        }
    }

    public @NotNull Transform2D withTranslation(@NotNull Vec2 translation) {
        return new Transform2D(translation, scale, rotationDegrees, origin);
    }

    public @NotNull Transform2D withScale(@NotNull Vec2 scale) {
        return new Transform2D(translation, scale, rotationDegrees, origin);
    }

    public @NotNull Transform2D withRotationDegrees(float rotationDegrees) {
        return new Transform2D(translation, scale, rotationDegrees, origin);
    }

    public @NotNull Transform2D withOrigin(@NotNull Vec2 origin) {
        return new Transform2D(translation, scale, rotationDegrees, origin);
    }

    public @NotNull Transform2D lerp(@NotNull Transform2D target, float t) {
        return new Transform2D(
                translation.lerp(target.translation, t),
                scale.lerp(target.scale, t),
                rotationDegrees + (target.rotationDegrees - rotationDegrees) * t,
                origin.lerp(target.origin, t)
        );
    }
}
