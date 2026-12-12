package io.github.bindglam.velia.layout;

import io.github.bindglam.velia.geometry.Size2D;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface LayoutPolicy {
    @NotNull Size2D layout(@NotNull LayoutNode container, @NotNull BoxConstraints constraints);
}
