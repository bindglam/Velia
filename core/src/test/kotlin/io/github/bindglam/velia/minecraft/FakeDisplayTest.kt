package io.github.bindglam.velia.minecraft

import com.github.retrooper.packetevents.PacketEvents
import com.github.retrooper.packetevents.PacketEventsAPI
import com.github.retrooper.packetevents.injector.ChannelInjector
import com.github.retrooper.packetevents.manager.player.PlayerManager
import com.github.retrooper.packetevents.manager.protocol.ProtocolManager
import com.github.retrooper.packetevents.manager.server.ServerManager
import com.github.retrooper.packetevents.manager.server.ServerVersion
import com.github.retrooper.packetevents.netty.NettyManager
import com.github.retrooper.packetevents.protocol.component.ComponentTypes
import com.github.retrooper.packetevents.protocol.entity.data.EntityData
import com.github.retrooper.packetevents.protocol.entity.type.EntityType
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes
import com.github.retrooper.packetevents.protocol.item.type.ItemTypes
import com.github.retrooper.packetevents.protocol.player.ClientVersion
import com.github.retrooper.packetevents.util.Quaternion4f
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.runtime.BackdropConfig
import io.github.bindglam.velia.runtime.InputConfig
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.runtime.UiSession
import io.github.bindglam.velia.style.Border
import io.github.bindglam.velia.style.CornerRadius
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.View
import io.github.retrooper.packetevents.impl.netty.NettyManagerImpl
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import org.bukkit.Color
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Display
import org.bukkit.entity.ItemDisplay
import org.bukkit.entity.Player
import org.bukkit.entity.TextDisplay
import org.bukkit.inventory.PlayerInventory
import org.bukkit.plugin.Plugin
import org.bukkit.util.Transformation
import org.joml.Quaternionf
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.util.UUID
import com.github.retrooper.packetevents.protocol.item.ItemStack as PacketItemStack
import com.github.retrooper.packetevents.util.Vector3f as PacketVector3f
import org.joml.Vector3f as JomlVector3f

class FakeDisplayTest {

    companion object {
        @JvmStatic
        @BeforeAll
        fun initPacketEvents() {
            if (PacketEvents.getAPI() != null) return
            val serverManager = ServerManager { ServerVersion.V_26_4 }
            val nettyManager = NettyManagerImpl()
            PacketEvents.setAPI(object : PacketEventsAPI<Unit>() {
                override fun isLoaded(): Boolean = true
                override fun init() = Unit
                override fun isInitialized(): Boolean = true
                override fun isTerminated(): Boolean = false
                override fun getPlugin(): Unit = Unit
                override fun getServerManager(): ServerManager = serverManager
                override fun getProtocolManager(): ProtocolManager =
                    throw UnsupportedOperationException("Not used in FakeDisplayTest")
                override fun getPlayerManager(): PlayerManager =
                    throw UnsupportedOperationException("Not used in FakeDisplayTest")
                override fun getNettyManager(): NettyManager = nettyManager
                override fun getInjector(): ChannelInjector =
                    throw UnsupportedOperationException("Not used in FakeDisplayTest")
            })
        }
    }

    private data class SpawnCall(
        val entityId: Int,
        val uuid: UUID,
        val entityType: EntityType,
        val x: Double,
        val y: Double,
        val z: Double,
        val yaw: Float,
        val pitch: Float,
    )

    private data class MetadataCall(
        val entityId: Int,
        val data: List<EntityData<*>>,
    )

    private data class DestroyCall(
        val entityIds: List<Int>,
    )

    private data class CameraCall(
        val targetEntityId: Int,
    )

    private data class PassengersCall(
        val vehicleEntityId: Int,
        val passengerEntityIds: List<Int>,
    )

    private data class TeleportCall(
        val entityId: Int,
        val x: Double,
        val y: Double,
        val z: Double,
        val yaw: Float,
        val pitch: Float,
        val onGround: Boolean,
    )

    private class RecordingTransport : PacketDisplayTransport {
        val spawns = mutableListOf<SpawnCall>()
        val metadata = mutableListOf<MetadataCall>()
        val destroys = mutableListOf<DestroyCall>()
        val cameras = mutableListOf<CameraCall>()
        val passengers = mutableListOf<PassengersCall>()
        val teleports = mutableListOf<TeleportCall>()
        val events = mutableListOf<String>()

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
            spawns += SpawnCall(entityId, uuid, entityType, x, y, z, yaw, pitch)
            events += "spawn:$entityId"
        }

        override fun sendMetadata(player: Player, entityId: Int, data: List<EntityData<*>>) {
            metadata += MetadataCall(entityId, data.toList())
            events += "metadata:$entityId"
        }

        override fun destroyEntities(player: Player, entityIds: IntArray) {
            destroys += DestroyCall(entityIds.toList())
            events += "destroy:${entityIds.toList()}"
        }

        override fun sendCamera(player: Player, targetEntityId: Int) {
            cameras += CameraCall(targetEntityId)
            events += "camera:$targetEntityId"
        }

        override fun sendPassengers(player: Player, vehicleEntityId: Int, passengerEntityIds: IntArray) {
            val ids = passengerEntityIds.toList()
            passengers += PassengersCall(vehicleEntityId, ids)
            events += "passengers:$vehicleEntityId=$ids"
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
            teleports += TeleportCall(entityId, x, y, z, yaw, pitch, onGround)
            events += "teleport:$entityId@$y"
        }

        fun clear() {
            spawns.clear()
            metadata.clear()
            destroys.clear()
            cameras.clear()
            passengers.clear()
            teleports.clear()
            events.clear()
        }
    }

    private fun fakePlayer(): Player {
        val uuid = UUID.randomUUID()
        lateinit var proxy: Player
        proxy = Proxy.newProxyInstance(
            Player::class.java.classLoader,
            arrayOf(Player::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getUniqueId" -> uuid
                "getName" -> "Tester"
                "equals" -> args != null && args[0] === proxy
                "hashCode" -> uuid.hashCode()
                "toString" -> "FakePlayer"
                else -> null
            }
        } as Player
        return proxy
    }

    @Test
    fun `initial FakeItemDisplay flush emits SpawnEntity and exact MC 26_4 metadata`() {
        val transport = RecordingTransport()
        val player = fakePlayer()
        val uuid = UUID.randomUUID()
        val paperItem = PacketItemStack.builder()
            .type(ItemTypes.PAPER)
            .version(ClientVersion.V_26_4)
            .build()

        val display = FakeItemDisplay(
            entityId = 1_000_000_042,
            uuid = uuid,
            x = 12.5,
            y = 65.25,
            z = -8.75,
            yaw = 45f,
            pitch = -10f,
            itemConverter = { paperItem },
        )
        display.billboard = Display.Billboard.FIXED
        display.interpolationDelay = 0
        display.interpolationDuration = 0
        display.teleportDuration = 0
        display.displayWidth = 0f
        display.displayHeight = 0f
        display.viewRange = 10f
        display.brightness = Display.Brightness(12, 7)
        display.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.GUI
        display.setItemStack(null)
        val expectedLeft = Quaternionf().rotateZ(0.5f)
        val expectedRight = Quaternionf().rotateY(Math.PI.toFloat())
        display.transformation = Transformation(
            JomlVector3f(1f, 2f, -4000f),
            Quaternionf(expectedLeft),
            JomlVector3f(0.5f, 0.25f, 0.2f),
            Quaternionf(expectedRight),
        )

        display.flush(player, transport)

        assertTrue(display.isSpawned)
        assertEquals(1, transport.spawns.size)
        val spawn = transport.spawns.single()
        assertEquals(1_000_000_042, spawn.entityId)
        assertEquals(uuid, spawn.uuid)
        assertEquals(EntityTypes.ITEM_DISPLAY, spawn.entityType)
        assertEquals(12.5, spawn.x)
        assertEquals(65.25, spawn.y)
        assertEquals(-8.75, spawn.z)
        assertEquals(45f, spawn.yaw)
        assertEquals(-10f, spawn.pitch)

        assertEquals(1, transport.metadata.size)
        val byIndex = transport.metadata.single().data.associate { it.index to it.value }
        assertEquals(0, byIndex[8])
        assertEquals(PacketVector3f(1f, 2f, -4000f), byIndex[11])
        assertEquals(PacketVector3f(0.5f, 0.25f, 0.2f), byIndex[12])
        val leftRot = byIndex[13] as Quaternion4f
        assertEquals(expectedLeft.x, leftRot.x, 0.0001f)
        assertEquals(expectedLeft.y, leftRot.y, 0.0001f)
        assertEquals(expectedLeft.z, leftRot.z, 0.0001f)
        assertEquals(expectedLeft.w, leftRot.w, 0.0001f)
        val rightRot = byIndex[14] as Quaternion4f
        assertEquals(expectedRight.x, rightRot.x, 0.0001f)
        assertEquals(expectedRight.y, rightRot.y, 0.0001f)
        assertEquals(expectedRight.z, rightRot.z, 0.0001f)
        assertEquals(expectedRight.w, rightRot.w, 0.0001f)
        assertEquals((12 shl 4) or (7 shl 20), byIndex[16])
        assertEquals(10f, byIndex[17])
        assertEquals(paperItem, byIndex[23])
        assertEquals(6.toByte(), byIndex[24])

        // Check FIXED transform code (8) as well
        transport.clear()
        display.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.FIXED
        display.flush(player, transport)
        assertEquals(0, transport.spawns.size)
        assertEquals(mapOf(24 to 8.toByte()), transport.metadata.single().data.associate { it.index to it.value })
    }

    @Test
    fun `incremental transform updates diff unchanged metadata and force-resend interpolationDelay`() {
        val transport = RecordingTransport()
        val player = fakePlayer()
        val paperItem = PacketItemStack.builder()
            .type(ItemTypes.PAPER)
            .version(ClientVersion.V_26_4)
            .build()

        val display = FakeItemDisplay(
            entityId = 1_000_000_100,
            uuid = UUID.randomUUID(),
            x = 0.0,
            y = 64.0,
            z = 0.0,
            itemConverter = { paperItem },
        )
        display.brightness = Display.Brightness(15, 15)
        display.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.GUI
        display.setItemStack(null)
        display.transformation = Transformation(
            JomlVector3f(0f, 0f, -4000f),
            Quaternionf(),
            JomlVector3f(1f, 1f, 0.2f),
            Quaternionf(),
        )
        display.flush(player, transport)
        transport.clear()

        // First transform update: interpolationDuration changes to 1, translation changes, item/brightness unchanged
        display.interpolationDuration = 1
        display.interpolationDelay = 0
        display.brightness = Display.Brightness(15, 15)
        display.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.GUI
        display.setItemStack(null)
        display.setPacketItemStack(paperItem)
        display.transformation = Transformation(
            JomlVector3f(0.25f, 0f, -4000f),
            Quaternionf(),
            JomlVector3f(1f, 1f, 0.2f),
            Quaternionf(),
        )
        display.flush(player, transport)

        assertEquals(0, transport.spawns.size)
        assertEquals(1, transport.metadata.size)
        val firstUpdate = transport.metadata.single().data.associate { it.index to it.value }
        assertEquals(setOf(8, 9, 11), firstUpdate.keys)
        assertEquals(0, firstUpdate[8])
        assertEquals(1, firstUpdate[9])
        assertEquals(PacketVector3f(0.25f, 0f, -4000f), firstUpdate[11])
        transport.clear()

        // Second translation-only update with interpolationDelay explicitly set to 0 again
        display.interpolationDelay = 0
        display.transformation = Transformation(
            JomlVector3f(0.5f, 0f, -4000f),
            Quaternionf(),
            JomlVector3f(1f, 1f, 0.2f),
            Quaternionf(),
        )
        display.flush(player, transport)

        val secondUpdate = transport.metadata.single().data.associate { it.index to it.value }
        assertEquals(setOf(8, 11), secondUpdate.keys)
        assertEquals(0, secondUpdate[8])
        assertEquals(PacketVector3f(0.5f, 0f, -4000f), secondUpdate[11])
        transport.clear()

        // Transform update without explicitly setting interpolationDelay still forces index 8 when interpolationDuration > 0
        display.transformation = Transformation(
            JomlVector3f(0.75f, 0f, -4000f),
            Quaternionf(),
            JomlVector3f(1f, 1f, 0.2f),
            Quaternionf(),
        )
        display.flush(player, transport)

        val thirdUpdate = transport.metadata.single().data.associate { it.index to it.value }
        assertEquals(setOf(8, 11), thirdUpdate.keys)
        assertEquals(0, thirdUpdate[8])
        assertEquals(PacketVector3f(0.75f, 0f, -4000f), thirdUpdate[11])
        transport.clear()

        // No-op flush emits zero packets
        display.flush(player, transport)
        assertEquals(0, transport.spawns.size)
        assertEquals(0, transport.metadata.size)
    }

    @Test
    fun `FakeTextDisplay encodes text lineWidth background opacity style flags and diffs properly`() {
        val transport = RecordingTransport()
        val player = fakePlayer()
        val textComponent = Component.text("Velia")

        val display = FakeTextDisplay(
            entityId = 1_000_000_200,
            uuid = UUID.randomUUID(),
            x = 1.0,
            y = 70.0,
            z = 2.0,
        )
        display.text(textComponent)
        display.lineWidth = 320
        display.backgroundColor = Color.fromARGB(0, 0, 0, 0)
        display.textOpacity = 128.toByte()
        display.isShadowed = true
        display.isSeeThrough = true
        display.alignment = TextDisplay.TextAlignment.LEFT
        display.flush(player, transport)

        assertEquals(1, transport.spawns.size)
        assertEquals(EntityTypes.TEXT_DISPLAY, transport.spawns.single().entityType)
        val initial = transport.metadata.single().data.associate { it.index to it.value }
        assertEquals(textComponent, initial[23])
        assertEquals(320, initial[24])
        assertEquals(0, initial[25])
        assertEquals(128.toByte(), initial[26])
        assertEquals((1 or 2 or 8).toByte(), initial[27])
        transport.clear()

        // Change alignment to RIGHT -> bit 16 instead of bit 8
        display.alignment = TextDisplay.TextAlignment.RIGHT
        display.flush(player, transport)
        assertEquals(mapOf(27 to (1 or 2 or 16).toByte()), transport.metadata.single().data.associate { it.index to it.value })
        transport.clear()

        // Reset flags to CENTER with no shadow/seeThrough -> 0
        display.alignment = TextDisplay.TextAlignment.CENTER
        display.isShadowed = false
        display.isSeeThrough = false
        display.flush(player, transport)
        assertEquals(mapOf(27 to 0.toByte()), transport.metadata.single().data.associate { it.index to it.value })
        transport.clear()

        // Reset backgroundColor to null -> MC default 0x40000000
        display.backgroundColor = null
        display.flush(player, transport)
        assertEquals(mapOf(25 to FakeTextDisplay.DEFAULT_BACKGROUND_ARGB), transport.metadata.single().data.associate { it.index to it.value })
        transport.clear()

        // Transform-only move does NOT resend text(23) or backgroundColor(25)
        display.transformation = Transformation(
            JomlVector3f(0.1f, 0.2f, -4000f),
            Quaternionf(),
            JomlVector3f(1f, 1f, 1f),
            Quaternionf(),
        )
        display.flush(player, transport)
        val moveUpdate = transport.metadata.single().data.associate { it.index to it.value }
        assertEquals(setOf(11), moveUpdate.keys)
        assertFalse(moveUpdate.containsKey(23))
        assertFalse(moveUpdate.containsKey(25))
    }

    @Test
    fun `isGlowing toggles shared flags bit 0x40 and markRemoved stops future flushes`() {
        val transport = RecordingTransport()
        val player = fakePlayer()
        val display = FakeTextDisplay(
            entityId = 1_000_000_300,
            uuid = UUID.randomUUID(),
            x = 0.0,
            y = 64.0,
            z = 0.0,
        )
        display.flush(player, transport)
        transport.clear()

        display.isGlowing = true
        display.flush(player, transport)
        assertEquals(mapOf(0 to 0x40.toByte()), transport.metadata.single().data.associate { it.index to it.value })
        transport.clear()

        display.isGlowing = false
        display.flush(player, transport)
        assertEquals(mapOf(0 to 0.toByte()), transport.metadata.single().data.associate { it.index to it.value })
        transport.clear()

        display.markRemoved()
        assertFalse(display.isValid)
        display.isGlowing = true
        display.flush(player, transport)
        assertEquals(0, transport.metadata.size)
    }

    @Test
    fun `FakeDisplayEntityIds generates distinct positive IDs in reserved high range`() {
        val first = FakeDisplayEntityIds.next()
        val second = FakeDisplayEntityIds.next()
        assertTrue(first >= 1_000_000_000)
        assertTrue(second >= 1_000_000_000)
        assertNotEquals(first, second)
    }

    @Test
    fun `CarrierItemFactory packet builders create paper PacketItemStacks with model and custom_model_data colors`() {
        val quad = CarrierItemFactory.createSdfQuadPacketItem(
            fill = Rgba.hex(0x112233),
            border = Border.of(2f, Rgba.hex(0x445566)),
            radius = CornerRadius.all(8f),
            opacity = 0.75f,
            clipMinYNorm = 0.25f,
            clipMaxYNorm = 0.75f,
            clipEnabled = true,
            isDot = false,
        )
        assertEquals(ItemTypes.PAPER, quad.type)
        assertEquals(
            CarrierItemFactory.SDF_QUAD_BORDERED_MODEL_KEY,
            quad.getComponent(ComponentTypes.ITEM_MODEL).orElseThrow().modelLocation.key(),
        )
        val quadColors = quad.getComponent(ComponentTypes.CUSTOM_MODEL_DATA_LISTS).orElseThrow().colors
        assertEquals(4, quadColors.size)
        assertEquals(0x112233, quadColors[0].asRGB())
        assertEquals(0x445566, quadColors[1].asRGB())

        val glow = CarrierItemFactory.createSdfGlowPacketItem(Rgba.hex(0xABCDEF))
        assertEquals(ItemTypes.PAPER, glow.type)
        assertEquals(
            CarrierItemFactory.SDF_GLOW_MODEL_KEY,
            glow.getComponent(ComponentTypes.ITEM_MODEL).orElseThrow().modelLocation.key(),
        )
        assertEquals(0xABCDEF, glow.getComponent(ComponentTypes.CUSTOM_MODEL_DATA_LISTS).orElseThrow().colors.single().asRGB())

        val texKey = Key.key("velia", "ui/banner")
        val tintedTex = CarrierItemFactory.createTexturePacketItem(texKey, Rgba.hex(0x0F1E2D))
        assertEquals(texKey, tintedTex.getComponent(ComponentTypes.ITEM_MODEL).orElseThrow().modelLocation.key())
        assertEquals(0x0F1E2D, tintedTex.getComponent(ComponentTypes.CUSTOM_MODEL_DATA_LISTS).orElseThrow().colors.single().asRGB())

        val plainTex = CarrierItemFactory.createTexturePacketItem(texKey, null)
        assertEquals(texKey, plainTex.getComponent(ComponentTypes.ITEM_MODEL).orElseThrow().modelLocation.key())
        assertFalse(plainTex.getComponent(ComponentTypes.CUSTOM_MODEL_DATA_LISTS).isPresent)

        val cursorDefault = CarrierItemFactory.createCursorPacketItem(null)
        assertEquals(
            CarrierItemFactory.DEFAULT_CURSOR_MODEL_KEY,
            cursorDefault.getComponent(ComponentTypes.ITEM_MODEL).orElseThrow().modelLocation.key(),
        )

        val modelKey = Key.key("velia", "models/blade")
        val model = CarrierItemFactory.createModelPacketItem(modelKey)
        assertEquals(modelKey, model.getComponent(ComponentTypes.ITEM_MODEL).orElseThrow().modelLocation.key())
    }

    @Test
    fun `MinecraftRenderBackend uses packet-only virtual seatAnchor and dismounts before destroy`() {
        val transport = RecordingTransport()
        var worldSpawnCalled = false
        val worldProxy = Proxy.newProxyInstance(
            World::class.java.classLoader,
            arrayOf(World::class.java),
        ) { _, method, _ ->
            if (method.name == "spawn") {
                worldSpawnCalled = true
            }
            null
        } as World

        var heldSlot = 3
        val inventoryProxy = Proxy.newProxyInstance(
            PlayerInventory::class.java.classLoader,
            arrayOf(PlayerInventory::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getHeldItemSlot" -> heldSlot
                "setHeldItemSlot" -> {
                    heldSlot = args[0] as Int
                    null
                }
                else -> null
            }
        } as PlayerInventory

        val schedulerProxy = Proxy.newProxyInstance(
            io.papermc.paper.threadedregions.scheduler.EntityScheduler::class.java.classLoader,
            arrayOf(io.papermc.paper.threadedregions.scheduler.EntityScheduler::class.java),
        ) { _, _, _ -> null } as io.papermc.paper.threadedregions.scheduler.EntityScheduler
        val playerUuid = UUID.randomUUID()
        val playerEntityId = 777
        val baseLoc = Location(worldProxy, 10.5, 64.0, -3.25, 45f, 10f)
        val eyeLoc = Location(worldProxy, 10.5, 65.62, -3.25, 45f, 10f)
        lateinit var playerProxy: Player
        playerProxy = Proxy.newProxyInstance(
            Player::class.java.classLoader,
            arrayOf(Player::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getUniqueId" -> playerUuid
                "getName" -> "SeatTester"
                "getEntityId" -> playerEntityId
                "getLocation" -> baseLoc
                "getEyeLocation" -> eyeLoc
                "getInventory" -> inventoryProxy
                "getVelocity" -> org.bukkit.util.Vector(0.0, 0.0, 0.0)
                "getFallDistance" -> 0f
                "getScheduler" -> schedulerProxy
                "isValid" -> true
                "setRotation" -> null
                "equals" -> args != null && args[0] === playerProxy
                "hashCode" -> playerUuid.hashCode()
                else -> null
            }
        } as Player

        val pluginProxy = Proxy.newProxyInstance(
            Plugin::class.java.classLoader,
            arrayOf(Plugin::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getLogger" -> java.util.logging.Logger.getLogger("FakeDisplayTest")
                else -> null
            }
        } as Plugin

        val app = UiApp.builder("virtual-seat-test", View { Box.empty() })
            .input(InputConfig.builder().hideFirstPersonHand(false).dragUsesItemUsePacket(false).build())
            .backdrop(BackdropConfig.NONE)
            .build()
        val sessionId = UUID.randomUUID()
        val sessionProxy = Proxy.newProxyInstance(
            UiSession::class.java.classLoader,
            arrayOf(UiSession::class.java),
        ) { _, method, args ->
            when (method.name) {
                "sessionId" -> sessionId
                "player" -> playerProxy
                "app" -> app
                "isOpen" -> true
                "runSync" -> {
                    (args[0] as Runnable).run()
                    null
                }
                else -> null
            }
        } as UiSession

        val backend = MinecraftRenderBackend(plugin = pluginProxy, transport = transport)
        backend.mount(sessionProxy)

        assertFalse(worldSpawnCalled, "seatAnchor must not spawn a real Bukkit world entity")
        assertEquals(2, transport.spawns.size)
        val cameraSpawn = transport.spawns[0]
        val seatSpawn = transport.spawns[1]
        assertEquals(EntityTypes.TEXT_DISPLAY, cameraSpawn.entityType)
        assertEquals(EntityTypes.TEXT_DISPLAY, seatSpawn.entityType)
        assertEquals(eyeLoc.y, cameraSpawn.y, 1e-6)
        assertEquals(baseLoc.y + MinecraftRenderBackend.SEAT_ANCHOR_Y_OFFSET, seatSpawn.y, 1e-6)

        assertEquals(listOf(PassengersCall(seatSpawn.entityId, listOf(playerEntityId))), transport.passengers)
        assertEquals(listOf(CameraCall(cameraSpawn.entityId)), transport.cameras)
        val passIdx = transport.events.indexOf("passengers:${seatSpawn.entityId}=[$playerEntityId]")
        val camIdx = transport.events.indexOf("camera:${cameraSpawn.entityId}")
        assertTrue(passIdx >= 0 && camIdx > passIdx, "SetPassengers must be sent before SetCamera")

        transport.clear()
        backend.unmount(sessionProxy)

        assertEquals(listOf(PassengersCall(seatSpawn.entityId, emptyList())), transport.passengers)
        assertEquals(listOf(CameraCall(playerEntityId)), transport.cameras)
        assertEquals(1, transport.destroys.size)
        assertEquals(setOf(cameraSpawn.entityId, seatSpawn.entityId), transport.destroys.single().entityIds.toSet())
        val ejectIdx = transport.events.indexOf("passengers:${seatSpawn.entityId}=[]")
        val resetCamIdx = transport.events.indexOf("camera:$playerEntityId")
        val destroyIdx = transport.events.indexOfFirst { it.startsWith("destroy:") }
        assertTrue(ejectIdx in 0 until resetCamIdx && resetCamIdx < destroyIdx, "Client must dismount before destroying virtual seat")
    }

    @Test
    fun `MinecraftRenderBackend tickGravity steps airborne player down to floor and cancels on unmount`() {
        val transport = RecordingTransport()
        val worldProxy = Proxy.newProxyInstance(
            World::class.java.classLoader,
            arrayOf(World::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getMinHeight" -> -64
                "isChunkLoaded" -> true
                "getBlockAt" -> {
                    val (bx, by, bz) = if (args.size == 1 && args[0] is Location) {
                        val loc = args[0] as Location
                        Triple(loc.blockX, loc.blockY, loc.blockZ)
                    } else {
                        Triple(args[0] as Int, args[1] as Int, args[2] as Int)
                    }
                    val boxes = if (by == 63) {
                        listOf(org.bukkit.util.BoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0))
                    } else {
                        emptyList()
                    }
                    val shape = Proxy.newProxyInstance(
                        org.bukkit.util.VoxelShape::class.java.classLoader,
                        arrayOf(org.bukkit.util.VoxelShape::class.java),
                    ) { _, shapeMethod, _ ->
                        when (shapeMethod.name) {
                            "getBoundingBoxes" -> boxes
                            else -> null
                        }
                    } as org.bukkit.util.VoxelShape
                    Proxy.newProxyInstance(
                        org.bukkit.block.Block::class.java.classLoader,
                        arrayOf(org.bukkit.block.Block::class.java),
                    ) { _, blockMethod, _ ->
                        when (blockMethod.name) {
                            "getCollisionShape" -> shape
                            "getType" -> if (by == 63) org.bukkit.Material.STONE else org.bukkit.Material.AIR
                            "getBlockData" -> null
                            "isLiquid" -> false
                            "getX" -> bx
                            "getY" -> by
                            "getZ" -> bz
                            else -> false
                        }
                    } as org.bukkit.block.Block
                }
                else -> null
            }
        } as World

        val inventoryProxy = Proxy.newProxyInstance(
            PlayerInventory::class.java.classLoader,
            arrayOf(PlayerInventory::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getHeldItemSlot" -> 0
                else -> null
            }
        } as PlayerInventory

        val playerUuid = UUID.randomUUID()
        val playerEntityId = 888
        var currentLoc = Location(worldProxy, 10.5, 65.0, -3.25, 30f, -5f)
        val eyeOffset = 1.62
        var scheduledCancelled = false
        lateinit var playerProxy: Player
        playerProxy = Proxy.newProxyInstance(
            Player::class.java.classLoader,
            arrayOf(Player::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getUniqueId" -> playerUuid
                "getName" -> "GravityTester"
                "getEntityId" -> playerEntityId
                "getLocation" -> currentLoc.clone()
                "getEyeLocation" -> currentLoc.clone().apply { y += eyeOffset }
                "getInventory" -> inventoryProxy
                "getVelocity" -> org.bukkit.util.Vector(0.0, 0.0, 0.0)
                "getFallDistance" -> 0f
                "getGameMode" -> org.bukkit.GameMode.SURVIVAL
                "getActivePotionEffects" -> emptyList<org.bukkit.potion.PotionEffect>()
                "isValid" -> true
                "isDead", "isFlying", "isInsideVehicle", "isInWater", "isInLava" -> false
                "teleport" -> {
                    currentLoc = (args[0] as Location).clone()
                    true
                }
                "setRotation" -> null
                "equals" -> args != null && args[0] === playerProxy
                "hashCode" -> playerUuid.hashCode()
                else -> null
            }
        } as Player

        val pluginProxy = Proxy.newProxyInstance(
            Plugin::class.java.classLoader,
            arrayOf(Plugin::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getLogger" -> java.util.logging.Logger.getLogger("FakeDisplayGravityTest")
                else -> null
            }
        } as Plugin

        val app = UiApp.builder("gravity-test", View { Box.empty() })
            .input(InputConfig.builder().hideFirstPersonHand(false).dragUsesItemUsePacket(false).build())
            .backdrop(BackdropConfig.NONE)
            .build()
        val sessionId = UUID.randomUUID()
        val sessionProxy = Proxy.newProxyInstance(
            UiSession::class.java.classLoader,
            arrayOf(UiSession::class.java),
        ) { _, method, args ->
            when (method.name) {
                "sessionId" -> sessionId
                "player" -> playerProxy
                "app" -> app
                "isOpen" -> true
                "runSync" -> {
                    (args[0] as Runnable).run()
                    null
                }
                else -> null
            }
        } as UiSession

        var scheduledTick: (() -> Unit)? = null
        val backend = MinecraftRenderBackend(
            plugin = pluginProxy,
            transport = transport,
            gravityScheduler = { _, task ->
                scheduledTick = task
                { scheduledCancelled = true }
            },
        )
        backend.mount(sessionProxy)
        val cameraId = transport.spawns[0].entityId
        val seatId = transport.spawns[1].entityId
        transport.clear()

        // Simulate mid-fall rotation / pitch reset on server player; virtual anchors stay locked to mount orientation.
        currentLoc.yaw = 145f
        currentLoc.pitch = 0f

        var ticks = 0
        while (currentLoc.y > 64.0 + 1e-6 && ticks < 20) {
            scheduledTick!!.invoke()
            ticks++
        }

        assertEquals(64.0, currentLoc.y, 1e-6)
        assertTrue(ticks in 3..8, "Expected 1-block fall to land cleanly, took $ticks ticks")
        assertEquals(ticks, transport.teleports.size)
        assertTrue(transport.teleports.all { it.entityId == seatId })
        assertTrue(transport.teleports.none { it.entityId == cameraId })
        val lastSeatTeleport = transport.teleports.last()
        assertEquals(64.0 + MinecraftRenderBackend.SEAT_ANCHOR_Y_OFFSET, lastSeatTeleport.y, 1e-6)
        assertEquals(30f, lastSeatTeleport.yaw)
        assertEquals(0f, lastSeatTeleport.pitch)
        assertTrue(lastSeatTeleport.onGround)

        transport.clear()
        scheduledTick!!.invoke()
        assertEquals(0, transport.teleports.size)

        backend.unmount(sessionProxy)
        assertTrue(scheduledCancelled)
    }

    @Test
    fun `MinecraftRenderBackend unmount removes backdrop postEffect and restores heldSlot when player is dead`() {
        val transport = RecordingTransport()
        val worldProxy = Proxy.newProxyInstance(
            World::class.java.classLoader,
            arrayOf(World::class.java),
        ) { _, _, _ -> null } as World

        val effects = linkedSetOf<Key>()
        val effectEvents = mutableListOf<String>()
        val postEffectsProxy = Proxy.newProxyInstance(
            io.papermc.paper.entity.PlayerPostEffects::class.java.classLoader,
            arrayOf(io.papermc.paper.entity.PlayerPostEffects::class.java),
        ) { _, method, args ->
            when (method.name) {
                "add" -> effects.add(args[0] as Key).also { effectEvents += "add:${args[0]}" }
                "remove" -> effects.remove(args[0] as Key).also { effectEvents += "remove:${args[0]}" }
                "clear" -> effects.clear().let { true }.also { effectEvents += "clear" }
                "update" -> null.also { effectEvents += "update" }
                "values" -> effects.toList()
                else -> null
            }
        } as io.papermc.paper.entity.PlayerPostEffects

        var heldSlot = 4
        val inventoryProxy = Proxy.newProxyInstance(
            PlayerInventory::class.java.classLoader,
            arrayOf(PlayerInventory::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getHeldItemSlot" -> heldSlot
                "setHeldItemSlot" -> {
                    heldSlot = args[0] as Int
                    null
                }
                else -> null
            }
        } as PlayerInventory

        val schedulerProxy = Proxy.newProxyInstance(
            io.papermc.paper.threadedregions.scheduler.EntityScheduler::class.java.classLoader,
            arrayOf(io.papermc.paper.threadedregions.scheduler.EntityScheduler::class.java),
        ) { _, _, _ -> null } as io.papermc.paper.threadedregions.scheduler.EntityScheduler

        var playerAlive = true
        var rotationCalls = 0
        val playerUuid = UUID.randomUUID()
        val baseLoc = Location(worldProxy, 10.5, 64.0, -3.25, 45f, 10f)
        val eyeLoc = Location(worldProxy, 10.5, 65.62, -3.25, 45f, 10f)
        lateinit var playerProxy: Player
        playerProxy = Proxy.newProxyInstance(
            Player::class.java.classLoader,
            arrayOf(Player::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getUniqueId" -> playerUuid
                "getName" -> "DeathBackdropTester"
                "getEntityId" -> 999
                "getLocation" -> baseLoc
                "getEyeLocation" -> eyeLoc
                "getInventory" -> inventoryProxy
                "getVelocity" -> org.bukkit.util.Vector(0.0, 0.0, 0.0)
                "getFallDistance" -> 0f
                "getScheduler" -> schedulerProxy
                "postEffects" -> postEffectsProxy
                "isValid" -> playerAlive
                "isDead" -> !playerAlive
                "setRotation" -> {
                    rotationCalls++
                    null
                }
                "equals" -> args != null && args[0] === playerProxy
                "hashCode" -> playerUuid.hashCode()
                else -> null
            }
        } as Player

        val pluginProxy = Proxy.newProxyInstance(
            Plugin::class.java.classLoader,
            arrayOf(Plugin::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getLogger" -> java.util.logging.Logger.getLogger("FakeDisplayDeathTest")
                else -> null
            }
        } as Plugin

        val app = UiApp.builder("death-backdrop-test", View { Box.empty() })
            .input(InputConfig.builder().hideFirstPersonHand(false).dragUsesItemUsePacket(false).build())
            .backdrop(BackdropConfig.DEFAULT)
            .build()
        val sessionId = UUID.randomUUID()
        val sessionProxy = Proxy.newProxyInstance(
            UiSession::class.java.classLoader,
            arrayOf(UiSession::class.java),
        ) { _, method, args ->
            when (method.name) {
                "sessionId" -> sessionId
                "player" -> playerProxy
                "app" -> app
                "isOpen" -> playerAlive
                "runSync" -> {
                    (args[0] as Runnable).run()
                    null
                }
                else -> null
            }
        } as UiSession

        val backend = MinecraftRenderBackend(plugin = pluginProxy, transport = transport)
        backend.mount(sessionProxy)
        assertTrue(effects.contains(MinecraftRenderBackend.BACKDROP_POST_EFFECT))
        assertEquals(listOf("add:${MinecraftRenderBackend.BACKDROP_POST_EFFECT}", "update"), effectEvents)

        effectEvents.clear()
        heldSlot = 2
        playerAlive = false
        backend.unmount(sessionProxy)

        assertFalse(effects.contains(MinecraftRenderBackend.BACKDROP_POST_EFFECT))
        assertEquals(listOf("remove:${MinecraftRenderBackend.BACKDROP_POST_EFFECT}", "update"), effectEvents)
        assertEquals(4, heldSlot)
        assertEquals(0, rotationCalls)
    }

    @Test
    fun `MinecraftRenderBackend clearStaleBackdrop only updates when velia backdrop is present`() {
        val transport = RecordingTransport()
        val otherEffect = Key.key("minecraft", "creeper")
        val effects = linkedSetOf(otherEffect, MinecraftRenderBackend.BACKDROP_POST_EFFECT)
        var updateCount = 0
        val postEffectsProxy = Proxy.newProxyInstance(
            io.papermc.paper.entity.PlayerPostEffects::class.java.classLoader,
            arrayOf(io.papermc.paper.entity.PlayerPostEffects::class.java),
        ) { _, method, args ->
            when (method.name) {
                "remove" -> effects.remove(args[0] as Key)
                "update" -> {
                    updateCount++
                    null
                }
                else -> null
            }
        } as io.papermc.paper.entity.PlayerPostEffects

        val worldProxy = Proxy.newProxyInstance(
            World::class.java.classLoader,
            arrayOf(World::class.java),
        ) { _, _, _ -> null } as World
        val playerUuid = UUID.randomUUID()
        val loc = Location(worldProxy, 0.0, 64.0, 0.0)
        val playerProxy = Proxy.newProxyInstance(
            Player::class.java.classLoader,
            arrayOf(Player::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getUniqueId" -> playerUuid
                "getName" -> "StaleBackdropTester"
                "postEffects" -> postEffectsProxy
                "getLocation" -> loc
                else -> null
            }
        } as Player

        val pluginProxy = Proxy.newProxyInstance(
            Plugin::class.java.classLoader,
            arrayOf(Plugin::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getLogger" -> java.util.logging.Logger.getLogger("FakeDisplayStaleTest")
                else -> null
            }
        } as Plugin

        val backend = MinecraftRenderBackend(plugin = pluginProxy, transport = transport)
        backend.clearStaleBackdrop(playerProxy)
        assertEquals(setOf(otherEffect), effects)
        assertEquals(1, updateCount)

        // Second call has no Velia backdrop left, so update() must not be emitted unnecessarily.
        backend.clearStaleBackdrop(playerProxy)
        assertEquals(1, updateCount)

        var sessionOpen = false
        var staleClearedCalls = 0
        val uiManagerProxy = Proxy.newProxyInstance(
            io.github.bindglam.velia.runtime.UiManager::class.java.classLoader,
            arrayOf(io.github.bindglam.velia.runtime.UiManager::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "hasOpenSession" -> sessionOpen
                else -> null
            }
        } as io.github.bindglam.velia.runtime.UiManager

        val listener = io.github.bindglam.velia.runtime.VeliaSessionListener(
            uiManager = uiManagerProxy,
            onClearStaleBackdrop = { staleClearedCalls++ },
        )
        listener.onJoin(org.bukkit.event.player.PlayerJoinEvent(playerProxy, Component.empty() as Component?))
        listener.onRespawn(org.bukkit.event.player.PlayerRespawnEvent(playerProxy, loc, false))
        assertEquals(2, staleClearedCalls)

        sessionOpen = true
        listener.onJoin(org.bukkit.event.player.PlayerJoinEvent(playerProxy, Component.empty() as Component?))
        listener.onRespawn(org.bukkit.event.player.PlayerRespawnEvent(playerProxy, loc, false))
        assertEquals(2, staleClearedCalls)
    }

    @Test
    fun `MinecraftRenderBackend tickGravity tracks fall distance applies damage on landing and preserves midair unmount fall`() {
        val transport = RecordingTransport()
        val worldProxy = Proxy.newProxyInstance(
            World::class.java.classLoader,
            arrayOf(World::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getMinHeight" -> -64
                "isChunkLoaded" -> true
                "getBlockAt" -> {
                    val (bx, by, bz) = if (args.size == 1 && args[0] is Location) {
                        val l = args[0] as Location
                        Triple(l.blockX, l.blockY, l.blockZ)
                    } else {
                        Triple(args[0] as Int, args[1] as Int, args[2] as Int)
                    }
                    val boxes = if (by == 63) {
                        listOf(org.bukkit.util.BoundingBox(0.0, 0.0, 0.0, 1.0, 1.0, 1.0))
                    } else {
                        emptyList()
                    }
                    val shape = Proxy.newProxyInstance(
                        org.bukkit.util.VoxelShape::class.java.classLoader,
                        arrayOf(org.bukkit.util.VoxelShape::class.java),
                    ) { _, shapeMethod, _ ->
                        when (shapeMethod.name) {
                            "getBoundingBoxes" -> boxes
                            else -> null
                        }
                    } as org.bukkit.util.VoxelShape
                    Proxy.newProxyInstance(
                        org.bukkit.block.Block::class.java.classLoader,
                        arrayOf(org.bukkit.block.Block::class.java),
                    ) { _, blockMethod, _ ->
                        when (blockMethod.name) {
                            "getCollisionShape" -> shape
                            "getType" -> if (by == 63) org.bukkit.Material.STONE else org.bukkit.Material.AIR
                            "getBlockData" -> null
                            "isLiquid" -> false
                            "getX" -> bx
                            "getY" -> by
                            "getZ" -> bz
                            else -> false
                        }
                    } as org.bukkit.block.Block
                }
                else -> null
            }
        } as World

        val inventoryProxy = Proxy.newProxyInstance(
            PlayerInventory::class.java.classLoader,
            arrayOf(PlayerInventory::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getHeldItemSlot" -> 0
                else -> null
            }
        } as PlayerInventory

        val playerUuid = UUID.randomUUID()
        var currentLoc = Location(worldProxy, 0.5, 74.0, 0.5)
        var fallDistanceProp = 0f
        var velocityProp = org.bukkit.util.Vector(0.0, 0.0, 0.0)
        lateinit var playerProxy: Player
        playerProxy = Proxy.newProxyInstance(
            Player::class.java.classLoader,
            arrayOf(Player::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getUniqueId" -> playerUuid
                "getName" -> "FallDamageTester"
                "getEntityId" -> 1234
                "getLocation" -> currentLoc.clone()
                "getEyeLocation" -> currentLoc.clone().apply { y += 1.62 }
                "getInventory" -> inventoryProxy
                "getVelocity" -> velocityProp
                "setVelocity" -> {
                    velocityProp = args[0] as org.bukkit.util.Vector
                    null
                }
                "getFallDistance" -> fallDistanceProp
                "setFallDistance" -> {
                    fallDistanceProp = args[0] as Float
                    null
                }
                "getGameMode" -> org.bukkit.GameMode.SURVIVAL
                "getActivePotionEffects" -> emptyList<org.bukkit.potion.PotionEffect>()
                "isValid" -> true
                "isDead", "isFlying", "isInsideVehicle", "isInWater", "isInLava" -> false
                "teleport" -> {
                    currentLoc = (args[0] as Location).clone()
                    true
                }
                "setRotation" -> null
                "equals" -> args != null && args[0] === playerProxy
                "hashCode" -> playerUuid.hashCode()
                else -> null
            }
        } as Player

        val pluginProxy = Proxy.newProxyInstance(
            Plugin::class.java.classLoader,
            arrayOf(Plugin::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getLogger" -> java.util.logging.Logger.getLogger("FakeDisplayFallTest")
                else -> null
            }
        } as Plugin

        val app = UiApp.builder("fall-damage-test", View { Box.empty() })
            .input(InputConfig.builder().hideFirstPersonHand(false).dragUsesItemUsePacket(false).build())
            .backdrop(BackdropConfig.NONE)
            .build()

        fun newSessionProxy(sessionId: UUID): UiSession = Proxy.newProxyInstance(
            UiSession::class.java.classLoader,
            arrayOf(UiSession::class.java),
        ) { _, method, args ->
            when (method.name) {
                "sessionId" -> sessionId
                "player" -> playerProxy
                "app" -> app
                "isOpen" -> true
                "runSync" -> {
                    (args[0] as Runnable).run()
                    null
                }
                else -> null
            }
        } as UiSession

        val recordedLandings = mutableListOf<Pair<Double, UiGravityPhysics.LandingModifier>>()
        var scheduledTick: (() -> Unit)? = null
        val backend = MinecraftRenderBackend(
            plugin = pluginProxy,
            transport = transport,
            gravityScheduler = { _, task ->
                scheduledTick = task
                { }
            },
            fallDamageApplier = { _, dist, mod -> recordedLandings += dist to mod },
        )

        // 1. 10-block fall to stone floor -> fallDistance reaches 10.0, landing resets to 0f.
        val s1 = newSessionProxy(UUID.randomUUID())
        backend.mount(s1)
        var ticks = 0
        while (currentLoc.y > 64.0 + 1e-6 && ticks < 40) {
            scheduledTick!!.invoke()
            ticks++
        }
        assertEquals(64.0, currentLoc.y, 1e-6)
        assertEquals(1, recordedLandings.size)
        assertEquals(10.0, recordedLandings.single().first, 1e-5)
        assertEquals(UiGravityPhysics.FallDamageKind.FALL, recordedLandings.single().second.kind)
        assertEquals(0f, fallDistanceProp)
        backend.unmount(s1)

        // 2. Midair unmount preserves accumulated fallDistance and downward velocity on player.
        currentLoc = Location(worldProxy, 0.5, 74.0, 0.5)
        fallDistanceProp = 0f
        velocityProp = org.bukkit.util.Vector(0.0, 0.0, 0.0)
        val s2 = newSessionProxy(UUID.randomUUID())
        backend.mount(s2)
        repeat(5) { scheduledTick!!.invoke() }
        assertTrue(fallDistanceProp > 0.5f)
        backend.unmount(s2)
        assertTrue(fallDistanceProp > 0.5f)
        assertTrue(velocityProp.y < 0.0)
    }
}
