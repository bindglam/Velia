package io.github.bindglam.velia

import com.mojang.brigadier.Command
import io.github.bindglam.velia.demo.ReactorStudioDemoApp
import io.github.bindglam.velia.demo.ShopDemoApp
import io.github.bindglam.velia.demo.WeaponsDemoApp
import io.github.bindglam.velia.minecraft.MinecraftInputListener
import io.github.bindglam.velia.minecraft.MinecraftRenderBackend
import io.github.bindglam.velia.minecraft.PointerRotationTracker
import io.github.bindglam.velia.reactive.Disposable
import io.github.bindglam.velia.resource.ResourcePackInfo
import io.github.bindglam.velia.resource.ResourcePackManager
import io.github.bindglam.velia.resource.ResourceRegistry
import io.github.bindglam.velia.resource.VeliaResourcePackManager
import io.github.bindglam.velia.resource.VeliaResourceRegistry
import io.github.bindglam.velia.runtime.SessionScheduler
import io.github.bindglam.velia.runtime.UiManager
import io.github.bindglam.velia.runtime.VeliaSessionListener
import io.github.bindglam.velia.runtime.VeliaUiManager
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import java.nio.file.Path

class VeliaPlugin : Velia, JavaPlugin() {
    private val resourceRegistry = VeliaResourceRegistry()
    private lateinit var resourcePackManager: VeliaResourcePackManager
    private lateinit var renderBackend: MinecraftRenderBackend
    private lateinit var uiManager: VeliaUiManager
    private lateinit var inputListener: MinecraftInputListener

    override fun onEnable() {
        val rotationTracker = PointerRotationTracker()
        renderBackend = MinecraftRenderBackend(this, rotationTracker = rotationTracker)
        uiManager = VeliaUiManager(
            backend = renderBackend,
            scheduler = SessionScheduler { player, task ->
                val scheduled = player.scheduler.runAtFixedRate(
                    this,
                    { _ ->
                        if (::inputListener.isInitialized) {
                            inputListener.pollRotation(player)
                        }
                        task.run()
                    },
                    null,
                    1L,
                    1L,
                ) ?: return@SessionScheduler Disposable.NOOP
                Disposable { scheduled.cancel() }
            },
        )
        inputListener = MinecraftInputListener(uiManager, rotationTracker)

        server.pluginManager.registerEvents(VeliaSessionListener(uiManager), this)
        server.pluginManager.registerEvents(inputListener, this)

        resourcePackManager = VeliaResourcePackManager(resourceRegistry, resourcePackPath())
        registerCommands()
        VeliaProvider.register(this)

        server.globalRegionScheduler.run(this) { _ ->
            if (resourcePackManager.currentPack() == null || resourcePackManager.isDirty()) {
                try {
                    val pack = resourcePackManager.rebuild()
                    logger.info("Generated Velia resource pack at ${pack.zipPath()} (${pack.entryCount()} entries, sha1=${pack.sha1Hex()})")
                } catch (e: Throwable) {
                    logger.severe("Failed to build Velia resource pack: ${e.message}")
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onDisable() {
        if (::uiManager.isInitialized) {
            uiManager.closeAll()
        }
        VeliaProvider.unregister()
    }

    override fun ui(): UiManager = uiManager

    override fun resources(): ResourceRegistry = resourceRegistry

    override fun packs(): ResourcePackManager = resourcePackManager

    fun resourcePackPath(): Path = dataFolder.toPath().resolve("pack.zip")

    fun generateResourcePack(): ResourcePackInfo {
        return resourcePackManager.rebuild()
    }

    private fun registerCommands() {
        lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
            val root = Commands.literal("velia")
                .then(
                    Commands.literal("demo")
                        .executes { ctx ->
                            val player = ctx.source.executor as? Player
                            if (player == null) {
                                ctx.source.sender.sendMessage(Component.text("Players only.", NamedTextColor.RED))
                                return@executes Command.SINGLE_SUCCESS
                            }
                            uiManager.open(player, WeaponsDemoApp.create())
                            Command.SINGLE_SUCCESS
                        }
                        .then(
                            Commands.literal("weapons")
                                .executes { ctx ->
                                    val player = ctx.source.executor as? Player
                                    if (player == null) {
                                        ctx.source.sender.sendMessage(Component.text("Players only.", NamedTextColor.RED))
                                        return@executes Command.SINGLE_SUCCESS
                                    }
                                    uiManager.open(player, WeaponsDemoApp.create())
                                    Command.SINGLE_SUCCESS
                                },
                        )
                        .then(
                            Commands.literal("reactor")
                                .executes { ctx ->
                                    val player = ctx.source.executor as? Player
                                    if (player == null) {
                                        ctx.source.sender.sendMessage(Component.text("Players only.", NamedTextColor.RED))
                                        return@executes Command.SINGLE_SUCCESS
                                    }
                                    uiManager.open(player, ReactorStudioDemoApp.create())
                                    Command.SINGLE_SUCCESS
                                },
                        )
                        .then(
                            Commands.literal("shop")
                                .executes { ctx ->
                                    val player = ctx.source.executor as? Player
                                    if (player == null) {
                                        ctx.source.sender.sendMessage(Component.text("Players only.", NamedTextColor.RED))
                                        return@executes Command.SINGLE_SUCCESS
                                    }
                                    uiManager.open(player, ShopDemoApp.create())
                                    Command.SINGLE_SUCCESS
                                },
                        ),
                )
                .then(
                    Commands.literal("showcase")
                        .executes { ctx ->
                            val player = ctx.source.executor as? Player
                            if (player == null) {
                                ctx.source.sender.sendMessage(Component.text("Players only.", NamedTextColor.RED))
                                return@executes Command.SINGLE_SUCCESS
                            }
                            uiManager.open(player, ReactorStudioDemoApp.create())
                            Command.SINGLE_SUCCESS
                        },
                )
                .then(
                    Commands.literal("shop")
                        .executes { ctx ->
                            val player = ctx.source.executor as? Player
                            if (player == null) {
                                ctx.source.sender.sendMessage(Component.text("Players only.", NamedTextColor.RED))
                                return@executes Command.SINGLE_SUCCESS
                            }
                            uiManager.open(player, ShopDemoApp.create())
                            Command.SINGLE_SUCCESS
                        },
                )
                .then(
                    Commands.literal("close")
                        .executes { ctx ->
                            val player = ctx.source.executor as? Player
                            if (player == null) {
                                ctx.source.sender.sendMessage(Component.text("Players only.", NamedTextColor.RED))
                                return@executes Command.SINGLE_SUCCESS
                            }
                            uiManager.close(player)
                            Command.SINGLE_SUCCESS
                        },
                )
                .then(
                    Commands.literal("pack")
                        .executes { ctx ->
                            val pack = generateResourcePack()
                            ctx.source.sender.sendMessage(
                                Component.text(
                                    "Built resource pack: ${pack.zipPath()} (${pack.entryCount()} entries, sha1=${pack.sha1Hex()})",
                                    NamedTextColor.GREEN,
                                ),
                            )
                            Command.SINGLE_SUCCESS
                        },
                )
                .build()

            event.registrar().register(root, "Velia core-shader UI commands")
        }
    }
}
