package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public sealed interface Element permits
        EmptyElement,
        ViewElement,
        ContextProvider,
        Box,
        Flex,
        Stack,
        ScrollArea,
        Text,
        ItemIcon,
        Image,
        Model3D,
        Callout,
        OverlayPortal {

    @Nullable String key();

    default @NotNull Modifier modifier() {
        return Modifier.empty();
    }

    static @NotNull EmptyElement empty() {
        return EmptyElement.INSTANCE;
    }

    static @NotNull ViewElement of(@NotNull View view) {
        return new ViewElement(null, Modifier.empty(), view);
    }

    static @NotNull ViewElement of(@NotNull String key, @NotNull View view) {
        return new ViewElement(key, Modifier.empty(), view);
    }
}
