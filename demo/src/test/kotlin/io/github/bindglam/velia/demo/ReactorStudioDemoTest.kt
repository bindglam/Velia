package io.github.bindglam.velia.demo

import io.github.bindglam.velia.engine.HeadlessHarness
import io.github.bindglam.velia.engine.Painter
import io.github.bindglam.velia.engine.UiNode
import io.github.bindglam.velia.event.CloseReason
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.minecraft.ViewportProjection
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.runtime.VeliaUiSession
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.abs
import kotlin.math.hypot

class ReactorStudioDemoTest {

    private fun clickKey(harness: HeadlessHarness, session: VeliaUiSession, key: String) {
        val bounds = session.boundsOf(key)
        assertNotNull(bounds, "Expected bounds for key '$key'")
        val center = bounds!!.center()
        session.handlePointerMove(center)
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session)
    }

    private fun plainTexts(harness: HeadlessHarness): List<String> =
        harness.backend.latestPrimitives<RenderPrimitive.Text>()
            .map { PlainTextComponentSerializer.plainText().serialize(it.content()) }

    private fun extractMw(harness: HeadlessHarness): Int {
        val badgeText = plainTexts(harness).firstOrNull { it.startsWith("출력 ") && it.endsWith(" MW") }
            ?: error("Could not find center MW badge text in ${plainTexts(harness)}")
        return badgeText.removePrefix("출력 ").removeSuffix(" MW").toInt()
    }

    private fun rectForKey(harness: HeadlessHarness, key: String): Rect? =
        harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .firstOrNull { it.nodeId().endsWith(":$key") }
            ?.bounds()

    private fun findNodeByKey(node: UiNode, key: String): UiNode? {
        if (node.element.key() == key) return node
        for (child in node.children) {
            val found = findNodeByKey(child, key)
            if (found != null) return found
        }
        return null
    }

    @Test
    fun `mount stays within ortho Z-budget and switches ContextProvider themes with auto-dismissing toast`() {
        val harness = HeadlessHarness()
        val session = harness.open(ReactorStudioDemoApp.create(headless = true))

        assertNotNull(session.boundsOf("top-bar"))
        assertNotNull(session.boundsOf("left-panel"))
        assertNotNull(session.boundsOf("center-panel"))
        assertNotNull(session.boundsOf("right-panel"))

        val zOrders = harness.backend.latestFrame().primitives().mapNotNull { prim ->
            when (prim) {
                is RenderPrimitive.RoundedRect -> prim.zOrder()
                is RenderPrimitive.Text -> prim.zOrder()
                is RenderPrimitive.Line -> prim.zOrder()
                is RenderPrimitive.Dot -> prim.zOrder()
                else -> null
            }
        }
        val maxMainZ = zOrders.filter { it < Painter.OVERLAY_Z_BASE }.maxOrNull() ?: 0
        assertTrue(
            ViewportProjection.orthoZFor(maxMainZ, Painter.OVERLAY_Z_BASE) < ViewportProjection.ORTHO_Z_MODEL3D_OUTLINE,
            "Main tree zOrder $maxMainZ exceeded Model3D outline layer",
        )

        val cyanBg = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.nodeId().endsWith(":left-panel") }.fillColor()

        clickKey(harness, session, "theme-amber")
        val amberBg = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.nodeId().endsWith(":left-panel") }.fillColor()
        assertNotEquals(cyanBg, amberBg)
        assertTrue(plainTexts(harness).any { it.contains("테마 변경: 솔라 앰버") })

        clickKey(harness, session, "theme-crimson")
        val crimsonBg = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.nodeId().endsWith(":left-panel") }.fillColor()
        assertNotEquals(amberBg, crimsonBg)
        assertTrue(plainTexts(harness).any { it.contains("테마 변경: 크림슨 코어") })

        // Toast auto-dismisses after 50 ticks
        harness.tick(session, 52)
        assertFalse(plainTexts(harness).any { it.contains("테마 변경: 크림슨 코어") })
    }

    @Test
    fun `module catalog filters scrolls equips core and updates derived MW telemetry`() {
        val harness = HeadlessHarness()
        val session = harness.open(ReactorStudioDemoApp.create(headless = true))
        val initialMw = extractMw(harness)

        // Scroll in unfiltered list
        val scrollBounds = session.boundsOf("module-scroll")!!
        session.handlePointerMove(scrollBounds.center())
        session.handleWheel(0f, -2f)
        harness.tick(session)

        // Filter to CORE modules and equip heavy_core (740 MW > 620 MW nether_star)
        clickKey(harness, session, "filter-core")
        assertNull(session.boundsOf("mod-blaze_rod"))
        assertNotNull(session.boundsOf("mod-heavy_core"))

        clickKey(harness, session, "mod-heavy_core")
        val corePart = harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>()
            .first { it.partId() == "core" }
        assertEquals("heavy_core", corePart.modelKey()?.value())
        assertTrue(extractMw(harness) > initialMw)
    }

    @Test
    fun `pointer-capture sliders support drag outside bounds wheel and expand 3D model parts`() {
        val harness = HeadlessHarness()
        val session = harness.open(ReactorStudioDemoApp.create(headless = true))

        fun partDist(partId: String): Float {
            val t = harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>()
                .first { it.partId() == partId }
                .transform()
                .translation()
            return hypot(hypot(t.x().toDouble(), t.y().toDouble()), t.z().toDouble()).toFloat()
        }

        val initialNorthDist = partDist("north")
        val initialEastDist = partDist("east")

        // Drag slider-explode from left to ~85% width while drifting cursor vertically outside track
        val sliderBounds = session.boundsOf("slider-explode")!!
        val startPos = Vec2.of(sliderBounds.x() + 10f, sliderBounds.center().y())
        val farPos = Vec2.of(sliderBounds.x() + sliderBounds.width() * 0.85f, sliderBounds.center().y() + 180f)
        session.handlePointerMove(startPos)
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerMove(farPos)
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session, 3)

        assertTrue(partDist("north") > initialNorthDist + 0.25f)
        assertTrue(partDist("east") > initialEastDist + 0.25f)

        // Wheel scroll over orbit speed slider updates display label
        val orbitBounds = session.boundsOf("slider-orbit")!!
        session.handlePointerMove(orbitBounds.center())
        repeat(3) {
            session.handleWheel(0f, 1f)
        }
        harness.tick(session)
        assertTrue(plainTexts(harness).any { it == "1.45x" })
    }

    @Test
    fun `3D hologram supports drag-to-rotate part hover outline pin and blueprint multi-callouts`() {
        val harness = HeadlessHarness()
        val session = harness.open(ReactorStudioDemoApp.create(headless = true))

        val modelNode = findNodeByKey(session.rootNode, "reactor-model-0")!!
        val modelCenter = modelNode.bounds.center()
        val beforeRotY = modelNode.currentRotation.y()

        // Drag horizontally to rotate model
        session.handlePointerMove(modelCenter)
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerMove(Vec2.of(modelCenter.x() + 75f, modelCenter.y() + 20f))
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session)

        assertTrue(abs(modelNode.currentRotation.y() - beforeRotY) > 10f)
        val rotAfterDrag = modelNode.currentRotation
        harness.tick(session)
        assertTrue(abs(modelNode.currentRotation.y() - rotAfterDrag.y()) < 5f)

        // Hover over center core part -> hover outline + callout emitted
        session.handlePointerMove(modelCenter)
        harness.tick(session)
        val coreHovered = harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>()
            .first { it.partId() == "core" }
        assertTrue(coreHovered.outline().enabled())
        assertTrue(harness.backend.latestPrimitives<RenderPrimitive.Line>().size == 1)

        // Click core to pin it, then move cursor away -> persistent normalOutline remains
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerUp(MouseButton.LEFT)
        session.handlePointerMove(Vec2.of(20f, 20f))
        harness.tick(session)
        val corePinned = harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>()
            .first { it.partId() == "core" }
        assertTrue(corePinned.outline().enabled())
        assertTrue(plainTexts(harness).any { it.contains("[고정]") })

        // Toggle Blueprint mode -> 4 simultaneous callouts (3 ModelPart + 1 ElementAnchor)
        clickKey(harness, session, "btn-blueprint")
        assertEquals(4, harness.backend.latestPrimitives<RenderPrimitive.Line>().size)
        assertEquals(4, harness.backend.latestPrimitives<RenderPrimitive.Dot>().size)
    }

    @Test
    fun `custom LayoutPolicy morphs resonance matrix with spring animation and live spectrum ticks`() {
        val harness = HeadlessHarness()
        val session = harness.open(ReactorStudioDemoApp.create(headless = true))

        val orbitPositions = (0 until 6).map { session.boundsOf("matrix-node-$it")!!.position() }
        val waveBefore = (0 until 10).map { rectForKey(harness, "wave-bar-$it")!!.height() }

        clickKey(harness, session, "mode-grid")
        val gridPositions = (0 until 6).map { session.boundsOf("matrix-node-$it")!!.position() }
        assertNotEquals(orbitPositions, gridPositions)
        // Row 0 nodes share identical Y; Row 1 nodes share a larger identical Y
        assertEquals(gridPositions[0].y(), gridPositions[1].y(), 0.5f)
        assertEquals(gridPositions[3].y(), gridPositions[4].y(), 0.5f)
        assertTrue(gridPositions[3].y() > gridPositions[0].y() + 40f)

        // Mid-spring check: rendered rect lies between ORBIT and GRID positions and wave spectrum animated
        harness.tick(session, 2)
        val midPos = rectForKey(harness, "matrix-node-0")!!.position()
        assertTrue(midPos != orbitPositions[0] && midPos != gridPositions[0])

        val waveAfter = (0 until 10).map { rectForKey(harness, "wave-bar-$it")!!.height() }
        assertNotEquals(waveBefore, waveAfter)

        // Switch to WAVE mode and verify Y spread
        clickKey(harness, session, "mode-wave")
        val wavePositions = (0 until 6).map { session.boundsOf("matrix-node-$it")!!.position() }
        assertNotEquals(gridPositions, wavePositions)
        assertTrue(wavePositions.maxOf { it.y() } - wavePositions.minOf { it.y() } > 60f)

        // Toggle off a resonance node -> MW drops
        val mwBeforeToggle = extractMw(harness)
        harness.tick(session, 30)
        clickKey(harness, session, "matrix-node-0")
        assertTrue(extractMw(harness) < mwBeforeToggle)
    }

    @Test
    fun `floating telemetry window drags cleanly with click pass-through and overclock modal stops bubbling`() {
        val harness = HeadlessHarness()
        val session = harness.open(ReactorStudioDemoApp.create(headless = true))

        // Open floating telemetry window
        clickKey(harness, session, "btn-telemetry")
        val initialWin = session.boundsOf("telemetry-window")!!
        val titlebar = session.boundsOf("telemetry-titlebar")!!
        val grabStart = titlebar.center()
        session.handlePointerMove(grabStart)
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerMove(Vec2.of(grabStart.x() - 200f, grabStart.y() + 120f))
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session)

        val movedWin = session.boundsOf("telemetry-window")!!
        assertEquals(initialWin.x() - 200f, movedWin.x(), 2f)
        assertEquals(initialWin.y() + 120f, movedWin.y(), 2f)

        // Clicks outside telemetry window still pass through to main UI buttons
        clickKey(harness, session, "theme-amber")
        assertTrue(plainTexts(harness).any { it.contains("테마 변경: 솔라 앰버") })

        // Open Overclock Modal, verify clicking dialog doesn't close (stopPropagation) and backdrop closes
        clickKey(harness, session, "btn-overclock")
        assertNotNull(session.boundsOf("overclock-dialog"))
        clickKey(harness, session, "overclock-dialog")
        assertNotNull(session.boundsOf("overclock-dialog"))

        session.handlePointerMove(Vec2.of(40f, 40f))
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session)
        assertNull(session.boundsOf("overclock-dialog"))

        // Re-open and confirm overclock -> MW surges & all 5 3D parts gain outlines
        val normalMw = extractMw(harness)
        clickKey(harness, session, "btn-overclock")
        clickKey(harness, session, "overclock-confirm")
        assertNull(session.boundsOf("overclock-dialog"))
        assertTrue(extractMw(harness) > (normalMw * 1.4f).toInt())
        val outlinedParts = harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>()
            .count { it.outline().enabled() }
        assertEquals(5, outlinedParts)

        // Sneak closes session cleanly
        session.handleSneak()
        assertFalse(session.isOpen())
        assertEquals(1, harness.backend.unmountCount)
    }
}
