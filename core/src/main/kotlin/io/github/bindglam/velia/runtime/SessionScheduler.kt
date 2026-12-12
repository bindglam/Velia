package io.github.bindglam.velia.runtime

import io.github.bindglam.velia.reactive.Disposable
import org.bukkit.entity.Player

fun interface SessionScheduler {
    fun scheduleRepeating(player: Player, task: Runnable): Disposable
}
