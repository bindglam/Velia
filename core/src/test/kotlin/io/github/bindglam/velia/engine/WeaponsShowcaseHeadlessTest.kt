package io.github.bindglam.velia.engine

import io.github.bindglam.velia.animation.AnimationSpec
import io.github.bindglam.velia.animation.Easing
import io.github.bindglam.velia.animation.Transition
import io.github.bindglam.velia.event.CloseReason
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
import io.github.bindglam.velia.runtime.InputConfig
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.style.AlignItems
import io.github.bindglam.velia.style.Border
import io.github.bindglam.velia.style.CornerRadius
import io.github.bindglam.velia.style.InteractionState
import io.github.bindglam.velia.style.JustifyContent
import io.github.bindglam.velia.style.Length
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.style.OutlineStyle
import io.github.bindglam.velia.style.ScrollbarStyle
import io.github.bindglam.velia.style.Style
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.Callout
import io.github.bindglam.velia.ui.Element
import io.github.bindglam.velia.ui.Flex
import io.github.bindglam.velia.ui.Model3D
import io.github.bindglam.velia.ui.ModelPart
import io.github.bindglam.velia.ui.OverlayPortal
import io.github.bindglam.velia.ui.ProjectedAnchor
import io.github.bindglam.velia.ui.ScrollArea
import io.github.bindglam.velia.ui.Text
import io.github.bindglam.velia.ui.View
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WeaponsShowcaseHeadlessTest {

    private data class WeaponSpec(val id: String, val name: String, val subtitle: String)

    @Test
    fun `full weapons menu showcase workflow matches video interaction flow`() {
        val harness = HeadlessHarness()
        val weapons = (1..14).map { idx ->
            WeaponSpec("w$idx", "Weapon #$idx", "Tier $idx")
        }
        val selectedWeapon = State.mutable<WeaponSpec?>(null)
        val hoveredPart = State.mutable<String?>(null)
        val scrollOffset = State.mutable(0f)
        var closeReason: CloseReason? = null

        val panelBg = Rgba.hex(0x16213E, 0.85f)
        val selectedBorder = Border.of(2f, Rgba.hex(0xFFB84D))

        val app = UiApp.builder("weapons", View { ctx ->
            val selected = ctx.watch(selectedWeapon)
            val part = ctx.watch(hoveredPart)

            Flex.rowBuilder()
                .modifier(Modifier.fill().justify(JustifyContent.CENTER).align(AlignItems.CENTER).gap(16f))
                .child(
                    Box.builder()
                        .key("list-panel")
                        .modifier(
                            Modifier.empty().size(460f, 540f)
                                .padding(16f)
                                .rounded(14f)
                                .background(panelBg)
                                .transition(Transition.all(AnimationSpec.tween(4, Easing.EASE_OUT_CUBIC))),
                        )
                        .child(
                            Flex.columnBuilder()
                                .modifier(Modifier.fill().gap(10f))
                                .child(Text.of("Weapons").key("title"))
                                .child(
                                    ScrollArea.builder(
                                        Flex.columnBuilder()
                                            .modifier(Modifier.empty().fillWidth().gap(8f))
                                            .children(weapons.map { w ->
                                                val isSel = selected?.id == w.id
                                                Box.builder()
                                                    .key("row-${w.id}")
                                                    .modifier(
                                                        Modifier.empty().fillWidth()
                                                            .height(Length.px(56f))
                                                            .padding(Insets.symmetric(8f, 12f))
                                                            .rounded(8f)
                                                            .background(Rgba.hex(0x1E2B4D, 0.7f))
                                                            .`when`(InteractionState.HOVERED, Style.background(Rgba.hex(0x2B3D6B, 0.9f)))
                                                            .`when`(InteractionState.SELECTED, Style.border(selectedBorder))
                                                            .selected(isSel)
                                                            .onClick {
                                                                selectedWeapon.set(w)
                                                                hoveredPart.set(null)
                                                            },
                                                    )
                                                    .child(Text.of(w.name))
                                                    .build()
                                            })
                                            .build(),
                                    )
                                        .key("weapon-scroll")
                                        .scrollOffset(scrollOffset)
                                        .scrollbar(ScrollbarStyle.builder().activeColorCompat().build())
                                        .modifier(Modifier.empty().fillWidth().height(Length.fraction(1f)))
                                        .build(),
                                )
                                .child(Text.of("Shift - close menu").key("hint"))
                                .build(),
                        )
                        .build(),
                )
                .child(
                    if (selected != null) {
                        Box.builder()
                            .key("inspect-panel")
                            .modifier(
                                Modifier.empty().size(460f, 540f)
                                    .padding(16f)
                                    .rounded(14f)
                                    .background(panelBg),
                            )
                            .child(
                                Flex.columnBuilder()
                                    .modifier(Modifier.fill().gap(12f))
                                    .child(Text.of(selected.name).key("inspect-title"))
                                    .child(
                                        Model3D.builder()
                                            .key("inspect-model")
                                            .modifier(Modifier.empty().fillWidth().height(Length.fraction(1f)))
                                            .spinVelocity(Vec3.of(0f, 3f, 0f))
                                            .part(
                                                ModelPart.builder("handle")
                                                    .model(Key.key("velia", "handle"))
                                                    .localTransform(Transform3D.IDENTITY.withTranslation(Vec3.of(0f, -0.5f, 0f)))
                                                    .hitbox(Vec3.of(0.6f, 0.8f, 0.6f), Vec3.ZERO)
                                                    .hoverOutline(OutlineStyle.of(Rgba.hex(0x4AA8FF), 2f))
                                                    .onHoverEnter { hoveredPart.set("handle") }
                                                    .onHoverExit { if (hoveredPart.get() == "handle") hoveredPart.set(null) }
                                                    .build(),
                                            )
                                            .part(
                                                ModelPart.builder("blade")
                                                    .model(Key.key("velia", "blade"))
                                                    .localTransform(Transform3D.IDENTITY.withTranslation(Vec3.of(0f, 0.5f, 0f)))
                                                    .hitbox(Vec3.of(0.8f, 0.8f, 0.6f), Vec3.ZERO)
                                                    .hoverOutline(OutlineStyle.of(Rgba.hex(0xFFD166), 2f))
                                                    .onHoverEnter { hoveredPart.set("blade") }
                                                    .onHoverExit { if (hoveredPart.get() == "blade") hoveredPart.set(null) }
                                                    .build(),
                                            )
                                            .build(),
                                    )
                                    .build(),
                            )
                            .build()
                    } else {
                        Element.empty()
                    },
                )
                .child(
                    if (selected != null && part != null) {
                        OverlayPortal.of(
                            Callout.builder(
                                ProjectedAnchor.modelPart("inspect-model", part),
                                Box.of(Text.of("Part: $part")).key("callout-box")
                                    .modifier(Modifier.empty().padding(8f).background(Rgba.hex(0x0F172A, 0.9f)).rounded(6f)),
                            ).build(),
                        )
                    } else {
                        Element.empty()
                    },
                )
                .build()
        })
            .viewport(Viewport(1920f, 1080f, 0f))
            .backdrop(BackdropConfig.builder().blurRadius(6f).vignetteStrength(0.65f).fadeTicks(3).build())
            .input(InputConfig.builder().closeOnSneak(true).build())
            .onClose { _, reason -> closeReason = reason }
            .build()

        val session = harness.open(app)

        // 1. Initially list panel is centered
        val initialListX = session.boundsOf("list-panel")!!.x()
        assertEquals((1920f - 460f) / 2f, initialListX, 0.1f)

        // 2. Scroll down with wheel
        session.handlePointerMove(session.boundsOf("weapon-scroll")!!.center())
        session.handleWheel(0f, -10f)
        harness.tick(session)
        assertTrue(scrollOffset.get() > 0f)

        // 3. Click Weapon #10 (now scrolled into view)
        val w10Bounds = session.boundsOf("row-w10")!!
        session.handlePointerMove(w10Bounds.center())
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session, 5)

        // List panel shifted left, inspect panel opened on right
        assertNotNull(session.boundsOf("inspect-panel"))
        assertTrue(session.boundsOf("list-panel")!!.x() < initialListX)
        assertTrue(harness.backend.latestPrimitives<RenderPrimitive.Text>().any { it.content() == Component.text("Weapon #10") })

        // 4. Hover over handle part in 3D inspect model -> Callout rendered in OverlayPortal
        val modelBounds = session.boundsOf("inspect-model")!!
        session.handlePointerMove(Vec2.of(modelBounds.center().x(), modelBounds.center().y() + modelBounds.height() * 0.14f))
        harness.tick(session)
        assertEquals("handle", hoveredPart.get())
        assertTrue(harness.backend.latestPrimitives<RenderPrimitive.Line>().isNotEmpty())
        assertTrue(harness.backend.latestPrimitives<RenderPrimitive.Text>().any { it.content() == Component.text("Part: handle") })

        // 5. Shift closes menu cleanly
        session.handleSneak()
        assertFalse(session.isOpen())
        assertEquals(CloseReason.SNEAK, closeReason)
        assertEquals(1, harness.backend.unmountCount)
    }

    private fun ScrollbarStyle.Builder.activeColorCompat(): ScrollbarStyle.Builder =
        thumbDragColor(Rgba.hex(0xFFB84D))
}
