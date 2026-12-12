package io.github.bindglam.velia.minecraft

import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.style.Border
import io.github.bindglam.velia.style.CornerRadius
import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.Consumable
import io.papermc.paper.datacomponent.item.CustomModelData
import io.papermc.paper.datacomponent.item.DyedItemColor
import io.papermc.paper.datacomponent.item.TooltipDisplay
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import org.bukkit.Color
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import kotlin.math.max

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

    fun createSdfQuadItem(
        fill: Rgba,
        border: Border,
        radius: CornerRadius,
        opacity: Float,
        clipMinYNorm: Float,
        clipMaxYNorm: Float,
        clipEnabled: Boolean,
        isDot: Boolean = false,
    ): ItemStack {
        val stack = ItemStack.of(Material.PAPER)
        val hasBorder = border.width() > 0f && border.color().a() > 0.001f
        stack.setData(
            DataComponentTypes.ITEM_MODEL,
            if (hasBorder) SDF_QUAD_BORDERED_MODEL_KEY else SDF_QUAD_MODEL_KEY,
        )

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

        stack.setData(
            DataComponentTypes.CUSTOM_MODEL_DATA,
            CustomModelData.customModelData()
                .addColor(Color.fromRGB(fillRgb))
                .addColor(Color.fromRGB(borderRgb))
                .addColor(Color.fromRGB(sdfParamsRgb))
                .addColor(Color.fromRGB(clipParamsRgb))
                .build(),
        )
        return stack
    }

    fun createSdfGlowItem(glowColor: Rgba): ItemStack {
        val stack = ItemStack.of(Material.PAPER)
        stack.setData(DataComponentTypes.ITEM_MODEL, SDF_GLOW_MODEL_KEY)
        stack.setData(
            DataComponentTypes.CUSTOM_MODEL_DATA,
            CustomModelData.customModelData()
                .addColor(Color.fromRGB(glowColor.toRgb24()))
                .build(),
        )
        return stack
    }

    fun createModelItem(item: ItemStack?, modelKey: Key?): ItemStack {
        if (item != null) {
            return item.clone()
        }
        val stack = ItemStack.of(Material.PAPER)
        if (modelKey != null) {
            stack.setData(DataComponentTypes.ITEM_MODEL, modelKey)
        }
        return stack
    }

    fun createTextureItem(textureKey: Key, tint: Rgba?): ItemStack {
        val stack = ItemStack.of(Material.PAPER)
        stack.setData(DataComponentTypes.ITEM_MODEL, textureKey)
        if (tint != null) {
            stack.setData(
                DataComponentTypes.CUSTOM_MODEL_DATA,
                CustomModelData.customModelData()
                    .addColor(Color.fromRGB(tint.toRgb24()))
                    .build(),
            )
        }
        return stack
    }

    fun createCursorItem(modelKey: Key?): ItemStack {
        val stack = ItemStack.of(Material.PAPER)
        stack.setData(DataComponentTypes.ITEM_MODEL, modelKey ?: DEFAULT_CURSOR_MODEL_KEY)
        return stack
    }
}
