package io.github.bindglam.velia.minecraft

import io.github.bindglam.velia.engine.HeadlessHarness
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.runtime.CursorConfig
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.View
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.util.UUID

class PointerRotationTrackerTest {

    @Test
    fun `initial sample establishes baseline and subsequent rotation scales by cursorScale`() {
        val tracker = PointerRotationTracker()
        val playerId = UUID.randomUUID()
        val sessionId = UUID.randomUUID()

        assertNull(tracker.sample(playerId, sessionId, currentYaw = 90f, currentPitch = 10f))
        assertNull(tracker.sample(playerId, sessionId, currentYaw = 90f, currentPitch = 10f))

        val delta = tracker.sample(playerId, sessionId, currentYaw = 92.5f, currentPitch = 11.5f)
        assertNotNull(delta)
        assertEquals(2.5f * PointerRotationTracker.DEFAULT_CURSOR_SCALE, delta!!.x(), 0.001f)
        assertEquals(1.5f * PointerRotationTracker.DEFAULT_CURSOR_SCALE, delta.y(), 0.001f)
    }

    @Test
    fun `yaw wrap-around across plus-minus 180 degrees produces shortest signed delta`() {
        val tracker = PointerRotationTracker()
        val playerId = UUID.randomUUID()
        val sessionId = UUID.randomUUID()

        tracker.beginSession(playerId, sessionId, initialYaw = 175f, initialPitch = 0f, pitchResetRequested = false)

        val rightWrap = tracker.sample(playerId, sessionId, currentYaw = -175f, currentPitch = 0f)
        assertNotNull(rightWrap)
        assertEquals(10f * PointerRotationTracker.DEFAULT_CURSOR_SCALE, rightWrap!!.x(), 0.001f)
        assertEquals(0f, rightWrap.y(), 0.001f)

        val leftWrap = tracker.sample(playerId, sessionId, currentYaw = 175f, currentPitch = 0f)
        assertNotNull(leftWrap)
        assertEquals(-10f * PointerRotationTracker.DEFAULT_CURSOR_SCALE, leftWrap!!.x(), 0.001f)
        assertEquals(0f, leftWrap.y(), 0.001f)
    }

    @Test
    fun `pitchResetRequested suppresses stale in-flight pitch until settled or timeout`() {
        val tracker = PointerRotationTracker()
        val playerId = UUID.randomUUID()
        val sessionId = UUID.randomUUID()

        tracker.beginSession(playerId, sessionId, initialYaw = 0f, initialPitch = 0f, pitchResetRequested = true)

        // Stale packet still at old high pitch is absorbed without cursor jump
        assertNull(tracker.sample(playerId, sessionId, currentYaw = 0f, currentPitch = 78f))
        // Client settles near 0 pitch -> clears reset gate without emitting fake delta
        assertNull(tracker.sample(playerId, sessionId, currentYaw = 0f, currentPitch = 0f))

        // Next real movement produces accurate delta from settled baseline
        val moved = tracker.sample(playerId, sessionId, currentYaw = 2f, currentPitch = 3f)
        assertNotNull(moved)
        assertEquals(2f * PointerRotationTracker.DEFAULT_CURSOR_SCALE, moved!!.x(), 0.001f)
        assertEquals(3f * PointerRotationTracker.DEFAULT_CURSOR_SCALE, moved.y(), 0.001f)

        // Timeout fallback also clears gate after MAX_RESET_WAIT_TICKS even if pitch stays offset
        val player2 = UUID.randomUUID()
        val session2 = UUID.randomUUID()
        tracker.beginSession(player2, session2, initialYaw = 0f, initialPitch = 0f, pitchResetRequested = true)
        repeat(PointerRotationTracker.MAX_RESET_WAIT_TICKS) {
            assertNull(tracker.sample(player2, session2, currentYaw = 0f, currentPitch = 65f))
        }
        val afterTimeout = tracker.sample(player2, session2, currentYaw = 1f, currentPitch = 66f)
        assertNotNull(afterTimeout)
        assertEquals(1f * PointerRotationTracker.DEFAULT_CURSOR_SCALE, afterTimeout!!.x(), 0.001f)
        assertEquals(1f * PointerRotationTracker.DEFAULT_CURSOR_SCALE, afterTimeout.y(), 0.001f)
    }

    @Test
    fun `new sessionId resets baseline cleanly without jumping`() {
        val tracker = PointerRotationTracker()
        val playerId = UUID.randomUUID()
        val session1 = UUID.randomUUID()
        val session2 = UUID.randomUUID()

        tracker.beginSession(playerId, session1, initialYaw = 0f, initialPitch = 0f, pitchResetRequested = false)
        assertNotNull(tracker.sample(playerId, session1, currentYaw = 5f, currentPitch = 5f))

        // Session replaced with different yaw/pitch -> returns null rather than huge delta
        assertNull(tracker.sample(playerId, session2, currentYaw = -120f, currentPitch = -40f))
        val delta = tracker.sample(playerId, session2, currentYaw = -119f, currentPitch = -39f)
        assertNotNull(delta)
        assertEquals(1f * PointerRotationTracker.DEFAULT_CURSOR_SCALE, delta!!.x(), 0.001f)
        assertEquals(1f * PointerRotationTracker.DEFAULT_CURSOR_SCALE, delta.y(), 0.001f)
    }

    @Test
    fun `tracker deltas drive VeliaUiSession cursorPosition and RenderPrimitive Cursor`() {
        val harness = HeadlessHarness()
        val app = UiApp.builder("tracker-test", View {
            Box.empty().key("root").modifier(Modifier.empty().size(1920f, 1080f))
        })
            .viewport(Viewport(1920f, 1080f, 0f))
            .cursor(CursorConfig.builder().initialPosition(Vec2.of(960f, 540f)).sensitivity(1f).build())
            .build()

        val player = harness.fakePlayer()
        val session = harness.open(app, player)
        val tracker = PointerRotationTracker()
        tracker.beginSession(player.uniqueId, session.sessionId(), initialYaw = 0f, initialPitch = 0f, pitchResetRequested = false)

        val delta = tracker.sample(player.uniqueId, session.sessionId(), currentYaw = 5f, currentPitch = -3f)
        assertNotNull(delta)
        session.handlePointerDelta(delta!!)
        harness.tick(session)

        val expectedX = 960f + 5f * PointerRotationTracker.DEFAULT_CURSOR_SCALE
        val expectedY = 540f - 3f * PointerRotationTracker.DEFAULT_CURSOR_SCALE
        assertEquals(expectedX, session.cursorPosition().x(), 0.001f)
        assertEquals(expectedY, session.cursorPosition().y(), 0.001f)

        val cursorPrim = harness.backend.latestPrimitives<RenderPrimitive.Cursor>().single()
        assertEquals(expectedX, cursorPrim.position().x(), 0.001f)
        assertEquals(expectedY, cursorPrim.position().y(), 0.001f)
    }
}
