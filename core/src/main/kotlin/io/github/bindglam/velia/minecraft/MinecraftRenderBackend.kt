package io.github.bindglam.velia.minecraft

import io.github.bindglam.velia.engine.DefaultTextMetricsProvider
import io.github.bindglam.velia.engine.Painter
import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.layout.TextMetricsProvider
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.render.RenderBackend
import io.github.bindglam.velia.render.RenderFrame
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.runtime.UiSession
import io.github.bindglam.velia.style.Border
import io.github.bindglam.velia.style.CornerRadius
import io.github.bindglam.velia.style.TextAlign
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.Color
import org.bukkit.GameMode
import org.bukkit.GameRules
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.attribute.Attribute
import org.bukkit.block.BlockFace
import org.bukkit.block.data.type.Speleothem
import org.bukkit.damage.DamageSource
import org.bukkit.damage.DamageType
import org.bukkit.entity.Display
import org.bukkit.entity.ItemDisplay
import org.bukkit.entity.Player
import org.bukkit.entity.TextDisplay
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.Plugin
import org.bukkit.util.Transformation
import org.bukkit.util.Vector
import org.joml.Quaternionf
import org.joml.Vector3f
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class MinecraftRenderBackend internal constructor(
    private val plugin: Plugin,
    private val rotationTracker: PointerRotationTracker? = null,
    private val transport: PacketDisplayTransport = PacketEventsDisplayTransport(plugin.logger),
    private val onSessionMounted: (UUID, Int) -> Unit = { _, _ -> },
    private val onSessionUnmounted: (UUID) -> Unit = {},
    private val gravityScheduler: (Player, () -> Unit) -> (() -> Unit)? = { player, task ->
        val handle = player.scheduler.runAtFixedRate(plugin, { _ -> task() }, null, 1L, 1L)
        handle?.let { { it.cancel() } }
    },
    private val fallDamageApplier: (Player, Double, UiGravityPhysics.LandingModifier) -> Unit = ::applyBukkitFallDamage,
) : RenderBackend {

    private val metrics = DefaultTextMetricsProvider()
    private val states = ConcurrentHashMap<UUID, VisualState>()
    private val pendingSyncCleanups = ConcurrentHashMap<UUID, PendingSyncCleanup>()

    private data class ClippedPrimitive(
        val primitive: RenderPrimitive,
        val clip: Rect?,
    )

    private class PendingSyncCleanup(
        val player: Player,
        val savedLocation: Location,
        val savedSlot: Int,
        val savedHotbar: Array<ItemStack?>?,
        val carrierInstalled: Boolean,
        val backdropActive: Boolean,
        val droppedHotbarOnDeath: AtomicBoolean,
        val residualFallDistance: Float = 0f,
        val residualVelocityY: Double = 0.0,
        val ran: AtomicBoolean = AtomicBoolean(false),
    )

    private class VisualState(
        val player: Player,
        val playerId: UUID,
        val playerEntityId: Int,
        val cameraAnchor: FakeTextDisplay,
        val seatAnchor: FakeTextDisplay,
        val savedLocation: Location,
        val anchorLocation: Location,
        var verticalVelocity: Double,
        var accumulatedFallDistance: Double,
        @Volatile var cancelGravityTask: (() -> Unit)? = null,
        val savedSlot: Int,
        val savedHotbar: Array<ItemStack?>?,
        val carrierInstalled: Boolean,
        var backdropActive: Boolean,
        var droppedHotbarOnDeath: Boolean = false,
    ) {
        val entities = HashMap<String, FakeDisplay>()
        var previousEntries: Map<String, ClippedPrimitive> = emptyMap()
        var previousCursor: RenderPrimitive.Cursor? = null
    }

    override fun mount(session: UiSession) {
        val player = session.player()
        flushPendingSyncCleanup(player)

        val app = session.app()
        val savedLocation = player.location.clone()
        val eye = player.eyeLocation
        val world = eye.world

        val anchorLocation = Location(world, eye.x, eye.y, eye.z, 0f, 0f)
        val cameraAnchor = FakeTextDisplay(
            entityId = FakeDisplayEntityIds.next(),
            uuid = UUID.randomUUID(),
            x = eye.x,
            y = eye.y,
            z = eye.z,
            yaw = eye.yaw,
            pitch = eye.pitch,
        ).apply {
            text(Component.empty())
            backgroundColor = Color.fromARGB(0, 0, 0, 0)
            teleportDuration = 0
        }
        cameraAnchor.flush(player, transport)

        val seatAnchor = FakeTextDisplay(
            entityId = FakeDisplayEntityIds.next(),
            uuid = UUID.randomUUID(),
            x = savedLocation.x,
            y = savedLocation.y + SEAT_ANCHOR_Y_OFFSET,
            z = savedLocation.z,
            yaw = savedLocation.yaw,
            pitch = 0f,
        ).apply {
            text(Component.empty())
            backgroundColor = Color.fromARGB(0, 0, 0, 0)
            teleportDuration = 0
        }
        seatAnchor.flush(player, transport)

        val resetPitch = abs(eye.pitch) > PointerRotationTracker.PITCH_RESET_THRESHOLD_DEG
        if (resetPitch) {
            player.setRotation(eye.yaw, 0f)
        }

        transport.sendPassengers(player, seatAnchor.entityId, intArrayOf(player.entityId))
        transport.sendCamera(player, cameraAnchor.entityId)
        rotationTracker?.beginSession(
            playerId = player.uniqueId,
            sessionId = session.sessionId(),
            initialYaw = eye.yaw,
            initialPitch = if (resetPitch) 0f else eye.pitch,
            pitchResetRequested = resetPitch,
        )

        val installCarrier = app.input().hideFirstPersonHand() || app.input().dragUsesItemUsePacket()
        val savedSlot = player.inventory.heldItemSlot
        val savedHotbar = if (installCarrier) {
            Array(HOTBAR_SIZE) { slot -> player.inventory.getItem(slot)?.clone() }
        } else {
            null
        }
        if (installCarrier) {
            val carrier = CarrierItemFactory.createCarrierItem(0)
            for (slot in 0 until HOTBAR_SIZE) {
                player.inventory.setItem(slot, carrier.clone())
            }
        }

        val backdropEnabled = app.backdrop().enabled()
        if (backdropEnabled) {
            player.postEffects().add(BACKDROP_POST_EFFECT)
            player.postEffects().update()
        }

        val initialVerticalVelocity = min(0.0, player.velocity.y)
        val initialFallDistance = max(0.0, player.fallDistance.toDouble())
        val state = VisualState(
            player = player,
            playerId = player.uniqueId,
            playerEntityId = player.entityId,
            cameraAnchor = cameraAnchor,
            seatAnchor = seatAnchor,
            savedLocation = savedLocation,
            anchorLocation = anchorLocation,
            verticalVelocity = initialVerticalVelocity,
            accumulatedFallDistance = initialFallDistance,
            savedSlot = savedSlot,
            savedHotbar = savedHotbar,
            carrierInstalled = installCarrier,
            backdropActive = backdropEnabled,
        )
        states[session.sessionId()] = state
        state.cancelGravityTask = gravityScheduler(player) {
            tickGravity(session.sessionId())
        }
        onSessionMounted(player.uniqueId, savedSlot)
    }

    internal fun tickGravity(sessionId: UUID) {
        val state = states[sessionId] ?: return
        val player = state.player
        if (!player.isValid || player.isDead || player.isFlying || player.gameMode == GameMode.SPECTATOR || player.isInsideVehicle) {
            state.verticalVelocity = 0.0
            if (player.isFlying || player.gameMode == GameMode.SPECTATOR || player.isInsideVehicle) {
                state.accumulatedFallDistance = 0.0
            }
            return
        }
        val currentLocation = player.location
        val world = currentLocation.world ?: run {
            state.verticalVelocity = 0.0
            return
        }
        val currentBlock = currentLocation.block
        if (player.isInWater || UiGravityPhysics.resetsFallDistance(currentBlock.type) || hasActiveEffect(player, LEVITATION_EFFECT_KEY)) {
            state.verticalVelocity = 0.0
            state.accumulatedFallDistance = 0.0
            player.fallDistance = 0f
            return
        }
        if (player.isInLava || currentBlock.isLiquid) {
            state.verticalVelocity = 0.0
            state.accumulatedFallDistance *= 0.5
            player.fallDistance = state.accumulatedFallDistance.toFloat()
            return
        }

        val slowFalling = hasActiveEffect(player, SLOW_FALLING_EFFECT_KEY)
        if (slowFalling) {
            state.accumulatedFallDistance = 0.0
        }
        val prevY = currentLocation.y
        val step = UiGravityPhysics.stepVertical(
            x = currentLocation.x,
            y = prevY,
            z = currentLocation.z,
            velocityY = state.verticalVelocity,
            minWorldY = world.minHeight,
            slowFalling = slowFalling,
        ) { bx, by, bz ->
            UiGravityPhysics.bukkitFloorBoxes(world, bx, by, bz)
        }
        state.verticalVelocity = step.nextVelocityY

        if (step.moved) {
            if (!slowFalling && step.nextY < prevY) {
                state.accumulatedFallDistance += (prevY - step.nextY)
            }
            val nextSeatY = step.nextY + SEAT_ANCHOR_Y_OFFSET

            state.savedLocation.x = currentLocation.x
            state.savedLocation.y = step.nextY
            state.savedLocation.z = currentLocation.z

            // Send virtual seat -> Bukkit player teleport while keeping cameraAnchor fixed at
            // anchorLocation so screen-space ortho UI displays never drift vertically (entityPos - cameraPos == 0).
            transport.teleportEntity(
                player = player,
                entityId = state.seatAnchor.entityId,
                x = currentLocation.x,
                y = nextSeatY,
                z = currentLocation.z,
                yaw = state.seatAnchor.yaw,
                pitch = 0f,
                onGround = step.onGround,
            )
            player.teleport(currentLocation.clone().apply { y = step.nextY })

            if (step.onGround) {
                val fallDistance = state.accumulatedFallDistance
                state.accumulatedFallDistance = 0.0
                player.fallDistance = 0f
                if (!slowFalling && fallDistance > 0.0) {
                    val modifier = landingModifierAt(world, currentLocation.x, step.nextY, currentLocation.z)
                    fallDamageApplier(player, fallDistance, modifier)
                }
            } else {
                player.fallDistance = state.accumulatedFallDistance.toFloat()
            }
        } else if (step.onGround && state.accumulatedFallDistance > 0.0) {
            val fallDistance = state.accumulatedFallDistance
            state.accumulatedFallDistance = 0.0
            player.fallDistance = 0f
            if (!slowFalling) {
                val modifier = landingModifierAt(world, currentLocation.x, currentLocation.y, currentLocation.z)
                fallDamageApplier(player, fallDistance, modifier)
            }
        }
    }

    private fun landingModifierAt(world: World, x: Double, y: Double, z: Double): UiGravityPhysics.LandingModifier {
        val bx = floor(x).toInt()
        val by = floor(y - 0.2).toInt()
        val bz = floor(z).toInt()
        if (!world.isChunkLoaded(bx shr 4, bz shr 4)) {
            return UiGravityPhysics.LandingModifier(0.0, 1.0, UiGravityPhysics.FallDamageKind.FALL)
        }
        val block = world.getBlockAt(bx, by, bz)
        val speleothem = block.blockData as? Speleothem
        val isUpwardDripstoneTip = speleothem != null &&
            speleothem.verticalDirection == BlockFace.UP &&
            (speleothem.thickness == Speleothem.Thickness.TIP || speleothem.thickness == Speleothem.Thickness.TIP_MERGE)
        return UiGravityPhysics.landingModifierFor(block.type, isUpwardDripstoneTip)
    }

    private fun hasActiveEffect(player: Player, effectKey: Key): Boolean =
        player.activePotionEffects.any { it.type.key() == effectKey }

    override fun commit(session: UiSession, frame: RenderFrame) {
        val state = states[session.sessionId()] ?: return
        val player = session.player()

        // Collect clipped primitives
        val clipStack = ArrayDeque<Rect>()
        val currentEntries = LinkedHashMap<String, ClippedPrimitive>()
        var currentCursor: RenderPrimitive.Cursor? = null

        for (prim in frame.primitives()) {
            when (prim) {
                is RenderPrimitive.ClipPush -> clipStack.addLast(prim.bounds())
                is RenderPrimitive.ClipPop -> if (clipStack.isNotEmpty()) clipStack.removeLast()
                is RenderPrimitive.Cursor -> currentCursor = prim
                is RenderPrimitive.Backdrop -> Unit
                else -> {
                    val id = primitiveId(prim) ?: continue
                    val activeClip = clipStack.lastOrNull()
                    if (activeClip != null && isFullyClippedOut(prim, activeClip)) {
                        continue
                    }
                    currentEntries[id] = ClippedPrimitive(prim, activeClip)
                }
            }
        }

        val removedEntityIds = ArrayList<Int>()
        val touchedEntities = LinkedHashSet<FakeDisplay>()

        // Remove despawned or clipped-out entities
        for (oldId in state.previousEntries.keys) {
            if (!currentEntries.containsKey(oldId)) {
                removeEntity(state, oldId, removedEntityIds)
                removeEntity(state, "$oldId$OUTLINE_SUFFIX", removedEntityIds)
            }
        }

        // Upsert added or changed entities
        for ((id, curr) in currentEntries) {
            val prev = state.previousEntries[id]
            if (prev == null || prev != curr) {
                upsertPrimitive(state, frame.viewport(), id, curr.primitive, curr.clip, removedEntityIds, touchedEntities)
            }
        }
        state.previousEntries = currentEntries

        // Upsert cursor
        if (currentCursor != null && currentCursor != state.previousCursor) {
            upsertCursor(state, frame.viewport(), currentCursor, removedEntityIds, touchedEntities)
            state.previousCursor = currentCursor
        } else if (currentCursor == null && state.previousCursor != null) {
            removeEntity(state, CURSOR_ENTITY_ID, removedEntityIds)
            state.previousCursor = null
        }

        if (removedEntityIds.isNotEmpty()) {
            transport.destroyEntities(player, removedEntityIds.toIntArray())
        }
        for (entity in touchedEntities) {
            entity.flush(player, transport)
        }
    }

    fun prepareDeathClose(player: Player, event: PlayerDeathEvent) {
        val state = states.values.firstOrNull { it.playerId == player.uniqueId }
        if (state != null) {
            if (applyDeathHotbarRestoration(state.savedHotbar, state.carrierInstalled, state.droppedHotbarOnDeath, event)) {
                state.droppedHotbarOnDeath = true
            }
            return
        }
        val pending = pendingSyncCleanups[player.uniqueId] ?: return
        if (applyDeathHotbarRestoration(pending.savedHotbar, pending.carrierInstalled, pending.droppedHotbarOnDeath.get(), event)) {
            pending.droppedHotbarOnDeath.set(true)
        }
    }

    private fun applyDeathHotbarRestoration(
        savedHotbar: Array<ItemStack?>?,
        carrierInstalled: Boolean,
        alreadyDropped: Boolean,
        event: PlayerDeathEvent,
    ): Boolean {
        if (alreadyDropped || !carrierInstalled || savedHotbar == null || event.keepInventory) return false
        event.drops.removeIf { CarrierItemFactory.isCarrierItem(it) }
        for (item in savedHotbar) {
            if (item != null && !item.type.isAir) {
                event.drops.add(item.clone())
            }
        }
        return true
    }

    override fun unmount(session: UiSession) {
        val state = states.remove(session.sessionId()) ?: return
        state.cancelGravityTask?.invoke()
        state.cancelGravityTask = null
        val player = session.player()

        onSessionUnmounted(player.uniqueId)
        rotationTracker?.remove(player.uniqueId)

        val destroyIds = ArrayList<Int>(state.entities.size + 2)
        for (entity in state.entities.values) {
            if (entity.isSpawned) {
                destroyIds.add(entity.entityId)
            }
            entity.markRemoved()
        }
        state.entities.clear()

        if (state.cameraAnchor.isSpawned) {
            destroyIds.add(state.cameraAnchor.entityId)
        }
        state.cameraAnchor.markRemoved()

        if (state.seatAnchor.isSpawned) {
            destroyIds.add(state.seatAnchor.entityId)
        }
        state.seatAnchor.markRemoved()

        transport.sendPassengers(player, state.seatAnchor.entityId, IntArray(0))
        transport.sendCamera(player, state.playerEntityId)
        if (destroyIds.isNotEmpty()) {
            transport.destroyEntities(player, destroyIds.toIntArray())
        }

        val cleanup = PendingSyncCleanup(
            player = player,
            savedLocation = state.savedLocation,
            savedSlot = state.savedSlot,
            savedHotbar = state.savedHotbar,
            carrierInstalled = state.carrierInstalled,
            backdropActive = state.backdropActive,
            droppedHotbarOnDeath = AtomicBoolean(state.droppedHotbarOnDeath),
            residualFallDistance = state.accumulatedFallDistance.toFloat(),
            residualVelocityY = state.verticalVelocity,
        )
        pendingSyncCleanups[player.uniqueId] = cleanup
        session.runSync {
            executeSyncCleanup(player.uniqueId, cleanup)
        }
    }

    fun flushPendingSyncCleanup(player: Player) {
        val cleanup = pendingSyncCleanups[player.uniqueId] ?: return
        executeSyncCleanup(player.uniqueId, cleanup)
    }

    fun flushAllPendingSyncCleanups() {
        for ((playerId, cleanup) in pendingSyncCleanups.entries.toList()) {
            executeSyncCleanup(playerId, cleanup)
        }
    }

    fun clearStaleBackdrop(player: Player) {
        val effects = player.postEffects()
        if (effects.remove(BACKDROP_POST_EFFECT)) {
            effects.update()
        }
    }

    private fun executeSyncCleanup(playerId: UUID, cleanup: PendingSyncCleanup) {
        if (!cleanup.ran.compareAndSet(false, true)) return
        pendingSyncCleanups.remove(playerId, cleanup)

        val player = cleanup.player

        if (player.isValid || player.isDead) {
            if (cleanup.carrierInstalled && cleanup.savedHotbar != null) {
                if (cleanup.droppedHotbarOnDeath.get()) {
                    for (slot in 0 until HOTBAR_SIZE) {
                        player.inventory.setItem(slot, null)
                    }
                } else {
                    for (slot in 0 until HOTBAR_SIZE) {
                        player.inventory.setItem(slot, cleanup.savedHotbar[slot])
                    }
                }
            }
            player.inventory.heldItemSlot = cleanup.savedSlot
            if (cleanup.backdropActive) {
                player.postEffects().remove(BACKDROP_POST_EFFECT)
                player.postEffects().update()
            }
            if (player.isValid) {
                player.setRotation(cleanup.savedLocation.yaw, cleanup.savedLocation.pitch)
                if (cleanup.residualFallDistance > 0f) {
                    player.fallDistance = cleanup.residualFallDistance
                }
                if (cleanup.residualVelocityY < 0.0) {
                    player.velocity = Vector(0.0, cleanup.residualVelocityY, 0.0)
                }
            }
        }
    }

    override fun textMetrics(): TextMetricsProvider = metrics

    private fun upsertPrimitive(
        state: VisualState,
        viewport: Viewport,
        id: String,
        prim: RenderPrimitive,
        clip: Rect?,
        removedEntityIds: MutableList<Int>,
        touchedEntities: MutableSet<FakeDisplay>,
    ) {
        val clipMinYNorm = if (clip != null) (clip.y() / viewport.logicalHeight()).coerceIn(0f, 1f) else 0f
        val clipMaxYNorm = if (clip != null) (clip.bottom() / viewport.logicalHeight()).coerceIn(0f, 1f) else 1f
        val clipEnabled = clip != null

        when (prim) {
            is RenderPrimitive.RoundedRect -> {
                val visibleBounds = clip?.let { prim.bounds().intersect(it) } ?: prim.bounds()
                if (visibleBounds.size().isEmpty()) {
                    removeEntity(state, id, removedEntityIds)
                    return
                }

                val hasFill = prim.fillColor().a() * prim.opacity() > 0.001f
                val hasBorder = prim.border().width() > 0f && prim.border().color().a() * prim.opacity() > 0.001f
                val hasShadowGlow = prim.shadow().color().a() * prim.opacity() > 0.001f && prim.shadow().blurRadius() > 0f
                val orthoZ = ViewportProjection.orthoZFor(prim.zOrder(), Painter.OVERLAY_Z_BASE)

                if (!hasFill && !hasBorder) {
                    if (hasShadowGlow) {
                        val center = visibleBounds.center()
                        val trans = ViewportProjection.toOrthoTranslation(viewport, center.x(), center.y(), orthoZ)
                        val isoSize = ViewportProjection.toOrthoSize(viewport, visibleBounds.width(), visibleBounds.height())
                        val entity = ensureItemDisplay(state, id, removedEntityIds, touchedEntities)
                        entity.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.GUI
                        entity.brightness = Display.Brightness(encodeAlpha4(prim.shadow().color().a() * prim.opacity()), 15)
                        entity.setPacketItemStack(CarrierItemFactory.createSdfGlowPacketItem(prim.shadow().color()))
                        entity.transformation = Transformation(trans, Quaternionf(), Vector3f(isoSize.x, isoSize.y, 0.2f), Quaternionf(ITEM_ORTHO_RIGHT_ROT))
                    } else {
                        removeEntity(state, id, removedEntityIds)
                    }
                    return
                }

                val center = visibleBounds.center()
                val trans = ViewportProjection.toOrthoTranslation(viewport, center.x(), center.y(), orthoZ)
                val isoSize = ViewportProjection.toOrthoSize(viewport, visibleBounds.width(), visibleBounds.height())
                val rotZ = Math.toRadians(-prim.transform().rotationDegrees().toDouble()).toFloat()
                val sx = isoSize.x * prim.transform().scale().x()
                val sy = isoSize.y * prim.transform().scale().y()
                val avgRadius = max(
                    max(prim.radius().topLeft(), prim.radius().topRight()),
                    max(prim.radius().bottomLeft(), prim.radius().bottomRight()),
                )

                val entity = ensureItemDisplay(state, id, removedEntityIds, touchedEntities)
                entity.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.GUI
                entity.brightness = Display.Brightness(
                    encodeAlpha4(prim.fillColor().a() * prim.opacity()),
                    encodeRadius4(avgRadius, visibleBounds.width(), visibleBounds.height(), isDot = false),
                )
                entity.setPacketItemStack(
                    CarrierItemFactory.createSdfQuadPacketItem(
                        fill = prim.fillColor(),
                        border = prim.border(),
                        radius = prim.radius(),
                        opacity = prim.opacity(),
                        clipMinYNorm = clipMinYNorm,
                        clipMaxYNorm = clipMaxYNorm,
                        clipEnabled = clipEnabled,
                        isDot = false,
                    ),
                )
                entity.transformation = Transformation(trans, Quaternionf().rotateZ(rotZ), Vector3f(sx, sy, 0.2f), Quaternionf(ITEM_ORTHO_RIGHT_ROT))
            }

            is RenderPrimitive.Dot -> {
                val diameter = prim.radius() * 2f
                val orthoZ = ViewportProjection.orthoZFor(prim.zOrder(), Painter.OVERLAY_Z_BASE)
                val trans = ViewportProjection.toOrthoTranslation(viewport, prim.center().x(), prim.center().y(), orthoZ)
                val isoSize = ViewportProjection.toOrthoSize(viewport, diameter, diameter)

                val entity = ensureItemDisplay(state, id, removedEntityIds, touchedEntities)
                entity.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.GUI
                entity.brightness = Display.Brightness(encodeAlpha4(prim.color().a()), 15)
                entity.setPacketItemStack(
                    CarrierItemFactory.createSdfQuadPacketItem(
                        fill = prim.color(),
                        border = Border.NONE,
                        radius = CornerRadius.all(prim.radius()),
                        opacity = 1f,
                        clipMinYNorm = clipMinYNorm,
                        clipMaxYNorm = clipMaxYNorm,
                        clipEnabled = clipEnabled,
                        isDot = true,
                    ),
                )
                entity.transformation = Transformation(trans, Quaternionf(), Vector3f(isoSize.x, isoSize.y, 0.2f), Quaternionf(ITEM_ORTHO_RIGHT_ROT))
            }

            is RenderPrimitive.Line -> {
                val orthoZ = ViewportProjection.orthoZFor(prim.zOrder(), Painter.OVERLAY_Z_BASE)
                val geom = ViewportProjection.orthoLineGeometry(viewport, prim.from(), prim.to(), prim.thickness(), orthoZ)

                val entity = ensureItemDisplay(state, id, removedEntityIds, touchedEntities)
                entity.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.GUI
                entity.brightness = Display.Brightness(encodeAlpha4(prim.color().a()), 0)
                entity.setPacketItemStack(
                    CarrierItemFactory.createSdfQuadPacketItem(
                        fill = prim.color(),
                        border = Border.NONE,
                        radius = CornerRadius.ZERO,
                        opacity = 1f,
                        clipMinYNorm = clipMinYNorm,
                        clipMaxYNorm = clipMaxYNorm,
                        clipEnabled = clipEnabled,
                        isDot = false,
                    ),
                )
                entity.transformation = Transformation(
                    geom.translation,
                    Quaternionf().rotateZ(geom.angleRad),
                    Vector3f(max(0.001f, geom.lengthIso), max(0.001f, geom.thicknessIso), 0.2f),
                    Quaternionf(ITEM_ORTHO_RIGHT_ROT),
                )
            }

            is RenderPrimitive.Text -> {
                val b = prim.bounds()
                val orthoZ = ViewportProjection.orthoZFor(prim.zOrder(), Painter.OVERLAY_Z_BASE)
                val trans = ViewportProjection.toOrthoTranslation(viewport, b.center().x(), b.bottom(), orthoZ)
                val targetCharIsoH = prim.fontSize() / (viewport.logicalHeight() * 0.5f)
                val textScale = max(0.01f, targetCharIsoH / 0.225f)
                val isoW = b.width() / (viewport.logicalHeight() * 0.5f)
                val lineWidthPx = max(1, ceil(isoW.toDouble() / textScale.toDouble() * 40.0).toInt())
                val alphaByte = (prim.opacity().coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)

                val entity = ensureTextDisplay(state, id, removedEntityIds, touchedEntities)
                entity.text(prim.content())
                entity.lineWidth = lineWidthPx
                entity.backgroundColor = Color.fromARGB(0, 0, 0, 0)
                entity.isShadowed = false
                entity.isSeeThrough = false
                entity.textOpacity = if (alphaByte < 4) 0 else alphaByte.toByte()
                entity.alignment = when (prim.align()) {
                    TextAlign.LEFT -> TextDisplay.TextAlignment.LEFT
                    TextAlign.CENTER -> TextDisplay.TextAlignment.CENTER
                    TextAlign.RIGHT -> TextDisplay.TextAlignment.RIGHT
                }
                entity.transformation = Transformation(trans, Quaternionf(), Vector3f(textScale, textScale, 1f), Quaternionf())
            }

            is RenderPrimitive.Item -> {
                val center = prim.bounds().center()
                val orthoZ = ViewportProjection.orthoZFor(prim.zOrder(), Painter.OVERLAY_Z_BASE)
                val trans = ViewportProjection.toOrthoTranslation(viewport, center.x(), center.y(), orthoZ)
                val isoSize = ViewportProjection.toOrthoSize(viewport, prim.bounds().width(), prim.bounds().height())
                val size = min(isoSize.x, isoSize.y)

                val entity = ensureItemDisplay(state, id, removedEntityIds, touchedEntities)
                entity.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.GUI
                entity.setItemStack(prim.item())
                entity.transformation = Transformation(trans, Quaternionf(), Vector3f(size, size, 0.05f), Quaternionf(ITEM_ORTHO_RIGHT_ROT))
            }

            is RenderPrimitive.Texture -> {
                val center = prim.bounds().center()
                val orthoZ = ViewportProjection.orthoZFor(prim.zOrder(), Painter.OVERLAY_Z_BASE)
                val trans = ViewportProjection.toOrthoTranslation(viewport, center.x(), center.y(), orthoZ)
                val isoSize = ViewportProjection.toOrthoSize(viewport, prim.bounds().width(), prim.bounds().height())

                val entity = ensureItemDisplay(state, id, removedEntityIds, touchedEntities)
                entity.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.GUI
                entity.setPacketItemStack(CarrierItemFactory.createTexturePacketItem(prim.texture(), prim.tint()))
                entity.transformation = Transformation(trans, Quaternionf(), Vector3f(isoSize.x, isoSize.y, 0.05f), Quaternionf(ITEM_ORTHO_RIGHT_ROT))
            }

            is RenderPrimitive.Model3DPart -> {
                val vb = prim.viewportBounds()
                val isoSize = ViewportProjection.toOrthoSize(viewport, vb.width(), vb.height())
                val baseScale = min(isoSize.x, isoSize.y) * 0.55f
                val offsetScale = min(isoSize.x, isoSize.y) * 0.345f

                val t = prim.transform().translation()
                val s = prim.transform().scale()
                val rot = prim.transform().rotationDegrees()
                val baseTrans = ViewportProjection.toOrthoTranslation(viewport, vb.center().x(), vb.center().y(), ViewportProjection.ORTHO_Z_MODEL3D)
                val partTrans = Vector3f(
                    baseTrans.x + t.x() * offsetScale,
                    baseTrans.y + t.y() * offsetScale,
                    baseTrans.z + t.z() * offsetScale,
                )
                val partQuat = Quaternionf()
                    .rotateY(Math.toRadians(rot.y().toDouble()).toFloat())
                    .rotateX(Math.toRadians(rot.x().toDouble()).toFloat())
                    .rotateZ(Math.toRadians(rot.z().toDouble()).toFloat())

                val entity = ensureItemDisplay(state, id, removedEntityIds, touchedEntities)
                entity.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.FIXED
                val modelBukkitItem = prim.item()
                if (modelBukkitItem != null) {
                    entity.setItemStack(modelBukkitItem)
                } else {
                    entity.setPacketItemStack(CarrierItemFactory.createModelPacketItem(prim.modelKey()))
                }
                entity.transformation = Transformation(
                    partTrans,
                    partQuat,
                    Vector3f(baseScale * s.x(), baseScale * s.y(), baseScale * s.z()),
                    Quaternionf(),
                )
                entity.isGlowing = false

                val outlineId = "$id$OUTLINE_SUFFIX"
                if (prim.outline().enabled()) {
                    val outlineEntity = ensureItemDisplay(state, outlineId, removedEntityIds, touchedEntities)
                    val c = prim.outline().color()
                    val encoded = ShaderCodec.encodeOutlineRgb332(c.r(), c.g(), c.b())
                    val expand = 1.07f + (prim.outline().thickness().coerceIn(0.5f, 8f) - 2f) * 0.015f
                    val outlineBaseTrans = ViewportProjection.toOrthoTranslation(
                        viewport,
                        vb.center().x(),
                        vb.center().y(),
                        ViewportProjection.ORTHO_Z_MODEL3D_OUTLINE,
                    )
                    val outlineTrans = Vector3f(
                        outlineBaseTrans.x + t.x() * offsetScale,
                        outlineBaseTrans.y + t.y() * offsetScale,
                        outlineBaseTrans.z - ViewportProjection.ORTHO_SENTINEL_Z + ViewportProjection.ORTHO_OUTLINE_SENTINEL_Z + t.z() * offsetScale,
                    )
                    outlineEntity.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.FIXED
                    outlineEntity.brightness = Display.Brightness(encoded.blockLight, encoded.skyLight)
                    if (modelBukkitItem != null) {
                        outlineEntity.setItemStack(modelBukkitItem)
                    } else {
                        outlineEntity.setPacketItemStack(CarrierItemFactory.createModelPacketItem(prim.modelKey()))
                    }
                    outlineEntity.transformation = Transformation(
                        outlineTrans,
                        partQuat,
                        Vector3f(baseScale * s.x() * expand, baseScale * s.y() * expand, baseScale * s.z() * expand),
                        Quaternionf(),
                    )
                } else {
                    removeEntity(state, outlineId, removedEntityIds)
                }
            }

            else -> Unit
        }
    }

    private fun upsertCursor(
        state: VisualState,
        viewport: Viewport,
        cursor: RenderPrimitive.Cursor,
        removedEntityIds: MutableList<Int>,
        touchedEntities: MutableSet<FakeDisplay>,
    ) {
        val cx = cursor.position().x() + cursor.size() * 0.5f - cursor.hotspot().x()
        val cy = cursor.position().y() + cursor.size() * 0.5f - cursor.hotspot().y()
        val trans = ViewportProjection.toOrthoTranslation(viewport, cx, cy, ViewportProjection.ORTHO_Z_CURSOR)
        val isoSize = ViewportProjection.toOrthoSize(viewport, cursor.size(), cursor.size())

        val entity = ensureItemDisplay(state, CURSOR_ENTITY_ID, removedEntityIds, touchedEntities)
        entity.itemDisplayTransform = ItemDisplay.ItemDisplayTransform.GUI
        entity.setPacketItemStack(CarrierItemFactory.createCursorPacketItem(cursor.modelKey()))
        entity.transformation = Transformation(trans, Quaternionf(), Vector3f(isoSize.x, isoSize.y, 0.05f), Quaternionf(ITEM_ORTHO_RIGHT_ROT))
    }

    private fun ensureItemDisplay(
        state: VisualState,
        id: String,
        removedEntityIds: MutableList<Int>,
        touchedEntities: MutableSet<FakeDisplay>,
    ): FakeItemDisplay {
        val existing = state.entities[id] as? FakeItemDisplay
        if (existing != null && existing.isValid) {
            existing.interpolationDuration = 1
            existing.interpolationDelay = 0
            touchedEntities.add(existing)
            return existing
        }
        removeEntity(state, id, removedEntityIds)
        val anchor = state.anchorLocation
        val created = FakeItemDisplay(
            entityId = FakeDisplayEntityIds.next(),
            uuid = UUID.randomUUID(),
            x = anchor.x,
            y = anchor.y,
            z = anchor.z,
        )
        configureDisplay(created)
        state.entities[id] = created
        touchedEntities.add(created)
        return created
    }

    private fun ensureTextDisplay(
        state: VisualState,
        id: String,
        removedEntityIds: MutableList<Int>,
        touchedEntities: MutableSet<FakeDisplay>,
    ): FakeTextDisplay {
        val existing = state.entities[id] as? FakeTextDisplay
        if (existing != null && existing.isValid) {
            existing.interpolationDuration = 1
            existing.interpolationDelay = 0
            touchedEntities.add(existing)
            return existing
        }
        removeEntity(state, id, removedEntityIds)
        val anchor = state.anchorLocation
        val created = FakeTextDisplay(
            entityId = FakeDisplayEntityIds.next(),
            uuid = UUID.randomUUID(),
            x = anchor.x,
            y = anchor.y,
            z = anchor.z,
        )
        configureDisplay(created)
        state.entities[id] = created
        touchedEntities.add(created)
        return created
    }

    private fun removeEntity(state: VisualState, id: String, removedEntityIds: MutableList<Int>) {
        val removed = state.entities.remove(id) ?: return
        if (removed.isSpawned) {
            removedEntityIds.add(removed.entityId)
        }
        removed.markRemoved()
    }

    private fun configureDisplay(display: FakeDisplay) {
        display.billboard = Display.Billboard.FIXED
        display.brightness = Display.Brightness(15, 15)
        display.interpolationDuration = 0
        display.interpolationDelay = 0
        display.teleportDuration = 0
        display.displayWidth = 0f
        display.displayHeight = 0f
        display.viewRange = 10f
    }

    private fun encodeAlpha4(alpha: Float): Int {
        val clamped = alpha.coerceIn(0f, 1f)
        if (clamped <= 0.001f) return 0
        return (clamped * 15f).roundToInt().coerceIn(1, 15)
    }

    private fun encodeRadius4(radiusPx: Float, widthPx: Float, heightPx: Float, isDot: Boolean): Int {
        if (isDot) return 15
        val minHalf = min(widthPx, heightPx) * 0.5f
        if (minHalf > 0f && radiusPx >= minHalf * 0.95f) return 15
        return (radiusPx / 2f).roundToInt().coerceIn(0, 14)
    }

    private fun isFullyClippedOut(prim: RenderPrimitive, clip: Rect): Boolean {
        return when (prim) {
            is RenderPrimitive.RoundedRect -> prim.bounds().intersect(clip).size().isEmpty()
            is RenderPrimitive.Texture -> prim.bounds().intersect(clip).size().isEmpty()
            is RenderPrimitive.Text -> {
                val b = prim.bounds()
                b.y() < clip.y() - 2f || b.bottom() > clip.bottom() + 2f || b.intersect(clip).size().isEmpty()
            }
            is RenderPrimitive.Item -> {
                val b = prim.bounds()
                b.y() < clip.y() - 2f || b.bottom() > clip.bottom() + 2f || b.intersect(clip).size().isEmpty()
            }
            else -> false
        }
    }

    private fun primitiveId(prim: RenderPrimitive): String? = when (prim) {
        is RenderPrimitive.RoundedRect -> prim.nodeId()
        is RenderPrimitive.Text -> prim.nodeId()
        is RenderPrimitive.Item -> prim.nodeId()
        is RenderPrimitive.Texture -> prim.nodeId()
        is RenderPrimitive.Model3DPart -> "${prim.nodeId()}#${prim.partId()}"
        is RenderPrimitive.Line -> prim.nodeId()
        is RenderPrimitive.Dot -> prim.nodeId()
        else -> null
    }

    companion object {
        val BACKDROP_POST_EFFECT: Key = Key.key("velia", "backdrop_blur")
        internal const val SEAT_ANCHOR_Y_OFFSET: Double = 0.6
        private val LEVITATION_EFFECT_KEY: Key = Key.key("minecraft", "levitation")
        private val SLOW_FALLING_EFFECT_KEY: Key = Key.key("minecraft", "slow_falling")
        private const val HOTBAR_SIZE = 9
        private const val CURSOR_ENTITY_ID = "__cursor__"
        private const val OUTLINE_SUFFIX = ":outline"
        private val ITEM_ORTHO_RIGHT_ROT: Quaternionf = Quaternionf().rotateY(Math.PI.toFloat())

        @Suppress("DEPRECATION")
        private fun applyBukkitFallDamage(
            player: Player,
            fallDistance: Double,
            landing: UiGravityPhysics.LandingModifier,
        ) {
            if (fallDistance <= 0.0 || (Bukkit.getServer() as Any?) == null || player.isInvulnerable) return
            val mode = player.gameMode
            if (mode != GameMode.SURVIVAL && mode != GameMode.ADVENTURE) return
            if (player.world.getGameRuleValue(GameRules.FALL_DAMAGE) == false) return

            val safeFall = player.getAttribute(Attribute.SAFE_FALL_DISTANCE)?.value
                ?: UiGravityPhysics.DEFAULT_SAFE_FALL_DISTANCE
            val fallMultiplier = player.getAttribute(Attribute.FALL_DAMAGE_MULTIPLIER)?.value
                ?: UiGravityPhysics.DEFAULT_FALL_DAMAGE_MULTIPLIER
            val damage = UiGravityPhysics.calculateFallDamage(
                fallDistance = fallDistance,
                safeFallDistance = safeFall,
                fallDamageMultiplier = fallMultiplier,
                landing = landing,
            )
            if (damage <= 0.0) return

            val damageType = when (landing.kind) {
                UiGravityPhysics.FallDamageKind.STALAGMITE -> DamageType.STALAGMITE
                UiGravityPhysics.FallDamageKind.FALL -> DamageType.FALL
            }
            player.damage(damage, DamageSource.builder(damageType).build())
        }
    }
}
