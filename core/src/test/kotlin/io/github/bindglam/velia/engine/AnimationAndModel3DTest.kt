package io.github.bindglam.velia.engine

import io.github.bindglam.velia.animation.AnimationSpec
import io.github.bindglam.velia.animation.Easing
import io.github.bindglam.velia.animation.Transition
import io.github.bindglam.velia.animation.TransitionProperty
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.geometry.Insets
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Transform3D
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.geometry.Vec3
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.reactive.State
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.runtime.BackdropConfig
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.style.Length
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.style.OutlineStyle
import io.github.bindglam.velia.ui.*
import net.kyori.adventure.key.Key
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class AnimationAndModel3DTest {

    @Test
    fun `implicit tween and spring transitions interpolate bounds and color over ticks`() {
        val harness = HeadlessHarness()
        val expanded = State.mutable(false)
        val startColor = Rgba.hex(0x000000)
        val endColor = Rgba.hex(0xFFFFFF)

        val app = UiApp.builder("anim-test", View { ctx ->
            val isExp = ctx.watch(expanded)
            Box.empty()
                .key("animated-box")
                .modifier(
                    Modifier.empty().size(if (isExp) 300f else 100f, 100f)
                        .background(if (isExp) endColor else startColor)
                        .transition(Transition.all(AnimationSpec.tween(4, Easing.LINEAR))),
                )
        }).viewport(Viewport(500f, 500f, 0f))
            .backdrop(BackdropConfig.NONE)
            .build()

        val session = harness.open(app)
        expanded.set(true)

        // Tick 2 of 4 -> midpoint (width ~ 200, color ~ 0.5)
        harness.tick(session, 2)
        val midRect = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.nodeId().contains("animated-box") }
        assertEquals(200f, midRect.bounds().width(), 1f)
        assertEquals(0.5f, midRect.fillColor().r(), 0.05f)

        // Tick 2 more -> final target
        harness.tick(session, 2)
        val endRect = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.nodeId().contains("animated-box") }
        assertEquals(300f, endRect.bounds().width(), 0.01f)
        assertEquals(1f, endRect.fillColor().r(), 0.01f)
    }

    @Test
    fun `Model3D spins continuously raycasts parts switches outline and projects Callout`() {
        val harness = HeadlessHarness()
        val hoveredPart = State.mutable<String?>(null)
        val clickedParts = mutableListOf<String>()

        val handleOutline = OutlineStyle.of(Rgba.hex(0x4AA8FF), 2f)
        val bladeOutline = OutlineStyle.of(Rgba.hex(0xFFD166), 2f)

        val app = UiApp.builder("model-test", View { ctx ->
            val activePart = ctx.watch(hoveredPart)
            Stack.builder()
                .modifier(Modifier.fill())
                .child(
                    Model3D.builder()
                        .key("weapon-3d")
                        .modifier(Modifier.empty().size(400f, 400f))
                        .spinVelocity(Vec3.of(0f, 5f, 0f))
                        .part(
                            ModelPart.builder("handle")
                                .model(Key.key("velia", "axe_handle"))
                                .localTransform(Transform3D.IDENTITY.withTranslation(Vec3.of(0f, -0.5f, 0f)))
                                .hitbox(Vec3.of(0.6f, 0.8f, 0.6f), Vec3.ZERO)
                                .hoverOutline(handleOutline)
                                .onHoverEnter { hoveredPart.set("handle") }
                                .onHoverExit { if (hoveredPart.get() == "handle") hoveredPart.set(null) }
                                .onClick { e -> clickedParts.add(e.partId()) }
                                .build(),
                        )
                        .part(
                            ModelPart.builder("blade")
                                .model(Key.key("velia", "axe_blade"))
                                .localTransform(Transform3D.IDENTITY.withTranslation(Vec3.of(0f, 0.5f, 0f)))
                                .hitbox(Vec3.of(0.8f, 0.8f, 0.6f), Vec3.ZERO)
                                .hoverOutline(bladeOutline)
                                .onHoverEnter { hoveredPart.set("blade") }
                                .onHoverExit { if (hoveredPart.get() == "blade") hoveredPart.set(null) }
                                .onClick { e -> clickedParts.add(e.partId()) }
                                .build(),
                        )
                        .build(),
                )
                .child(
                    if (activePart != null) {
                        Callout.builder(
                            ProjectedAnchor.modelPart("weapon-3d", activePart),
                            Box.of(Text.of("Part: $activePart")).modifier(Modifier.empty().padding(6f)),
                        ).key("part-callout").build()
                    } else {
                        io.github.bindglam.velia.ui.Element.empty()
                    },
                )
                .build()
        }).viewport(Viewport(400f, 400f, 0f)).build()

        val session = harness.open(app)
        val frame0 = harness.backend.latestFrame()
        val initialBladeRot = frame0.primitives().filterIsInstance<RenderPrimitive.Model3DPart>()
            .first { it.partId() == "blade" }.transform().rotationDegrees()

        // Tick once -> spin rotation advances by +5 deg Y
        harness.tick(session)
        val frame1 = harness.backend.latestFrame()
        val nextBladeRot = frame1.primitives().filterIsInstance<RenderPrimitive.Model3DPart>()
            .first { it.partId() == "blade" }.transform().rotationDegrees()
        assertEquals(initialBladeRot.y() + 5f, nextBladeRot.y(), 0.01f)

        // Hover over upper area (blade at y > 0 in world -> screen y < 200)
        session.handlePointerMove(Vec2.of(200f, 145f))
        harness.tick(session)
        assertEquals("blade", hoveredPart.get())

        val bladePart = harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>().first { it.partId() == "blade" }
        assertEquals(bladeOutline, bladePart.outline())
        assertTrue(harness.backend.latestPrimitives<RenderPrimitive.Dot>().isNotEmpty())
        assertTrue(harness.backend.latestPrimitives<RenderPrimitive.Line>().isNotEmpty())

        // Click blade
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerUp(MouseButton.LEFT)
        assertEquals(listOf("blade"), clickedParts)

        // Move to lower area (handle at y < 0 in world -> screen y > 200)
        session.handlePointerMove(Vec2.of(200f, 255f))
        harness.tick(session)
        assertEquals("handle", hoveredPart.get())

        val diff = RenderDiff.diff(frame0, harness.backend.latestFrame())
        assertNotEquals(0, diff.added.size + diff.updated.size)
    }

    @Test
    fun `stationary cursor updates Model3D part outline on tick as part rotates into and out of cursor`() {
        val harness = HeadlessHarness()
        val orbOutline = OutlineStyle.of(Rgba.hex(0x4AA8FF), 2f)

        val app = UiApp.builder("stationary-hover-test", View {
            Model3D.builder()
                .key("spinner")
                .modifier(Modifier.empty().size(400f, 400f))
                .spinVelocity(Vec3.of(0f, 15f, 0f))
                .part(
                    ModelPart.builder("orb")
                        .model(Key.key("velia", "orb"))
                        .localTransform(Transform3D.IDENTITY.withTranslation(Vec3.of(0.8f, 0f, 0f)))
                        .hitbox(Vec3.of(0.4f, 0.4f, 0.4f), Vec3.ZERO)
                        .hoverOutline(orbOutline)
                        .build(),
                )
                .build()
        }).viewport(Viewport(400f, 400f, 0f)).build()

        val session = harness.open(app)
        // Park cursor at the center of the viewport; at rotY = 0, orb is off to the right at x = 0.8
        session.handlePointerMove(Vec2.of(200f, 200f))
        harness.tick(session)
        assertFalse(harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>().single().outline().enabled())

        // Rotate to rotY = 90 deg (total 6 ticks from mount): orb swings directly onto Z axis under center cursor
        harness.tick(session, 5)
        assertTrue(harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>().single().outline().enabled())

        // Rotate to rotY = 180 deg (6 more ticks): orb swings to -X, leaving center cursor
        harness.tick(session, 6)
        assertFalse(harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>().single().outline().enabled())
    }

    @Test
    fun `parent layout transition propagates animated offset to non-animated child without double-offsetting own layout transition`() {
        val harness = HeadlessHarness()
        val shifted = State.mutable(false)

        val app = UiApp.builder("anim-parent-offset-test", View { ctx ->
            val isShifted = ctx.watch(shifted)
            Box.builder()
                .modifier(Modifier.fill())
                .child(
                    Box.builder()
                        .key("outer-card")
                        .modifier(
                            Modifier.empty()
                                .absolute(Length.px(if (isShifted) 200f else 0f), Length.px(0f))
                                .size(200f, 120f)
                                .padding(Insets.all(20f))
                                .background(Rgba.hex(0x1E293B))
                                .transition(Transition.of(AnimationSpec.tween(4, Easing.LINEAR), TransitionProperty.LAYOUT)),
                        )
                        .child(
                            Flex.columnBuilder()
                                .modifier(Modifier.fill())
                                .child(Text.of("Locked Child").key("locked-child"))
                                .child(
                                    Box.empty()
                                        .key("self-animated-child")
                                        .modifier(
                                            Modifier.empty()
                                                .size(if (isShifted) 80f else 40f, 20f)
                                                .background(Rgba.hex(0x38BDF8))
                                                .transition(Transition.of(AnimationSpec.tween(4, Easing.LINEAR), TransitionProperty.LAYOUT)),
                                        ),
                                )
                                .build(),
                        )
                        .build(),
                )
                .build()
        }).viewport(Viewport(600f, 300f, 0f))
            .backdrop(BackdropConfig.NONE)
            .build()

        val session = harness.open(app)
        shifted.set(true)
        harness.tick(session, 2)

        val outerRect = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.nodeId().endsWith(":outer-card") }
            .bounds()
        val childText = harness.backend.latestPrimitives<RenderPrimitive.Text>()
            .first { it.nodeId().endsWith(":locked-child") }
            .bounds()
        val selfAnimChild = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.nodeId().endsWith(":self-animated-child") }
            .bounds()

        assertEquals(100f, outerRect.x(), 0.5f)
        assertEquals(outerRect.x() + 20f, childText.x(), 0.5f)
        assertEquals(outerRect.x() + 20f, selfAnimChild.x(), 0.5f)
        assertEquals(60f, selfAnimChild.width(), 0.5f)
    }
}
