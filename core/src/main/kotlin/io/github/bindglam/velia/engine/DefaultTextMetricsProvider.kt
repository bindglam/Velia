package io.github.bindglam.velia.engine

import io.github.bindglam.velia.geometry.Size2D
import io.github.bindglam.velia.layout.TextMeasurement
import io.github.bindglam.velia.layout.TextMetricsProvider
import net.kyori.adventure.text.Component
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
        val plain = PlainTextComponentSerializer.plainText().serialize(text)
        val effectiveLineHeight = if (lineHeight > 0f) lineHeight else fontSize * 1.25f

        if (plain.isEmpty()) {
            return TextMeasurement(Size2D.of(0f, effectiveLineHeight), 1)
        }

        val isBold = text.hasDecoration(TextDecoration.BOLD)
        val lines = wrapLines(plain, fontSize, isBold, maxWidth)
        var maxLineWidth = 0f
        for (line in lines) {
            val w = measureLineWidth(line, fontSize, isBold)
            if (w > maxLineWidth) {
                maxLineWidth = w
            }
        }
        val clampedWidth = if (maxWidth.isFinite()) minOf(maxLineWidth, maxWidth) else maxLineWidth
        val totalHeight = max(1, lines.size) * effectiveLineHeight
        return TextMeasurement(Size2D.of(ceil(clampedWidth), ceil(totalHeight)), max(1, lines.size))
    }

    private fun measureLineWidth(line: String, fontSize: Float, isBold: Boolean): Float {
        if (line.isEmpty()) return 0f
        var total = 0f
        for (ch in line) {
            total += when {
                ch == ' ' -> fontSize * 0.44f
                ch in "il.,:;|!'" -> fontSize * (if (isBold) 0.44f else 0.33f)
                ch in "Itfk()[]·" -> fontSize * (if (isBold) 0.61f else 0.50f)
                ch in "mwMW@#—" -> fontSize * (if (isBold) 0.86f else 0.75f)
                ch.code > 0x2E80 -> fontSize * 1.0f
                else -> fontSize * (if (isBold) 0.78f else 0.67f)
            }
        }
        return total
    }

    private fun wrapLines(text: String, fontSize: Float, isBold: Boolean, maxWidth: Float): List<String> {
        val paragraphs = text.split('\n')
        if (!maxWidth.isFinite() || maxWidth <= 0f) {
            return paragraphs
        }

        val result = mutableListOf<String>()
        for (paragraph in paragraphs) {
            if (paragraph.isEmpty()) {
                result.add("")
                continue
            }
            if (measureLineWidth(paragraph, fontSize, isBold) <= maxWidth) {
                result.add(paragraph)
                continue
            }

            val words = paragraph.split(' ')
            val current = StringBuilder()
            for (word in words) {
                if (current.isEmpty()) {
                    if (measureLineWidth(word, fontSize, isBold) <= maxWidth) {
                        current.append(word)
                    } else {
                        breakWordByChar(word, fontSize, isBold, maxWidth, result, current)
                    }
                } else {
                    val candidate = "$current $word"
                    if (measureLineWidth(candidate, fontSize, isBold) <= maxWidth) {
                        current.append(' ').append(word)
                    } else {
                        result.add(current.toString())
                        current.setLength(0)
                        if (measureLineWidth(word, fontSize, isBold) <= maxWidth) {
                            current.append(word)
                        } else {
                            breakWordByChar(word, fontSize, isBold, maxWidth, result, current)
                        }
                    }
                }
            }
            if (current.isNotEmpty()) {
                result.add(current.toString())
            }
        }
        return result
    }

    private fun breakWordByChar(
        word: String,
        fontSize: Float,
        isBold: Boolean,
        maxWidth: Float,
        outLines: MutableList<String>,
        current: StringBuilder,
    ) {
        for (ch in word) {
            val next = current.toString() + ch
            if (current.isNotEmpty() && measureLineWidth(next, fontSize, isBold) > maxWidth) {
                outLines.add(current.toString())
                current.setLength(0)
            }
            current.append(ch)
        }
    }
}
