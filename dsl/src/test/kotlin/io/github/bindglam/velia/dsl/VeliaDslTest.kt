package io.github.bindglam.velia.dsl

import io.github.bindglam.velia.animation.AnimationSpec
import io.github.bindglam.velia.animation.Easing
import io.github.bindglam.velia.engine.HeadlessHarness
import io.github.bindglam.velia.event.EventPhase
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.event.UiEvent
import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.geometry.Vec3
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.reactive.ContextKey
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.style.AlignItems
import io.github.bindglam.velia.style.InteractionState
import io.github.bindglam.velia.style.JustifyContent
import io.github.bindglam.velia.style.Length
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.style.PointerEvents
import io.github.bindglam.velia.style.TextAlign
import io.github.bindglam.velia.ui.EmptyElement
import io.github.bindglam.velia.ui.ProjectedAnchor
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class VeliaDslTest {

    @Test
    fun `units modifier style theme and config builders map cleanly to api`() {
        assertEquals(Length.px(12f), 12.px)
        assertEquals(Length.percent(50f), 50.0.percent)
        assertEquals(Length.fraction(2f), 2f.fr)

        val mod = modifier {
            size(240.px, 64.px)
            padding(8f, 12f)
            rounded(10f)
            background(0x16213E, 0.85f)
            border(1.5f, Rgba.hex(0x304570))
            hovered {
                background(0x23355E, 0.92f)
            }
            pressed {
                opacity(0.8f)
            }
            selectedStyle {
                border(2f, Rgba.hex(0xFFB84D))
            }
            transitionAll(AnimationSpec.tween(4, Easing.EASE_OUT_CUBIC))
            selected(true)
            on<UiEvent.Click>(EventPhase.BUBBLE) { _ -> }
        } + modifier {
            focusable(true)
        }

        assertEquals(Length.px(240f), mod.style().width())
        assertEquals(Length.px(64f), mod.style().height())
        assertTrue(mod.stateStyles().containsKey(InteractionState.HOVERED))
        assertTrue(mod.stateStyles().containsKey(InteractionState.PRESSED))
        assertTrue(mod.stateStyles().containsKey(InteractionState.SELECTED))
        assertEquals(true, mod.isSelected)
        assertEquals(true, mod.isFocusable)
        assertEquals(1, mod.transitions().size)
        assertEquals(1, mod.eventListeners().size)

        val app = uiApp("dsl-cfg-test") {
            viewport = Viewport(1280f, 720f, 0f)
            theme {
                defaultFontSize = 15f
                accentColor = Rgba.hex(0xFFAA33)
                scrollbarStyle {
                    width = 8f
                    thumbDragColor = Rgba.hex(0xFFAA33)
                }
            }
            backdrop {
                enabled = true
                blurRadius = 4f
                vignetteStrength = 0.5f
                fadeTicks = 2
            }
            cursor {
                size = 20f
                sensitivity = 1.25f
                hotspot = Vec2.of(2f, 2f)
            }
            input {
                closeOnSneak = false
                dragThresholdPx = 5f
            }
            root {
                box {}
            }
        }

        assertEquals(Viewport(1280f, 720f, 0f), app.viewport())
        assertEquals(15f, app.theme().defaultFontSize())
        assertEquals(8f, app.theme().scrollbarStyle().width())
        assertEquals(4f, app.backdrop().blurRadius())
        assertEquals(20f, app.cursor().size())
        assertEquals(false, app.input().closeOnSneak())
        assertEquals(5f, app.input().dragThresholdPx())

        assertThrows(IllegalStateException::class.java) {
            uiApp("missing-root") {}
        }
    }

    @Test
    fun `single child scope enforces at most one child`() {
        val emptyRoot = uiRoot {}
        assertTrue(emptyRoot is EmptyElement)

        val singleScroll = scrollArea {
            box(key = "inside") {}
        }
        assertEquals("inside", singleScroll.child().key())

        assertThrows(IllegalStateException::class.java) {
            scrollArea {
                box {}
                box {}
            }
        }
    }

    @Test
    fun `reactive delegates and container dsl render and react headlessly`() {
        val countState = mutableState(0)
        val labelState = derivedState(countState) { "Clicks: ${countState.get()}" }
        val badgeKey = ContextKey.of("dsl:badge", "default")
        var mounted = false
        var unmounted = false

        val harness = HeadlessHarness()
        val app = uiApp("dsl-headless") {
            viewport = Viewport(800f, 600f, 0f)
            root(
                onMount = { mounted = true },
                onUnmount = { unmounted = true },
            ) {
                var count by countState
                val currentLabel = watch(labelState)
                val remembered = remember("local-flag") { "active" }

                contextProvider(badgeKey, "vip") {
                    row(
                        key = "root-row",
                        modifier = fillModifier(),
                        justify = JustifyContent.CENTER,
                        align = AlignItems.CENTER,
                        gap = 12f,
                    ) {
                        box(
                            key = "btn",
                            modifier = modifier {
                                size(180.px, 60.px)
                                padding(10f)
                                rounded(8f)
                                background(0x1E2C4F, 0.85f)
                                hovered {
                                    background(0x334E88, 0.95f)
                                }
                                onClick {
                                    count += 1
                                }
                            },
                            justify = JustifyContent.CENTER,
                            align = AlignItems.CENTER,
                        ) {
                            text(
                                currentLabel,
                                key = "btn-label",
                                fontSize = 14f,
                                align = TextAlign.CENTER,
                                modifier = modifier { pointerEvents(PointerEvents.NONE) },
                            )
                        }

                        image(
                            texture = Key.key("dsl", "ui/badge"),
                            key = "badge-img",
                            modifier = modifier { size(32.px, 32.px) },
                        )

                        view(key = "sub-view") {
                            text("${require(badgeKey)}:${remembered.get()}", key = "ctx-text")
                        }

                        model3D(
                            key = "preview",
                            modifier = modifier { size(120.px, 120.px) },
                            spinVelocity = Vec3.of(0f, 2f, 0f),
                        ) {
                            part(id = "core") {
                                model(Key.key("dsl", "core"))
                                translate(0f, 0.2f, 0f)
                                scale(1.1f)
                                hitbox(Vec3.of(1f, 1f, 1f))
                                hoverOutline(Rgba.hex(0xFFD166), 2f)
                            }
                        }

                        overlayPortal(layer = 5, key = "callout-portal") {
                            callout(anchor = ProjectedAnchor.modelPart("preview", "core")) {
                                box(modifier = modifier { size(100.px, 40.px) }) {
                                    text("Core Part")
                                }
                            }
                        }
                    }
                }
            }
        }

        val session = harness.open(app)
        assertTrue(mounted)

        val btnBounds = session.boundsOf("btn")
        assertNotNull(btnBounds)
        assertEquals(Rect.of(btnBounds!!.x(), btnBounds.y(), 180f, 60f), btnBounds)

        // Hover updates state style color
        session.handlePointerMove(btnBounds.center())
        harness.tick(session)
        val hoveredRect = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .firstOrNull { it.nodeId().endsWith(":btn") }
        assertNotNull(hoveredRect)
        assertEquals(Rgba.hex(0x334E88, 0.95f), hoveredRect!!.fillColor())

        // Click updates MutableState delegate + Derived text
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session)

        val texts = harness.backend.latestPrimitives<RenderPrimitive.Text>()
            .map { PlainTextComponentSerializer.plainText().serialize(it.content()) }
        assertTrue(texts.contains("Clicks: 1"))
        assertTrue(texts.contains("vip:active"))
        assertTrue(texts.contains("Core Part"))

        assertEquals(1, harness.backend.latestPrimitives<RenderPrimitive.Texture>().size)
        assertEquals(1, harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>().size)

        session.close()
        assertTrue(unmounted)
    }
}
