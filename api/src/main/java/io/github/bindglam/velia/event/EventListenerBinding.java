package io.github.bindglam.velia.event;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Immutable binding pairing a {@link UiEvent} subtype, an {@link EventPhase}, and a
 * {@link UiEventHandler} callback.
 *
 * <p>{@link UiEvent} 하위 타입, {@link EventPhase}, {@link UiEventHandler} 콜백을 하나로 묶는
 * 불변 이벤트 리스너 바인딩입니다.</p>
 *
 * @param <E> concrete {@link UiEvent} type handled by this binding. / 이 바인딩이 처리하는 구체적인 {@link UiEvent} 타입.
 * @param eventType runtime class of the event to listen for. / 수신할 이벤트의 런타임 클래스.
 * @param phase dispatch phase in which the handler is invoked. / 핸들러가 호출될 이벤트 전파 단계.
 * @param handler callback invoked when a matching event is dispatched. / 일치하는 이벤트가 전파될 때 호출되는 핸들러.
 */
public record EventListenerBinding<E extends UiEvent>(
        @NotNull Class<E> eventType,
        @NotNull EventPhase phase,
        @NotNull UiEventHandler<E> handler
) {
    /**
     * Validates that {@code eventType}, {@code phase}, and {@code handler} are non-null.
     *
     * <p>{@code eventType}, {@code phase}, {@code handler}가 null이 아닌지 검증합니다.</p>
     *
     * @throws NullPointerException if any component is {@code null}. / 구성 요소 중 하나라도 {@code null}인 경우.
     */
    public EventListenerBinding {
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(handler, "handler");
    }

    /**
     * Creates a listener binding for the given event type, phase, and handler.
     *
     * <p>지정한 이벤트 타입, 전파 단계 및 핸들러로 리스너 바인딩을 생성합니다.</p>
     *
     * @param <E> concrete {@link UiEvent} type handled by the binding. / 바인딩이 처리하는 구체적인 {@link UiEvent} 타입.
     * @param eventType runtime class of the event to listen for. / 수신할 이벤트의 런타임 클래스.
     * @param phase dispatch phase in which the handler runs. / 핸들러가 실행될 전파 단계.
     * @param handler callback invoked for matching events. / 일치하는 이벤트에 대해 호출할 콜백.
     * @return a new {@link EventListenerBinding}. / 새 {@link EventListenerBinding}.
     */
    public static <E extends UiEvent> @NotNull EventListenerBinding<E> of(
            @NotNull Class<E> eventType,
            @NotNull EventPhase phase,
            @NotNull UiEventHandler<E> handler
    ) {
        return new EventListenerBinding<>(eventType, phase, handler);
    }

    /**
     * Creates a listener binding registered for {@link EventPhase#BUBBLE}.
     *
     * <p>{@link EventPhase#BUBBLE} 단계에 등록되는 리스너 바인딩을 생성합니다.</p>
     *
     * @param <E> concrete {@link UiEvent} type handled by the binding. / 바인딩이 처리하는 구체적인 {@link UiEvent} 타입.
     * @param eventType runtime class of the event to listen for. / 수신할 이벤트의 런타임 클래스.
     * @param handler callback invoked during bubbling. / 버블링 단계에서 호출할 콜백.
     * @return a new {@link EventListenerBinding} in {@link EventPhase#BUBBLE}. / {@link EventPhase#BUBBLE} 단계의 새 {@link EventListenerBinding}.
     */
    public static <E extends UiEvent> @NotNull EventListenerBinding<E> bubble(
            @NotNull Class<E> eventType,
            @NotNull UiEventHandler<E> handler
    ) {
        return new EventListenerBinding<>(eventType, EventPhase.BUBBLE, handler);
    }
}
