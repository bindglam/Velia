package io.github.bindglam.velia.resource

import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

object PngGenerator {

    fun generateSdfQuadTexture(): ByteArray = generateSolidMarkerTexture(0xFEFFFFFD.toInt())

    fun generateSdfBorderTexture(): ByteArray = generateSolidMarkerTexture(0xFEFFFFFC.toInt())

    fun generateSdfGlowTexture(): ByteArray = generateSolidMarkerTexture(0xFEFFFFFB.toInt())

    private fun generateSolidMarkerTexture(argb: Int): ByteArray {
        val image = BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB)
        for (y in 0 until 16) {
            for (x in 0 until 16) {
                image.setRGB(x, y, argb)
            }
        }
        return encodePng(image)
    }

    fun generateCursorTexture(): ByteArray {
        val size = 16
        val image = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
        // Simple crisp pointer arrow (B = border, W = fill, . = transparent)
        val pattern = arrayOf(
            "B...............",
            "BB..............",
            "BWB.............",
            "BWWB............",
            "BWWWB...........",
            "BWWWWB..........",
            "BWWWWWB.........",
            "BWWWWWWB........",
            "BWWWWWWWB.......",
            "BWWWWWWWWB......",
            "BWWWWWBBBB......",
            "BWWBWWB.........",
            "BWB.BWWB........",
            "BB..BWWB........",
            ".....BWWB.......",
            "......BB........",
        )
        for (y in 0 until size) {
            val row = pattern[y]
            for (x in 0 until size) {
                val argb = when (row[x]) {
                    'B' -> 0xFF0B1020.toInt()
                    'W' -> 0xFFFFFFFF.toInt()
                    else -> 0x00000000
                }
                image.setRGB(x, y, argb)
            }
        }
        return encodePng(image)
    }

    private fun encodePng(image: BufferedImage): ByteArray {
        val out = ByteArrayOutputStream()
        ImageIO.write(image, "png", out)
        return out.toByteArray()
    }
}
