package io.github.bindglam.velia.demo

import io.github.bindglam.velia.engine.HeadlessHarness
import io.github.bindglam.velia.engine.Painter
import io.github.bindglam.velia.engine.UiNode
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.minecraft.ViewportProjection
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.runtime.VeliaUiSession
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.abs

class SkillTreeDemoTest {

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

    private fun findNodeByKey(node: UiNode, key: String): UiNode? {
        if (node.element.key() == key) return node
        for (child in node.children) {
            val found = findNodeByKey(child, key)
            if (found != null) return found
        }
        return null
    }

    private fun assertNodeAndIconAligned(harness: HeadlessHarness, session: VeliaUiSession, key: String) {
        val node = findNodeByKey(session.rootNode, key)
        assertNotNull(node, "Expected UiNode for '$key'")
        val iconNode = node!!.children.single()
        val rects = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
        val nodePrim = rects.firstOrNull { it.nodeId() == node.nodeId }
        assertNotNull(nodePrim, "Expected RoundedRect primitive for '$key'")
        val iconPrim = rects.firstOrNull { it.nodeId() == iconNode.nodeId }
        assertNotNull(iconPrim, "Expected icon RoundedRect child for '$key'")
        assertEquals(nodePrim!!.bounds().center().x(), iconPrim!!.bounds().center().x(), 0.05f)
        assertEquals(nodePrim.bounds().center().y(), iconPrim.bounds().center().y(), 0.05f)
    }

    @Test
    fun `initial mount renders skill tree within ortho Z-budget and starts with 5 allocated points`() {
        val harness = HeadlessHarness()
        val session = harness.open(SkillTreeDemoApp.create(headless = true))

        assertNotNull(session.boundsOf("skill-canvas"))
        assertNotNull(session.boundsOf("skill-header"))
        assertNotNull(session.boundsOf("skill-hint"))
        assertNotNull(session.boundsOf("node-core"))
        assertNotNull(session.boundsOf("node-arc_starfall"))
        assertNotNull(session.boundsOf("node-van_bastion"))
        assertNull(session.boundsOf("skill-tooltip"))

        val texts = plainTexts(harness)
        assertTrue(texts.contains("스킬 트리"))
        assertTrue(texts.contains("5 / 25 포인트 투자됨"))
        assertTrue(texts.any { it.contains("100%") })

        val coreBounds = session.boundsOf("node-core")!!
        assertEquals(960f, coreBounds.center().x(), 0.5f)
        assertEquals(540f, coreBounds.center().y(), 0.5f)

        val zOrders = harness.backend.latestFrame().primitives().mapNotNull { prim ->
            when (prim) {
                is RenderPrimitive.RoundedRect -> prim.zOrder()
                is RenderPrimitive.Text -> prim.zOrder()
                else -> null
            }
        }
        val maxMainZ = zOrders.filter { it < Painter.OVERLAY_Z_BASE }.maxOrNull() ?: 0
        assertTrue(
            ViewportProjection.orthoZFor(maxMainZ, Painter.OVERLAY_Z_BASE) < ViewportProjection.ORTHO_Z_MODEL3D_OUTLINE,
            "Main tree zOrder $maxMainZ exceeded outline layer",
        )
        val maxOverlayZ = zOrders.filter { it >= Painter.OVERLAY_Z_BASE }.maxOrNull() ?: Painter.OVERLAY_Z_BASE
        assertTrue(
            ViewportProjection.orthoZFor(maxOverlayZ, Painter.OVERLAY_Z_BASE) < ViewportProjection.ORTHO_Z_CURSOR,
            "Overlay zOrder $maxOverlayZ exceeded cursor layer",
        )
    }

    @Test
    fun `dragging canvas and dragging from a node pans tree without accidental allocation`() {
        val harness = HeadlessHarness()
        val session = harness.open(SkillTreeDemoApp.create(headless = true))

        val initialCore = session.boundsOf("node-core")!!.center()

        // Drag on empty canvas
        val emptyPoint = Vec2.of(300f, 300f)
        session.handlePointerMove(emptyPoint)
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerMove(emptyPoint.add(Vec2.of(120f, -80f)))
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session)

        val pannedCore = session.boundsOf("node-core")!!.center()
        assertEquals(initialCore.x() + 120f, pannedCore.x(), 0.5f)
        assertEquals(initialCore.y() - 80f, pannedCore.y(), 0.5f)
        assertTrue(plainTexts(harness).contains("5 / 25 포인트 투자됨"))
        assertNodeAndIconAligned(harness, session, "node-core")

        // Drag starting directly on an unallocated adjacent node (nat_sprout) pans without allocating it
        val sproutCenter = session.boundsOf("node-nat_sprout")!!.center()
        session.handlePointerMove(sproutCenter)
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerMove(sproutCenter.add(Vec2.of(-60f, 40f)))
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session)

        val pannedCore2 = session.boundsOf("node-core")!!.center()
        assertEquals(pannedCore.x() - 60f, pannedCore2.x(), 0.5f)
        assertEquals(pannedCore.y() + 40f, pannedCore2.y(), 0.5f)
        assertTrue(plainTexts(harness).contains("5 / 25 포인트 투자됨"))
    }

    @Test
    fun `scroll wheel zooms in and out around cursor and recenter resets view`() {
        val harness = HeadlessHarness()
        val session = harness.open(SkillTreeDemoApp.create(headless = true))

        val initialSize = session.boundsOf("node-core")!!.width()

        // Zoom in anchored off-center
        val anchorCursor = Vec2.of(1120f, 390f)
        session.handlePointerMove(anchorCursor)
        session.handleWheel(0f, 2f)
        harness.tick(session)

        val zoomedInBounds = session.boundsOf("node-core")!!
        assertTrue(zoomedInBounds.width() > initialSize + 10f)
        // Core is at world (0,0) while anchorCursor was (+160, -150), so zooming in shifts core away from anchor
        assertTrue(zoomedInBounds.center().x() < 960f)
        assertTrue(zoomedInBounds.center().y() > 540f)
        assertTrue(plainTexts(harness).any { it.contains("130%") })
        assertNodeAndIconAligned(harness, session, "node-core")

        // Zoom back out past 100%
        session.handleWheel(0f, -4f)
        harness.tick(session)
        val zoomedOutBounds = session.boundsOf("node-core")!!
        assertTrue(zoomedOutBounds.width() < initialSize)

        // Recenter resets pan to (960, 540) and zoom to 100%
        clickKey(harness, session, "btn-recenter")
        val resetBounds = session.boundsOf("node-core")!!
        assertEquals(initialSize, resetBounds.width(), 0.5f)
        assertEquals(960f, resetBounds.center().x(), 0.5f)
        assertEquals(540f, resetBounds.center().y(), 0.5f)
        assertTrue(plainTexts(harness).any { it.contains("100%") })
    }

    @Test
    fun `allocation enforces adjacency connectivity refund tooltip reset and close`() {
        val harness = HeadlessHarness()
        val session = harness.open(SkillTreeDemoApp.create(headless = true))

        // Hover unallocated non-adjacent node (nat_bloom) -> tooltip shows locked
        val bloomCenter = session.boundsOf("node-nat_bloom")!!.center()
        session.handlePointerMove(bloomCenter)
        harness.tick(session)
        assertNotNull(session.boundsOf("skill-tooltip"))
        assertTrue(plainTexts(harness).contains("성장의 가루"))
        assertTrue(plainTexts(harness).contains("잠김"))

        // Clicking locked node (nat_bloom) does NOT allocate
        clickKey(harness, session, "node-nat_bloom")
        assertTrue(plainTexts(harness).contains("5 / 25 포인트 투자됨"))

        // Clicking adjacent available node (nat_sprout) allocates it (5 -> 6)
        clickKey(harness, session, "node-nat_sprout")
        assertTrue(plainTexts(harness).contains("6 / 25 포인트 투자됨"))
        assertTrue(plainTexts(harness).contains("투자됨"))

        // Now nat_bloom is adjacent and allocatable (6 -> 7)
        clickKey(harness, session, "node-nat_bloom")
        assertTrue(plainTexts(harness).contains("7 / 25 포인트 투자됨"))

        // Bridging node nat_sprout cannot be refunded while nat_bloom depends on it
        clickKey(harness, session, "node-nat_sprout")
        assertTrue(plainTexts(harness).contains("7 / 25 포인트 투자됨"))
        assertTrue(plainTexts(harness).contains("연결된 하위 노드를 먼저 회수하세요"))

        // Refunding leaf nat_bloom succeeds (7 -> 6), then nat_sprout can be refunded (6 -> 5)
        clickKey(harness, session, "node-nat_bloom")
        assertTrue(plainTexts(harness).contains("6 / 25 포인트 투자됨"))
        clickKey(harness, session, "node-nat_sprout")
        assertTrue(plainTexts(harness).contains("5 / 25 포인트 투자됨"))

        // Reset keeps only root node (1 / 25)
        clickKey(harness, session, "btn-reset")
        assertTrue(plainTexts(harness).contains("1 / 25 포인트 투자됨"))

        // Clicking root node never refunds it
        clickKey(harness, session, "node-core")
        assertTrue(plainTexts(harness).contains("1 / 25 포인트 투자됨"))
        assertTrue(abs(session.boundsOf("node-core")!!.center().x() - 960f) < 0.5f)

        // Close button closes session
        clickKey(harness, session, "btn-close")
        assertFalse(session.isOpen())
    }
}
