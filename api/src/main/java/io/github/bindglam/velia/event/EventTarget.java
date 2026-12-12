package io.github.bindglam.velia.event;

import io.github.bindglam.velia.geometry.Rect;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface EventTarget {
    @Nullable String key();

    @NotNull Rect layoutBounds();

    boolean hasPointerCapture();
}
