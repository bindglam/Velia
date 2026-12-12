package io.github.bindglam.velia

import com.mojang.brigadier.Command
import io.github.bindglam.velia.demo.ReactorStudioDemoApp
import io.github.bindglam.velia.demo.ShopDemoApp
import io.github.bindglam.velia.demo.SkillTreeDemoApp
import io.github.bindglam.velia.demo.WeaponsDemoApp
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

class VeliaDemoPlugin : JavaPlugin() {

    override fun onEnable() {
        registerCommands()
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
                .build()

            event.registrar().register(root, "Velia demo UI commands")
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
