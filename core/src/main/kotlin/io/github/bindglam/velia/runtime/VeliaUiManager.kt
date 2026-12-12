package io.github.bindglam.velia.runtime

import io.github.bindglam.velia.event.CloseReason
import io.github.bindglam.velia.render.RenderBackend
import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executor

class VeliaUiManager(
    private val backend: RenderBackend,
    private val scheduler: SessionScheduler,
    private val syncExecutor: SessionSyncExecutor = SessionSyncExecutor.INLINE,
    private val actorExecutor: Executor = Executor { it.run() },
) : UiManager {

    private val sessions = ConcurrentHashMap<UUID, VeliaUiSession>()

    override fun open(player: Player, app: UiApp): UiSession {
        val playerId = player.uniqueId
        sessions[playerId]?.close(CloseReason.REPLACED)

        val session = VeliaUiSession(
            player = player,
            app = app,
            backend = backend,
            onClosed = { closed -> sessions.remove(playerId, closed) },
            syncExecutor = syncExecutor,
            actorExecutor = actorExecutor,
        )
        sessions[playerId] = session
        session.mount()
        if (session.isOpen()) {
            val task = scheduler.scheduleRepeating(player) {
                session.enqueueTick()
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

    fun session(playerId: UUID): VeliaUiSession? = sessions[playerId]

    override fun hasOpenSession(player: Player): Boolean = sessions[player.uniqueId]?.isOpen() == true

    override fun activeSessions(): Collection<UiSession> = sessions.values.toList()
}
