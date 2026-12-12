package io.github.bindglam.velia.demo

import io.github.bindglam.velia.engine.HeadlessHarness
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.runtime.VeliaUiSession
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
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
}
