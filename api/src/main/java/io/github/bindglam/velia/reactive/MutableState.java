package io.github.bindglam.velia.reactive;

import org.jetbrains.annotations.NotNull;

import java.util.function.UnaryOperator;

public interface MutableState<T> extends State<T> {
    void set(T value);

    default void update(@NotNull UnaryOperator<T> updater) {
        set(updater.apply(get()));
    }
}
