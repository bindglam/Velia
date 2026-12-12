package io.github.bindglam.velia.layout;

import io.github.bindglam.velia.geometry.Rect;
import io.github.bindglam.velia.geometry.Size2D;
import io.github.bindglam.velia.style.Style;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface LayoutNode {
    @NotNull Style style();

    @NotNull List<? extends LayoutNode> children();

    @NotNull Size2D measure(@NotNull BoxConstraints constraints);

    void place(float x, float y);

    @NotNull Size2D measuredSize();

    @NotNull Rect bounds();
}
