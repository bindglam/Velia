package io.github.bindglam.velia.runtime

import io.github.bindglam.velia.event.CloseReason
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerChangedWorldEvent
import org.bukkit.event.player.PlayerQuitEvent

class VeliaSessionListener(
    private val uiManager: UiManager,
    private val onBeforeDeathClose: (UiSession, PlayerDeathEvent) -> Unit = { _, _ -> },
) : Listener {

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        uiManager.close(event.player, CloseReason.DISCONNECT)
    }

    @EventHandler
    fun onWorldChange(event: PlayerChangedWorldEvent) {
        uiManager.close(event.player, CloseReason.WORLD_CHANGE)
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onDeath(event: PlayerDeathEvent) {
        val session = uiManager.session(event.player)
        if (session != null && session.isOpen()) {
            onBeforeDeathClose(session, event)
            uiManager.close(event.player, CloseReason.DEATH)
        }
    }
}
