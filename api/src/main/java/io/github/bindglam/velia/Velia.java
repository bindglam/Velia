package io.github.bindglam.velia;

import io.github.bindglam.velia.resource.ResourcePackManager;
import io.github.bindglam.velia.resource.ResourceRegistry;
import io.github.bindglam.velia.runtime.UiManager;
import org.jetbrains.annotations.NotNull;

public interface Velia {
    @NotNull UiManager ui();

    @NotNull ResourceRegistry resources();

    @NotNull ResourcePackManager packs();
}
