package io.github.bindglam.velia.ui;

import org.jetbrains.annotations.Nullable;

public final class EmptyElement implements Element {
    public static final EmptyElement INSTANCE = new EmptyElement();

    private EmptyElement() {
    }

    @Override
    public @Nullable String key() {
        return null;
    }
}
