package io.github.bindglam.velia.minecraft

import com.github.retrooper.packetevents.event.PacketListenerAbstract
import com.github.retrooper.packetevents.event.PacketListenerPriority
import com.github.retrooper.packetevents.event.PacketReceiveEvent
import com.github.retrooper.packetevents.protocol.packettype.PacketType
import com.github.retrooper.packetevents.protocol.player.DiggingAction
import com.github.retrooper.packetevents.protocol.player.InteractionHand
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientAnimation
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientHeldItemChange
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerInput
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerPositionAndRotation
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerRotation
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientUseItem
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerHeldItemChange
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.runtime.VeliaUiManager
import io.github.bindglam.velia.runtime.VeliaUiSession
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class PacketInputListener(
    private val uiManager: VeliaUiManager,
    private val rotationTracker: PointerRotationTracker = PointerRotationTracker(),
    private val clockNanos: () -> Long = System::nanoTime,
) : PacketListenerAbstract(PacketListenerPriority.NORMAL) {

    private val trackedSlot = ConcurrentHashMap<UUID, Int>()
    private val isRightDragging = ConcurrentHashMap<UUID, Boolean>()
    private val wasSneaking = ConcurrentHashMap<UUID, Boolean>()
    private val lastBlockPlacementNanos = ConcurrentHashMap<UUID, Long>()

    fun beginSession(playerId: UUID, initialSlot: Int) {
        isRightDragging.remove(playerId)
        wasSneaking.remove(playerId)
        lastBlockPlacementNanos.remove(playerId)
        trackedSlot[playerId] = initialSlot
    }

    fun cleanup(playerId: UUID) {
        trackedSlot.remove(playerId)
        isRightDragging.remove(playerId)
        wasSneaking.remove(playerId)
        lastBlockPlacementNanos.remove(playerId)
        rotationTracker.remove(playerId)
    }

    override fun onPacketReceive(event: PacketReceiveEvent) {
        val user = event.user
        val playerId = user.uuid ?: return
        if (activeSession(playerId) == null) return

        when (event.packetType) {
            PacketType.Play.Client.PLAYER_ROTATION -> {
                val packet = WrapperPlayClientPlayerRotation(event)
                if (onRotationPacket(playerId, packet.yaw, packet.pitch)) {
                    event.isCancelled = true
                }
            }

            PacketType.Play.Client.PLAYER_POSITION_AND_ROTATION -> {
                val packet = WrapperPlayClientPlayerPositionAndRotation(event)
                onRotationPacket(playerId, packet.yaw, packet.pitch)
            }

            PacketType.Play.Client.HELD_ITEM_CHANGE -> {
                val packet = WrapperPlayClientHeldItemChange(event)
                val cancel = onHeldItemChangePacket(playerId, packet.slot) { resetSlot ->
                    user.sendPacket(WrapperPlayServerHeldItemChange(resetSlot))
                }
                if (cancel) {
                    event.isCancelled = true
                }
            }

            PacketType.Play.Client.USE_ITEM -> {
                val packet = WrapperPlayClientUseItem(event)
                if (onUseItemPacket(playerId, packet.hand)) {
                    event.isCancelled = true
                }
            }

            PacketType.Play.Client.PLAYER_BLOCK_PLACEMENT -> {
                if (onBlockPlacementPacket(playerId)) {
                    event.isCancelled = true
                }
            }

            PacketType.Play.Client.PLAYER_DIGGING -> {
                val packet = WrapperPlayClientPlayerDigging(event)
                if (onDiggingPacket(playerId, packet.action)) {
                    event.isCancelled = true
                }
            }

            PacketType.Play.Client.ANIMATION -> {
                val packet = WrapperPlayClientAnimation(event)
                if (onAnimationPacket(playerId, packet.hand)) {
                    event.isCancelled = true
                }
            }

            PacketType.Play.Client.PLAYER_INPUT -> {
                val packet = WrapperPlayClientPlayerInput(event)
                if (onPlayerInputPacket(playerId, packet.isShift)) {
                    event.isCancelled = true
                }
            }

            PacketType.Play.Client.ATTACK,
            PacketType.Play.Client.INTERACT_ENTITY,
            -> {
                if (onAttackOrInteractEntityPacket(playerId)) {
                    event.isCancelled = true
                }
            }

            else -> Unit
        }
    }

    internal fun onRotationPacket(playerId: UUID, yaw: Float, pitch: Float): Boolean {
        val session = activeSession(playerId) ?: return false
        val delta = rotationTracker.sample(playerId, session.sessionId(), yaw, pitch)
        if (delta != null) {
            session.enqueueInput { session.handlePointerDelta(delta) }
        }
        return true
    }

    internal fun onHeldItemChangePacket(
        playerId: UUID,
        newSlot: Int,
        sendSlotReset: (Int) -> Unit = {},
    ): Boolean {
        val session = activeSession(playerId) ?: return false
        releaseRightDrag(playerId, session)

        val prevSlot = trackedSlot[playerId]
        if (prevSlot == null) {
            trackedSlot[playerId] = newSlot
            return false
        }

        val delta = ShaderCodec.wrapHotbarDelta(prevSlot, newSlot)
        val input = session.app().input()
        val carrierInstalled = input.hideFirstPersonHand() || input.dragUsesItemUsePacket()
        val cancel: Boolean
        if (carrierInstalled) {
            trackedSlot[playerId] = newSlot
            cancel = false
        } else {
            cancel = true
            sendSlotReset(prevSlot)
        }

        if (delta != 0) {
            session.enqueueInput { session.handleWheel(0f, -delta.toFloat()) }
        }
        return cancel
    }

    internal fun onUseItemPacket(playerId: UUID, hand: InteractionHand): Boolean {
        if (hand != InteractionHand.MAIN_HAND) return false
        val session = activeSession(playerId) ?: return false

        return if (session.app().input().dragUsesItemUsePacket()) {
            if (isRightDragging.put(playerId, true) != true) {
                session.enqueueInput { session.handlePointerDown(MouseButton.LEFT) }
            }
            false
        } else {
            session.enqueueInput {
                session.handlePointerDown(MouseButton.RIGHT)
                session.handlePointerUp(MouseButton.RIGHT)
            }
            true
        }
    }

    internal fun onBlockPlacementPacket(playerId: UUID): Boolean {
        if (activeSession(playerId) == null) return false
        lastBlockPlacementNanos[playerId] = clockNanos()
        return true
    }

    internal fun onDiggingPacket(playerId: UUID, action: DiggingAction): Boolean {
        val session = activeSession(playerId) ?: return false
        if (action == DiggingAction.RELEASE_USE_ITEM || action == DiggingAction.CANCEL_USE_ITEM) {
            releaseRightDrag(playerId, session)
            return false
        }
        return true
    }

    internal fun onAnimationPacket(playerId: UUID, hand: InteractionHand): Boolean {
        if (hand != InteractionHand.MAIN_HAND) return false
        val session = activeSession(playerId) ?: return false

        val lastPlacement = lastBlockPlacementNanos[playerId]
        if (lastPlacement != null && (clockNanos() - lastPlacement) < BLOCK_PLACEMENT_SWING_SUPPRESS_NANOS) {
            return true
        }

        releaseRightDrag(playerId, session)
        session.enqueueInput {
            session.handlePointerDown(MouseButton.LEFT)
            session.handlePointerUp(MouseButton.LEFT)
        }
        return true
    }

    internal fun onPlayerInputPacket(playerId: UUID, sneaking: Boolean): Boolean {
        val session = activeSession(playerId) ?: return false
        val prev = wasSneaking.put(playerId, sneaking) ?: false
        if (sneaking && !prev && session.app().input().closeOnSneak()) {
            session.enqueueInput { session.handleSneak() }
        }
        return true
    }

    internal fun onAttackOrInteractEntityPacket(playerId: UUID): Boolean =
        activeSession(playerId) != null

    private fun releaseRightDrag(playerId: UUID, session: VeliaUiSession) {
        if (isRightDragging.remove(playerId) == true) {
            session.enqueueInput { session.handlePointerUp(MouseButton.LEFT) }
        }
    }

    private fun activeSession(playerId: UUID): VeliaUiSession? {
        val session = uiManager.session(playerId) ?: return null
        return if (session.isOpen()) session else null
    }

    companion object {
        const val BLOCK_PLACEMENT_SWING_SUPPRESS_NANOS: Long = 40_000_000L
    }
}
