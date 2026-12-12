package io.github.bindglam.velia.demo

import io.github.bindglam.velia.engine.HeadlessHarness
import io.github.bindglam.velia.engine.Painter
import io.github.bindglam.velia.engine.UiNode
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.geometry.Rect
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

class ShopDemoTest {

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

    private fun rectForKey(harness: HeadlessHarness, key: String): Rect? =
        harness.backend.latestPrimitives<RenderPrimitive.RoundedRect>()
            .firstOrNull { it.nodeId().endsWith(":$key") }
            ?.bounds()

    private fun textForKey(harness: HeadlessHarness, key: String): String {
        val prim = harness.backend.latestPrimitives<RenderPrimitive.Text>()
            .firstOrNull { it.nodeId().endsWith(":$key") }
            ?: error("Missing text primitive for key '$key'")
        return PlainTextComponentSerializer.plainText().serialize(prim.content())
    }

    private fun findNodeByKey(node: UiNode, key: String): UiNode? {
        if (node.element.key() == key) return node
        for (child in node.children) {
            val found = findNodeByKey(child, key)
            if (found != null) return found
        }
        return null
    }

    @Test
    fun `mount stays within ortho Z-budget for main tree and overlays`() {
        val harness = HeadlessHarness()
        val session = harness.open(ShopDemoApp.create(headless = true))

        assertNotNull(session.boundsOf("shop-header"))
        assertNotNull(session.boundsOf("catalog-panel"))
        assertNotNull(session.boundsOf("detail-panel"))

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

        clickKey(harness, session, "btn-cart")
        val overlayMaxZ = harness.backend.latestFrame().primitives().mapNotNull { prim ->
            when (prim) {
                is RenderPrimitive.RoundedRect -> prim.zOrder()
                is RenderPrimitive.Text -> prim.zOrder()
                else -> null
            }
        }.filter { it >= Painter.OVERLAY_Z_BASE }.maxOrNull() ?: Painter.OVERLAY_Z_BASE
        assertTrue(
            ViewportProjection.orthoZFor(overlayMaxZ, Painter.OVERLAY_Z_BASE) < ViewportProjection.ORTHO_Z_CURSOR,
            "Overlay zOrder $overlayMaxZ exceeded Cursor layer",
        )
    }

    @Test
    fun `category filter sale filter and sort modes reorder catalog cleanly`() {
        val harness = HeadlessHarness()
        val session = harness.open(ShopDemoApp.create(headless = true))

        assertEquals("상품 12종", textForKey(harness, "catalog-count"))

        // Filter weapons (3 items)
        clickKey(harness, session, "cat-weapon")
        assertEquals("상품 3종", textForKey(harness, "catalog-count"))
        assertNotNull(session.boundsOf("card-netherite_sword"))
        assertNull(session.boundsOf("card-beacon"))

        // Back to all & toggle sale-only (5 discounted items)
        clickKey(harness, session, "cat-all")
        clickKey(harness, session, "toggle-sale")
        assertEquals("상품 5종", textForKey(harness, "catalog-count"))
        assertNotNull(session.boundsOf("card-elytra"))
        assertNull(session.boundsOf("card-beacon"))

        // Turn off sale-only and verify sort ordering
        clickKey(harness, session, "toggle-sale")
        assertEquals("상품 12종", textForKey(harness, "catalog-count"))

        clickKey(harness, session, "sort-price-asc")
        val maceAscY = session.boundsOf("card-mace")!!.y()
        val beaconAscY = session.boundsOf("card-beacon")!!.y()
        assertTrue(maceAscY < beaconAscY)

        clickKey(harness, session, "sort-price-desc")
        val beaconDescY = session.boundsOf("card-beacon")!!.y()
        val maceDescY = session.boundsOf("card-mace")!!.y()
        assertTrue(beaconDescY < maceDescY)

        clickKey(harness, session, "sort-rarity")
        val beaconRarityY = session.boundsOf("card-beacon")!!.y()
        val expRarityY = session.boundsOf("card-experience_bottle")!!.y()
        assertTrue(beaconRarityY < expRarityY)
    }

    @Test
    fun `item selection spring-animates stat bars stepper clamps qty and 3D preview emits callout`() {
        val harness = HeadlessHarness()
        val session = harness.open(ShopDemoApp.create(headless = true))

        val initialStat1W = rectForKey(harness, "detail-stat-1-fill")!!.width()

        // Select Trident (stat1 = 78 < 94) -> stat bar springs down smoothly
        clickKey(harness, session, "card-trident")
        assertEquals("심연의 삼지창", textForKey(harness, "detail-title"))
        val midStat1W = rectForKey(harness, "detail-stat-1-fill")!!.width()
        assertTrue(midStat1W < initialStat1W)
        harness.tick(session, 25)
        val settledStat1W = rectForKey(harness, "detail-stat-1-fill")!!.width()
        assertTrue(settledStat1W < midStat1W)

        // Quantity stepper: click + -> 2, wheel + -> 3, MAX -> 5 (stock of trident), wheel + stays clamped at 5
        clickKey(harness, session, "qty-plus")
        assertTrue(textForKey(harness, "detail-total").contains("2,900 G"))

        val qtyBounds = session.boundsOf("qty-display")!!
        session.handlePointerMove(qtyBounds.center())
        session.handleWheel(0f, 1f)
        harness.tick(session)
        assertTrue(textForKey(harness, "detail-total").contains("4,350 G"))

        clickKey(harness, session, "qty-max")
        assertTrue(textForKey(harness, "detail-total").contains("7,250 G"))
        assertTrue(plainTexts(harness).contains("잔액 부족"))

        // 3D model drag rotation and part hover Callout
        val modelNode = findNodeByKey(session.rootNode, "shop-model-trident-0")!!
        val modelCenter = modelNode.bounds.center()
        val rotBefore = modelNode.currentRotation.y()

        session.handlePointerMove(modelCenter)
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerMove(Vec2.of(modelCenter.x() + 65f, modelCenter.y() + 10f))
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session)
        assertTrue(abs(modelNode.currentRotation.y() - rotBefore) > 8f)

        session.handlePointerMove(modelCenter)
        harness.tick(session)
        val itemPart = harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>()
            .first { it.partId() == "item" }
        assertTrue(itemPart.outline().enabled())
        assertEquals(1, harness.backend.latestPrimitives<RenderPrimitive.Line>().size)
        assertEquals(1, harness.backend.latestPrimitives<RenderPrimitive.Dot>().size)
    }

    @Test
    fun `instant single-item checkout updates balance stock celebration outline and auto-dismisses toast`() {
        val harness = HeadlessHarness()
        val session = harness.open(ShopDemoApp.create(headless = true))

        assertEquals("6,500 G", textForKey(harness, "wallet-gold-text"))
        assertEquals("남은 재고 3개", textForKey(harness, "detail-stock-badge"))

        // Open checkout for netherite_sword (1,800 G)
        clickKey(harness, session, "btn-buy-now")
        assertNotNull(session.boundsOf("checkout-dialog"))

        // Clicking dialog itself does not close (stopPropagation)
        clickKey(harness, session, "checkout-dialog")
        assertNotNull(session.boundsOf("checkout-dialog"))

        // Clicking backdrop dismisses modal
        session.handlePointerMove(Vec2.of(40f, 40f))
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerUp(MouseButton.LEFT)
        harness.tick(session)
        assertNull(session.boundsOf("checkout-dialog"))

        // Re-open & confirm purchase
        clickKey(harness, session, "btn-buy-now")
        clickKey(harness, session, "checkout-confirm")
        assertNull(session.boundsOf("checkout-dialog"))

        assertEquals("4,700 G", textForKey(harness, "wallet-gold-text"))
        assertEquals("남은 재고 2개", textForKey(harness, "detail-stock-badge"))
        assertTrue(plainTexts(harness).any { it.contains("구매 완료! 발할라 룬 대검 ×1") })

        // Celebration outline active on 3D item
        val itemPart = harness.backend.latestPrimitives<RenderPrimitive.Model3DPart>()
            .first { it.partId() == "item" }
        assertTrue(itemPart.outline().enabled())

        // Toast auto-dismisses after 45 ticks
        harness.tick(session, 47)
        assertFalse(plainTexts(harness).any { it.contains("구매 완료! 발할라 룬 대검") })
    }

    @Test
    fun `cart drawer supports quick-add inline edits click-through and dual-currency bulk checkout`() {
        val harness = HeadlessHarness()
        val session = harness.open(ShopDemoApp.create(headless = true))

        // Quick-add Crystal weapon + Gold consumable (should not change selected item away from sword)
        clickKey(harness, session, "quick-add-mace")
        assertEquals("발할라 룬 대검", textForKey(harness, "detail-title"))

        // Scroll down catalog to bring experience_bottle into view, then quick-add it
        val scrollBounds = session.boundsOf("shop-scroll")!!
        session.handlePointerMove(scrollBounds.center())
        session.handleWheel(0f, -6f)
        harness.tick(session)
        clickKey(harness, session, "quick-add-experience_bottle")

        // Open Cart Drawer and increment experience_bottle to qty 2
        clickKey(harness, session, "btn-cart")
        assertNotNull(session.boundsOf("cart-drawer"))
        clickKey(harness, session, "cart-inc-experience_bottle")
        assertEquals("2", textForKey(harness, "cart-qty-experience_bottle"))

        // Clicks outside Cart Drawer still reach catalog filters
        clickKey(harness, session, "toggle-sale")
        assertEquals("상품 5종", textForKey(harness, "catalog-count"))
        clickKey(harness, session, "toggle-sale")

        // Checkout full cart: mace (65 ◆) + experience_bottle x2 (360 G)
        clickKey(harness, session, "cart-checkout")
        assertNotNull(session.boundsOf("checkout-dialog"))
        clickKey(harness, session, "checkout-confirm")

        assertNull(session.boundsOf("checkout-dialog"))
        assertNull(session.boundsOf("cart-drawer"))
        assertEquals("6,140 G", textForKey(harness, "wallet-gold-text"))
        assertEquals("115 ◆", textForKey(harness, "wallet-crystal-text"))

        // Verify stock decremented on mace (2 -> 1) and experience_bottle (32 -> 30)
        clickKey(harness, session, "card-mace")
        assertEquals("남은 재고 1개", textForKey(harness, "detail-stock-badge"))
    }

    @Test
    fun `insufficient funds blocks purchase until wallet refill and sneak closes cleanly`() {
        val harness = HeadlessHarness()
        val session = harness.open(ShopDemoApp.create(headless = true))

        // Scroll to beacon (3,200 G, stock 2 -> 2x = 6,400 G) and buy 2 -> balance 100 G
        val scrollBounds = session.boundsOf("shop-scroll")!!
        session.handlePointerMove(scrollBounds.center())
        session.handleWheel(0f, -8f)
        harness.tick(session)

        clickKey(harness, session, "card-beacon")
        clickKey(harness, session, "qty-max")
        clickKey(harness, session, "btn-buy-now")
        clickKey(harness, session, "checkout-confirm")
        assertEquals("100 G", textForKey(harness, "wallet-gold-text"))

        // Now try buying shulker_box (750 G) with 100 G -> blocked with toast, no modal
        clickKey(harness, session, "card-shulker_box")
        clickKey(harness, session, "btn-buy-now")
        assertNull(session.boundsOf("checkout-dialog"))
        assertTrue(plainTexts(harness).any { it.contains("골드가 650 G 부족합니다.") })

        // Refill wallet (+5,000 G, +50 ◆) and complete purchase
        clickKey(harness, session, "btn-refill")
        assertEquals("5,100 G", textForKey(harness, "wallet-gold-text"))
        assertEquals("230 ◆", textForKey(harness, "wallet-crystal-text"))

        clickKey(harness, session, "btn-buy-now")
        assertNotNull(session.boundsOf("checkout-dialog"))
        clickKey(harness, session, "checkout-confirm")
        assertEquals("4,350 G", textForKey(harness, "wallet-gold-text"))

        // Sneak closes cleanly
        session.handleSneak()
        assertFalse(session.isOpen())
        assertEquals(1, harness.backend.unmountCount)
    }
}
