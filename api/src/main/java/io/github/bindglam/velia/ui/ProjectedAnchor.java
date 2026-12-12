package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Vec2;
import io.github.bindglam.velia.geometry.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public sealed interface ProjectedAnchor permits
        ProjectedAnchor.ScreenPoint,
        ProjectedAnchor.ElementAnchor,
        ProjectedAnchor.ModelPartAnchor {

    static @NotNull ScreenPoint screen(@NotNull Vec2 point) {
        return new ScreenPoint(point);
    }

    static @NotNull ElementAnchor element(@NotNull String elementKey, @NotNull Vec2 normalizedPoint) {
        return new ElementAnchor(elementKey, normalizedPoint);
    }

    static @NotNull ModelPartAnchor modelPart(
            @NotNull String modelElementKey,
            @NotNull String partId,
            @NotNull Vec3 localOffset
    ) {
        return new ModelPartAnchor(modelElementKey, partId, localOffset);
    }

    static @NotNull ModelPartAnchor modelPart(@NotNull String modelElementKey, @NotNull String partId) {
        return new ModelPartAnchor(modelElementKey, partId, Vec3.ZERO);
    }

    record ScreenPoint(@NotNull Vec2 point) implements ProjectedAnchor {
        public ScreenPoint {
            Objects.requireNonNull(point, "point");
        }
    }

    record ElementAnchor(@NotNull String elementKey, @NotNull Vec2 normalizedPoint) implements ProjectedAnchor {
        public ElementAnchor {
            Objects.requireNonNull(elementKey, "elementKey");
            Objects.requireNonNull(normalizedPoint, "normalizedPoint");
        }
    }

    record ModelPartAnchor(
            @NotNull String modelElementKey,
            @NotNull String partId,
            @NotNull Vec3 localOffset
    ) implements ProjectedAnchor {
        public ModelPartAnchor {
            Objects.requireNonNull(modelElementKey, "modelElementKey");
            Objects.requireNonNull(partId, "partId");
            Objects.requireNonNull(localOffset, "localOffset");
        }
    }
}
