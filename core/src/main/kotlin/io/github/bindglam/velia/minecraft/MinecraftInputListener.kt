package io.github.bindglam.velia.minecraft

import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.runtime.UiManager
import io.github.bindglam.velia.runtime.VeliaUiSession
import io.papermc.paper.event.player.PlayerArmSwingEvent
import io.papermc.paper.event.player.PlayerStopUsingItemEvent
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.entity.EntityDismountEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerInputEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.player.PlayerSwapHandItemsEvent
import org.bukkit.inventory.EquipmentSlot
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class MinecraftInputListener(
    private val uiManager: UiManager,
    private val rotationTracker: PointerRotationTracker = PointerRotationTracker(),
) : Listener {

    private val wasSneaking = ConcurrentHashMap<UUID, Boolean>()
    private val isRightDragging = ConcurrentHashMap<UUID, Boolean>()
    private val rightDragStartTick = ConcurrentHashMap<UUID, Long>()
    private val lastLeftClickTick = ConcurrentHashMap<UUID, Long>()

    fun pollRotation(player: Player) {
        val session = activeSession(player)
        if (session == null) {
            cleanup(player.uniqueId)
            return
        }
        val dragStart = rightDragStartTick[player.uniqueId]
        if (dragStart != null && isRightDragging[player.uniqueId] == true) {
            if (player.world.fullTime > dragStart && !player.isHandRaised) {
                releaseRightDrag(player.uniqueId, session)
            }
        }
        val loc = player.location
        val delta = rotationTracker.sample(player.uniqueId, session.sessionId(), loc.yaw, loc.pitch)
        if (delta != null) {
            session.handlePointerDelta(delta)
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onPlayerMove(event: PlayerMoveEvent) {
        val player = event.player
        val session = activeSession(player) ?: return

        if (session.app().input().lockMovement()) {
            val from = event.from
            val to = event.to
            to.x = from.x
            to.y = from.y
            to.z = from.z
            event.to = to
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    fun onEntityDismount(event: EntityDismountEvent) {
        val player = event.entity as? Player ?: return
        val session = activeSession(player) ?: return
        if (session.app().input().closeOnSneak()) {
            session.handleSneak()
            if (!session.isOpen()) {
                cleanup(player.uniqueId)
            }
        } else if (event.isCancellable) {
            event.isCancelled = true
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    fun onPlayerInput(event: PlayerInputEvent) {
        val player = event.player
        val session = activeSession(player) ?: return
        val sneaking = event.input.isSneak
        val prev = wasSneaking.put(player.uniqueId, sneaking) ?: false
        if (sneaking && !prev) {
            session.handleSneak()
            if (!session.isOpen()) {
                cleanup(player.uniqueId)
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onPlayerInteract(event: PlayerInteractEvent) {
        if (event.hand != EquipmentSlot.HAND) return
        val player = event.player
        val session = activeSession(player) ?: return

        when (event.action) {
            Action.RIGHT_CLICK_AIR, Action.RIGHT_CLICK_BLOCK -> {
                if (session.app().input().dragUsesItemUsePacket()) {
                    event.setUseInteractedBlock(Event.Result.DENY)
                    event.setUseItemInHand(Event.Result.ALLOW)
                    rightDragStartTick[player.uniqueId] = player.world.fullTime
                    if (isRightDragging.put(player.uniqueId, true) != true) {
                        session.handlePointerDown(MouseButton.LEFT)
                    }
                } else {
                    event.isCancelled = true
                    session.handlePointerDown(MouseButton.RIGHT)
                    session.handlePointerUp(MouseButton.RIGHT)
                }
            }

            Action.LEFT_CLICK_AIR, Action.LEFT_CLICK_BLOCK -> {
                event.isCancelled = true
                lastLeftClickTick[player.uniqueId] = player.world.fullTime
                session.handlePointerDown(MouseButton.LEFT)
                session.handlePointerUp(MouseButton.LEFT)
            }

            else -> Unit
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onArmSwing(event: PlayerArmSwingEvent) {
        if (event.hand != EquipmentSlot.HAND) return
        val player = event.player
        val session = activeSession(player) ?: return
        if (isRightDragging[player.uniqueId] == true) {
            if (player.isHandRaised) return
            releaseRightDrag(player.uniqueId, session)
        }

        val tick = player.world.fullTime
        val prevTick = lastLeftClickTick.put(player.uniqueId, tick)
        if (prevTick == tick) return

        event.isCancelled = true
        session.handlePointerDown(MouseButton.LEFT)
        session.handlePointerUp(MouseButton.LEFT)
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onStopUsingItem(event: PlayerStopUsingItemEvent) {
        val player = event.player
        val session = activeSession(player) ?: return
        rightDragStartTick.remove(player.uniqueId)
        releaseRightDrag(player.uniqueId, session)
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onItemHeld(event: PlayerItemHeldEvent) {
        val player = event.player
        val session = activeSession(player) ?: return

        val input = session.app().input()
        val carrierInstalled = input.hideFirstPersonHand() || input.dragUsesItemUsePacket()
        if (!carrierInstalled) {
            event.isCancelled = true
        }
        releaseRightDrag(player.uniqueId, session)

        val delta = ShaderCodec.wrapHotbarDelta(event.previousSlot, event.newSlot)
        if (delta != 0) {
            session.handleWheel(0f, -delta.toFloat())
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onDropItem(event: PlayerDropItemEvent) {
        if (activeSession(event.player) != null) {
            event.isCancelled = true
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onSwapHandItems(event: PlayerSwapHandItemsEvent) {
        if (activeSession(event.player) != null) {
            event.isCancelled = true
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onInventoryClick(event: InventoryClickEvent) {
        val player = event.whoClicked as? Player ?: return
        if (activeSession(player) != null) {
            event.isCancelled = true
        }
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        cleanup(event.player.uniqueId)
    }

    fun cleanup(playerId: UUID) {
        wasSneaking.remove(playerId)
        isRightDragging.remove(playerId)
        rightDragStartTick.remove(playerId)
        lastLeftClickTick.remove(playerId)
        rotationTracker.remove(playerId)
    }

    private fun releaseRightDrag(playerId: UUID, session: VeliaUiSession) {
        if (isRightDragging.remove(playerId) == true) {
            rightDragStartTick.remove(playerId)
            session.handlePointerUp(MouseButton.LEFT)
        }
    }

    private fun activeSession(player: Player): VeliaUiSession? {
        val session = uiManager.session(player) as? VeliaUiSession ?: return null
        return if (session.isOpen()) session else null
    }
}
