package io.github.bindglam.velia.reactive;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Default {@link MutableState} implementation backed by a {@code volatile} value field and a {@link CopyOnWriteArrayList}
 * of change listeners.
 *
 * <p>{@code volatile} 값 필드와 변경 리스너용 {@link CopyOnWriteArrayList}를 기반으로 동작하는 기본 {@link MutableState} 구현체입니다.</p>
 *
 * @param <T> type of the stored value. / 저장된 값의 타입.
 */
final class SimpleMutableState<T> implements MutableState<T> {
    private final CopyOnWriteArrayList<Consumer<T>> listeners = new CopyOnWriteArrayList<>();
    private volatile T value;

    /**
     * Creates a mutable state initialized with the given value.
     *
     * <p>지정된 초기값으로 가변 상태를 생성합니다.</p>
     *
     * @param initialValue initial state value. / 초기 상태 값.
     */
    SimpleMutableState(T initialValue) {
        this.value = initialValue;
    }

    /**
     * Returns the current {@code volatile} state value.
     *
     * <p>현재 {@code volatile} 상태 값을 반환합니다.</p>
     *
     * @return current state value. / 현재 상태 값.
     */
    @Override
    public T get() {
        return value;
    }

    /**
     * Updates the value if {@link Objects#equals(Object, Object)} detects a change and notifies registered listeners.
     *
     * <p>{@link Objects#equals(Object, Object)} 기준으로 변경이 감지되면 값을 갱신하고 등록된 리스너에 알립니다.</p>
     *
     * @param value new state value. / 새 상태 값.
     */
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

    /**
     * Adds a listener to the {@link CopyOnWriteArrayList} and returns a disposable that removes it.
     *
     * <p>{@link CopyOnWriteArrayList}에 리스너를 추가하고 이를 제거하는 해제 핸들을 반환합니다.</p>
     *
     * @param listener consumer receiving updated values. / 갱신된 값을 전달받는 소비자.
     * @return disposable handle removing the listener. / 리스너를 제거하는 해제 핸들.
     */
    @Override
    public @NotNull Disposable subscribe(@NotNull Consumer<T> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }
}
