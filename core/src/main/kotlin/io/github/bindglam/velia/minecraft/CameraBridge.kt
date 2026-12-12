package io.github.bindglam.velia.minecraft

import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import java.lang.reflect.Constructor
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.util.logging.Logger

class CameraBridge(
    private val logger: Logger,
) {
    private var initialized = false
    private var available = false
    private var warnedFailure = false

    private var craftPlayerGetHandle: Method? = null
    private var craftEntityGetHandle: Method? = null
    private var serverPlayerConnectionField: Field? = null
    private var connectionSendMethod: Method? = null
    private var cameraPacketConstructor: Constructor<*>? = null

    fun sendCamera(player: Player, target: Entity): Boolean {
        ensureInitialized()
        if (!available) return false

        return try {
            val serverPlayer = craftPlayerGetHandle!!.invoke(player)
            val nmsTarget = craftEntityGetHandle!!.invoke(target)
            val connection = serverPlayerConnectionField!!.get(serverPlayer)
            val packet = cameraPacketConstructor!!.newInstance(nmsTarget)
            connectionSendMethod!!.invoke(connection, packet)
            true
        } catch (t: Throwable) {
            logOnce("Failed to send ClientboundSetCameraPacket", t)
            false
        }
    }

    fun resetCamera(player: Player): Boolean = sendCamera(player, player)

    @Synchronized
    private fun ensureInitialized() {
        if (initialized) return
        initialized = true
        try {
            val nmsEntityClass = Class.forName("net.minecraft.world.entity.Entity")
            val packetClass = Class.forName("net.minecraft.network.protocol.Packet")
            val cameraPacketClass = Class.forName("net.minecraft.network.protocol.game.ClientboundSetCameraPacket")
            val serverPlayerClass = Class.forName("net.minecraft.server.level.ServerPlayer")
            val listenerClass = Class.forName("net.minecraft.server.network.ServerCommonPacketListenerImpl")

            val craftPlayerClass = Class.forName("org.bukkit.craftbukkit.entity.CraftPlayer")
            val craftEntityClass = Class.forName("org.bukkit.craftbukkit.entity.CraftEntity")

            craftPlayerGetHandle = craftPlayerClass.getMethod("getHandle")
            craftEntityGetHandle = craftEntityClass.getMethod("getHandle")
            serverPlayerConnectionField = serverPlayerClass.getField("connection")
            connectionSendMethod = listenerClass.getMethod("send", packetClass)
            cameraPacketConstructor = cameraPacketClass.getConstructor(nmsEntityClass)
            available = true
        } catch (t: Throwable) {
            available = false
            logOnce("CameraBridge reflection initialization failed; camera lock disabled", t)
        }
    }

    private fun logOnce(message: String, t: Throwable) {
        if (!warnedFailure) {
            warnedFailure = true
            logger.warning("$message: ${t.javaClass.simpleName}: ${t.message}")
        }
    }
}
