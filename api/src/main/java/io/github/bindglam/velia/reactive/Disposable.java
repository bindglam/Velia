package io.github.bindglam.velia.reactive;

@FunctionalInterface
public interface Disposable {
    Disposable NOOP = () -> {};

    void dispose();
}
