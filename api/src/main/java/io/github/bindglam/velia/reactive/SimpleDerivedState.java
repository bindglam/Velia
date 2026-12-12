package io.github.bindglam.velia.reactive;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class SimpleDerivedState<T> implements Derived<T> {
    private final Supplier<T> computation;
    private final CopyOnWriteArrayList<Consumer<T>> listeners = new CopyOnWriteArrayList<>();
    private final List<Disposable> subscriptions;
    private volatile T cachedValue;
    private volatile boolean disposed = false;

    SimpleDerivedState(@NotNull Supplier<T> computation, @NotNull State<?>... dependencies) {
        this.computation = computation;
        this.cachedValue = computation.get();
        this.subscriptions = new ArrayList<>(dependencies.length);
        for (State<?> dependency : dependencies) {
            subscriptions.add(dependency.subscribe(ignored -> recompute()));
        }
    }

    private void recompute() {
        if (disposed) {
            return;
        }
        T next = computation.get();
        if (Objects.equals(cachedValue, next)) {
            return;
        }
        cachedValue = next;
        for (Consumer<T> listener : listeners) {
            listener.accept(next);
        }
    }

    @Override
    public T get() {
        return cachedValue;
    }

    @Override
    public @NotNull Disposable subscribe(@NotNull Consumer<T> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    @Override
    public void dispose() {
        if (disposed) {
            return;
        }
        disposed = true;
        for (Disposable subscription : subscriptions) {
            subscription.dispose();
        }
        subscriptions.clear();
        listeners.clear();
    }
}
