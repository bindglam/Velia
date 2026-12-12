package io.github.bindglam.velia.reactive;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Default {@link Derived} implementation that caches the computed value, subscribes to upstream {@link State} dependencies,
 * and notifies listeners when the recomputed value changes.
 *
 * <p>계산된 값을 캐시하고 상위 {@link State} 의존성을 구독하며, 재계산 결과가 변경되면 리스너에게 알리는 기본 {@link Derived} 구현체입니다.</p>
 *
 * @param <T> type of the derived value. / 파생 값의 타입.
 */
final class SimpleDerivedState<T> implements Derived<T> {
    private final Supplier<T> computation;
    private final CopyOnWriteArrayList<Consumer<T>> listeners = new CopyOnWriteArrayList<>();
    private final List<Disposable> subscriptions;
    private volatile T cachedValue;
    private volatile boolean disposed = false;

    /**
     * Creates a derived state evaluated immediately and whenever any dependency emits a change.
     *
     * <p>즉시 평가되며 의존성 중 하나라도 변경을 방출할 때마다 재평가되는 파생 상태를 생성합니다.</p>
     *
     * @param computation  supplier producing the derived value. / 파생 값을 생성하는 공급자.
     * @param dependencies upstream states to observe for changes. / 변경을 관찰할 상위 상태 목록.
     */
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

    /**
     * Returns the latest cached derived value.
     *
     * <p>가장 최근에 캐시된 파생 값을 반환합니다.</p>
     *
     * @return current cached value. / 현재 캐시된 값.
     */
    @Override
    public T get() {
        return cachedValue;
    }

    /**
     * Registers a change listener that is invoked when the derived value changes.
     *
     * <p>파생 값이 변경될 때 호출되는 변경 리스너를 등록합니다.</p>
     *
     * @param listener consumer receiving updated values. / 갱신된 값을 전달받는 소비자.
     * @return disposable handle that removes the listener. / 리스너를 제거하는 해제 핸들.
     */
    @Override
    public @NotNull Disposable subscribe(@NotNull Consumer<T> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    /**
     * Marks this derived state as disposed, unsubscribes from all upstream dependencies, and clears listeners.
     *
     * <p>이 파생 상태를 해제 상태로 표시하고 모든 상위 의존성 구독을 해지하며 리스너를 비웁니다.</p>
     */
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
