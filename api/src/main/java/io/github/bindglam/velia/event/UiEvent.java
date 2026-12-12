package io.github.bindglam.velia.event;

import io.github.bindglam.velia.geometry.Vec2;
import io.github.bindglam.velia.geometry.Vec3;
import io.github.bindglam.velia.runtime.UiSession;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public sealed interface UiEvent permits
        UiEvent.PointerEvent,
        UiEvent.DragEvent,
        UiEvent.FocusEvent,
        UiEvent.ModelPartEvent {

    @NotNull UiSession session();

    @NotNull EventTarget target();

    @NotNull EventTarget currentTarget();

    @NotNull EventPhase phase();

    boolean isPropagationStopped();

    void stopPropagation();

    boolean isDefaultPrevented();

    void preventDefault();

    sealed interface PointerEvent extends UiEvent permits
            PointerMove,
            PointerEnter,
            PointerLeave,
            PointerDown,
            PointerUp,
            Click,
            Wheel {
        @NotNull Vec2 screenPosition();

        @NotNull Vec2 localPosition();
    }

    sealed interface DragEvent extends UiEvent permits
            DragStart,
            DragMove,
            DragEnd {
        @NotNull MouseButton button();

        @NotNull Vec2 screenPosition();

        @NotNull Vec2 localPosition();

        @NotNull Vec2 delta();
    }

    sealed interface FocusEvent extends UiEvent permits
            FocusIn,
            FocusOut {
    }

    sealed interface ModelPartEvent extends UiEvent permits
            PartHoverEnter,
            PartHoverExit,
            PartClick {
        @NotNull String partId();

        @NotNull Vec3 hitPointLocal();

        @NotNull Vec2 screenPosition();
    }

    non-sealed interface PointerMove extends PointerEvent {
        @NotNull Vec2 delta();
    }

    non-sealed interface PointerEnter extends PointerEvent {
    }

    non-sealed interface PointerLeave extends PointerEvent {
    }

    non-sealed interface PointerDown extends PointerEvent {
        @NotNull MouseButton button();
    }

    non-sealed interface PointerUp extends PointerEvent {
        @NotNull MouseButton button();
    }

    non-sealed interface Click extends PointerEvent {
        @NotNull MouseButton button();

        int clickCount();
    }

    non-sealed interface Wheel extends PointerEvent {
        float deltaX();

        float deltaY();
    }

    non-sealed interface DragStart extends DragEvent {
        @NotNull Vec2 startScreenPosition();
    }

    non-sealed interface DragMove extends DragEvent {
        @NotNull Vec2 startScreenPosition();
    }

    non-sealed interface DragEnd extends DragEvent {
        @NotNull Vec2 startScreenPosition();

        boolean cancelled();
    }

    non-sealed interface FocusIn extends FocusEvent {
        @Nullable EventTarget previousFocus();
    }

    non-sealed interface FocusOut extends FocusEvent {
        @Nullable EventTarget nextFocus();
    }

    non-sealed interface PartHoverEnter extends ModelPartEvent {
    }

    non-sealed interface PartHoverExit extends ModelPartEvent {
    }

    non-sealed interface PartClick extends ModelPartEvent {
        @NotNull MouseButton button();
    }
}
