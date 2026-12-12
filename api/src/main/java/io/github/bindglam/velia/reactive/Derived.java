package io.github.bindglam.velia.reactive;

/**
 * Read-only reactive {@link State} computed from upstream dependencies that can be disposed when no longer needed.
 *
 * <p>상위 의존성으로부터 계산되는 읽기 전용 반응형 {@link State}이며, 더 이상 필요하지 않을 때 해제할 수 있습니다.</p>
 *
 * @param <T> type of the derived value. / 파생된 값의 타입.
 */
public interface Derived<T> extends State<T>, Disposable {
}
