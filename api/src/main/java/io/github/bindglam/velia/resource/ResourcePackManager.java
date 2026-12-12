package io.github.bindglam.velia.resource;

import io.github.bindglam.velia.reactive.Disposable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.function.Consumer;

public interface ResourcePackManager {
    @NotNull Path outputPath();

    @Nullable ResourcePackInfo currentPack();

    boolean isDirty();

    @NotNull ResourcePackInfo rebuild();

    @NotNull Disposable onPackBuilt(@NotNull Consumer<ResourcePackInfo> listener);
}
