package io.github.bindglam.velia.minecraft

import org.bukkit.Material
import org.bukkit.World
import org.bukkit.util.BoundingBox
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max

internal object UiGravityPhysics {
    const val PLAYER_HALF_WIDTH: Double = 0.3
    const val GRAVITY: Double = 0.08
    const val SLOW_FALLING_GRAVITY: Double = 0.01
    const val VERTICAL_DRAG: Double = 0.98
    const val TERMINAL_VELOCITY: Double = -3.92
    const val EPSILON: Double = 1e-4
    const val VOID_FLOOR_MARGIN: Double = 64.0
    const val DEFAULT_SAFE_FALL_DISTANCE: Double = 3.0
    const val DEFAULT_FALL_DAMAGE_MULTIPLIER: Double = 1.0
    const val FALL_POWER_EPSILON: Double = 1e-6
    private const val FLUSH_WALL_SKIN: Double = 1e-6
    private const val MOVE_THRESHOLD: Double = 1e-6

    enum class FallDamageKind {
        FALL,
        STALAGMITE,
    }

    data class LandingModifier(
        val distanceOffset: Double,
        val damageMultiplier: Double,
        val kind: FallDamageKind,
    )

    private val FALL_RESET_MATERIALS: Set<Material> = setOf(
        Material.WATER,
        Material.BUBBLE_COLUMN,
        Material.COBWEB,
        Material.POWDER_SNOW,
        Material.SWEET_BERRY_BUSH,
        Material.SCAFFOLDING,
        Material.LADDER,
        Material.VINE,
        Material.TWISTING_VINES,
        Material.TWISTING_VINES_PLANT,
        Material.WEEPING_VINES,
        Material.WEEPING_VINES_PLANT,
        Material.CAVE_VINES,
        Material.CAVE_VINES_PLANT,
        Material.SLIME_BLOCK,
    )

    data class GravityStepResult(
        val nextY: Double,
        val nextVelocityY: Double,
        val onGround: Boolean,
        val moved: Boolean,
    )

    fun stepVertical(
        x: Double,
        y: Double,
        z: Double,
        velocityY: Double,
        minWorldY: Int,
        slowFalling: Boolean,
        floorBoxes: (bx: Int, by: Int, bz: Int) -> Collection<BoundingBox>,
    ): GravityStepResult {
        val voidFloorY = minWorldY.toDouble() - VOID_FLOOR_MARGIN
        if (y <= voidFloorY + MOVE_THRESHOLD) {
            return GravityStepResult(
                nextY = y,
                nextVelocityY = 0.0,
                onGround = false,
                moved = false,
            )
        }

        val gravity = if (slowFalling && velocityY <= 0.0) SLOW_FALLING_GRAVITY else GRAVITY
        val candidateVy = max(TERMINAL_VELOCITY, (velocityY - gravity) * VERTICAL_DRAG)
        val rawTargetY = y + candidateVy
        val targetY = max(voidFloorY, rawTargetY)

        val minX = x - PLAYER_HALF_WIDTH + FLUSH_WALL_SKIN
        val maxX = x + PLAYER_HALF_WIDTH - FLUSH_WALL_SKIN
        val minZ = z - PLAYER_HALF_WIDTH + FLUSH_WALL_SKIN
        val maxZ = z + PLAYER_HALF_WIDTH - FLUSH_WALL_SKIN

        val minBx = floor(minX).toInt()
        val maxBx = floor(maxX).toInt()
        val minBz = floor(minZ).toInt()
        val maxBz = floor(maxZ).toInt()
        // Subtract 1 from minBy so tall collision shapes such as fences/walls (maxY = 1.5) are included.
        val minBy = floor(targetY - EPSILON).toInt() - 1
        val maxBy = floor(y + EPSILON).toInt()

        var bestLandingY: Double? = null
        for (bx in minBx..maxBx) {
            for (bz in minBz..maxBz) {
                for (by in minBy..maxBy) {
                    val boxes = floorBoxes(bx, by, bz)
                    for (box in boxes) {
                        if (box.maxX <= minX || box.minX >= maxX) continue
                        if (box.maxZ <= minZ || box.minZ >= maxZ) continue
                        val topY = box.maxY
                        if (topY <= y + EPSILON && topY >= targetY - EPSILON) {
                            if (bestLandingY == null || topY > bestLandingY) {
                                bestLandingY = topY
                            }
                        }
                    }
                }
            }
        }

        if (bestLandingY != null) {
            val groundedAlready = abs(bestLandingY - y) <= MOVE_THRESHOLD
            val finalY = if (groundedAlready) y else bestLandingY
            return GravityStepResult(
                nextY = finalY,
                nextVelocityY = 0.0,
                onGround = true,
                moved = !groundedAlready,
            )
        }

        if (targetY <= voidFloorY + MOVE_THRESHOLD) {
            return GravityStepResult(
                nextY = voidFloorY,
                nextVelocityY = 0.0,
                onGround = false,
                moved = abs(voidFloorY - y) > MOVE_THRESHOLD,
            )
        }

        return GravityStepResult(
            nextY = targetY,
            nextVelocityY = candidateVy,
            onGround = false,
            moved = abs(targetY - y) > MOVE_THRESHOLD,
        )
    }

    fun bukkitFloorBoxes(world: World, bx: Int, by: Int, bz: Int): Collection<BoundingBox> {
        if (!world.isChunkLoaded(bx shr 4, bz shr 4)) return emptyList()
        val boxes = world.getBlockAt(bx, by, bz).collisionShape.boundingBoxes
        if (boxes.isEmpty()) return emptyList()
        val ox = bx.toDouble()
        val oy = by.toDouble()
        val oz = bz.toDouble()
        return boxes.map { box ->
            BoundingBox(
                box.minX + ox,
                box.minY + oy,
                box.minZ + oz,
                box.maxX + ox,
                box.maxY + oy,
                box.maxZ + oz,
            )
        }
    }

    fun resetsFallDistance(material: Material?): Boolean =
        material != null && material in FALL_RESET_MATERIALS

    fun landingModifierFor(
        material: Material?,
        isUpwardDripstoneTip: Boolean = false,
    ): LandingModifier = when {
        material == Material.SLIME_BLOCK -> LandingModifier(0.0, 0.0, FallDamageKind.FALL)
        material == Material.HAY_BLOCK || material == Material.HONEY_BLOCK ->
            LandingModifier(0.0, 0.2, FallDamageKind.FALL)
        material != null && material.name.endsWith("_BED") ->
            LandingModifier(0.0, 0.5, FallDamageKind.FALL)
        material == Material.POINTED_DRIPSTONE && isUpwardDripstoneTip ->
            LandingModifier(2.0, 2.0, FallDamageKind.STALAGMITE)
        else -> LandingModifier(0.0, 1.0, FallDamageKind.FALL)
    }

    fun calculateFallDamage(
        fallDistance: Double,
        safeFallDistance: Double = DEFAULT_SAFE_FALL_DISTANCE,
        fallDamageMultiplier: Double = DEFAULT_FALL_DAMAGE_MULTIPLIER,
        landing: LandingModifier = LandingModifier(0.0, 1.0, FallDamageKind.FALL),
    ): Double {
        if (fallDistance <= 0.0 || landing.damageMultiplier <= 0.0 || fallDamageMultiplier <= 0.0) {
            return 0.0
        }
        val power = (fallDistance + landing.distanceOffset + FALL_POWER_EPSILON) - safeFallDistance
        if (power <= 0.0) return 0.0
        val damage = floor(power * landing.damageMultiplier * fallDamageMultiplier).toInt()
        return if (damage > 0) damage.toDouble() else 0.0
    }
}
