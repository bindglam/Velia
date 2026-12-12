package io.github.bindglam.velia.runtime

import io.github.bindglam.velia.event.CloseReason
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerChangedWorldEvent
import org.bukkit.event.player.PlayerQuitEvent

class VeliaSessionListener(
    private val uiManager: UiManager,
    private val onPlayerDeath: (Player, PlayerDeathEvent) -> Unit = { _, _ -> },
    private val onAfterSessionCleanup: (Player) -> Unit = {},
) : Listener {

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        uiManager.close(event.player, CloseReason.DISCONNECT)
        onAfterSessionCleanup(event.player)
    }

    @EventHandler
    fun onWorldChange(event: PlayerChangedWorldEvent) {
        uiManager.close(event.player, CloseReason.WORLD_CHANGE)
        onAfterSessionCleanup(event.player)
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onDeath(event: PlayerDeathEvent) {
        val player = event.player
        onPlayerDeath(player, event)
        val session = uiManager.session(player)
        if (session != null && session.isOpen()) {
            uiManager.close(player, CloseReason.DEATH)
        }
        onAfterSessionCleanup(player)
    }
}
