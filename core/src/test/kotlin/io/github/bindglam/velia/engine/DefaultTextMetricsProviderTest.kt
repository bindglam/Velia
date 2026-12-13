package io.github.bindglam.velia.engine

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextDecoration
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class DefaultTextMetricsProviderTest {

    private val metrics = DefaultTextMetricsProvider()

    @Test
    fun `MinecraftFontMetrics returns exact MC 26_4 advance and bold widths across all providers`() {
        // SpaceProvider
        assertEquals(4f, MinecraftFontMetrics.advancePx(' '.code, false))
        assertEquals(5f, MinecraftFontMetrics.advancePx(' '.code, true))
        assertEquals(0f, MinecraftFontMetrics.advancePx('\u200c'.code, false))
        assertEquals(1f, MinecraftFontMetrics.advancePx('\u200c'.code, true))

        // BitmapProvider: ascii.png
        for (ch in listOf('!', 'i', '.', ':')) {
            assertEquals(2f, MinecraftFontMetrics.advancePx(ch.code, false), "normal $ch")
            assertEquals(3f, MinecraftFontMetrics.advancePx(ch.code, true), "bold $ch")
        }
        for (ch in listOf('l', '`')) {
            assertEquals(3f, MinecraftFontMetrics.advancePx(ch.code, false), "normal $ch")
            assertEquals(4f, MinecraftFontMetrics.advancePx(ch.code, true), "bold $ch")
        }
        for (ch in listOf('I', 't', '(')) {
            assertEquals(4f, MinecraftFontMetrics.advancePx(ch.code, false), "normal $ch")
            assertEquals(5f, MinecraftFontMetrics.advancePx(ch.code, true), "bold $ch")
        }
        for (ch in listOf('f', 'k')) {
            assertEquals(5f, MinecraftFontMetrics.advancePx(ch.code, false), "normal $ch")
            assertEquals(6f, MinecraftFontMetrics.advancePx(ch.code, true), "bold $ch")
        }
        for (ch in listOf('A', 'a', 'm', 'W', '0')) {
            assertEquals(6f, MinecraftFontMetrics.advancePx(ch.code, false), "normal $ch")
            assertEquals(7f, MinecraftFontMetrics.advancePx(ch.code, true), "bold $ch")
        }
        for (ch in listOf('@', '~')) {
            assertEquals(7f, MinecraftFontMetrics.advancePx(ch.code, false), "normal $ch")
            assertEquals(8f, MinecraftFontMetrics.advancePx(ch.code, true), "bold $ch")
        }

        // BitmapProvider: accented.png (height=12, scale=1.0)
        assertEquals(6f, MinecraftFontMetrics.advancePx('À'.code, false))
        assertEquals(7f, MinecraftFontMetrics.advancePx('À'.code, true))

        // BitmapProvider: nonlatin_european.png (1-bit indexed PNG)
        assertEquals(9f, MinecraftFontMetrics.advancePx('█'.code, false))
        assertEquals(10f, MinecraftFontMetrics.advancePx('█'.code, true))
        assertEquals(8f, MinecraftFontMetrics.advancePx('★'.code, false))
        assertEquals(9f, MinecraftFontMetrics.advancePx('★'.code, true))
        assertEquals(6f, MinecraftFontMetrics.advancePx('◆'.code, false))
        assertEquals(7f, MinecraftFontMetrics.advancePx('◆'.code, true))
        assertEquals(7f, MinecraftFontMetrics.advancePx('▶'.code, false))
        assertEquals(8f, MinecraftFontMetrics.advancePx('▶'.code, true))
        assertEquals(8f, MinecraftFontMetrics.advancePx('⚔'.code, false))
        assertEquals(9f, MinecraftFontMetrics.advancePx('⚔'.code, true))

        // UnihexProvider with size_overrides (boldOffset = 0.5f)
        for (ch in listOf('가', '나', '한', '글')) {
            assertEquals(8f, MinecraftFontMetrics.advancePx(ch.code, false), "normal $ch")
            assertEquals(8.5f, MinecraftFontMetrics.advancePx(ch.code, true), "bold $ch")
        }
        for (ch in listOf('ㄱ', 'ㅏ', '中', 'あ')) {
            assertEquals(9f, MinecraftFontMetrics.advancePx(ch.code, false), "normal $ch")
            assertEquals(9.5f, MinecraftFontMetrics.advancePx(ch.code, true), "bold $ch")
        }

        // Supplementary plane (> U+FFFF) Unihex
        val emojiCp = "😀".codePointAt(0)
        assertEquals(8f, MinecraftFontMetrics.advancePx(emojiCp, false))
        assertEquals(8.5f, MinecraftFontMetrics.advancePx(emojiCp, true))

        // Missing glyph fallback (SpecialGlyphs.MISSING: 5px + 1px gap = 6px, bold + 1px = 7px)
        for (missingCp in listOf(0xE000, 0x10FFFE, -1)) {
            assertEquals(6f, MinecraftFontMetrics.advancePx(missingCp, false), "missing $missingCp")
            assertEquals(7f, MinecraftFontMetrics.advancePx(missingCp, true), "missing bold $missingCp")
        }
    }

    @Test
    fun `measure scales linearly by fontSize relative to 9px MC baseline`() {
        // "Ai": 'A'(6) + 'i'(2) = 8 MC px
        val m9 = metrics.measure(Component.text("Ai"), 9f, 12f, Float.POSITIVE_INFINITY)
        assertEquals(8f, m9.size().width())
        assertEquals(12f, m9.size().height())
        assertEquals(1, m9.lineCount())

        val m18 = metrics.measure(Component.text("Ai"), 18f, 24f, Float.POSITIVE_INFINITY)
        assertEquals(16f, m18.size().width())
        assertEquals(24f, m18.size().height())
        assertEquals(1, m18.lineCount())

        // Hangul "한글": 8 + 8 = 16 MC px
        val hangul = metrics.measure(Component.text("한글"), 9f, 11f, Float.POSITIVE_INFINITY)
        assertEquals(16f, hangul.size().width())
        assertEquals(1, hangul.lineCount())
    }

    @Test
    fun `measure traverses nested Components with bold inheritance and explicit false override`() {
        // Parent bold: "A" (6+1=7) + child inherits bold "가" (8+0.5=8.5) + child overrides bold=false "A" (6) + parent bold "!" (2+1=3) = 24.5 -> ceil 25
        val component = Component.text("A")
            .decorate(TextDecoration.BOLD)
            .append(Component.text("가"))
            .append(Component.text("A").decoration(TextDecoration.BOLD, TextDecoration.State.FALSE))
            .append(Component.text("!"))

        val measured = metrics.measure(component, 9f, 12f, Float.POSITIVE_INFINITY)
        assertEquals(25f, measured.size().width())
        assertEquals(1, measured.lineCount())
    }

    @Test
    fun `measure counts supplementary emoji as single Unihex glyph rather than two surrogates`() {
        val emoji = metrics.measure(Component.text("😀"), 9f, 12f, Float.POSITIVE_INFINITY)
        assertEquals(8f, emoji.size().width())
        assertEquals(1, emoji.lineCount())

        val boldEmoji = metrics.measure(Component.text("😀").decorate(TextDecoration.BOLD), 9f, 12f, Float.POSITIVE_INFINITY)
        assertEquals(9f, boldEmoji.size().width()) // ceil(8.5f) == 9f
    }

    @Test
    fun `measure handles explicit newlines, space wrapping, mid-word wrapping, and forward progress`() {
        // Explicit trailing newline creates a trailing line
        val withNewlines = metrics.measure(Component.text("A\n"), 9f, 10f, Float.POSITIVE_INFINITY)
        assertEquals(6f, withNewlines.size().width())
        assertEquals(20f, withNewlines.size().height())
        assertEquals(2, withNewlines.lineCount())

        val wrappedWithNewlines = metrics.measure(Component.text("A\n"), 9f, 10f, 50f)
        assertEquals(6f, wrappedWithNewlines.size().width())
        assertEquals(20f, wrappedWithNewlines.size().height())
        assertEquals(2, wrappedWithNewlines.lineCount())

        // Space wrapping: "AA AA" -> "AA"(12) + ' '(4) + "AA"(12) = 28.
        // At maxWidth=20: wraps at space (consumes space), producing ["AA", "AA"] (width 12, lines 2).
        val spaceWrapped = metrics.measure(Component.text("AA AA"), 9f, 10f, 20f)
        assertEquals(12f, spaceWrapped.size().width())
        assertEquals(20f, spaceWrapped.size().height())
        assertEquals(2, spaceWrapped.lineCount())

        // Mid-word wrap: "AAAA" (24px) with maxWidth=14f -> "AA"(12), "AA"(12)
        val midWord = metrics.measure(Component.text("AAAA"), 9f, 10f, 14f)
        assertEquals(12f, midWord.size().width())
        assertEquals(20f, midWord.size().height())
        assertEquals(2, midWord.lineCount())

        // Forward progress when single char (A=6px) > maxWidth (2px): breaks cleanly per character without infinite loop
        val narrow = metrics.measure(Component.text("AA"), 9f, 10f, 2f)
        assertEquals(2, narrow.lineCount())
        assertEquals(2f, narrow.size().width())
        assertEquals(20f, narrow.size().height())
    }
}
