package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

public record Transform3D(
        @NotNull Vec3 translation,
        @NotNull Vec3 rotationDegrees,
        @NotNull Vec3 scale
) {
    public static final Transform3D IDENTITY = new Transform3D(Vec3.ZERO, Vec3.ZERO, Vec3.ONE);

    public @NotNull Transform3D withTranslation(@NotNull Vec3 translation) {
        return new Transform3D(translation, rotationDegrees, scale);
    }

    public @NotNull Transform3D withRotationDegrees(@NotNull Vec3 rotationDegrees) {
        return new Transform3D(translation, rotationDegrees, scale);
    }

    public @NotNull Transform3D withScale(@NotNull Vec3 scale) {
        return new Transform3D(translation, rotationDegrees, scale);
    }

    public @NotNull Transform3D lerp(@NotNull Transform3D target, float t) {
        return new Transform3D(
                translation.lerp(target.translation, t),
                rotationDegrees.lerp(target.rotationDegrees, t),
                scale.lerp(target.scale, t)
        );
    }
}
