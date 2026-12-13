package io.github.bindglam.velia.minecraft

import io.github.bindglam.velia.engine.HeadlessHarness
import io.github.bindglam.velia.runtime.InputConfig
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.View
import io.papermc.paper.event.player.PlayerArmSwingEvent
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.block.BlockFace
import org.bukkit.entity.Item
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.block.Action
import org.bukkit.event.entity.EntityDismountEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerTeleportEvent
import org.bukkit.inventory.EquipmentSlot
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.util.UUID

class MinecraftInputListenerTest {

    private fun createFakeWorld(): World {
        lateinit var worldProxy: World
        worldProxy = Proxy.newProxyInstance(
            World::class.java.classLoader,
            arrayOf(World::class.java),
        ) { _, method, args ->
            when (method.name) {
                "equals" -> args != null && args[0] === worldProxy
                "hashCode" -> System.identityHashCode(worldProxy)
                "toString" -> "FakeWorld"
                else -> null
            }
        } as World
        return worldProxy
    }

    private fun createFakePlayer(world: World = createFakeWorld()): Player {
        val uuid = UUID.randomUUID()
        lateinit var playerProxy: Player
        playerProxy = Proxy.newProxyInstance(
            Player::class.java.classLoader,
            arrayOf(Player::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getUniqueId" -> uuid
                "getName" -> "Tester"
                "getWorld" -> world
                "getLocation" -> Location(world, 0.0, 64.0, 0.0, 0f, 0f)
                "equals" -> args != null && args[0] === playerProxy
                "hashCode" -> uuid.hashCode()
                "toString" -> "FakePlayer"
                else -> null
            }
        } as Player
        return playerProxy
    }

    private fun createFakeDroppedItem(): Item = Proxy.newProxyInstance(
        Item::class.java.classLoader,
        arrayOf(Item::class.java),
    ) { _, method, _ ->
        when (method.name) {
            "toString" -> "FakeDroppedItem"
            else -> null
        }
    } as Item

    private fun openInteractiveTarget(
        harness: HeadlessHarness,
        player: Player,
        inputConfig: InputConfig,
        onPointerDown: () -> Unit = {},
        onPointerUp: () -> Unit = {},
        onClick: () -> Unit = {},
        onWheel: (Float) -> Unit = {},
    ) {
        val view = View {
            Box.builder()
                .key("target")
                .modifier(
                    Modifier.empty()
                        .size(200f, 200f)
                        .onPointerDown { _ -> onPointerDown() }
                        .onPointerUp { _ -> onPointerUp() }
                        .onClick { _ -> onClick() }
                        .onWheel { e -> onWheel(e.deltaY()) },
                )
                .build()
        }
        val app = UiApp.builder("input-guard-test", view)
            .input(inputConfig)
            .build()
        val session = harness.open(app, player)
        val bounds = session.boundsOf("target")
        assertNotNull(bounds)
        session.handlePointerMove(bounds!!.center())
    }

    @Test
    fun `carrier mode guards block and item interactions without duplicating packet UI events`() {
        val harness = HeadlessHarness()
        val listener = MinecraftInputListener(harness.manager)
        val player = createFakePlayer()

        var pointerDownCount = 0
        var pointerUpCount = 0
        var clickCount = 0
        val wheelDeltas = mutableListOf<Float>()

        val inputConfig = InputConfig.builder()
            .hideFirstPersonHand(true)
            .dragUsesItemUsePacket(true)
            .build()
        openInteractiveTarget(
            harness,
            player,
            inputConfig,
            onPointerDown = { pointerDownCount++ },
            onPointerUp = { pointerUpCount++ },
            onClick = { clickCount++ },
            onWheel = { wheelDeltas.add(it) },
        )

        val blockRightClick = PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, null, null, BlockFace.SELF, EquipmentSlot.HAND)
        val airRightClick = PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, null, null, BlockFace.SELF, EquipmentSlot.HAND)
        listener.onPlayerInteract(blockRightClick)
        listener.onPlayerInteract(airRightClick)
        assertEquals(Event.Result.DENY, blockRightClick.useInteractedBlock())
        assertEquals(Event.Result.ALLOW, blockRightClick.useItemInHand())
        assertEquals(Event.Result.ALLOW, airRightClick.useItemInHand())

        val heldEvent = PlayerItemHeldEvent(player, 0, 1)
        listener.onItemHeld(heldEvent)
        assertFalse(heldEvent.isCancelled)

        val swingEvent = PlayerArmSwingEvent(player, EquipmentSlot.HAND)
        listener.onArmSwing(swingEvent)
        assertTrue(swingEvent.isCancelled)

        val leftAir = PlayerInteractEvent(player, Action.LEFT_CLICK_AIR, null, null, BlockFace.SELF, EquipmentSlot.HAND)
        listener.onPlayerInteract(leftAir)
        assertEquals(Event.Result.DENY, leftAir.useItemInHand())

        // Netty PacketInputListener owns all UI dispatches; Bukkit guard never fires duplicate UI events
        assertEquals(0, pointerDownCount)
        assertEquals(0, pointerUpCount)
        assertEquals(0, clickCount)
        assertTrue(wheelDeltas.isEmpty())
    }

    @Test
    fun `non-carrier mode cancels hotbar scroll and right click interact without duplicating UI events`() {
        val harness = HeadlessHarness()
        val listener = MinecraftInputListener(harness.manager)
        val player = createFakePlayer()

        var pointerDownCount = 0
        val wheelDeltas = mutableListOf<Float>()
        val inputConfig = InputConfig.builder()
            .hideFirstPersonHand(false)
            .dragUsesItemUsePacket(false)
            .build()
        openInteractiveTarget(
            harness,
            player,
            inputConfig,
            onPointerDown = { pointerDownCount++ },
            onWheel = { wheelDeltas.add(it) },
        )

        val heldEvent = PlayerItemHeldEvent(player, 2, 5)
        listener.onItemHeld(heldEvent)
        assertTrue(heldEvent.isCancelled)

        val rightClick = PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, null, null, BlockFace.SELF, EquipmentSlot.HAND)
        listener.onPlayerInteract(rightClick)
        assertEquals(Event.Result.DENY, rightClick.useItemInHand())

        assertEquals(0, pointerDownCount)
        assertTrue(wheelDeltas.isEmpty())
    }

    @Test
    fun `movement lock preserves rotation while clamping XYZ and drop or swap events are cancelled`() {
        val harness = HeadlessHarness()
        val listener = MinecraftInputListener(harness.manager)
        val world = createFakeWorld()
        val player = createFakePlayer(world)

        openInteractiveTarget(
            harness,
            player,
            InputConfig.builder().lockMovement(true).closeOnSneak(false).build(),
        )

        val from = Location(world, 10.0, 64.0, -5.0, 20f, 5f)
        val to = Location(world, 12.0, 65.0, -3.0, 45f, -12f)
        val moveEvent = PlayerMoveEvent(player, from, to)
        listener.onPlayerMove(moveEvent)
        assertEquals(10.0, moveEvent.to.x)
        assertEquals(64.0, moveEvent.to.y)
        assertEquals(-5.0, moveEvent.to.z)
        assertEquals(45f, moveEvent.to.yaw)
        assertEquals(-12f, moveEvent.to.pitch)

        val teleportTo = Location(world, 10.0, 62.5, -5.0, 20f, 5f)
        val teleportEvent = org.bukkit.event.player.PlayerTeleportEvent(player, from, teleportTo)
        listener.onPlayerMove(teleportEvent)
        assertFalse(teleportEvent.isCancelled)
        assertEquals(62.5, teleportEvent.to.y)

        val dropEvent = PlayerDropItemEvent(player, createFakeDroppedItem())
        listener.onDropItem(dropEvent)
        assertTrue(dropEvent.isCancelled)

        val dismountEvent = EntityDismountEvent(player, player, true)
        listener.onEntityDismount(dismountEvent)
        assertTrue(dismountEvent.isCancelled)
    }
}
