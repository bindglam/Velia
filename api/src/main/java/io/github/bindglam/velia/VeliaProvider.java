package io.github.bindglam.velia;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VeliaProvider {
    private static @Nullable Velia instance = null;

    private VeliaProvider() {
        throw new UnsupportedOperationException();
    }

    public static @NotNull Velia get() {
        if(VeliaProvider.instance == null)
            throw new IllegalStateException("Not initialized");
        return VeliaProvider.instance;
    }

    @ApiStatus.Internal
    static void register(@NotNull Velia velia) {
        if(VeliaProvider.instance != null)
            throw new IllegalStateException("Already initialized");
        VeliaProvider.instance = velia;
    }

    @ApiStatus.Internal
    static void unregister() {
        if(VeliaProvider.instance == null)
            throw new IllegalStateException("Not initialized");
        VeliaProvider.instance = null;
    }
}
