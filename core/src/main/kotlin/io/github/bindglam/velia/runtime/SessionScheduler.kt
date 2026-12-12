package io.github.bindglam.velia.runtime

import io.github.bindglam.velia.reactive.Disposable
import org.bukkit.entity.Player
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.ThreadFactory
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

fun interface SessionScheduler {
    fun scheduleRepeating(player: Player, task: Runnable): Disposable
}

fun interface SessionSyncExecutor {
    fun runSync(player: Player, action: Runnable)

    companion object {
        val INLINE: SessionSyncExecutor = SessionSyncExecutor { _, action -> action.run() }
    }
}

class VeliaUiExecutor(
    threadCount: Int = 2,
) : Executor {

    private val threadIds = AtomicInteger(0)
    private val pool = Executors.newScheduledThreadPool(
        threadCount.coerceAtLeast(1),
        ThreadFactory { runnable ->
            Thread(runnable, "velia-ui-${threadIds.incrementAndGet()}").apply {
                isDaemon = true
            }
        },
    )

    override fun execute(command: Runnable) {
        if (pool.isShutdown) return
        try {
            pool.execute(command)
        } catch (_: Throwable) {
        }
    }

    fun scheduleRepeating(periodMs: Long, task: Runnable): Disposable {
        if (pool.isShutdown) return Disposable.NOOP
        return try {
            val future = pool.scheduleAtFixedRate(
                {
                    try {
                        task.run()
                    } catch (_: Throwable) {
                    }
                },
                periodMs,
                periodMs,
                TimeUnit.MILLISECONDS,
            )
            Disposable { future.cancel(false) }
        } catch (_: Throwable) {
            Disposable.NOOP
        }
    }

    fun shutdown() {
        pool.shutdownNow()
    }
}
