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
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.inventory.EquipmentSlot
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.util.UUID

class MinecraftInputListenerTest {

    private class FakePlayerState(
        val uuid: UUID = UUID.randomUUID(),
        var fullTime: Long = 10L,
        var handRaised: Boolean = false,
        var yaw: Float = 0f,
        var pitch: Float = 0f,
    )

    private fun createFakePlayer(state: FakePlayerState): Player {
        lateinit var worldProxy: World
        worldProxy = Proxy.newProxyInstance(
            World::class.java.classLoader,
            arrayOf(World::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getFullTime" -> state.fullTime
                "equals" -> args != null && args[0] === worldProxy
                "hashCode" -> System.identityHashCode(worldProxy)
                "toString" -> "FakeWorld"
                else -> null
            }
        } as World

        lateinit var playerProxy: Player
        playerProxy = Proxy.newProxyInstance(
            Player::class.java.classLoader,
            arrayOf(Player::class.java),
        ) { _, method, args ->
            when (method.name) {
                "getUniqueId" -> state.uuid
                "getName" -> "Tester"
                "getWorld" -> worldProxy
                "getLocation" -> Location(worldProxy, 0.0, 64.0, 0.0, state.yaw, state.pitch)
                "isHandRaised" -> state.handRaised
                "equals" -> args != null && args[0] === playerProxy
                "hashCode" -> state.uuid.hashCode()
                "toString" -> "FakePlayer"
                else -> null
            }
        } as Player
        return playerProxy
    }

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
        val app = UiApp.builder("input-test", view)
            .input(inputConfig)
            .build()
        val session = harness.open(app, player)
        val bounds = session.boundsOf("target")
        assertNotNull(bounds)
        session.handlePointerMove(bounds!!.center())
    }

    @Test
    fun `carrier mode keeps hotbar scroll uncancelled dispatches wheel and releases active right-drag`() {
        val harness = HeadlessHarness()
        val listener = MinecraftInputListener(harness.manager)
        val state = FakePlayerState(fullTime = 10L)
        val player = createFakePlayer(state)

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

        // Start a right-drag
        state.handRaised = true
        listener.onPlayerInteract(
            PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, null, null, BlockFace.SELF, EquipmentSlot.HAND),
        )
        assertEquals(1, pointerDownCount)
        assertEquals(0, pointerUpCount)

        // Scrolling advances slot without cancelling event, dispatches wheel, and releases right-drag
        state.handRaised = false
        val heldEvent = PlayerItemHeldEvent(player, 0, 1)
        listener.onItemHeld(heldEvent)
        assertFalse(heldEvent.isCancelled)
        assertEquals(listOf(-1f), wheelDeltas)
        assertEquals(1, pointerUpCount)
        assertEquals(1, clickCount)

        // Subsequent arm-swing left click is not blocked by stale right-drag
        state.fullTime = 11L
        val swingEvent = PlayerArmSwingEvent(player, EquipmentSlot.HAND)
        listener.onArmSwing(swingEvent)
        assertTrue(swingEvent.isCancelled)
        assertEquals(2, pointerDownCount)
        assertEquals(2, pointerUpCount)
        assertEquals(2, clickCount)
    }

    @Test
    fun `non-carrier mode still cancels hotbar scroll while dispatching wheel`() {
        val harness = HeadlessHarness()
        val listener = MinecraftInputListener(harness.manager)
        val state = FakePlayerState()
        val player = createFakePlayer(state)

        val wheelDeltas = mutableListOf<Float>()
        val inputConfig = InputConfig.builder()
            .hideFirstPersonHand(false)
            .dragUsesItemUsePacket(false)
            .build()
        openInteractiveTarget(
            harness,
            player,
            inputConfig,
            onWheel = { wheelDeltas.add(it) },
        )

        val heldEvent = PlayerItemHeldEvent(player, 2, 5)
        listener.onItemHeld(heldEvent)
        assertTrue(heldEvent.isCancelled)
        assertEquals(listOf(-3f), wheelDeltas)
    }

    @Test
    fun `right-click block then air fires pointerDown once and pollRotation recovers missing stopUsingItem`() {
        val harness = HeadlessHarness()
        val listener = MinecraftInputListener(harness.manager)
        val state = FakePlayerState(fullTime = 20L, handRaised = true)
        val player = createFakePlayer(state)

        var pointerDownCount = 0
        var pointerUpCount = 0
        var clickCount = 0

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
        )

        val blockInteract = PlayerInteractEvent(
            player,
            Action.RIGHT_CLICK_BLOCK,
            null,
            null,
            BlockFace.SELF,
            EquipmentSlot.HAND,
        )
        val airInteract = PlayerInteractEvent(
            player,
            Action.RIGHT_CLICK_AIR,
            null,
            null,
            BlockFace.SELF,
            EquipmentSlot.HAND,
        )
        listener.onPlayerInteract(blockInteract)
        listener.onPlayerInteract(airInteract)

        assertEquals(Event.Result.DENY, blockInteract.useInteractedBlock())
        assertEquals(Event.Result.ALLOW, blockInteract.useItemInHand())
        assertEquals(1, pointerDownCount)
        assertEquals(0, pointerUpCount)

        // Same tick does not prematurely release even if handRaised is false
        state.handRaised = false
        listener.pollRotation(player)
        assertEquals(0, pointerUpCount)

        // Next tick with handRaised == false recovers missed PlayerStopUsingItemEvent
        state.fullTime = 21L
        listener.pollRotation(player)
        assertEquals(1, pointerUpCount)
        assertEquals(1, clickCount)

        // Subsequent left click succeeds cleanly
        state.fullTime = 22L
        val swingEvent = PlayerArmSwingEvent(player, EquipmentSlot.HAND)
        listener.onArmSwing(swingEvent)
        assertEquals(2, clickCount)
    }
}
