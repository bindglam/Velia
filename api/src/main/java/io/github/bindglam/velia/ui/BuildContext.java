package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.reactive.ContextKey;
import io.github.bindglam.velia.reactive.Disposable;
import io.github.bindglam.velia.reactive.MutableState;
import io.github.bindglam.velia.reactive.State;
import io.github.bindglam.velia.runtime.UiSession;
import io.github.bindglam.velia.style.Theme;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public interface BuildContext {
    @NotNull UiSession session();

    default @NotNull Theme theme() {
        return require(Theme.CONTEXT_KEY);
    }

    <T> @Nullable T get(@NotNull ContextKey<T> key);

    <T> @NotNull T require(@NotNull ContextKey<T> key);

    <T> T watch(@NotNull State<T> state);

    <T> @NotNull MutableState<T> rememberState(@NotNull String id, @NotNull Supplier<T> initialValue);

    void onDispose(@NotNull Disposable disposable);

    @NotNull OverlayHandle showOverlay(@NotNull Element element);
}
