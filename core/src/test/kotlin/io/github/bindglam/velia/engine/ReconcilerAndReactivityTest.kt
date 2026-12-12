package io.github.bindglam.velia.engine

import io.github.bindglam.velia.reactive.ContextKey
import io.github.bindglam.velia.reactive.Disposable
import io.github.bindglam.velia.reactive.State
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.BuildContext
import io.github.bindglam.velia.ui.ContextProvider
import io.github.bindglam.velia.ui.Element
import io.github.bindglam.velia.ui.Flex
import io.github.bindglam.velia.ui.Text
import io.github.bindglam.velia.ui.View
import net.kyori.adventure.text.Component
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ReconcilerAndReactivityTest {

    @Test
    fun `watching state selectively rebuilds subscribed view and updates rendered text`() {
        val harness = HeadlessHarness()
        val counter = State.mutable(0)
        var rootBuilds = 0
        var childBuilds = 0

        val childView = View { ctx ->
            childBuilds++
            val value = ctx.watch(counter)
            Text.of("Count=$value").key("count-text")
        }

        val app = UiApp.builder("reactivity", View {
            rootBuilds++
            Flex.column(
                Text.of("Static Header").key("header"),
                Element.of("counter-view", childView),
            )
        }).build()

        val session = harness.open(app)
        assertEquals(1, rootBuilds)
        assertEquals(1, childBuilds)

        counter.set(42)
        harness.tick(session)

        assertEquals(1, rootBuilds, "Unrelated parent view should not rebuild")
        assertEquals(2, childBuilds, "Watched child view should rebuild once")

        val textPrims = harness.backend.latestPrimitives<RenderPrimitive.Text>()
        assertTrue(textPrims.any { it.content() == Component.text("Count=42") })
    }

    @Test
    fun `rememberState survives parent rebuilds and onMount onUnmount onDispose fire properly`() {
        val harness = HeadlessHarness()
        val showChild = State.mutable(true)
        val parentLabel = State.mutable("A")
        val events = mutableListOf<String>()

        val childView = object : View {
            override fun build(ctx: BuildContext): Element {
                val local = ctx.rememberState("local") { 10 }
                val watched = ctx.watch(local)
                return Box.of(Text.of("Local=$watched")).key("local-box")
                    .modifier(Modifier.empty().size(100f, 40f).onClick { local.update { it + 5 } })
            }

            override fun onMount(ctx: BuildContext) {
                events.add("mount")
                ctx.onDispose(Disposable { events.add("dispose") })
            }

            override fun onUnmount(ctx: BuildContext) {
                events.add("unmount")
            }
        }

        val app = UiApp.builder("lifecycle", View { ctx ->
            val label = ctx.watch(parentLabel)
            val visible = ctx.watch(showChild)
            Flex.column(
                Text.of(label),
                if (visible) Element.of("child-key", childView) else Element.empty(),
            )
        }).build()

        val session = harness.open(app)
        assertEquals(listOf("mount"), events)

        // Trigger click to mutate remembered state
        val boxBounds = session.boundsOf("local-box")!!
        session.handlePointerMove(boxBounds.center())
        session.handlePointerDown(io.github.bindglam.velia.event.MouseButton.LEFT)
        session.handlePointerUp(io.github.bindglam.velia.event.MouseButton.LEFT)
        harness.tick(session)
        assertTrue(harness.backend.latestPrimitives<RenderPrimitive.Text>().any { it.content() == Component.text("Local=15") })

        // Parent rebuild keeps child mounted and preserves remembered state
        parentLabel.set("B")
        harness.tick(session)
        assertEquals(listOf("mount"), events)
        assertTrue(harness.backend.latestPrimitives<RenderPrimitive.Text>().any { it.content() == Component.text("Local=15") })

        // Removing child triggers onUnmount & onDispose
        showChild.set(false)
        harness.tick(session)
        assertEquals(listOf("mount", "unmount", "dispose"), events)
    }

    @Test
    fun `ContextProvider propagates custom values down subtree`() {
        val harness = HeadlessHarness()
        val accentNameKey = ContextKey.of("accent-name", "default")

        val consumer = View { ctx ->
            Text.of(ctx.require(accentNameKey)).key("ctx-text")
        }

        val app = UiApp.builder("context-test", View {
            ContextProvider.of(accentNameKey, "gold-edition", Element.of(consumer))
        }).build()

        harness.open(app)
        val texts = harness.backend.latestPrimitives<RenderPrimitive.Text>()
        assertTrue(texts.any { it.content() == Component.text("gold-edition") })
    }
}
