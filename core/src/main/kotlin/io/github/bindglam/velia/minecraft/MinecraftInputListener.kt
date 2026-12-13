package io.github.bindglam.velia.minecraft

import io.github.bindglam.velia.runtime.UiManager
import io.github.bindglam.velia.runtime.VeliaUiSession
import io.papermc.paper.event.player.PlayerArmSwingEvent
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.entity.EntityDismountEvent
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerSwapHandItemsEvent
import org.bukkit.event.player.PlayerTeleportEvent
import org.bukkit.inventory.EquipmentSlot

class MinecraftInputListener(
    private val uiManager: UiManager,
) : Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onPlayerMove(event: PlayerMoveEvent) {
        if (event is PlayerTeleportEvent) return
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
            session.enqueueInput { session.handleSneak() }
        } else if (event.isCancellable) {
            event.isCancelled = true
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onPlayerInteract(event: PlayerInteractEvent) {
        if (event.hand != EquipmentSlot.HAND) return
        val session = activeSession(event.player) ?: return

        when (event.action) {
            Action.RIGHT_CLICK_AIR, Action.RIGHT_CLICK_BLOCK -> {
                if (session.app().input().dragUsesItemUsePacket()) {
                    event.setUseInteractedBlock(Event.Result.DENY)
                    event.setUseItemInHand(Event.Result.ALLOW)
                } else {
                    event.isCancelled = true
                }
            }

            Action.LEFT_CLICK_AIR, Action.LEFT_CLICK_BLOCK -> {
                event.isCancelled = true
            }

            else -> Unit
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onArmSwing(event: PlayerArmSwingEvent) {
        if (event.hand != EquipmentSlot.HAND) return
        if (activeSession(event.player) != null) {
            event.isCancelled = true
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    fun onItemHeld(event: PlayerItemHeldEvent) {
        val session = activeSession(event.player) ?: return
        val input = session.app().input()
        val carrierInstalled = input.hideFirstPersonHand() || input.dragUsesItemUsePacket()
        if (!carrierInstalled) {
            event.isCancelled = true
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

    private fun activeSession(player: Player): VeliaUiSession? {
        val session = uiManager.session(player) as? VeliaUiSession ?: return null
        return if (session.isOpen()) session else null
    }
}
