package io.github.bindglam.velia.minecraft

import com.github.retrooper.packetevents.protocol.entity.data.EntityData
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes
import com.github.retrooper.packetevents.protocol.entity.type.EntityType
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes
import com.github.retrooper.packetevents.util.Quaternion4f
import io.github.retrooper.packetevents.util.SpigotConversionUtil
import net.kyori.adventure.text.Component
import org.bukkit.Color
import org.bukkit.entity.Display
import org.bukkit.entity.ItemDisplay
import org.bukkit.entity.Player
import org.bukkit.entity.TextDisplay
import org.bukkit.inventory.ItemStack
import org.bukkit.util.Transformation
import org.joml.Quaternionf
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger
import com.github.retrooper.packetevents.protocol.item.ItemStack as PacketItemStack
import com.github.retrooper.packetevents.util.Vector3f as PacketVector3f
import org.joml.Vector3f as JomlVector3f

object FakeDisplayEntityIds {
    private const val INITIAL_ID = 1_000_000_000
    private const val MAX_ID = 1_999_999_999
    private val counter = AtomicInteger(INITIAL_ID)

    fun next(): Int = counter.getAndUpdate { current ->
        if (current >= MAX_ID) INITIAL_ID else current + 1
    }
}

sealed class FakeDisplay(
    val entityId: Int,
    val uuid: UUID,
    val entityType: EntityType,
    val x: Double,
    val y: Double,
    val z: Double,
    val yaw: Float = 0f,
    val pitch: Float = 0f,
) {
    var isSpawned: Boolean = false
        private set

    var isValid: Boolean = true
        private set

    private var dirtyBits: Int = 0

    private var _translation = JomlVector3f(0f, 0f, 0f)
    private var _scale = JomlVector3f(1f, 1f, 1f)
    private var _leftRotation = Quaternionf(0f, 0f, 0f, 1f)
    private var _rightRotation = Quaternionf(0f, 0f, 0f, 1f)

    var isGlowing: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                dirtyBits = dirtyBits or DIRTY_SHARED_FLAGS
            }
        }

    var interpolationDelay: Int = 0
        set(value) {
            field = value
            // MC clients restart transformation interpolation only when index 8 is resent explicitly.
            dirtyBits = dirtyBits or DIRTY_INTERPOLATION_DELAY
        }

    var interpolationDuration: Int = 0
        set(value) {
            if (field != value) {
                field = value
                dirtyBits = dirtyBits or DIRTY_INTERPOLATION_DURATION
            }
        }

    var teleportDuration: Int = 0
        set(value) {
            if (field != value) {
                field = value
                dirtyBits = dirtyBits or DIRTY_TELEPORT_DURATION
            }
        }

    var transformation: Transformation
        get() = Transformation(
            JomlVector3f(_translation),
            Quaternionf(_leftRotation),
            JomlVector3f(_scale),
            Quaternionf(_rightRotation),
        )
        set(value) {
            var transformChanged = false
            val nextTranslation = value.translation
            if (!sameVec(_translation, nextTranslation)) {
                _translation.set(nextTranslation)
                dirtyBits = dirtyBits or DIRTY_TRANSLATION
                transformChanged = true
            }
            val nextScale = value.scale
            if (!sameVec(_scale, nextScale)) {
                _scale.set(nextScale)
                dirtyBits = dirtyBits or DIRTY_SCALE
                transformChanged = true
            }
            val nextLeftRot = value.leftRotation
            if (!sameQuat(_leftRotation, nextLeftRot)) {
                _leftRotation.set(nextLeftRot)
                dirtyBits = dirtyBits or DIRTY_LEFT_ROTATION
                transformChanged = true
            }
            val nextRightRot = value.rightRotation
            if (!sameQuat(_rightRotation, nextRightRot)) {
                _rightRotation.set(nextRightRot)
                dirtyBits = dirtyBits or DIRTY_RIGHT_ROTATION
                transformChanged = true
            }
            if (transformChanged && isSpawned && interpolationDuration > 0) {
                dirtyBits = dirtyBits or DIRTY_INTERPOLATION_DELAY
            }
        }

    var billboard: Display.Billboard = Display.Billboard.FIXED
        set(value) {
            if (field != value) {
                field = value
                dirtyBits = dirtyBits or DIRTY_BILLBOARD
            }
        }

    var brightness: Display.Brightness? = null
        set(value) {
            if (!sameBrightness(field, value)) {
                field = value
                dirtyBits = dirtyBits or DIRTY_BRIGHTNESS
            }
        }

    var viewRange: Float = 1f
        set(value) {
            if (field != value) {
                field = value
                dirtyBits = dirtyBits or DIRTY_VIEW_RANGE
            }
        }

    var displayWidth: Float = 0f
        set(value) {
            if (field != value) {
                field = value
                dirtyBits = dirtyBits or DIRTY_WIDTH
            }
        }

    var displayHeight: Float = 0f
        set(value) {
            if (field != value) {
                field = value
                dirtyBits = dirtyBits or DIRTY_HEIGHT
            }
        }

    fun markRemoved() {
        isValid = false
    }

    fun flush(player: Player, transport: PacketDisplayTransport) {
        if (!isValid) return
        if (!isSpawned) {
            transport.spawnEntity(player, entityId, uuid, entityType, x, y, z, yaw, pitch)
            isSpawned = true
        }

        val data = ArrayList<EntityData<*>>(16)
        val bits = dirtyBits
        if (bits != 0) {
            if ((bits and DIRTY_SHARED_FLAGS) != 0) {
                val flags: Byte = if (isGlowing) FLAG_GLOWING else 0
                data.add(EntityData(IDX_SHARED_FLAGS, EntityDataTypes.BYTE, flags))
            }
            if ((bits and DIRTY_INTERPOLATION_DELAY) != 0) {
                data.add(EntityData(IDX_INTERPOLATION_DELAY, EntityDataTypes.INT, interpolationDelay))
            }
            if ((bits and DIRTY_INTERPOLATION_DURATION) != 0) {
                data.add(EntityData(IDX_INTERPOLATION_DURATION, EntityDataTypes.INT, interpolationDuration))
            }
            if ((bits and DIRTY_TELEPORT_DURATION) != 0) {
                data.add(EntityData(IDX_TELEPORT_DURATION, EntityDataTypes.INT, teleportDuration))
            }
            if ((bits and DIRTY_TRANSLATION) != 0) {
                data.add(
                    EntityData(
                        IDX_TRANSLATION,
                        EntityDataTypes.VECTOR3F,
                        PacketVector3f(_translation.x, _translation.y, _translation.z),
                    ),
                )
            }
            if ((bits and DIRTY_SCALE) != 0) {
                data.add(
                    EntityData(
                        IDX_SCALE,
                        EntityDataTypes.VECTOR3F,
                        PacketVector3f(_scale.x, _scale.y, _scale.z),
                    ),
                )
            }
            if ((bits and DIRTY_LEFT_ROTATION) != 0) {
                data.add(
                    EntityData(
                        IDX_LEFT_ROTATION,
                        EntityDataTypes.QUATERNION,
                        Quaternion4f(_leftRotation.x, _leftRotation.y, _leftRotation.z, _leftRotation.w),
                    ),
                )
            }
            if ((bits and DIRTY_RIGHT_ROTATION) != 0) {
                data.add(
                    EntityData(
                        IDX_RIGHT_ROTATION,
                        EntityDataTypes.QUATERNION,
                        Quaternion4f(_rightRotation.x, _rightRotation.y, _rightRotation.z, _rightRotation.w),
                    ),
                )
            }
            if ((bits and DIRTY_BILLBOARD) != 0) {
                data.add(EntityData(IDX_BILLBOARD, EntityDataTypes.BYTE, billboardByte(billboard)))
            }
            if ((bits and DIRTY_BRIGHTNESS) != 0) {
                val packed = brightness?.let { (it.blockLight shl 4) or (it.skyLight shl 20) } ?: -1
                data.add(EntityData(IDX_BRIGHTNESS, EntityDataTypes.INT, packed))
            }
            if ((bits and DIRTY_VIEW_RANGE) != 0) {
                data.add(EntityData(IDX_VIEW_RANGE, EntityDataTypes.FLOAT, viewRange))
            }
            if ((bits and DIRTY_WIDTH) != 0) {
                data.add(EntityData(IDX_WIDTH, EntityDataTypes.FLOAT, displayWidth))
            }
            if ((bits and DIRTY_HEIGHT) != 0) {
                data.add(EntityData(IDX_HEIGHT, EntityDataTypes.FLOAT, displayHeight))
            }
            dirtyBits = 0
        }

        appendSubclassDirtyMetadata(data)

        if (data.isNotEmpty()) {
            transport.sendMetadata(player, entityId, data)
        }
    }

    protected abstract fun appendSubclassDirtyMetadata(data: MutableList<EntityData<*>>)

    private fun sameVec(a: JomlVector3f, b: JomlVector3f): Boolean =
        a.x == b.x && a.y == b.y && a.z == b.z

    private fun sameQuat(a: Quaternionf, b: Quaternionf): Boolean =
        a.x == b.x && a.y == b.y && a.z == b.z && a.w == b.w

    private fun sameBrightness(a: Display.Brightness?, b: Display.Brightness?): Boolean {
        if (a === b) return true
        if (a == null || b == null) return false
        return a.blockLight == b.blockLight && a.skyLight == b.skyLight
    }

    private fun billboardByte(billboard: Display.Billboard): Byte = when (billboard) {
        Display.Billboard.FIXED -> 0
        Display.Billboard.VERTICAL -> 1
        Display.Billboard.HORIZONTAL -> 2
        Display.Billboard.CENTER -> 3
    }

    companion object {
        private const val IDX_SHARED_FLAGS = 0
        private const val IDX_INTERPOLATION_DELAY = 8
        private const val IDX_INTERPOLATION_DURATION = 9
        private const val IDX_TELEPORT_DURATION = 10
        private const val IDX_TRANSLATION = 11
        private const val IDX_SCALE = 12
        private const val IDX_LEFT_ROTATION = 13
        private const val IDX_RIGHT_ROTATION = 14
        private const val IDX_BILLBOARD = 15
        private const val IDX_BRIGHTNESS = 16
        private const val IDX_VIEW_RANGE = 17
        private const val IDX_WIDTH = 20
        private const val IDX_HEIGHT = 21

        private const val FLAG_GLOWING: Byte = 0x40

        private const val DIRTY_SHARED_FLAGS = 1 shl 0
        private const val DIRTY_INTERPOLATION_DELAY = 1 shl 1
        private const val DIRTY_INTERPOLATION_DURATION = 1 shl 2
        private const val DIRTY_TELEPORT_DURATION = 1 shl 3
        private const val DIRTY_TRANSLATION = 1 shl 4
        private const val DIRTY_SCALE = 1 shl 5
        private const val DIRTY_LEFT_ROTATION = 1 shl 6
        private const val DIRTY_RIGHT_ROTATION = 1 shl 7
        private const val DIRTY_BILLBOARD = 1 shl 8
        private const val DIRTY_BRIGHTNESS = 1 shl 9
        private const val DIRTY_VIEW_RANGE = 1 shl 10
        private const val DIRTY_WIDTH = 1 shl 11
        private const val DIRTY_HEIGHT = 1 shl 12
    }
}

class FakeItemDisplay(
    entityId: Int,
    uuid: UUID,
    x: Double,
    y: Double,
    z: Double,
    yaw: Float = 0f,
    pitch: Float = 0f,
    private val itemConverter: (ItemStack?) -> PacketItemStack = DEFAULT_ITEM_CONVERTER,
) : FakeDisplay(entityId, uuid, EntityTypes.ITEM_DISPLAY, x, y, z, yaw, pitch) {

    private var itemDirtyBits: Int = 0
    private var hasBukkitItem: Boolean = false
    private var lastBukkitItem: ItemStack? = null
    private var packetItem: PacketItemStack = PacketItemStack.EMPTY

    var itemDisplayTransform: ItemDisplay.ItemDisplayTransform = ItemDisplay.ItemDisplayTransform.NONE
        set(value) {
            if (field != value) {
                field = value
                itemDirtyBits = itemDirtyBits or SUB_DIRTY_ITEM_TRANSFORM
            }
        }

    fun setItemStack(item: ItemStack?) {
        if (hasBukkitItem && lastBukkitItem == item) return
        hasBukkitItem = true
        lastBukkitItem = item?.clone()
        applyPacketItemStack(itemConverter(item))
    }

    internal fun setPacketItemStack(item: PacketItemStack) {
        hasBukkitItem = false
        lastBukkitItem = null
        applyPacketItemStack(item)
    }

    private fun applyPacketItemStack(item: PacketItemStack) {
        if (packetItem == item) return
        packetItem = item
        itemDirtyBits = itemDirtyBits or SUB_DIRTY_ITEM_STACK
    }

    override fun appendSubclassDirtyMetadata(data: MutableList<EntityData<*>>) {
        val bits = itemDirtyBits
        if (bits == 0) return
        if ((bits and SUB_DIRTY_ITEM_STACK) != 0) {
            data.add(EntityData(IDX_ITEM_STACK, EntityDataTypes.ITEMSTACK, packetItem))
        }
        if ((bits and SUB_DIRTY_ITEM_TRANSFORM) != 0) {
            data.add(EntityData(IDX_ITEM_DISPLAY_TRANSFORM, EntityDataTypes.BYTE, itemTransformByte(itemDisplayTransform)))
        }
        itemDirtyBits = 0
    }

    private fun itemTransformByte(transform: ItemDisplay.ItemDisplayTransform): Byte = when (transform) {
        ItemDisplay.ItemDisplayTransform.NONE -> 0
        ItemDisplay.ItemDisplayTransform.THIRDPERSON_LEFTHAND -> 1
        ItemDisplay.ItemDisplayTransform.THIRDPERSON_RIGHTHAND -> 2
        ItemDisplay.ItemDisplayTransform.FIRSTPERSON_LEFTHAND -> 3
        ItemDisplay.ItemDisplayTransform.FIRSTPERSON_RIGHTHAND -> 4
        ItemDisplay.ItemDisplayTransform.HEAD -> 5
        ItemDisplay.ItemDisplayTransform.GUI -> 6
        ItemDisplay.ItemDisplayTransform.GROUND -> 7
        ItemDisplay.ItemDisplayTransform.FIXED -> 8
    }

    companion object {
        val DEFAULT_ITEM_CONVERTER: (ItemStack?) -> PacketItemStack = { stack ->
            if (stack == null || stack.type.isAir) {
                PacketItemStack.EMPTY
            } else {
                SpigotConversionUtil.fromBukkitItemStack(stack)
            }
        }

        private const val IDX_ITEM_STACK = 23
        private const val IDX_ITEM_DISPLAY_TRANSFORM = 24

        private const val SUB_DIRTY_ITEM_STACK = 1 shl 0
        private const val SUB_DIRTY_ITEM_TRANSFORM = 1 shl 1
    }
}

class FakeTextDisplay(
    entityId: Int,
    uuid: UUID,
    x: Double,
    y: Double,
    z: Double,
    yaw: Float = 0f,
    pitch: Float = 0f,
) : FakeDisplay(entityId, uuid, EntityTypes.TEXT_DISPLAY, x, y, z, yaw, pitch) {

    private var textDirtyBits: Int = 0
    private var _text: Component = Component.empty()
    private var _backgroundArgb: Int = DEFAULT_BACKGROUND_ARGB
    private var lastSentStyleFlags: Byte = 0

    var lineWidth: Int = 200
        set(value) {
            if (field != value) {
                field = value
                textDirtyBits = textDirtyBits or SUB_DIRTY_LINE_WIDTH
            }
        }

    var backgroundColor: Color? = null
        set(value) {
            field = value
            val nextArgb = value?.asARGB() ?: DEFAULT_BACKGROUND_ARGB
            if (_backgroundArgb != nextArgb) {
                _backgroundArgb = nextArgb
                textDirtyBits = textDirtyBits or SUB_DIRTY_BACKGROUND_COLOR
            }
        }

    var textOpacity: Byte = (-1).toByte()
        set(value) {
            if (field != value) {
                field = value
                textDirtyBits = textDirtyBits or SUB_DIRTY_TEXT_OPACITY
            }
        }

    var isShadowed: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                textDirtyBits = textDirtyBits or SUB_DIRTY_STYLE_FLAGS
            }
        }

    var isSeeThrough: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                textDirtyBits = textDirtyBits or SUB_DIRTY_STYLE_FLAGS
            }
        }

    var alignment: TextDisplay.TextAlignment = TextDisplay.TextAlignment.CENTER
        set(value) {
            if (field != value) {
                field = value
                textDirtyBits = textDirtyBits or SUB_DIRTY_STYLE_FLAGS
            }
        }

    fun text(): Component = _text

    fun text(component: Component?) {
        val next = component ?: Component.empty()
        if (_text != next) {
            _text = next
            textDirtyBits = textDirtyBits or SUB_DIRTY_TEXT
        }
    }

    override fun appendSubclassDirtyMetadata(data: MutableList<EntityData<*>>) {
        val bits = textDirtyBits
        if (bits == 0) return
        if ((bits and SUB_DIRTY_TEXT) != 0) {
            data.add(EntityData(IDX_TEXT, EntityDataTypes.ADV_COMPONENT, _text))
        }
        if ((bits and SUB_DIRTY_LINE_WIDTH) != 0) {
            data.add(EntityData(IDX_LINE_WIDTH, EntityDataTypes.INT, lineWidth))
        }
        if ((bits and SUB_DIRTY_BACKGROUND_COLOR) != 0) {
            data.add(EntityData(IDX_BACKGROUND_COLOR, EntityDataTypes.INT, _backgroundArgb))
        }
        if ((bits and SUB_DIRTY_TEXT_OPACITY) != 0) {
            data.add(EntityData(IDX_TEXT_OPACITY, EntityDataTypes.BYTE, textOpacity))
        }
        if ((bits and SUB_DIRTY_STYLE_FLAGS) != 0) {
            val flags = currentStyleFlags()
            if (flags != lastSentStyleFlags) {
                data.add(EntityData(IDX_STYLE_FLAGS, EntityDataTypes.BYTE, flags))
                lastSentStyleFlags = flags
            }
        }
        textDirtyBits = 0
    }

    private fun currentStyleFlags(): Byte {
        var flags = 0
        if (isShadowed) flags = flags or FLAG_SHADOW
        if (isSeeThrough) flags = flags or FLAG_SEE_THROUGH
        flags = flags or when (alignment) {
            TextDisplay.TextAlignment.CENTER -> 0
            TextDisplay.TextAlignment.LEFT -> FLAG_ALIGN_LEFT
            TextDisplay.TextAlignment.RIGHT -> FLAG_ALIGN_RIGHT
        }
        return flags.toByte()
    }

    companion object {
        const val DEFAULT_BACKGROUND_ARGB = 0x40000000

        private const val IDX_TEXT = 23
        private const val IDX_LINE_WIDTH = 24
        private const val IDX_BACKGROUND_COLOR = 25
        private const val IDX_TEXT_OPACITY = 26
        private const val IDX_STYLE_FLAGS = 27

        private const val FLAG_SHADOW = 1
        private const val FLAG_SEE_THROUGH = 2
        private const val FLAG_ALIGN_LEFT = 8
        private const val FLAG_ALIGN_RIGHT = 16

        private const val SUB_DIRTY_TEXT = 1 shl 0
        private const val SUB_DIRTY_LINE_WIDTH = 1 shl 1
        private const val SUB_DIRTY_BACKGROUND_COLOR = 1 shl 2
        private const val SUB_DIRTY_TEXT_OPACITY = 1 shl 3
        private const val SUB_DIRTY_STYLE_FLAGS = 1 shl 4
    }
}
