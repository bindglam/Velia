package io.github.bindglam.velia.minecraft

import com.github.retrooper.packetevents.protocol.component.ComponentTypes
import com.github.retrooper.packetevents.protocol.component.builtin.item.ItemCustomModelData
import com.github.retrooper.packetevents.protocol.component.builtin.item.ItemModel
import com.github.retrooper.packetevents.protocol.item.type.ItemTypes
import com.github.retrooper.packetevents.resources.ResourceLocation
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.style.Border
import io.github.bindglam.velia.style.CornerRadius
import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.Consumable
import io.papermc.paper.datacomponent.item.DyedItemColor
import io.papermc.paper.datacomponent.item.TooltipDisplay
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import org.bukkit.Color
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import kotlin.math.max
import com.github.retrooper.packetevents.protocol.color.Color as PacketColor
import com.github.retrooper.packetevents.protocol.item.ItemStack as PacketItemStack

object CarrierItemFactory {

    val CARRIER_MODEL_KEY: Key = Key.key("velia", "ui/carrier")
    val SDF_QUAD_MODEL_KEY: Key = Key.key("velia", "ui/sdf_quad")
    val SDF_QUAD_BORDERED_MODEL_KEY: Key = Key.key("velia", "ui/sdf_quad_bordered")
    val SDF_GLOW_MODEL_KEY: Key = Key.key("velia", "ui/sdf_glow")
    val DEFAULT_CURSOR_MODEL_KEY: Key = Key.key("velia", "cursor/default")

    fun createCarrierItem(backdropRgb: Int = 0): ItemStack {
        val stack = ItemStack.of(Material.LEATHER_HORSE_ARMOR)
        stack.setData(DataComponentTypes.ITEM_MODEL, CARRIER_MODEL_KEY)
        stack.setData(DataComponentTypes.ITEM_NAME, Component.empty())
        stack.setData(
            DataComponentTypes.CONSUMABLE,
            Consumable.consumable()
                .consumeSeconds(999999f)
                .animation(ItemUseAnimation.NONE)
                .hasConsumeParticles(false)
                .build(),
        )
        stack.setData(
            DataComponentTypes.DYED_COLOR,
            DyedItemColor.dyedItemColor(Color.fromRGB(backdropRgb and 0xFFFFFF)),
        )
        stack.setData(
            DataComponentTypes.TOOLTIP_DISPLAY,
            TooltipDisplay.tooltipDisplay().hideTooltip(true).build(),
        )
        return stack
    }

    fun isCarrierItem(stack: ItemStack?): Boolean {
        if (stack == null || stack.type != Material.LEATHER_HORSE_ARMOR) return false
        return stack.getData(DataComponentTypes.ITEM_MODEL) == CARRIER_MODEL_KEY
    }

    fun createSdfQuadPacketItem(
        fill: Rgba,
        border: Border,
        radius: CornerRadius,
        opacity: Float,
        clipMinYNorm: Float,
        clipMaxYNorm: Float,
        clipEnabled: Boolean,
        isDot: Boolean = false,
    ): PacketItemStack {
        val hasBorder = border.width() > 0f && border.color().a() > 0.001f
        val avgRadius = max(
            max(radius.topLeft(), radius.topRight()),
            max(radius.bottomLeft(), radius.bottomRight()),
        )
        val effectiveAlpha = (fill.a() * opacity).coerceIn(0f, 1f)
        val fillRgb = fill.toRgb24()
        val borderRgb = border.color().toRgb24()
        val sdfParamsRgb = ShaderCodec.encodeSdfParams(effectiveAlpha, avgRadius, border.width())
        var flags = 0
        if (clipEnabled) flags = flags or ShaderCodec.FLAG_CLIP_ENABLED
        if (isDot) flags = flags or ShaderCodec.FLAG_IS_DOT
        val clipParamsRgb = ShaderCodec.encodeClipBounds(clipMinYNorm, clipMaxYNorm, flags)

        return buildPaperPacketItem(
            modelKey = if (hasBorder) SDF_QUAD_BORDERED_MODEL_KEY else SDF_QUAD_MODEL_KEY,
            colors = listOf(fillRgb, borderRgb, sdfParamsRgb, clipParamsRgb),
        )
    }

    fun createSdfGlowPacketItem(glowColor: Rgba): PacketItemStack =
        buildPaperPacketItem(
            modelKey = SDF_GLOW_MODEL_KEY,
            colors = listOf(glowColor.toRgb24()),
        )

    fun createTexturePacketItem(textureKey: Key, tint: Rgba?): PacketItemStack =
        buildPaperPacketItem(
            modelKey = textureKey,
            colors = if (tint != null) listOf(tint.toRgb24()) else emptyList(),
        )

    fun createCursorPacketItem(modelKey: Key?): PacketItemStack =
        buildPaperPacketItem(modelKey = modelKey ?: DEFAULT_CURSOR_MODEL_KEY)

    fun createModelPacketItem(modelKey: Key?): PacketItemStack =
        buildPaperPacketItem(modelKey = modelKey)

    private fun buildPaperPacketItem(
        modelKey: Key?,
        colors: List<Int> = emptyList(),
    ): PacketItemStack {
        // Set type/amount before components so PatchableComponentMap resolves base Paper defaults.
        val builder = PacketItemStack.builder()
            .type(ItemTypes.PAPER)
            .amount(1)
        if (modelKey != null) {
            builder.component(ComponentTypes.ITEM_MODEL, ItemModel(ResourceLocation(modelKey)))
        }
        if (colors.isNotEmpty()) {
            builder.component(
                ComponentTypes.CUSTOM_MODEL_DATA_LISTS,
                ItemCustomModelData(
                    emptyList(),
                    emptyList(),
                    emptyList(),
                    colors.map { PacketColor(it and 0xFFFFFF) },
                ),
            )
        }
        return builder.build()
    }
}
