package io.github.bindglam.velia.minecraft

import io.github.bindglam.velia.geometry.Vec2
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

class PointerRotationTracker(
    private val cursorScale: Float = DEFAULT_CURSOR_SCALE,
) {
    private data class Sample(
        val sessionId: UUID,
        var lastYaw: Float,
        var lastPitch: Float,
        var awaitingPitchReset: Boolean,
        var resetWaitTicks: Int,
    )

    private val samples = ConcurrentHashMap<UUID, Sample>()

    fun beginSession(
        playerId: UUID,
        sessionId: UUID,
        initialYaw: Float,
        initialPitch: Float,
        pitchResetRequested: Boolean,
    ) {
        samples[playerId] = Sample(
            sessionId = sessionId,
            lastYaw = initialYaw,
            lastPitch = initialPitch,
            awaitingPitchReset = pitchResetRequested,
            resetWaitTicks = 0,
        )
    }

    fun sample(playerId: UUID, sessionId: UUID, currentYaw: Float, currentPitch: Float): Vec2? {
        val existing = samples[playerId]
        if (existing == null || existing.sessionId != sessionId) {
            samples[playerId] = Sample(
                sessionId = sessionId,
                lastYaw = currentYaw,
                lastPitch = currentPitch,
                awaitingPitchReset = false,
                resetWaitTicks = 0,
            )
            return null
        }

        synchronized(existing) {
            if (existing.awaitingPitchReset) {
                existing.resetWaitTicks++
                existing.lastYaw = currentYaw
                existing.lastPitch = currentPitch
                if (abs(currentPitch) < PITCH_RESET_SETTLED_DEG || existing.resetWaitTicks >= MAX_RESET_WAIT_TICKS) {
                    existing.awaitingPitchReset = false
                }
                return null
            }

            val dyaw = ShaderCodec.normalizeYawDelta(existing.lastYaw, currentYaw)
            val dpitch = currentPitch - existing.lastPitch
            existing.lastYaw = currentYaw
            existing.lastPitch = currentPitch

            if (dyaw == 0f && dpitch == 0f) {
                return null
            }
            return Vec2.of(dyaw * cursorScale, dpitch * cursorScale)
        }
    }

    fun remove(playerId: UUID) {
        samples.remove(playerId)
    }

    companion object {
        const val DEFAULT_CURSOR_SCALE: Float = 14f
        const val PITCH_RESET_THRESHOLD_DEG: Float = 50f
        const val PITCH_RESET_SETTLED_DEG: Float = 5f
        const val MAX_RESET_WAIT_TICKS: Int = 10
    }
}
