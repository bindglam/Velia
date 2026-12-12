package io.github.bindglam.velia.render;

import io.github.bindglam.velia.layout.TextMetricsProvider;
import io.github.bindglam.velia.runtime.UiSession;
import org.jetbrains.annotations.NotNull;

public interface RenderBackend {
    void mount(@NotNull UiSession session);

    void commit(@NotNull UiSession session, @NotNull RenderFrame frame);

    void unmount(@NotNull UiSession session);

    @NotNull TextMetricsProvider textMetrics();
}
