package io.github.bindglam.velia.runtime

import io.github.bindglam.velia.event.CloseReason
import io.github.bindglam.velia.render.RenderBackend
import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class VeliaUiManager(
    private val backend: RenderBackend,
    private val scheduler: SessionScheduler,
) : UiManager {

    private val sessions = ConcurrentHashMap<UUID, VeliaUiSession>()

    override fun open(player: Player, app: UiApp): UiSession {
        val playerId = player.uniqueId
        sessions[playerId]?.close(CloseReason.REPLACED)

        val session = VeliaUiSession(player, app, backend) { closed ->
            sessions.remove(playerId, closed)
        }
        sessions[playerId] = session
        session.mount()
        if (session.isOpen()) {
            val task = scheduler.scheduleRepeating(player) {
                session.tick()
            }
            session.attachTask(task)
        }
        return session
    }

    override fun close(player: Player, reason: CloseReason) {
        sessions[player.uniqueId]?.close(reason)
    }

    override fun closeAll() {
        for (session in sessions.values.toList()) {
            session.close(CloseReason.PLUGIN)
        }
        sessions.clear()
    }

    override fun session(player: Player): UiSession? = sessions[player.uniqueId]

    override fun hasOpenSession(player: Player): Boolean = sessions[player.uniqueId]?.isOpen() == true

    override fun activeSessions(): Collection<UiSession> = sessions.values.toList()
}
