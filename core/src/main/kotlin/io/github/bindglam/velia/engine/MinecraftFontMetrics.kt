package io.github.bindglam.velia.engine

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Exact Minecraft 26.4 (`minecraft:default`) glyph advance metrics backed by
 * `metrics/mc_default_font.vfm` (VFM1 paged binary lookup table).
 */
internal object MinecraftFontMetrics {
    const val LINE_HEIGHT_PX: Float = 9.0f
    const val MISSING_ADVANCE_PX: Float = 6.0f
    const val MISSING_BOLD_OFFSET_PX: Float = 1.0f

    private const val RESOURCE_PATH = "metrics/mc_default_font.vfm"
    private const val EXPECTED_MAGIC = 0x56464D31 // "VFM1"
    private const val EXPECTED_PAGE_COUNT = 0x1100
    private const val PAGE_SIZE = 256
    private const val HEADER_BYTES = 8
    private const val MAX_CODE_POINT = 0x10FFFF
    private const val MISSING_ENTRY = 0xFF
    private const val ADVANCE_MASK = 0x3F
    private const val UNIHEX_FLAG = 0x40

    private val pageIndex: ShortArray
    private val pageData: ByteArray

    init {
        val stream = MinecraftFontMetrics::class.java.classLoader.getResourceAsStream(RESOURCE_PATH)
            ?: throw IllegalStateException("Missing bundled font metrics resource: $RESOURCE_PATH")
        val bytes = stream.use { it.readBytes() }
        if (bytes.size < HEADER_BYTES) {
            throw IllegalStateException("Corrupt font metrics resource '$RESOURCE_PATH': header truncated (${bytes.size} bytes)")
        }

        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        val magic = buf.getInt()
        if (magic != EXPECTED_MAGIC) {
            throw IllegalStateException(
                "Invalid font metrics magic in '$RESOURCE_PATH': 0x${magic.toUInt().toString(16)}",
            )
        }
        val pageCount = buf.getShort().toInt() and 0xFFFF
        val uniquePageCount = buf.getShort().toInt() and 0xFFFF
        if (pageCount != EXPECTED_PAGE_COUNT || uniquePageCount <= 0) {
            throw IllegalStateException(
                "Invalid font metrics geometry in '$RESOURCE_PATH': pageCount=$pageCount, uniquePageCount=$uniquePageCount",
            )
        }
        val expectedLength = HEADER_BYTES + pageCount * 2 + uniquePageCount * PAGE_SIZE
        if (bytes.size != expectedLength) {
            throw IllegalStateException(
                "Corrupt font metrics resource '$RESOURCE_PATH': expected $expectedLength bytes, got ${bytes.size}",
            )
        }

        val index = ShortArray(pageCount)
        for (i in 0 until pageCount) {
            val pid = buf.getShort()
            if ((pid.toInt() and 0xFFFF) >= uniquePageCount) {
                throw IllegalStateException(
                    "Invalid page index at $i in '$RESOURCE_PATH': ${(pid.toInt() and 0xFFFF)} >= $uniquePageCount",
                )
            }
            index[i] = pid
        }

        val data = ByteArray(uniquePageCount * PAGE_SIZE)
        buf.get(data)

        pageIndex = index
        pageData = data
    }

    fun advancePx(codePoint: Int, bold: Boolean): Float {
        if (codePoint < 0 || codePoint > MAX_CODE_POINT) {
            return if (bold) MISSING_ADVANCE_PX + MISSING_BOLD_OFFSET_PX else MISSING_ADVANCE_PX
        }
        val pageId = pageIndex[codePoint ushr 8].toInt() and 0xFFFF
        val entry = pageData[(pageId shl 8) or (codePoint and 0xFF)].toInt() and 0xFF
        if (entry == MISSING_ENTRY) {
            return if (bold) MISSING_ADVANCE_PX + MISSING_BOLD_OFFSET_PX else MISSING_ADVANCE_PX
        }
        val base = (entry and ADVANCE_MASK).toFloat()
        if (!bold) return base
        val boldOffset = if ((entry and UNIHEX_FLAG) != 0) 0.5f else 1.0f
        return base + boldOffset
    }

    fun logicalAdvance(codePoint: Int, bold: Boolean, fontSize: Float): Float {
        return advancePx(codePoint, bold) * (fontSize / LINE_HEIGHT_PX)
    }
}
