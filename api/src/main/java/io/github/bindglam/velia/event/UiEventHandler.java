package io.github.bindglam.velia.event;

import org.jetbrains.annotations.NotNull;

/**
 * Functional callback invoked when a matching {@link UiEvent} is dispatched.
 *
 * <p>Handlers run on the owning {@link io.github.bindglam.velia.runtime.UiSession}'s serialized
 * async UI actor thread; bridge any Bukkit world or inventory operations via
 * {@link io.github.bindglam.velia.runtime.UiSession#runSync(Runnable)}.</p>
 *
 * <p>일치하는 {@link UiEvent}가 전파될 때 호출되는 함수형 콜백입니다.</p>
 *
 * <p>핸들러는 소속 {@link io.github.bindglam.velia.runtime.UiSession}의 직렬화된 비동기 UI 액터 스레드에서
 * 실행되므로, Bukkit 월드나 인벤토리 작업은
 * {@link io.github.bindglam.velia.runtime.UiSession#runSync(Runnable)}로 위임해야 합니다.</p>
 *
 * @param <E> concrete {@link UiEvent} type handled by this callback. / 이 콜백이 처리하는 구체적인 {@link UiEvent} 타입.
 */
@FunctionalInterface
public interface UiEventHandler<E extends UiEvent> {
    /**
     * Handles the dispatched UI event.
     *
     * <p>전파된 UI 이벤트를 처리합니다.</p>
     *
     * @param event the dispatched {@link UiEvent} instance. / 전파된 {@link UiEvent} 인스턴스.
     */
    void handle(@NotNull E event);
}
