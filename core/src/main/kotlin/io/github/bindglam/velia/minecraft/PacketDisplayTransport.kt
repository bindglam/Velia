package io.github.bindglam.velia.minecraft

import com.github.retrooper.packetevents.PacketEvents
import com.github.retrooper.packetevents.protocol.entity.data.EntityData
import com.github.retrooper.packetevents.protocol.entity.type.EntityType
import com.github.retrooper.packetevents.protocol.world.Location
import com.github.retrooper.packetevents.wrapper.PacketWrapper
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerCamera
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityTeleport
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetPassengers
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity
import org.bukkit.entity.Player
import java.util.UUID
import java.util.logging.Logger

interface PacketDisplayTransport {
    fun spawnEntity(
        player: Player,
        entityId: Int,
        uuid: UUID,
        entityType: EntityType,
        x: Double,
        y: Double,
        z: Double,
        yaw: Float,
        pitch: Float,
    )

    fun sendMetadata(player: Player, entityId: Int, data: List<EntityData<*>>)

    fun destroyEntities(player: Player, entityIds: IntArray)

    fun sendCamera(player: Player, targetEntityId: Int)

    fun sendPassengers(player: Player, vehicleEntityId: Int, passengerEntityIds: IntArray)

    fun teleportEntity(
        player: Player,
        entityId: Int,
        x: Double,
        y: Double,
        z: Double,
        yaw: Float,
        pitch: Float,
        onGround: Boolean = false,
    )
}

class PacketEventsDisplayTransport(
    private val logger: Logger,
) : PacketDisplayTransport {

    override fun spawnEntity(
        player: Player,
        entityId: Int,
        uuid: UUID,
        entityType: EntityType,
        x: Double,
        y: Double,
        z: Double,
        yaw: Float,
        pitch: Float,
    ) {
        val packet = WrapperPlayServerSpawnEntity(
            entityId,
            uuid,
            entityType,
            Location(x, y, z, yaw, pitch),
            yaw,
            0,
            null,
        )
        send(player, packet, "spawn entity")
    }

    override fun sendMetadata(player: Player, entityId: Int, data: List<EntityData<*>>) {
        if (data.isEmpty()) return
        send(player, WrapperPlayServerEntityMetadata(entityId, data), "entity metadata")
    }

    override fun destroyEntities(player: Player, entityIds: IntArray) {
        if (entityIds.isEmpty()) return
        send(player, WrapperPlayServerDestroyEntities(*entityIds), "destroy entities")
    }

    override fun sendCamera(player: Player, targetEntityId: Int) {
        send(player, WrapperPlayServerCamera(targetEntityId), "camera")
    }

    override fun sendPassengers(player: Player, vehicleEntityId: Int, passengerEntityIds: IntArray) {
        send(player, WrapperPlayServerSetPassengers(vehicleEntityId, passengerEntityIds), "set passengers")
    }

    override fun teleportEntity(
        player: Player,
        entityId: Int,
        x: Double,
        y: Double,
        z: Double,
        yaw: Float,
        pitch: Float,
        onGround: Boolean,
    ) {
        send(
            player,
            WrapperPlayServerEntityTeleport(entityId, Location(x, y, z, yaw, pitch), onGround),
            "teleport entity",
        )
    }

    private fun send(player: Player, packet: PacketWrapper<*>, label: String) {
        try {
            val user = PacketEvents.getAPI()?.playerManager?.getUser(player) ?: return
            user.sendPacket(packet)
        } catch (t: Throwable) {
            logger.warning("Failed to send $label packet to ${player.name}: ${t.javaClass.simpleName}: ${t.message}")
        }
    }
}
