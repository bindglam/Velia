package io.github.bindglam.velia.reactive;

import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Observable reactive value container supporting synchronous reads and change subscriptions.
 *
 * <p>동기식 값 조회와 변경 구독을 지원하는 관찰 가능한 반응형 값 컨테이너입니다.</p>
 *
 * @param <T> type of the observed value. / 관찰되는 값의 타입.
 */
public interface State<T> {
    /**
     * Returns the current value held by this state.
     *
     * <p>이 상태가 보관 중인 현재 값을 반환합니다.</p>
     *
     * @return current state value. / 현재 상태 값.
     */
    T get();

    /**
     * Subscribes a listener that will be notified when the state value changes.
     *
     * <p>상태 값이 변경될 때 알림을 받을 리스너를 구독 등록합니다.</p>
     *
     * @param listener consumer invoked with the new value on change. / 변경 시 새 값으로 호출될 소비자.
     * @return disposable handle used to cancel the subscription. / 구독을 취소하는 데 사용하는 해제 핸들.
     */
    @NotNull Disposable subscribe(@NotNull Consumer<T> listener);

    /**
     * Creates an immutable constant {@link State} that always returns {@code value} and never notifies listeners.
     *
     * <p>항상 {@code value}를 반환하며 리스너에 알림을 보내지 않는 불변 상수 {@link State}를 생성합니다.</p>
     *
     * @param <T>   value type. / 값 타입.
     * @param value constant value returned by {@link #get()}. / {@link #get()}이 반환할 상수 값.
     * @return constant state instance. / 상수 상태 인스턴스.
     */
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

    /**
     * Creates a new {@link MutableState} initialized with {@code initialValue}.
     *
     * <p>{@code initialValue}로 초기화된 새 {@link MutableState}를 생성합니다.</p>
     *
     * @param <T>          value type. / 값 타입.
     * @param initialValue initial state value. / 초기 상태 값.
     * @return mutable state instance. / 가변 상태 인스턴스.
     */
    static <T> @NotNull MutableState<T> mutable(T initialValue) {
        return new SimpleMutableState<>(initialValue);
    }

    /**
     * Creates a {@link Derived} state computed from {@code computation} and re-evaluated whenever any listed dependency changes.
     *
     * <p>{@code computation}으로부터 계산되며 나열된 의존성 중 하나가 변경될 때마다 재평가되는 {@link Derived} 상태를 생성합니다.</p>
     *
     * @param <T>          derived value type. / 파생 값 타입.
     * @param computation  supplier computing the derived value. / 파생 값을 계산하는 공급자.
     * @param dependencies upstream states whose updates trigger recomputation. / 업데이트 시 재계산을 트리거할 상위 상태들.
     * @return disposable derived state instance. / 해제 가능한 파생 상태 인스턴스.
     */
    static <T> @NotNull Derived<T> derived(@NotNull Supplier<T> computation, @NotNull State<?>... dependencies) {
        return new SimpleDerivedState<>(computation, dependencies);
    }
}
