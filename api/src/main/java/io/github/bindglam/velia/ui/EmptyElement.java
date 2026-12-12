package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class EmptyElement implements Element {
    public static final EmptyElement INSTANCE = new EmptyElement();

    private EmptyElement() {
    }

    @Override
    public @Nullable String key() {
        return null;
    }

    @Override
    public @NotNull Modifier modifier() {
        return Modifier.empty();
    }
}
