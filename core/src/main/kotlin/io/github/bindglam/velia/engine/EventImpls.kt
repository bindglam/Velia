package io.github.bindglam.velia.engine

import io.github.bindglam.velia.event.EventPhase
import io.github.bindglam.velia.event.EventTarget
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.event.UiEvent
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.geometry.Vec3
import io.github.bindglam.velia.runtime.UiSession

internal abstract class AbstractUiEvent(
    private val session: UiSession,
    private val target: EventTarget,
) {
    var mutableCurrentTarget: EventTarget = target
    var mutablePhase: EventPhase = EventPhase.TARGET
    private var propagationStopped: Boolean = false
    private var defaultPrevented: Boolean = false

    fun session(): UiSession = session
    fun target(): EventTarget = target
    fun currentTarget(): EventTarget = mutableCurrentTarget
    fun phase(): EventPhase = mutablePhase
    fun isPropagationStopped(): Boolean = propagationStopped
    fun stopPropagation() {
        propagationStopped = true
    }

    fun isDefaultPrevented(): Boolean = defaultPrevented
    fun preventDefault() {
        defaultPrevented = true
    }
}

internal class PointerMoveEventImpl(
    session: UiSession,
    target: EventTarget,
    private val screenPosition: Vec2,
    private val localPosition: Vec2,
    private val delta: Vec2,
) : AbstractUiEvent(session, target), UiEvent.PointerMove {
    override fun screenPosition(): Vec2 = screenPosition
    override fun localPosition(): Vec2 = localPosition
    override fun delta(): Vec2 = delta
}

internal class PointerEnterEventImpl(
    session: UiSession,
    target: EventTarget,
    private val screenPosition: Vec2,
    private val localPosition: Vec2,
) : AbstractUiEvent(session, target), UiEvent.PointerEnter {
    override fun screenPosition(): Vec2 = screenPosition
    override fun localPosition(): Vec2 = localPosition
}

internal class PointerLeaveEventImpl(
    session: UiSession,
    target: EventTarget,
    private val screenPosition: Vec2,
    private val localPosition: Vec2,
) : AbstractUiEvent(session, target), UiEvent.PointerLeave {
    override fun screenPosition(): Vec2 = screenPosition
    override fun localPosition(): Vec2 = localPosition
}

internal class PointerDownEventImpl(
    session: UiSession,
    target: EventTarget,
    private val screenPosition: Vec2,
    private val localPosition: Vec2,
    private val button: MouseButton,
) : AbstractUiEvent(session, target), UiEvent.PointerDown {
    override fun screenPosition(): Vec2 = screenPosition
    override fun localPosition(): Vec2 = localPosition
    override fun button(): MouseButton = button
}

internal class PointerUpEventImpl(
    session: UiSession,
    target: EventTarget,
    private val screenPosition: Vec2,
    private val localPosition: Vec2,
    private val button: MouseButton,
) : AbstractUiEvent(session, target), UiEvent.PointerUp {
    override fun screenPosition(): Vec2 = screenPosition
    override fun localPosition(): Vec2 = localPosition
    override fun button(): MouseButton = button
}

internal class ClickEventImpl(
    session: UiSession,
    target: EventTarget,
    private val screenPosition: Vec2,
    private val localPosition: Vec2,
    private val button: MouseButton,
    private val clickCount: Int,
) : AbstractUiEvent(session, target), UiEvent.Click {
    override fun screenPosition(): Vec2 = screenPosition
    override fun localPosition(): Vec2 = localPosition
    override fun button(): MouseButton = button
    override fun clickCount(): Int = clickCount
}

internal class WheelEventImpl(
    session: UiSession,
    target: EventTarget,
    private val screenPosition: Vec2,
    private val localPosition: Vec2,
    private val deltaX: Float,
    private val deltaY: Float,
) : AbstractUiEvent(session, target), UiEvent.Wheel {
    override fun screenPosition(): Vec2 = screenPosition
    override fun localPosition(): Vec2 = localPosition
    override fun deltaX(): Float = deltaX
    override fun deltaY(): Float = deltaY
}

internal class DragStartEventImpl(
    session: UiSession,
    target: EventTarget,
    private val button: MouseButton,
    private val screenPosition: Vec2,
    private val localPosition: Vec2,
    private val delta: Vec2,
    private val startScreenPosition: Vec2,
) : AbstractUiEvent(session, target), UiEvent.DragStart {
    override fun button(): MouseButton = button
    override fun screenPosition(): Vec2 = screenPosition
    override fun localPosition(): Vec2 = localPosition
    override fun delta(): Vec2 = delta
    override fun startScreenPosition(): Vec2 = startScreenPosition
}

internal class DragMoveEventImpl(
    session: UiSession,
    target: EventTarget,
    private val button: MouseButton,
    private val screenPosition: Vec2,
    private val localPosition: Vec2,
    private val delta: Vec2,
    private val startScreenPosition: Vec2,
) : AbstractUiEvent(session, target), UiEvent.DragMove {
    override fun button(): MouseButton = button
    override fun screenPosition(): Vec2 = screenPosition
    override fun localPosition(): Vec2 = localPosition
    override fun delta(): Vec2 = delta
    override fun startScreenPosition(): Vec2 = startScreenPosition
}

internal class DragEndEventImpl(
    session: UiSession,
    target: EventTarget,
    private val button: MouseButton,
    private val screenPosition: Vec2,
    private val localPosition: Vec2,
    private val delta: Vec2,
    private val startScreenPosition: Vec2,
    private val cancelled: Boolean,
) : AbstractUiEvent(session, target), UiEvent.DragEnd {
    override fun button(): MouseButton = button
    override fun screenPosition(): Vec2 = screenPosition
    override fun localPosition(): Vec2 = localPosition
    override fun delta(): Vec2 = delta
    override fun startScreenPosition(): Vec2 = startScreenPosition
    override fun cancelled(): Boolean = cancelled
}

internal class FocusInEventImpl(
    session: UiSession,
    target: EventTarget,
    private val previousFocus: EventTarget?,
) : AbstractUiEvent(session, target), UiEvent.FocusIn {
    override fun previousFocus(): EventTarget? = previousFocus
}

internal class FocusOutEventImpl(
    session: UiSession,
    target: EventTarget,
    private val nextFocus: EventTarget?,
) : AbstractUiEvent(session, target), UiEvent.FocusOut {
    override fun nextFocus(): EventTarget? = nextFocus
}

internal class PartHoverEnterEventImpl(
    session: UiSession,
    target: EventTarget,
    private val partId: String,
    private val hitPointLocal: Vec3,
    private val screenPosition: Vec2,
) : AbstractUiEvent(session, target), UiEvent.PartHoverEnter {
    override fun partId(): String = partId
    override fun hitPointLocal(): Vec3 = hitPointLocal
    override fun screenPosition(): Vec2 = screenPosition
}

internal class PartHoverExitEventImpl(
    session: UiSession,
    target: EventTarget,
    private val partId: String,
    private val hitPointLocal: Vec3,
    private val screenPosition: Vec2,
) : AbstractUiEvent(session, target), UiEvent.PartHoverExit {
    override fun partId(): String = partId
    override fun hitPointLocal(): Vec3 = hitPointLocal
    override fun screenPosition(): Vec2 = screenPosition
}

internal class PartClickEventImpl(
    session: UiSession,
    target: EventTarget,
    private val partId: String,
    private val hitPointLocal: Vec3,
    private val screenPosition: Vec2,
    private val button: MouseButton,
) : AbstractUiEvent(session, target), UiEvent.PartClick {
    override fun partId(): String = partId
    override fun hitPointLocal(): Vec3 = hitPointLocal
    override fun screenPosition(): Vec2 = screenPosition
    override fun button(): MouseButton = button
}
