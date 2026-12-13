package io.github.bindglam.velia.minecraft

import com.github.retrooper.packetevents.protocol.player.DiggingAction
import com.github.retrooper.packetevents.protocol.player.InteractionHand
import io.github.bindglam.velia.engine.HeadlessHarness
import io.github.bindglam.velia.runtime.InputConfig
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.View
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PacketInputListenerTest {

    private fun openInteractiveTarget(
        harness: HeadlessHarness,
        inputConfig: InputConfig,
        onPointerDown: () -> Unit = {},
        onPointerUp: () -> Unit = {},
        onClick: () -> Unit = {},
        onWheel: (Float) -> Unit = {},
    ) = run {
        val player = harness.fakePlayer()
        val view = View {
            Box.builder()
                .key("target")
                .modifier(
                    Modifier.empty()
                        .size(200f, 200f)
                        .onPointerDown { _ -> onPointerDown() }
                        .onPointerUp { _ -> onPointerUp() }
                        .onClick { _ -> onClick() }
                        .onWheel { e -> onWheel(e.deltaY()) },
                )
                .build()
        }
        val app = UiApp.builder("packet-input-test", view)
            .input(inputConfig)
            .build()
        val session = harness.open(app, player)
        val bounds = session.boundsOf("target")
        assertNotNull(bounds)
        session.handlePointerMove(bounds!!.center())
        session
    }

    @Test
    fun `rotation packet moves cursor and triggers hover and pointer delta`() {
        val harness = HeadlessHarness()
        val tracker = PointerRotationTracker(cursorScale = 2f)
        val listener = PacketInputListener(harness.manager, tracker)

        val session = openInteractiveTarget(harness, InputConfig.DEFAULT)
        val playerId = session.player().uniqueId
        tracker.beginSession(playerId, session.sessionId(), initialYaw = 10f, initialPitch = 0f, pitchResetRequested = false)
        val before = session.cursorPosition()

        assertTrue(listener.onRotationPacket(playerId, yaw = 15f, pitch = -3f))
        val after = session.cursorPosition()
        assertTrue(after.x() > before.x())
        assertTrue(after.y() < before.y())

        session.close()
        assertFalse(listener.onRotationPacket(playerId, yaw = 18f, pitch = -2f))
    }

    @Test
    fun `hotbar scroll supports carrier uncancelled mode and non-carrier cancel with slot reset`() {
        val harness = HeadlessHarness()
        val tracker = PointerRotationTracker()
        val listener = PacketInputListener(harness.manager, tracker)

        val carrierWheelDeltas = mutableListOf<Float>()
        var carrierUpCount = 0
        val carrierSession = openInteractiveTarget(
            harness,
            InputConfig.builder().hideFirstPersonHand(true).dragUsesItemUsePacket(true).build(),
            onPointerUp = { carrierUpCount++ },
            onWheel = { carrierWheelDeltas += it },
        )
        val p1 = carrierSession.player().uniqueId
        listener.beginSession(p1, initialSlot = 8)

        // Start right-drag, then scroll 8 -> 0 (+1)
        assertFalse(listener.onUseItemPacket(p1, InteractionHand.MAIN_HAND))
        val resetsCarrier = mutableListOf<Int>()
        val cancelCarrier = listener.onHeldItemChangePacket(p1, newSlot = 0) { resetsCarrier += it }
        assertFalse(cancelCarrier)
        assertTrue(resetsCarrier.isEmpty())
        assertEquals(1, carrierUpCount)
        assertEquals(listOf(-1f), carrierWheelDeltas)

        // Non-carrier mode cancels packet, sends slot reset back to prevSlot, and keeps prevSlot anchored
        val nonCarrierWheels = mutableListOf<Float>()
        val nonCarrierSession = openInteractiveTarget(
            harness,
            InputConfig.builder().hideFirstPersonHand(false).dragUsesItemUsePacket(false).build(),
            onWheel = { nonCarrierWheels += it },
        )
        val p2 = nonCarrierSession.player().uniqueId
        listener.beginSession(p2, initialSlot = 4)

        val resets = mutableListOf<Int>()
        assertTrue(listener.onHeldItemChangePacket(p2, newSlot = 5) { resets += it })
        assertTrue(listener.onHeldItemChangePacket(p2, newSlot = 5) { resets += it })
        assertEquals(listOf(4, 4), resets)
        assertEquals(listOf(-1f, -1f), nonCarrierWheels)
    }

    @Test
    fun `right drag starts on USE_ITEM and releases on RELEASE_USE_ITEM and CANCEL_USE_ITEM`() {
        val harness = HeadlessHarness()
        val listener = PacketInputListener(harness.manager, PointerRotationTracker())
        var downCount = 0
        var upCount = 0
        val session = openInteractiveTarget(
            harness,
            InputConfig.builder().hideFirstPersonHand(true).dragUsesItemUsePacket(true).build(),
            onPointerDown = { downCount++ },
            onPointerUp = { upCount++ },
        )
        val id = session.player().uniqueId

        // First USE_ITEM starts drag, duplicate USE_ITEM while held is ignored
        assertFalse(listener.onUseItemPacket(id, InteractionHand.MAIN_HAND))
        assertFalse(listener.onUseItemPacket(id, InteractionHand.MAIN_HAND))
        assertEquals(1, downCount)
        assertEquals(0, upCount)

        // Release via RELEASE_USE_ITEM
        assertFalse(listener.onDiggingPacket(id, DiggingAction.RELEASE_USE_ITEM))
        assertEquals(1, upCount)

        // Start again and release via CANCEL_USE_ITEM
        assertFalse(listener.onUseItemPacket(id, InteractionHand.MAIN_HAND))
        assertFalse(listener.onDiggingPacket(id, DiggingAction.CANCEL_USE_ITEM))
        assertEquals(2, downCount)
        assertEquals(2, upCount)

        // Non-release digging actions are cancelled
        assertTrue(listener.onDiggingPacket(id, DiggingAction.START_DIGGING))
        assertTrue(listener.onDiggingPacket(id, DiggingAction.DROP_ITEM))
        assertTrue(listener.onDiggingPacket(id, DiggingAction.SWAP_ITEM_WITH_OFFHAND))
        assertTrue(listener.onAttackOrInteractEntityPacket(id))
    }

    @Test
    fun `animation click suppresses duplicate block placement swing within 40ms and non-drag USE_ITEM fires click`() {
        var nowNanos = 1_000_000_000L
        val harness = HeadlessHarness()
        val listener = PacketInputListener(harness.manager, PointerRotationTracker(), clockNanos = { nowNanos })
        var clickCount = 0
        val session = openInteractiveTarget(
            harness,
            InputConfig.builder().hideFirstPersonHand(false).dragUsesItemUsePacket(false).build(),
            onClick = { clickCount++ },
        )
        val id = session.player().uniqueId

        assertTrue(listener.onBlockPlacementPacket(id))
        // 10ms later -> suppressed
        nowNanos += 10_000_000L
        assertTrue(listener.onAnimationPacket(id, InteractionHand.MAIN_HAND))
        assertEquals(0, clickCount)

        // After 50ms -> dispatches click
        nowNanos += 50_000_000L
        assertTrue(listener.onAnimationPacket(id, InteractionHand.MAIN_HAND))
        assertEquals(1, clickCount)

        // Non-drag mode USE_ITEM cancels and dispatches click (down + up)
        assertTrue(listener.onUseItemPacket(id, InteractionHand.MAIN_HAND))
        assertEquals(2, clickCount)
    }

    @Test
    fun `player input sneak edge closes session`() {
        val harness = HeadlessHarness()
        val listener = PacketInputListener(harness.manager, PointerRotationTracker())
        val session = openInteractiveTarget(
            harness,
            InputConfig.builder().closeOnSneak(true).build(),
        )
        val id = session.player().uniqueId

        assertTrue(listener.onPlayerInputPacket(id, sneaking = false))
        assertTrue(session.isOpen())

        assertTrue(listener.onPlayerInputPacket(id, sneaking = true))
        assertFalse(session.isOpen())
        assertFalse(listener.onPlayerInputPacket(id, sneaking = true))
    }
}
