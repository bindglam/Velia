package io.github.bindglam.velia.minecraft

import org.bukkit.Material
import org.bukkit.util.BoundingBox
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UiGravityPhysicsTest {

    private fun solidFloor(surfaceY: Int): (Int, Int, Int) -> Collection<BoundingBox> = { bx, by, bz ->
        if (by == surfaceY) {
            listOf(BoundingBox(bx.toDouble(), by.toDouble(), bz.toDouble(), bx + 1.0, by + 1.0, bz + 1.0))
        } else {
            emptyList()
        }
    }

    @Test
    fun `grounded player emits no vertical movement`() {
        val result = UiGravityPhysics.stepVertical(
            x = 10.5,
            y = 64.0,
            z = -3.5,
            velocityY = 0.0,
            minWorldY = -64,
            slowFalling = false,
            floorBoxes = solidFloor(63),
        )
        assertFalse(result.moved)
        assertTrue(result.onGround)
        assertEquals(64.0, result.nextY, 1e-6)
        assertEquals(0.0, result.nextVelocityY, 1e-6)
    }

    @Test
    fun `airborne player accelerates with gravity and lands cleanly on solid block`() {
        var y = 66.0
        var vy = 0.0
        var ticks = 0
        var result: UiGravityPhysics.GravityStepResult
        do {
            result = UiGravityPhysics.stepVertical(
                x = 10.5,
                y = y,
                z = -3.5,
                velocityY = vy,
                minWorldY = -64,
                slowFalling = false,
                floorBoxes = solidFloor(63),
            )
            y = result.nextY
            vy = result.nextVelocityY
            ticks++
        } while (!result.onGround && ticks < 40)

        assertTrue(result.onGround)
        assertEquals(64.0, result.nextY, 1e-6)
        assertEquals(0.0, result.nextVelocityY, 1e-6)
        assertTrue(ticks in 6..12, "Expected realistic MC fall duration, took $ticks ticks")
    }

    @Test
    fun `player lands on half slab and 1_5 block fence collider`() {
        val slab = UiGravityPhysics.stepVertical(
            x = 0.5,
            y = 64.55,
            z = 0.5,
            velocityY = -0.1,
            minWorldY = -64,
            slowFalling = false,
        ) { bx, by, bz ->
            if (by == 64 && bx == 0 && bz == 0) {
                listOf(BoundingBox(0.0, 64.0, 0.0, 1.0, 64.5, 1.0))
            } else {
                emptyList()
            }
        }
        assertTrue(slab.onGround)
        assertTrue(slab.moved)
        assertEquals(64.5, slab.nextY, 1e-6)

        val fence = UiGravityPhysics.stepVertical(
            x = 0.5,
            y = 65.58,
            z = 0.5,
            velocityY = -0.2,
            minWorldY = -64,
            slowFalling = false,
        ) { bx, by, bz ->
            if (by == 64 && bx == 0 && bz == 0) {
                listOf(BoundingBox(0.375, 64.0, 0.375, 0.625, 65.5, 0.625))
            } else {
                emptyList()
            }
        }
        assertTrue(fence.onGround)
        assertTrue(fence.moved)
        assertEquals(65.5, fence.nextY, 1e-6)
    }

    @Test
    fun `flush wall beside player does not stop downward fall`() {
        // Player footprint X is [10.0, 10.6]; adjacent wall fills X=[9.0, 10.0] vertically across y=60..70.
        val result = UiGravityPhysics.stepVertical(
            x = 10.3,
            y = 68.0,
            z = 0.5,
            velocityY = 0.0,
            minWorldY = -64,
            slowFalling = false,
        ) { bx, by, bz ->
            if (bx == 9 && bz == 0 && by in 60..70) {
                listOf(BoundingBox(9.0, by.toDouble(), 0.0, 10.0, by + 1.0, 1.0))
            } else {
                emptyList()
            }
        }
        assertFalse(result.onGround)
        assertTrue(result.moved)
        assertEquals(68.0 + ((0.0 - UiGravityPhysics.GRAVITY) * UiGravityPhysics.VERTICAL_DRAG), result.nextY, 1e-6)
    }

    @Test
    fun `player edge support catches block within half width 0_3 and drops beyond 0_3`() {
        val supported = UiGravityPhysics.stepVertical(
            x = 1.25,
            y = 64.0,
            z = 0.5,
            velocityY = 0.0,
            minWorldY = -64,
            slowFalling = false,
        ) { bx, by, bz ->
            if (bx == 0 && by == 63 && bz == 0) {
                listOf(BoundingBox(0.0, 63.0, 0.0, 1.0, 64.0, 1.0))
            } else {
                emptyList()
            }
        }
        assertTrue(supported.onGround)
        assertFalse(supported.moved)

        val unsupported = UiGravityPhysics.stepVertical(
            x = 1.35,
            y = 64.0,
            z = 0.5,
            velocityY = 0.0,
            minWorldY = -64,
            slowFalling = false,
        ) { bx, by, bz ->
            if (bx == 0 && by == 63 && bz == 0) {
                listOf(BoundingBox(0.0, 63.0, 0.0, 1.0, 64.0, 1.0))
            } else {
                emptyList()
            }
        }
        assertFalse(unsupported.onGround)
        assertTrue(unsupported.moved)
    }

    @Test
    fun `slow falling uses reduced gravity and void floor stops infinite descent`() {
        val slow = UiGravityPhysics.stepVertical(
            x = 0.5,
            y = 100.0,
            z = 0.5,
            velocityY = 0.0,
            minWorldY = -64,
            slowFalling = true,
        ) { _, _, _ -> emptyList() }
        assertTrue(slow.moved)
        assertEquals(
            (0.0 - UiGravityPhysics.SLOW_FALLING_GRAVITY) * UiGravityPhysics.VERTICAL_DRAG,
            slow.nextVelocityY,
            1e-6,
        )

        val clamped = UiGravityPhysics.stepVertical(
            x = 0.5,
            y = -127.5,
            z = 0.5,
            velocityY = -2.0,
            minWorldY = -64,
            slowFalling = false,
        ) { _, _, _ -> emptyList() }
        assertEquals(-128.0, clamped.nextY, 1e-6)
        assertEquals(0.0, clamped.nextVelocityY, 1e-6)
        assertTrue(clamped.moved)

        val stopped = UiGravityPhysics.stepVertical(
            x = 0.5,
            y = -128.0,
            z = 0.5,
            velocityY = 0.0,
            minWorldY = -64,
            slowFalling = false,
        ) { _, _, _ -> emptyList() }
        assertFalse(stopped.moved)
        assertEquals(0.0, stopped.nextVelocityY, 1e-6)
    }

    @Test
    fun `vanilla fall damage formula scales with fall distance and landing blocks`() {
        assertEquals(0.0, UiGravityPhysics.calculateFallDamage(3.0), 1e-6)
        assertEquals(1.0, UiGravityPhysics.calculateFallDamage(4.0), 1e-6)
        assertEquals(20.0, UiGravityPhysics.calculateFallDamage(23.0), 1e-6)

        val hay = UiGravityPhysics.landingModifierFor(Material.HAY_BLOCK)
        assertEquals(4.0, UiGravityPhysics.calculateFallDamage(23.0, landing = hay), 1e-6)

        val bed = UiGravityPhysics.landingModifierFor(Material.RED_BED)
        assertEquals(10.0, UiGravityPhysics.calculateFallDamage(23.0, landing = bed), 1e-6)

        val slime = UiGravityPhysics.landingModifierFor(Material.SLIME_BLOCK)
        assertEquals(0.0, UiGravityPhysics.calculateFallDamage(50.0, landing = slime), 1e-6)

        val stalagmite = UiGravityPhysics.landingModifierFor(Material.POINTED_DRIPSTONE, isUpwardDripstoneTip = true)
        assertEquals(UiGravityPhysics.FallDamageKind.STALAGMITE, stalagmite.kind)
        // floor((10 + 2 + 1e-6 - 3) * 2) = 18
        assertEquals(18.0, UiGravityPhysics.calculateFallDamage(10.0, landing = stalagmite), 1e-6)

        assertEquals(
            6.0,
            UiGravityPhysics.calculateFallDamage(10.0, safeFallDistance = 4.0, fallDamageMultiplier = 1.0),
            1e-6,
        )
        assertEquals(
            21.0,
            UiGravityPhysics.calculateFallDamage(10.0, safeFallDistance = 3.0, fallDamageMultiplier = 3.0),
            1e-6,
        )

        assertTrue(UiGravityPhysics.resetsFallDistance(Material.WATER))
        assertTrue(UiGravityPhysics.resetsFallDistance(Material.COBWEB))
        assertTrue(UiGravityPhysics.resetsFallDistance(Material.POWDER_SNOW))
        assertTrue(UiGravityPhysics.resetsFallDistance(Material.SLIME_BLOCK))
        assertFalse(UiGravityPhysics.resetsFallDistance(Material.STONE))
    }
}
