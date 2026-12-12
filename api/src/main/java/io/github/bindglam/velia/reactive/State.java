package io.github.bindglam.velia.reactive;

import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;
import java.util.function.Supplier;

public interface State<T> {
    T get();

    @NotNull Disposable subscribe(@NotNull Consumer<T> listener);

    static <T> @NotNull State<T> constant(T value) {
        return new State<>() {
            @Override
            public T get() {
                return value;
            }

            @Override
            public @NotNull Disposable subscribe(@NotNull Consumer<T> listener) {
                return Disposable.NOOP;
            }
        };
    }

    static <T> @NotNull MutableState<T> mutable(T initialValue) {
        return new SimpleMutableState<>(initialValue);
    }

    static <T> @NotNull Derived<T> derived(@NotNull Supplier<T> computation, @NotNull State<?>... dependencies) {
        return new SimpleDerivedState<>(computation, dependencies);
    }
}
