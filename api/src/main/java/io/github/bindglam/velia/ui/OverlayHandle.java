package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.reactive.Disposable;
import org.jetbrains.annotations.NotNull;

public interface OverlayHandle extends Disposable {
    void update(@NotNull Element element);

    boolean isActive();
}
