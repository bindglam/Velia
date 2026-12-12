package io.github.bindglam.velia.engine

import io.github.bindglam.velia.event.EventListenerBinding
import io.github.bindglam.velia.event.EventPhase
import io.github.bindglam.velia.event.EventTarget
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.event.UiEvent
import io.github.bindglam.velia.event.UiEventHandler
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.geometry.Vec3
import io.github.bindglam.velia.render.DirtyFlags
import io.github.bindglam.velia.runtime.UiSession
import io.github.bindglam.velia.style.InteractionState
import io.github.bindglam.velia.ui.Model3D
import io.github.bindglam.velia.ui.ModelPart
import io.github.bindglam.velia.ui.ScrollArea
import kotlin.math.max

class EventDispatcher(
    private val session: UiSession,
    private val hitTester: HitTester,
) {
    var cursorPosition: Vec2 = session.app().cursor().initialPosition()
        private set

    var hoveredNode: UiNode? = null
        private set

    var capturedNode: UiNode? = null
        private set

    var focusedNode: UiNode? = null
        private set

    private var hoveredPath: List<UiNode> = emptyList()
    private var pressedNode: UiNode? = null
    private var pressedButton: MouseButton? = null
    private var pressStartScreen: Vec2 = Vec2.ZERO
    private var dragging: Boolean = false

    fun isDragging(): Boolean = dragging

    fun setPointerCapture(target: EventTarget) {
        val node = target as? UiNode ?: return
        capturedNode?.pointerCaptured = false
        capturedNode = node
        node.pointerCaptured = true
    }

    fun releasePointerCapture() {
        capturedNode?.pointerCaptured = false
        capturedNode = null
    }

    fun handlePointerMove(newPosition: Vec2, root: UiNode, overlays: List<UiNode>) {
        val delta = newPosition.sub(cursorPosition)
        cursorPosition = newPosition

        // Captured target receives drag/move exclusively
        val captured = capturedNode
        if (captured != null) {
            if (captured.draggingScrollbar && captured.element is ScrollArea) {
                updateScrollbarDrag(captured, newPosition)
            }
            val button = pressedButton ?: MouseButton.LEFT
            val local = toLocal(captured, newPosition)
            if (dragging) {
                dispatch(
                    DragMoveEventImpl(session, captured, button, newPosition, local, delta, pressStartScreen),
                    captured,
                    bubbles = true,
                )
            }
            dispatch(
                PointerMoveEventImpl(session, captured, newPosition, local, delta),
                captured,
                bubbles = true,
            )
            return
        }

        // Check if pressed target transitions into drag
        val pressed = pressedNode
        val btn = pressedButton
        if (pressed != null && btn != null) {
            val dist = newPosition.distanceTo(pressStartScreen)
            if (!dragging && dist >= session.app().input().dragThresholdPx()) {
                dragging = true
                pressed.interactionStates.add(InteractionState.DRAGGING)
                pressed.refreshResolvedStyle()
                pressed.markDirty(DirtyFlags.PAINT)
                val localStart = toLocal(pressed, pressStartScreen)
                dispatch(
                    DragStartEventImpl(session, pressed, btn, newPosition, localStart, delta, pressStartScreen),
                    pressed,
                    bubbles = true,
                )
            }
            if (dragging) {
                if (pressed.element is Model3D && (pressed.element as Model3D).dragToRotate()) {
                    val rot = pressed.currentRotation
                    pressed.currentRotation = Vec3.of(rot.x() + delta.y() * 0.4f, rot.y() + delta.x() * 0.4f, rot.z())
                    pressed.markDirty(DirtyFlags.PAINT)
                }
                val local = toLocal(pressed, newPosition)
                dispatch(
                    DragMoveEventImpl(session, pressed, btn, newPosition, local, delta, pressStartScreen),
                    pressed,
                    bubbles = true,
                )
            }
        }

        // Hit-test and update hover path
        val hit = hitTester.hitTest(newPosition, root, overlays)
        updateHoverPath(hit, newPosition)

        if (hit != null) {
            updateModelPartHover(hit, newPosition)
            val local = toLocal(hit, newPosition)
            dispatch(
                PointerMoveEventImpl(session, hit, newPosition, local, delta),
                hit,
                bubbles = true,
            )
        }
    }

    fun handlePointerDown(button: MouseButton, root: UiNode, overlays: List<UiNode>) {
        val hit = capturedNode ?: hitTester.hitTest(cursorPosition, root, overlays) ?: return

        // Focus update
        updateFocus(hit)

        pressedNode = hit
        pressedButton = button
        pressStartScreen = cursorPosition
        dragging = false

        hit.interactionStates.add(InteractionState.PRESSED)
        hit.refreshResolvedStyle()
        hit.markDirty(DirtyFlags.PAINT)

        // Built-in ScrollArea scrollbar grab
        if (hit.element is ScrollArea && button == MouseButton.LEFT) {
            if (hit.thumbRect.contains(cursorPosition)) {
                hit.draggingScrollbar = true
                hit.scrollbarGrabOffsetY = cursorPosition.y() - hit.thumbRect.y()
                hit.interactionStates.add(InteractionState.DRAGGING)
                hit.refreshResolvedStyle()
                hit.markDirty(DirtyFlags.PAINT)
                dragging = true
                setPointerCapture(hit)
            } else if (hit.trackRect.contains(cursorPosition)) {
                val targetThumbTop = cursorPosition.y() - hit.thumbRect.height() * 0.5f
                hit.draggingScrollbar = true
                hit.scrollbarGrabOffsetY = cursorPosition.y() - targetThumbTop
                hit.interactionStates.add(InteractionState.DRAGGING)
                hit.refreshResolvedStyle()
                updateScrollbarDrag(hit, cursorPosition)
                dragging = true
                setPointerCapture(hit)
            }
        }

        val local = toLocal(hit, cursorPosition)
        dispatch(
            PointerDownEventImpl(session, hit, cursorPosition, local, button),
            hit,
            bubbles = true,
        )
    }

    fun handlePointerUp(button: MouseButton, root: UiNode, overlays: List<UiNode>) {
        val pressed = pressedNode
        val activeCapture = capturedNode
        val targetForUp = activeCapture ?: hitTester.hitTest(cursorPosition, root, overlays)

        val wasDragging = dragging
        val wasScrollbarDrag = pressed?.draggingScrollbar == true

        if (pressed != null) {
            pressed.interactionStates.remove(InteractionState.PRESSED)
            pressed.interactionStates.remove(InteractionState.DRAGGING)
            pressed.draggingScrollbar = false
            pressed.refreshResolvedStyle()
            pressed.markDirty(DirtyFlags.PAINT)
        }

        if (wasScrollbarDrag) {
            releasePointerCapture()
        }

        if (wasDragging && pressed != null) {
            val local = toLocal(pressed, cursorPosition)
            dispatch(
                DragEndEventImpl(
                    session = session,
                    target = pressed,
                    button = button,
                    screenPosition = cursorPosition,
                    localPosition = local,
                    delta = Vec2.ZERO,
                    startScreenPosition = pressStartScreen,
                    cancelled = false,
                ),
                pressed,
                bubbles = true,
            )
        }

        if (targetForUp != null) {
            val local = toLocal(targetForUp, cursorPosition)
            dispatch(
                PointerUpEventImpl(session, targetForUp, cursorPosition, local, button),
                targetForUp,
                bubbles = true,
            )

            if (!wasDragging && pressed != null && targetForUp === pressed) {
                dispatch(
                    ClickEventImpl(session, targetForUp, cursorPosition, local, button, 1),
                    targetForUp,
                    bubbles = true,
                )
                if (targetForUp.element is Model3D) {
                    dispatchModelPartClick(targetForUp, cursorPosition, button)
                }
            }
        }

        pressedNode = null
        pressedButton = null
        dragging = false

        // Refresh hover state after release
        val hitAfter = hitTester.hitTest(cursorPosition, root, overlays)
        updateHoverPath(hitAfter, cursorPosition)
    }

    fun handleWheel(deltaX: Float, deltaY: Float, root: UiNode, overlays: List<UiNode>) {
        val hit = capturedNode ?: hitTester.hitTest(cursorPosition, root, overlays) ?: return
        val local = toLocal(hit, cursorPosition)
        val event = WheelEventImpl(session, hit, cursorPosition, local, deltaX, deltaY)
        dispatch(event, hit, bubbles = true)
        if (event.isDefaultPrevented()) return

        // Built-in ScrollArea wheel scrolling if not prevented
        var cur: UiNode? = hit
        while (cur != null) {
            val elem = cur.element
            if (elem is ScrollArea && elem.vertical() && cur.maxScrollY > 0f) {
                val next = (cur.internalScrollOffsetY - deltaY * elem.wheelStep()).coerceIn(0f, cur.maxScrollY)
                if (next != cur.internalScrollOffsetY) {
                    applyScrollOffset(cur, elem, next)
                    break
                }
            }
            cur = cur.parent
        }
    }

    private fun updateScrollbarDrag(scrollNode: UiNode, pointerPos: Vec2) {
        val elem = scrollNode.element as? ScrollArea ?: return
        val track = scrollNode.trackRect
        val thumb = scrollNode.thumbRect
        val travel = track.height() - thumb.height()
        if (travel <= 0f || scrollNode.maxScrollY <= 0f) return

        val desiredThumbTop = (pointerPos.y() - scrollNode.scrollbarGrabOffsetY)
            .coerceIn(track.y(), track.y() + travel)
        val ratio = ((desiredThumbTop - track.y()) / travel).coerceIn(0f, 1f)
        val nextScroll = ratio * scrollNode.maxScrollY
        applyScrollOffset(scrollNode, elem, nextScroll)
    }

    private fun applyScrollOffset(scrollNode: UiNode, elem: ScrollArea, nextOffset: Float) {
        scrollNode.internalScrollOffsetY = nextOffset
        val controlled = elem.scrollOffset()
        if (controlled != null && controlled.get() != nextOffset) {
            controlled.set(nextOffset)
        }
        scrollNode.markSubtreeLayoutDirty()
        session.requestRebuild()
    }

    private fun updateHoverPath(newTarget: UiNode?, pos: Vec2) {
        val newPath = if (newTarget != null) buildAncestorPath(newTarget) else emptyList()
        val oldPath = hoveredPath
        if (oldPath == newPath) {
            hoveredNode = newTarget
            return
        }

        // Find common prefix
        var common = 0
        val minSize = minOf(oldPath.size, newPath.size)
        while (common < minSize && oldPath[common] === newPath[common]) {
            common++
        }

        // Fire PointerLeave bottom-up on exited nodes
        for (i in oldPath.size - 1 downTo common) {
            val node = oldPath[i]
            node.interactionStates.remove(InteractionState.HOVERED)
            if (node.element is Model3D && node.hoveredPartId != null) {
                val oldPartId = node.hoveredPartId!!
                node.hoveredPartId = null
                val oldPart = (node.element as Model3D).parts().firstOrNull { it.id() == oldPartId }
                if (oldPart != null) {
                    dispatchToModelPart(
                        oldPart,
                        PartHoverExitEventImpl(session, node, oldPartId, Vec3.ZERO, pos),
                    )
                }
            }
            node.refreshResolvedStyle()
            node.markDirty(DirtyFlags.PAINT)
            dispatch(
                PointerLeaveEventImpl(session, node, pos, toLocal(node, pos)),
                node,
                bubbles = false,
            )
        }

        // Fire PointerEnter top-down on entered nodes
        for (i in common until newPath.size) {
            val node = newPath[i]
            node.interactionStates.add(InteractionState.HOVERED)
            node.refreshResolvedStyle()
            node.markDirty(DirtyFlags.PAINT)
            dispatch(
                PointerEnterEventImpl(session, node, pos, toLocal(node, pos)),
                node,
                bubbles = false,
            )
        }

        hoveredPath = newPath
        hoveredNode = newTarget
    }

    fun refreshModelPartHover(root: UiNode, overlays: List<UiNode>) {
        if (capturedNode != null || dragging) return
        val hit = hitTester.hitTest(cursorPosition, root, overlays)
        if (hit != null && hit.element is Model3D) {
            updateModelPartHover(hit, cursorPosition)
        }
    }

    private fun updateModelPartHover(node: UiNode, pos: Vec2) {
        val elem = node.element as? Model3D ?: return
        val modelTransform = elem.baseTransform().withRotationDegrees(node.currentRotation)
        val hit = Model3DMath.raycastPart(pos, node.bounds, elem.parts(), modelTransform)
        val nextPartId = hit?.part?.id()
        val prevPartId = node.hoveredPartId
        if (nextPartId == prevPartId) return

        if (prevPartId != null) {
            val prevPart = elem.parts().firstOrNull { it.id() == prevPartId }
            if (prevPart != null) {
                dispatchToModelPart(
                    prevPart,
                    PartHoverExitEventImpl(session, node, prevPartId, hit?.localHitPoint ?: Vec3.ZERO, pos),
                )
            }
        }
        node.hoveredPartId = nextPartId
        node.markDirty(DirtyFlags.PAINT)
        if (hit != null) {
            dispatchToModelPart(
                hit.part,
                PartHoverEnterEventImpl(session, node, hit.part.id(), hit.localHitPoint, pos),
            )
        }
    }

    private fun dispatchModelPartClick(node: UiNode, pos: Vec2, button: MouseButton) {
        val elem = node.element as? Model3D ?: return
        val modelTransform = elem.baseTransform().withRotationDegrees(node.currentRotation)
        val hit = Model3DMath.raycastPart(pos, node.bounds, elem.parts(), modelTransform) ?: return
        dispatchToModelPart(
            hit.part,
            PartClickEventImpl(session, node, hit.part.id(), hit.localHitPoint, pos, button),
        )
    }

    private fun updateFocus(hit: UiNode) {
        var candidate: UiNode? = hit
        while (candidate != null && candidate.element.modifier().isFocusable != true) {
            candidate = candidate.parent
        }
        val prev = focusedNode
        if (prev === candidate) return
        if (prev != null) {
            prev.interactionStates.remove(InteractionState.FOCUSED)
            prev.refreshResolvedStyle()
            prev.markDirty(DirtyFlags.PAINT)
            dispatch(FocusOutEventImpl(session, prev, candidate), prev, bubbles = false)
        }
        focusedNode = candidate
        if (candidate != null) {
            candidate.interactionStates.add(InteractionState.FOCUSED)
            candidate.refreshResolvedStyle()
            candidate.markDirty(DirtyFlags.PAINT)
            dispatch(FocusInEventImpl(session, candidate, prev), candidate, bubbles = false)
        }
    }

    internal fun dispatch(event: AbstractUiEvent, target: UiNode, bubbles: Boolean) {
        val path = buildAncestorPath(target)

        // Phase 1: CAPTURE (root -> parent)
        for (i in 0 until max(0, path.size - 1)) {
            if (event.isPropagationStopped()) return
            val current = path[i]
            event.mutablePhase = EventPhase.CAPTURE
            event.mutableCurrentTarget = current
            invokeListeners(current.element.modifier().eventListeners(), EventPhase.CAPTURE, event as UiEvent)
        }

        // Phase 2: TARGET
        if (event.isPropagationStopped()) return
        event.mutablePhase = EventPhase.TARGET
        event.mutableCurrentTarget = target
        invokeListeners(target.element.modifier().eventListeners(), EventPhase.TARGET, event as UiEvent)
        if (!event.isPropagationStopped()) {
            // Also invoke BUBBLE listeners registered directly on the target node
            invokeListeners(target.element.modifier().eventListeners(), EventPhase.BUBBLE, event as UiEvent)
        }

        // Phase 3: BUBBLE (parent -> root)
        if (!bubbles) return
        for (i in path.size - 2 downTo 0) {
            if (event.isPropagationStopped()) return
            val current = path[i]
            event.mutablePhase = EventPhase.BUBBLE
            event.mutableCurrentTarget = current
            invokeListeners(current.element.modifier().eventListeners(), EventPhase.BUBBLE, event as UiEvent)
        }
    }

    private fun dispatchToModelPart(part: ModelPart, event: AbstractUiEvent) {
        event.mutablePhase = EventPhase.TARGET
        invokeListeners(part.eventListeners(), EventPhase.TARGET, event as UiEvent)
    }

    @Suppress("UNCHECKED_CAST")
    private fun invokeListeners(
        bindings: List<EventListenerBinding<*>>,
        phase: EventPhase,
        event: UiEvent,
    ) {
        for (binding in bindings) {
            if (binding.phase() != phase) continue
            if (binding.eventType().isInstance(event)) {
                val handler = binding.handler() as UiEventHandler<UiEvent>
                handler.handle(event)
                if (event.isPropagationStopped()) return
            }
        }
    }

    private fun buildAncestorPath(target: UiNode): List<UiNode> {
        val reversed = ArrayList<UiNode>(8)
        var cur: UiNode? = target
        while (cur != null) {
            reversed.add(cur)
            cur = cur.parent
        }
        reversed.reverse()
        return reversed
    }

    private fun toLocal(node: UiNode, screenPos: Vec2): Vec2 {
        val b = node.bounds
        return Vec2.of(screenPos.x() - b.x(), screenPos.y() - b.y())
    }
}
