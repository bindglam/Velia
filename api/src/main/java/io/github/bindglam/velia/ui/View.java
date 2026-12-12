package io.github.bindglam.velia.ui;

import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface View {
    @NotNull Element build(@NotNull BuildContext context);

    default void onMount(@NotNull BuildContext context) {
    }

    default void onUnmount(@NotNull BuildContext context) {
    }
}
