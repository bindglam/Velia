package io.github.bindglam.velia.engine

import io.github.bindglam.velia.event.EventPhase
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.event.UiEvent
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.reactive.State
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.style.InteractionState
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.style.ScrollbarStyle
import io.github.bindglam.velia.style.Style
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.Flex
import io.github.bindglam.velia.ui.ScrollArea
import io.github.bindglam.velia.ui.View
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class EventAndPointerCaptureTest {

    @Test
    fun `click dispatches capture target bubble and respects stopPropagation`() {
        val harness = HeadlessHarness()
        val trace = mutableListOf<String>()
        var stopAtTarget = false

        val app = UiApp.builder("event-phases", View {
            Box.builder()
                .key("outer")
                .modifier(
                    Modifier.empty().size(200f, 200f)
                        .on(UiEvent.Click::class.java, EventPhase.CAPTURE) { trace.add("outer:capture") }
                        .onClick { trace.add("outer:bubble") },
                )
                .child(
                    Box.empty()
                        .key("inner")
                        .modifier(
                            Modifier.empty().size(100f, 100f)
                                .onClick { e ->
                                    trace.add("inner:target")
                                    if (stopAtTarget) e.stopPropagation()
                                },
                        ),
                )
                .build()
        }).viewport(Viewport(400f, 400f, 0f)).build()

        val session = harness.open(app)
        val innerCenter = session.boundsOf("inner")!!.center()

        session.handlePointerMove(innerCenter)
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerUp(MouseButton.LEFT)
        assertEquals(listOf("outer:capture", "inner:target", "outer:bubble"), trace)

        trace.clear()
        stopAtTarget = true
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerUp(MouseButton.LEFT)
        assertEquals(listOf("outer:capture", "inner:target"), trace)
    }

    @Test
    fun `hover enter and leave update HOVERED pseudo-state and clipped scroll children reject hits`() {
        val harness = HeadlessHarness()
        val hoverLog = mutableListOf<String>()
        val normalBg = Rgba.hex(0x112233)
        val hoverBg = Rgba.hex(0x445566)

        val app = UiApp.builder("hover-clip", View {
            ScrollArea.builder(
                Flex.columnBuilder()
                    .modifier(Modifier.empty().fillWidth())
                    .child(
                        Box.empty()
                            .key("visible-row")
                            .modifier(
                                Modifier.empty().size(150f, 80f)
                                    .background(normalBg)
                                    .`when`(InteractionState.HOVERED, Style.background(hoverBg))
                                    .onPointerEnter { hoverLog.add("enter:visible") }
                                    .onPointerLeave { hoverLog.add("leave:visible") },
                            ),
                    )
                    .child(
                        Box.empty()
                            .key("clipped-row")
                            .modifier(
                                Modifier.empty().size(150f, 120f)
                                    .onPointerEnter { hoverLog.add("enter:clipped") },
                            ),
                    )
                    .build(),
            )
                .key("scroll")
                .modifier(Modifier.empty().size(200f, 100f))
                .build()
        }).viewport(Viewport(400f, 400f, 0f)).build()

        val session = harness.open(app)

        // Move inside visible-row (y=40)
        session.handlePointerMove(Vec2.of(50f, 40f))
        harness.tick(session)
        assertEquals(listOf("enter:visible"), hoverLog)
        val visibleRect = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.bounds() == session.boundsOf("visible-row") }
        assertEquals(hoverBg, visibleRect.fillColor())

        // Move to y=150 (clipped-row layout bounds exist below viewport, but clipped outside ScrollArea!)
        session.handlePointerMove(Vec2.of(50f, 150f))
        harness.tick(session)
        assertEquals(listOf("enter:visible", "leave:visible"), hoverLog)
    }

    @Test
    fun `scrollbar drag uses pointer capture even when cursor drifts horizontally outside track`() {
        val harness = HeadlessHarness()
        val scrollOffset = State.mutable(0f)
        val dragColor = Rgba.hex(0xFFB84D)
        val idleColor = Rgba.hex(0x7F8EA3)

        val app = UiApp.builder("scrollbar-drag", View {
            ScrollArea.builder(
                Flex.columnBuilder()
                    .modifier(Modifier.empty().fillWidth())
                    .children((1..10).map { idx ->
                        Box.empty().key("row-$idx").modifier(Modifier.empty().size(180f, 50f))
                    })
                    .build(),
            )
                .key("scroll")
                .scrollOffset(scrollOffset)
                .scrollbar(
                    ScrollbarStyle.builder()
                        .width(8f)
                        .thumbColor(idleColor)
                        .thumbDragColor(dragColor)
                        .build(),
                )
                .modifier(Modifier.empty().size(200f, 200f))
                .build()
        }).viewport(Viewport(400f, 400f, 0f)).build()

        val session = harness.open(app)
        val scrollNode = session.rootNode.children.first()
        val thumbCenter = scrollNode.thumbRect.center()

        // Grab thumb
        session.handlePointerMove(thumbCenter)
        session.handlePointerDown(MouseButton.LEFT)
        harness.tick(session)

        assertNotNull(session.capturedTarget())
        assertTrue(session.isDragging())
        val thumbPrimDuringDrag = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.nodeId().endsWith(":sb-thumb") }
        assertEquals(dragColor, thumbPrimDuringDrag.fillColor())

        // Drift pointer far to the right (x=380) and downward (y=160): pointer capture must keep dragging!
        session.handlePointerMove(Vec2.of(380f, 160f))
        harness.tick(session)
        assertTrue(scrollOffset.get() > 100f, "Scroll offset should advance via pointer capture: ${scrollOffset.get()}")

        // Release
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session)
        assertFalse(session.isDragging())
        assertEquals(null, session.capturedTarget())
    }
}
