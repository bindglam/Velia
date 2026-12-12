package io.github.bindglam.velia.reactive;

/**
 * Handle representing a subscription or resource that can be released to stop receiving updates or free dependencies.
 *
 * <p>업데이트 수신을 중단하거나 의존성을 해제하기 위해 정리할 수 있는 구독 또는 리소스 핸들입니다.</p>
 */
@FunctionalInterface
public interface Disposable {
    /**
     * Shared no-op disposable instance that performs nothing on {@link #dispose()}.
     *
     * <p>{@link #dispose()} 호출 시 아무 작업도 수행하지 않는 공용 빈 해제 핸들입니다.</p>
     */
    Disposable NOOP = () -> {};

    /**
     * Releases the underlying subscription or resource.
     *
     * <p>연결된 구독이나 리소스를 해제합니다.</p>
     */
    void dispose();
}
