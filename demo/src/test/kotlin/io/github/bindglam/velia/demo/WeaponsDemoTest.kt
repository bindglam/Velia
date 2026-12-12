package io.github.bindglam.velia.demo

import io.github.bindglam.velia.engine.HeadlessHarness
import io.github.bindglam.velia.engine.UiNode
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.runtime.VeliaUiSession
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WeaponsDemoTest {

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

    @Test
    fun `initial render shows list panel and clicking weapon opens inspect and part callout`() {
        val harness = HeadlessHarness()
        val session = harness.open(WeaponsDemoApp.create(headless = true))

        assertNotNull(session.boundsOf("list-panel"))
        assertNull(session.boundsOf("inspect-panel"))
        assertTrue(plainTexts(harness).contains("무기 도감"))

        clickKey(harness, session, "row-iron_sword")

        assertNotNull(session.boundsOf("inspect-panel"))
        val modelBounds = session.boundsOf("inspect-model")
        assertNotNull(modelBounds)
        assertTrue(plainTexts(harness).contains("지속적인 전투에 적합한 단련된 철제 검입니다."))

        session.handlePointerMove(modelBounds!!.center())
        harness.tick(session)

        val hoveredTexts = plainTexts(harness)
        assertTrue(hoveredTexts.contains("무기 본체"), "Expected '무기 본체' callout, got $hoveredTexts")
        assertTrue(hoveredTexts.contains("날카롭게 제련된 철 칼날입니다."), "Expected blade description, got $hoveredTexts")
    }

    @Test
    fun `scrolling rows and sliding list-panel keep children aligned without layout lag`() {
        val harness = HeadlessHarness()
        val session = harness.open(WeaponsDemoApp.create(headless = true))

        val initialPanelX = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.nodeId().endsWith(":list-panel") }
            .bounds().x()
        val scrollBounds = session.boundsOf("weapon-scroll")!!
        val initialRowBounds = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.nodeId().endsWith(":row-iron_sword") }
            .bounds()

        // Scroll down and verify row box + child icon box move by the same delta immediately on next tick
        session.handlePointerMove(scrollBounds.center())
        session.handleWheel(0f, -2f)
        harness.tick(session)

        val rowNode = findNodeByKey(session.rootNode, "row-iron_sword")!!
        val iconNodeId = rowNode.children.first().children.first().nodeId
        val rects = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
        val scrolledRowPrim = rects.first { it.nodeId() == rowNode.nodeId }
        val scrolledIconPrim = rects.first { it.nodeId() == iconNodeId }
        assertTrue(scrolledRowPrim.bounds().y() < initialRowBounds.y())
        assertEquals(
            scrolledRowPrim.bounds().center().y(),
            scrolledIconPrim.bounds().center().y(),
            0.5f,
        )

        // Click row to trigger list-panel 5-tick layout slide -> after 1 tick menu-title stays locked at panel.x + 20f
        session.handlePointerMove(scrolledRowPrim.bounds().center())
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session)

        val slidingPanelX = harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .first { it.nodeId().endsWith(":list-panel") }
            .bounds().x()
        val titleX = harness.backend.latestPrimitives<RenderPrimitive.Text>()
            .first { it.nodeId().endsWith(":menu-title") }
            .bounds().x()
        assertTrue(slidingPanelX < initialPanelX, "Expected list-panel to be sliding left")
        // list-panel has padding(20f) + border(1.5f) = 21.5f content inset
        assertEquals(slidingPanelX + 21.5f, titleX, 0.05f)
    }
}
