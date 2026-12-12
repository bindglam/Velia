package io.github.bindglam.velia.engine

import io.github.bindglam.velia.geometry.Insets
import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.geometry.Size2D
import io.github.bindglam.velia.layout.LayoutPolicy
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.reactive.State
import io.github.bindglam.velia.style.AlignItems
import io.github.bindglam.velia.style.JustifyContent
import io.github.bindglam.velia.style.Length
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.style.Overflow
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.Flex
import io.github.bindglam.velia.ui.ScrollArea
import io.github.bindglam.velia.ui.Stack
import io.github.bindglam.velia.ui.Text
import io.github.bindglam.velia.ui.View
import io.github.bindglam.velia.runtime.UiApp
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class LayoutEngineTest {

    @Test
    fun `flex row resolves px fraction percent gap padding and alignment`() {
        val harness = HeadlessHarness()
        val app = UiApp.builder("flex-test", View {
            Flex.rowBuilder()
                .key("row")
                .modifier(
                    Modifier.fill()
                        .padding(20f)
                        .gap(10f)
                        .align(AlignItems.CENTER),
                )
                .child(
                    Box.empty().key("fixed")
                        .modifier(Modifier.empty().size(200f, 100f)),
                )
                .child(
                    Box.empty().key("grow1")
                        .modifier(Modifier.empty().width(Length.fraction(1f)).height(Length.px(60f))),
                )
                .child(
                    Box.empty().key("grow2")
                        .modifier(Modifier.empty().width(Length.fraction(2f)).height(Length.percent(50f))),
                )
                .build()
        }).viewport(Viewport(1000f, 500f, 0f)).build()

        val session = harness.open(app)

        // Inner width = 1000 - 40 = 960; gaps = 20; remaining = 960 - 200 - 20 = 740 -> 1:2 split (246.67, 493.33)
        // Wait: grow2 height percent(50%) against inner height (500 - 40 = 460) -> 230
        val fixed = session.boundsOf("fixed")!!
        val grow1 = session.boundsOf("grow1")!!
        val grow2 = session.boundsOf("grow2")!!

        assertEquals(20f, fixed.x(), 0.01f)
        assertEquals(200f, fixed.width(), 0.01f)
        assertEquals(100f, fixed.height(), 0.01f)

        assertEquals(230f, grow1.x(), 0.01f)
        assertEquals(740f / 3f, grow1.width(), 0.1f)
        assertEquals(60f, grow1.height(), 0.01f)

        assertEquals(740f * 2f / 3f, grow2.width(), 0.1f)
        assertEquals(230f, grow2.height(), 0.01f)

        // Vertical centering inside 460px inner height (y = 20 + (460 - h)/2)
        assertEquals(20f + (460f - 100f) / 2f, fixed.y(), 0.01f)
        assertEquals(20f + (460f - 60f) / 2f, grow1.y(), 0.01f)
    }

    @Test
    fun `flex column supports space-between justification`() {
        val harness = HeadlessHarness()
        val app = UiApp.builder("col-test", View {
            Flex.columnBuilder()
                .modifier(Modifier.empty().size(300f, 400f).justify(JustifyContent.SPACE_BETWEEN))
                .child(Box.empty().key("top").modifier(Modifier.empty().size(100f, 50f)))
                .child(Box.empty().key("mid").modifier(Modifier.empty().size(100f, 50f)))
                .child(Box.empty().key("bot").modifier(Modifier.empty().size(100f, 50f)))
                .build()
        }).viewport(Viewport(300f, 400f, 0f)).build()

        val session = harness.open(app)
        assertEquals(0f, session.boundsOf("top")!!.y(), 0.01f)
        assertEquals(175f, session.boundsOf("mid")!!.y(), 0.01f)
        assertEquals(350f, session.boundsOf("bot")!!.y(), 0.01f)
    }

    @Test
    fun `stack supports relative centering and absolute positioning`() {
        val harness = HeadlessHarness()
        val app = UiApp.builder("stack-test", View {
            Stack.builder()
                .modifier(Modifier.fill().justify(JustifyContent.CENTER).align(AlignItems.CENTER))
                .child(Box.empty().key("center-box").modifier(Modifier.empty().size(200f, 100f)))
                .child(
                    Box.empty().key("abs-badge").modifier(
                        Modifier.empty().size(40f, 20f).absolute(Length.px(12f), Length.px(16f)),
                    ),
                )
                .build()
        }).viewport(Viewport(800f, 600f, 0f)).build()

        val session = harness.open(app)
        assertEquals(Rect.of(300f, 250f, 200f, 100f), session.boundsOf("center-box"))
        assertEquals(Rect.of(12f, 16f, 40f, 20f), session.boundsOf("abs-badge"))
    }

    @Test
    fun `custom LayoutPolicy controls child placement and container size`() {
        val harness = HeadlessHarness()
        val diagonalPolicy = LayoutPolicy { container, _ ->
            var offset = 0f
            for (child in container.children()) {
                val size = child.measure(io.github.bindglam.velia.layout.BoxConstraints.loose(200f, 200f))
                child.place(offset, offset)
                offset += size.width()
            }
            Size2D.of(offset, offset)
        }
        val app = UiApp.builder("policy-test", View {
            Box.builder()
                .key("host")
                .layoutPolicy(diagonalPolicy)
                .child(Box.empty().key("c1").modifier(Modifier.empty().size(50f, 50f)))
                .child(Box.empty().key("c2").modifier(Modifier.empty().size(30f, 30f)))
                .build()
        }).viewport(Viewport(500f, 500f, 0f)).build()

        val session = harness.open(app)
        assertEquals(Rect.of(0f, 0f, 50f, 50f), session.boundsOf("c1"))
        assertEquals(Rect.of(50f, 50f, 30f, 30f), session.boundsOf("c2"))
    }

    @Test
    fun `scroll area clamps scroll offset and text wraps to container width`() {
        val harness = HeadlessHarness()
        val scrollState = State.mutable(9999f)
        val app = UiApp.builder("scroll-wrap-test", View {
            ScrollArea.builder(
                Flex.columnBuilder()
                    .key("content")
                    .modifier(Modifier.empty().fillWidth().gap(10f))
                    .child(
                        Text.builder(net.kyori.adventure.text.Component.text(
                            "This is a long wrapped description sentence inside a narrow scroll container",
                        )).key("wrapped-text").wrap(true).build(),
                    )
                    .child(Box.empty().key("tall-item").modifier(Modifier.empty().size(100f, 500f)))
                    .build(),
            )
                .key("scroll")
                .scrollOffset(scrollState)
                .modifier(Modifier.empty().size(200f, 200f).overflow(Overflow.SCROLL).padding(Insets.all(10f)))
                .build()
        }).viewport(Viewport(800f, 600f, 0f)).build()

        val session = harness.open(app)
        val wrapped = session.boundsOf("wrapped-text")!!
        val content = session.boundsOf("content")!!
        assertTrue(wrapped.width() <= 180f, "Wrapped text should fit inner width: ${wrapped.width()}")
        assertTrue(wrapped.height() > 20f, "Wrapped text should span multiple lines: ${wrapped.height()}")
        // Content bottom should align with scroll viewport bottom (y=190) when clamped to maxScrollY
        assertEquals(190f, content.bottom(), 0.5f)
    }
}
