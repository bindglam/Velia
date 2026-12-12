package io.github.bindglam.velia.engine

import io.github.bindglam.velia.layout.TextMetricsProvider
import io.github.bindglam.velia.reactive.Disposable
import io.github.bindglam.velia.render.RenderBackend
import io.github.bindglam.velia.render.RenderFrame
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.runtime.SessionScheduler
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.runtime.UiSession
import io.github.bindglam.velia.runtime.VeliaUiManager
import io.github.bindglam.velia.runtime.VeliaUiSession
import org.bukkit.entity.Player
import java.lang.reflect.Proxy
import java.util.UUID

class HeadlessRenderBackend : RenderBackend {
    private val metrics = DefaultTextMetricsProvider()
    val frames = mutableListOf<RenderFrame>()
    var mountCount = 0
    var unmountCount = 0

    override fun mount(session: UiSession) {
        mountCount++
    }

    override fun commit(session: UiSession, frame: RenderFrame) {
        frames.add(frame)
    }

    override fun unmount(session: UiSession) {
        unmountCount++
    }

    override fun textMetrics(): TextMetricsProvider = metrics

    fun latestFrame(): RenderFrame = frames.last()

    inline fun <reified T : RenderPrimitive> latestPrimitives(): List<T> =
        latestFrame().primitives().filterIsInstance<T>()
}

class HeadlessHarness {
    val backend = HeadlessRenderBackend()
    private val scheduledTasks = mutableMapOf<UUID, Runnable>()
    val manager = VeliaUiManager(
        backend = backend,
        scheduler = SessionScheduler { player, task ->
            val id = player.uniqueId
            scheduledTasks[id] = task
            Disposable { scheduledTasks.remove(id, task) }
        },
    )

    fun fakePlayer(name: String = "Tester", uuid: UUID = UUID.randomUUID()): Player {
        return Proxy.newProxyInstance(
            Player::class.java.classLoader,
            arrayOf(Player::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getUniqueId" -> uuid
                "getName" -> name
                "equals" -> false
                "hashCode" -> uuid.hashCode()
                "toString" -> "FakePlayer($name)"
                else -> null
            }
        } as Player
    }

    fun open(app: UiApp, player: Player = fakePlayer()): VeliaUiSession {
        return manager.open(player, app) as VeliaUiSession
    }

    fun tick(session: VeliaUiSession, count: Int = 1) {
        repeat(count) {
            session.tick()
        }
    }
}
