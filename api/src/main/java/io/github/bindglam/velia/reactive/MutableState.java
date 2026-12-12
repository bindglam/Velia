package io.github.bindglam.velia.reactive;

import org.jetbrains.annotations.NotNull;

import java.util.function.UnaryOperator;

/**
 * Writable reactive {@link State} holder whose value can be replaced or transformed in place.
 *
 * <p>값을 교체하거나 변환하여 갱신할 수 있는 쓰기 가능한 반응형 {@link State} 홀더입니다.</p>
 *
 * @param <T> type of the stored value. / 저장된 값의 타입.
 */
public interface MutableState<T> extends State<T> {
    /**
     * Replaces the current state value and notifies subscribers if the value changed.
     *
     * <p>현재 상태 값을 교체하고 값이 변경된 경우 구독자에게 알립니다.</p>
     *
     * @param value new state value. / 새 상태 값.
     */
    void set(T value);

    /**
     * Atomically computes a new value from the current {@link #get()} value and passes it to {@link #set(Object)}.
     *
     * <p>현재 {@link #get()} 값으로부터 새 값을 계산하여 {@link #set(Object)}에 전달합니다.</p>
     *
     * @param updater transformation function applied to the current value. / 현재 값에 적용할 변환 함수.
     */
    default void update(@NotNull UnaryOperator<T> updater) {
        set(updater.apply(get()));
    }
}
