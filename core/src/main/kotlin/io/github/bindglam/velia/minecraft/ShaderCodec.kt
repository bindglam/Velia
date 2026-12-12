package io.github.bindglam.velia.minecraft

import kotlin.math.roundToInt

object ShaderCodec {

    data class SdfParams(
        val alpha: Float,
        val cornerRadiusPx: Float,
        val borderWidthPx: Float,
    )

    data class ClipParams(
        val clipMinYNorm: Float,
        val clipMaxYNorm: Float,
        val flags: Int,
    ) {
        val clipEnabled: Boolean get() = (flags and 0x01) != 0
        val isDot: Boolean get() = (flags and 0x02) != 0
    }

    data class LightPair(
        val blockLight: Int,
        val skyLight: Int,
    )

    const val FLAG_CLIP_ENABLED: Int = 0x01
    const val FLAG_IS_DOT: Int = 0x02

    fun encodeSdfParams(alpha: Float, cornerRadiusPx: Float, borderWidthPx: Float): Int {
        val r = (alpha.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
        val g = cornerRadiusPx.roundToInt().coerceIn(0, 255)
        val b = (borderWidthPx * 4f).roundToInt().coerceIn(0, 255)
        return (r shl 16) or (g shl 8) or b
    }

    fun decodeSdfParams(rgb: Int): SdfParams {
        val r = ((rgb ushr 16) and 0xFF) / 255f
        val g = ((rgb ushr 8) and 0xFF).toFloat()
        val b = (rgb and 0xFF) / 4f
        return SdfParams(r, g, b)
    }

    fun encodeClipBounds(clipMinYNorm: Float, clipMaxYNorm: Float, flags: Int): Int {
        val r = (clipMinYNorm.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
        val g = (clipMaxYNorm.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
        val b = flags and 0xFF
        return (r shl 16) or (g shl 8) or b
    }

    fun decodeClipBounds(rgb: Int): ClipParams {
        val r = ((rgb ushr 16) and 0xFF) / 255f
        val g = ((rgb ushr 8) and 0xFF) / 255f
        val b = rgb and 0xFF
        return ClipParams(r, g, b)
    }

    fun encodeBackdrop(blurRadius: Float, vignette: Float, progress: Float): Int {
        val r = (blurRadius.coerceIn(0f, 31.875f) * 8f).roundToInt().coerceIn(0, 255)
        val g = (vignette.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
        val b = (progress.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255)
        return (r shl 16) or (g shl 8) or b
    }

    fun encodeOutlineRgb332(r: Float, g: Float, b: Float): LightPair {
        val r3 = (r.coerceIn(0f, 1f) * 7f).roundToInt().coerceIn(0, 7)
        val g3 = (g.coerceIn(0f, 1f) * 7f).roundToInt().coerceIn(0, 7)
        val b2 = (b.coerceIn(0f, 1f) * 3f).roundToInt().coerceIn(0, 3)
        val blockLight = (r3 shl 1) or ((b2 ushr 1) and 1)
        val skyLight = (g3 shl 1) or (b2 and 1)
        return LightPair(blockLight, skyLight)
    }

    fun decodeOutlineRgb332(blockLight: Int, skyLight: Int): Triple<Float, Float, Float> {
        val r = ((blockLight ushr 1) and 7) / 7f
        val g = ((skyLight ushr 1) and 7) / 7f
        val b = (((blockLight and 1) shl 1) or (skyLight and 1)) / 3f
        return Triple(r, g, b)
    }

    fun wrapHotbarDelta(previousSlot: Int, newSlot: Int): Int {
        val prev = Math.floorMod(previousSlot, 9)
        val next = Math.floorMod(newSlot, 9)
        var delta = next - prev
        if (delta > 4) delta -= 9
        if (delta < -4) delta += 9
        return delta
    }

    fun normalizeYawDelta(fromYaw: Float, toYaw: Float): Float {
        var diff = (toYaw - fromYaw) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        return diff
    }
}
