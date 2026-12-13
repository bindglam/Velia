package io.github.bindglam.velia

import com.github.retrooper.packetevents.PacketEvents
import com.github.retrooper.packetevents.event.PacketListenerCommon
import com.mojang.brigadier.Command
import io.github.bindglam.velia.minecraft.MinecraftInputListener
import io.github.bindglam.velia.minecraft.MinecraftRenderBackend
import io.github.bindglam.velia.minecraft.PacketInputListener
import io.github.bindglam.velia.minecraft.PointerRotationTracker
import io.github.bindglam.velia.resource.ResourcePackInfo
import io.github.bindglam.velia.resource.ResourcePackManager
import io.github.bindglam.velia.resource.ResourceRegistry
import io.github.bindglam.velia.resource.VeliaResourcePackManager
import io.github.bindglam.velia.resource.VeliaResourceRegistry
import io.github.bindglam.velia.runtime.SessionScheduler
import io.github.bindglam.velia.runtime.SessionSyncExecutor
import io.github.bindglam.velia.runtime.UiManager
import io.github.bindglam.velia.runtime.VeliaSessionListener
import io.github.bindglam.velia.runtime.VeliaUiExecutor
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
    private lateinit var uiExecutor: VeliaUiExecutor
    private lateinit var uiManager: VeliaUiManager
    private lateinit var inputListener: MinecraftInputListener
    private var packetInputListener: PacketInputListener? = null
    private var packetInputRegistration: PacketListenerCommon? = null

    override fun onEnable() {
        val rotationTracker = PointerRotationTracker()
        uiExecutor = VeliaUiExecutor()
        val syncExecutor = SessionSyncExecutor { player, action ->
            if (!isEnabled) {
                if (server.isOwnedByCurrentRegion(player) || server.isPrimaryThread) {
                    action.run()
                }
                return@SessionSyncExecutor
            }
            if (server.isOwnedByCurrentRegion(player)) {
                action.run()
            } else {
                player.scheduler.run(this, { _ -> action.run() }, null)
            }
        }

        val packetApi = checkNotNull(PacketEvents.getAPI()) { "PacketEvents API is required by Velia" }

        renderBackend = MinecraftRenderBackend(
            plugin = this,
            rotationTracker = rotationTracker,
            onSessionMounted = { playerId, savedSlot -> packetInputListener?.beginSession(playerId, savedSlot) },
            onSessionUnmounted = { playerId -> packetInputListener?.cleanup(playerId) },
        )
        uiManager = VeliaUiManager(
            backend = renderBackend,
            scheduler = SessionScheduler { _, task ->
                uiExecutor.scheduleRepeating(UI_TICK_PERIOD_MS, task)
            },
            syncExecutor = syncExecutor,
            actorExecutor = uiExecutor,
        )

        val pktListener = PacketInputListener(uiManager, rotationTracker)
        packetInputListener = pktListener
        packetInputRegistration = packetApi.eventManager.registerListener(pktListener)
        inputListener = MinecraftInputListener(uiManager)

        server.pluginManager.registerEvents(
            VeliaSessionListener(
                uiManager = uiManager,
                onPlayerDeath = { player, event -> renderBackend.prepareDeathClose(player, event) },
                onAfterSessionCleanup = { player -> renderBackend.flushPendingSyncCleanup(player) },
                onClearStaleBackdrop = { player -> renderBackend.clearStaleBackdrop(player) },
            ),
            this,
        )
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
        packetInputRegistration?.let { reg ->
            PacketEvents.getAPI()?.eventManager?.unregisterListener(reg)
        }
        packetInputRegistration = null
        packetInputListener = null

        if (::uiManager.isInitialized) {
            uiManager.closeAll()
        }
        if (::renderBackend.isInitialized) {
            renderBackend.flushAllPendingSyncCleanups()
        }
        if (::uiExecutor.isInitialized) {
            uiExecutor.shutdown()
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

    companion object {
        private const val UI_TICK_PERIOD_MS = 50L
    }
}
