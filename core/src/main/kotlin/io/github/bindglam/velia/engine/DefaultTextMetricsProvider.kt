package io.github.bindglam.velia.engine

import io.github.bindglam.velia.geometry.Size2D
import io.github.bindglam.velia.layout.TextMeasurement
import io.github.bindglam.velia.layout.TextMetricsProvider
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import kotlin.math.ceil
import kotlin.math.max

class DefaultTextMetricsProvider : TextMetricsProvider {

    override fun measure(
        text: Component,
        fontSize: Float,
        lineHeight: Float,
        maxWidth: Float,
    ): TextMeasurement {
        val effectiveLineHeight = if (lineHeight > 0f) lineHeight else fontSize * 1.25f
        val buffer = StyledCodePointBuffer()
        appendComponent(text, inheritedBold = false, buffer = buffer)

        val length = buffer.size
        if (length == 0 || fontSize <= 0f) {
            return TextMeasurement(Size2D.of(0f, effectiveLineHeight), 1)
        }

        val pxScale = fontSize / MinecraftFontMetrics.LINE_HEIGHT_PX
        var maxLinePx = 0f
        var lineCount = 0

        if (!maxWidth.isFinite() || maxWidth <= 0f) {
            var currentWidthPx = 0f
            for (i in 0 until length) {
                val cp = buffer.codePoint(i)
                if (cp == NEWLINE_CP) {
                    maxLinePx = max(maxLinePx, currentWidthPx)
                    lineCount++
                    currentWidthPx = 0f
                } else {
                    currentWidthPx += MinecraftFontMetrics.advancePx(cp, buffer.bold(i))
                }
            }
            maxLinePx = max(maxLinePx, currentWidthPx)
            lineCount++
        } else {
            val maxWidthPx = max(1.0f, maxWidth / pxScale)
            var start = 0
            var endedWithNewline = false

            while (start < length) {
                var currentWidthPx = 0f
                var hadNonZeroWidthChar = false
                var lastSpaceIdx = -1
                var widthBeforeLastSpacePx = 0f
                var brokeAtNewline = false
                var wrapped = false

                var i = start
                while (i < length) {
                    val cp = buffer.codePoint(i)
                    val bold = buffer.bold(i)
                    if (cp == NEWLINE_CP) {
                        maxLinePx = max(maxLinePx, currentWidthPx)
                        lineCount++
                        start = i + 1
                        brokeAtNewline = true
                        wrapped = true
                        break
                    }
                    if (cp == SPACE_CP) {
                        lastSpaceIdx = i
                        widthBeforeLastSpacePx = currentWidthPx
                    }

                    val charW = MinecraftFontMetrics.advancePx(cp, bold)
                    val nextWidthPx = currentWidthPx + charW
                    if (hadNonZeroWidthChar && nextWidthPx > maxWidthPx) {
                        if (lastSpaceIdx != -1) {
                            maxLinePx = max(maxLinePx, widthBeforeLastSpacePx)
                            lineCount++
                            start = lastSpaceIdx + 1
                        } else {
                            maxLinePx = max(maxLinePx, currentWidthPx)
                            lineCount++
                            start = i
                        }
                        wrapped = true
                        break
                    }

                    currentWidthPx = nextWidthPx
                    if (charW != 0f) {
                        hadNonZeroWidthChar = true
                    }
                    i++
                }

                if (!wrapped) {
                    maxLinePx = max(maxLinePx, currentWidthPx)
                    lineCount++
                    endedWithNewline = false
                    break
                } else {
                    endedWithNewline = brokeAtNewline
                }
            }

            if (endedWithNewline) {
                lineCount++
            }
        }

        val measuredWidth = maxLinePx * pxScale
        val clampedWidth = if (maxWidth.isFinite()) minOf(measuredWidth, maxWidth) else measuredWidth
        val finalLineCount = max(1, lineCount)
        val totalHeight = finalLineCount * effectiveLineHeight
        return TextMeasurement(Size2D.of(ceil(clampedWidth), ceil(totalHeight)), finalLineCount)
    }

    private fun appendComponent(
        component: Component,
        inheritedBold: Boolean,
        buffer: StyledCodePointBuffer,
    ) {
        val effectiveBold = when (component.decoration(TextDecoration.BOLD)) {
            TextDecoration.State.TRUE -> true
            TextDecoration.State.FALSE -> false
            TextDecoration.State.NOT_SET -> inheritedBold
        }

        if (component is TextComponent) {
            appendString(component.content(), effectiveBold, buffer)
        } else {
            val ownText = PlainTextComponentSerializer.plainText().serialize(component.children(emptyList()))
            appendString(ownText, effectiveBold, buffer)
        }

        for (child in component.children()) {
            appendComponent(child, effectiveBold, buffer)
        }
    }

    private fun appendString(
        text: String,
        bold: Boolean,
        buffer: StyledCodePointBuffer,
    ) {
        var offset = 0
        while (offset < text.length) {
            val cp = Character.codePointAt(text, offset)
            buffer.add(cp, bold)
            offset += Character.charCount(cp)
        }
    }

    private class StyledCodePointBuffer(initialCapacity: Int = 64) {
        private var codePoints = IntArray(initialCapacity)
        private var boldFlags = BooleanArray(initialCapacity)
        var size: Int = 0
            private set

        fun add(codePoint: Int, bold: Boolean) {
            if (size == codePoints.size) {
                val newCap = codePoints.size * 2
                codePoints = codePoints.copyOf(newCap)
                boldFlags = boldFlags.copyOf(newCap)
            }
            codePoints[size] = codePoint
            boldFlags[size] = bold
            size++
        }

        fun codePoint(index: Int): Int = codePoints[index]

        fun bold(index: Int): Boolean = boldFlags[index]
    }

    private companion object {
        const val NEWLINE_CP: Int = '\n'.code
        const val SPACE_CP: Int = ' '.code
    }
}
