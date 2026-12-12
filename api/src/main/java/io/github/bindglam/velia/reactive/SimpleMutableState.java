package io.github.bindglam.velia.reactive;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

final class SimpleMutableState<T> implements MutableState<T> {
    private final CopyOnWriteArrayList<Consumer<T>> listeners = new CopyOnWriteArrayList<>();
    private volatile T value;

    SimpleMutableState(T initialValue) {
        this.value = initialValue;
    }

    @Override
    public T get() {
        return value;
    }

    @Override
    public void set(T value) {
        if (Objects.equals(this.value, value)) {
            return;
        }
        this.value = value;
        for (Consumer<T> listener : listeners) {
            listener.accept(value);
        }
    }

    @Override
    public @NotNull Disposable subscribe(@NotNull Consumer<T> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }
}
