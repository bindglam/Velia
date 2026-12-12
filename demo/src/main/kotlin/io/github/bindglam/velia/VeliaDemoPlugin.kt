package io.github.bindglam.velia

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.IntegerArgumentType
import io.github.bindglam.velia.demo.ReactorStudioDemoApp
import io.github.bindglam.velia.demo.ShopDemoApp
import io.github.bindglam.velia.demo.SkillTreeDemoApp
import io.github.bindglam.velia.demo.WeaponsDemoApp
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import java.util.concurrent.atomic.AtomicInteger

class VeliaDemoPlugin : JavaPlugin() {

    private var activeLagTask: ScheduledTask? = null

    override fun onEnable() {
        registerCommands()
    }

    override fun onDisable() {
        activeLagTask?.cancel()
        activeLagTask = null
    }

    private fun registerCommands() {
        lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
            val root = Commands.literal("veliademo")
                .executes(playerAction { VeliaProvider.get().ui().open(it, WeaponsDemoApp.create()) })
                .then(
                    Commands.literal("weapons")
                        .executes(playerAction { VeliaProvider.get().ui().open(it, WeaponsDemoApp.create()) }),
                )
                .then(
                    Commands.literal("reactor")
                        .executes(playerAction { VeliaProvider.get().ui().open(it, ReactorStudioDemoApp.create()) }),
                )
                .then(
                    Commands.literal("showcase")
                        .executes(playerAction { VeliaProvider.get().ui().open(it, ReactorStudioDemoApp.create()) }),
                )
                .then(
                    Commands.literal("shop")
                        .executes(playerAction { VeliaProvider.get().ui().open(it, ShopDemoApp.create()) }),
                )
                .then(
                    Commands.literal("skilltree")
                        .executes(playerAction { VeliaProvider.get().ui().open(it, SkillTreeDemoApp.create()) }),
                )
                .then(
                    Commands.literal("skills")
                        .executes(playerAction { VeliaProvider.get().ui().open(it, SkillTreeDemoApp.create()) }),
                )
                .then(
                    Commands.literal("close")
                        .executes(playerAction { VeliaProvider.get().ui().close(it) }),
                )
                .then(
                    Commands.literal("lag")
                        .requires { it.sender.isOp }
                        .then(
                            Commands.literal("stop")
                                .executes { ctx ->
                                    stopLagSimulation(ctx.source.sender)
                                    Command.SINGLE_SUCCESS
                                },
                        )
                        .then(
                            Commands.argument("ms", IntegerArgumentType.integer(1, 5000))
                                .executes { ctx ->
                                    val ms = IntegerArgumentType.getInteger(ctx, "ms")
                                    startLagSimulation(ctx.source.sender, ms, ticks = 1, delaySeconds = 0)
                                    Command.SINGLE_SUCCESS
                                }
                                .then(
                                    Commands.argument("ticks", IntegerArgumentType.integer(1, 200))
                                        .executes { ctx ->
                                            val ms = IntegerArgumentType.getInteger(ctx, "ms")
                                            val ticks = IntegerArgumentType.getInteger(ctx, "ticks")
                                            startLagSimulation(ctx.source.sender, ms, ticks, delaySeconds = 0)
                                            Command.SINGLE_SUCCESS
                                        }
                                        .then(
                                            Commands.argument("delaySeconds", IntegerArgumentType.integer(0, 30))
                                                .executes { ctx ->
                                                    val ms = IntegerArgumentType.getInteger(ctx, "ms")
                                                    val ticks = IntegerArgumentType.getInteger(ctx, "ticks")
                                                    val delaySeconds = IntegerArgumentType.getInteger(ctx, "delaySeconds")
                                                    startLagSimulation(ctx.source.sender, ms, ticks, delaySeconds)
                                                    Command.SINGLE_SUCCESS
                                                },
                                        ),
                                ),
                        ),
                )
                .build()

            event.registrar().register(root, "Velia demo UI commands")
        }
    }

    private fun startLagSimulation(sender: CommandSender, sleepMs: Int, ticks: Int, delaySeconds: Int) {
        activeLagTask?.cancel()
        activeLagTask = null

        val remaining = AtomicInteger(ticks)
        val initialDelayTicks = (delaySeconds.toLong() * 20L).coerceAtLeast(1L)
        activeLagTask = server.globalRegionScheduler.runAtFixedRate(
            this,
            { task ->
                if (!isEnabled) {
                    task.cancel()
                    if (activeLagTask === task) {
                        activeLagTask = null
                    }
                    return@runAtFixedRate
                }
                try {
                    Thread.sleep(sleepMs.toLong())
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    task.cancel()
                    if (activeLagTask === task) {
                        activeLagTask = null
                    }
                    return@runAtFixedRate
                }
                if (remaining.decrementAndGet() <= 0) {
                    task.cancel()
                    if (activeLagTask === task) {
                        activeLagTask = null
                    }
                    sender.sendMessage(
                        Component.text("[Velia-Demo] Lag simulation finished (${sleepMs}ms x $ticks ticks).", NamedTextColor.GREEN),
                    )
                }
            },
            initialDelayTicks,
            1L,
        )

        val delayText = if (delaySeconds > 0) " after ${delaySeconds}s delay" else ""
        sender.sendMessage(
            Component.text(
                "[Velia-Demo] Lag simulation scheduled$delayText: ${sleepMs}ms x $ticks ticks (stop: /veliademo lag stop).",
                NamedTextColor.YELLOW,
            ),
        )
    }

    private fun stopLagSimulation(sender: CommandSender) {
        val current = activeLagTask
        activeLagTask = null
        if (current != null) {
            current.cancel()
            sender.sendMessage(Component.text("[Velia-Demo] Lag simulation stopped.", NamedTextColor.GREEN))
        } else {
            sender.sendMessage(Component.text("[Velia-Demo] No active lag simulation.", NamedTextColor.GRAY))
        }
    }

    private fun playerAction(action: (Player) -> Unit): Command<CommandSourceStack> = Command { ctx ->
        val player = ctx.source.executor as? Player
        if (player == null) {
            ctx.source.sender.sendMessage(Component.text("Players only.", NamedTextColor.RED))
            return@Command Command.SINGLE_SUCCESS
        }
        action(player)
        Command.SINGLE_SUCCESS
    }
}
