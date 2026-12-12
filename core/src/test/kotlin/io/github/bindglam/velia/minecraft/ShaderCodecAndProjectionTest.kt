package io.github.bindglam.velia.minecraft

import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.layout.Viewport
import org.joml.Vector3f
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.PI

class ShaderCodecAndProjectionTest {

    @Test
    fun `ShaderCodec round-trips SDF and clip parameters`() {
        val sdfEncoded = ShaderCodec.encodeSdfParams(alpha = 0.8f, cornerRadiusPx = 12f, borderWidthPx = 2.5f)
        val sdf = ShaderCodec.decodeSdfParams(sdfEncoded)
        assertEquals(0.8f, sdf.alpha, 0.01f)
        assertEquals(12f, sdf.cornerRadiusPx, 0.01f)
        assertEquals(2.5f, sdf.borderWidthPx, 0.01f)

        val clipEncoded = ShaderCodec.encodeClipBounds(
            clipMinYNorm = 0.2f,
            clipMaxYNorm = 0.8f,
            flags = ShaderCodec.FLAG_CLIP_ENABLED or ShaderCodec.FLAG_IS_DOT,
        )
        val clip = ShaderCodec.decodeClipBounds(clipEncoded)
        assertEquals(0.2f, clip.clipMinYNorm, 0.01f)
        assertEquals(0.8f, clip.clipMaxYNorm, 0.01f)
        assertTrue(clip.clipEnabled)
        assertTrue(clip.isDot)

        val noDot = ShaderCodec.decodeClipBounds(ShaderCodec.encodeClipBounds(0f, 1f, 0))
        assertFalse(noDot.clipEnabled)
        assertFalse(noDot.isDot)
    }

    @Test
    fun `hotbar wrap delta and yaw normalization handle wrap boundaries`() {
        assertEquals(1, ShaderCodec.wrapHotbarDelta(8, 0))
        assertEquals(-1, ShaderCodec.wrapHotbarDelta(0, 8))
        assertEquals(3, ShaderCodec.wrapHotbarDelta(2, 5))
        assertEquals(-3, ShaderCodec.wrapHotbarDelta(5, 2))

        assertEquals(20f, ShaderCodec.normalizeYawDelta(170f, -170f), 0.001f)
        assertEquals(-20f, ShaderCodec.normalizeYawDelta(-170f, 170f), 0.001f)
    }

    @Test
    fun `ViewportProjection maps screen center corners zOrder and lines accurately`() {
        val viewport = Viewport(1920f, 1080f, 0f)
        val origin = Vector3f(10f, 65f, 20f)
        val basis = ViewportProjection.basisFromYawPitch(origin, yawDeg = 0f, pitchDeg = 0f, viewport = viewport)

        // Screen center lies directly along forward * planeDistance
        val center = ViewportProjection.toWorldPosition(basis, viewport, 960f, 540f, zOrder = 0)
        assertEquals(10f, center.x, 0.001f)
        assertEquals(65f, center.y, 0.001f)
        assertEquals(20f + basis.planeDistance, center.z, 0.001f)

        // Higher zOrder moves closer to camera origin
        val front = ViewportProjection.toWorldPosition(basis, viewport, 960f, 540f, zOrder = 10)
        assertTrue(front.z < center.z)
        assertEquals(10 * ViewportProjection.Z_STEP, center.z - front.z, 0.0001f)

        // Top-left and bottom-right corners are symmetric around center
        val topLeft = ViewportProjection.toWorldPosition(basis, viewport, 0f, 0f, zOrder = 0)
        val bottomRight = ViewportProjection.toWorldPosition(basis, viewport, 1920f, 1080f, zOrder = 0)
        assertEquals(center.x, (topLeft.x + bottomRight.x) * 0.5f, 0.001f)
        assertEquals(center.y, (topLeft.y + bottomRight.y) * 0.5f, 0.001f)

        // Horizontal line has angle ~ 0 and exact plane-proportional length
        val line = ViewportProjection.lineGeometry(
            basis,
            viewport,
            from = Vec2.of(0f, 540f),
            to = Vec2.of(960f, 540f),
            thicknessPx = 4f,
            zOrder = 1,
        )
        assertEquals(basis.planeWidth * 0.5f, line.lengthWorld, 0.001f)
        assertEquals(0f, line.angleRad, 0.001f)

        // 45-degree diagonal line has angle ~ -PI/4 in screen Y-down -> world Y-up
        val diag = ViewportProjection.lineGeometry(
            basis,
            viewport,
            from = Vec2.of(0f, 0f),
            to = Vec2.of(1920f, 1080f),
            thicknessPx = 2f,
            zOrder = 1,
        )
        assertTrue(diag.angleRad < 0f && diag.angleRad > -(PI / 2).toFloat())
    }

    @Test
    fun `textFacingQuaternion faces toward camera while baseFacingQuaternion matches ItemDisplay orientation`() {
        val viewport = Viewport(1920f, 1080f, 0f)
        val origin = Vector3f(0f, 64f, 0f)
        for (yaw in listOf(0f, 45f, -90f, 180f)) {
            val basis = ViewportProjection.basisFromYawPitch(origin, yawDeg = yaw, pitchDeg = 15f, viewport = viewport)

            val itemQuat = ViewportProjection.baseFacingQuaternion(basis)
            val itemNegZ = itemQuat.transform(Vector3f(0f, 0f, -1f))
            val expectedToCam = Vector3f(basis.forward).negate()
            assertEquals(expectedToCam.x, itemNegZ.x, 0.001f)
            assertEquals(expectedToCam.y, itemNegZ.y, 0.001f)
            assertEquals(expectedToCam.z, itemNegZ.z, 0.001f)

            val textQuat = ViewportProjection.textFacingQuaternion(basis)
            val textX = textQuat.transform(Vector3f(1f, 0f, 0f))
            val textY = textQuat.transform(Vector3f(0f, 1f, 0f))
            val textZ = textQuat.transform(Vector3f(0f, 0f, 1f))

            assertEquals(basis.right.x, textX.x, 0.001f)
            assertEquals(basis.right.y, textX.y, 0.001f)
            assertEquals(basis.right.z, textX.z, 0.001f)

            assertEquals(basis.up.x, textY.x, 0.001f)
            assertEquals(basis.up.y, textY.y, 0.001f)
            assertEquals(basis.up.z, textY.z, 0.001f)

            assertEquals(expectedToCam.x, textZ.x, 0.001f)
            assertEquals(expectedToCam.y, textZ.y, 0.001f)
            assertEquals(expectedToCam.z, textZ.z, 0.001f)
        }
    }

    @Test
    fun `ortho projection maps isotropic screen coords Z layers and line geometry`() {
        val viewport = Viewport(1920f, 1080f, 0f)

        val center = ViewportProjection.toOrthoTranslation(viewport, 960f, 540f, orthoZ = 0.5f)
        assertEquals(0f, center.x, 0.001f)
        assertEquals(0f, center.y, 0.001f)
        assertEquals(ViewportProjection.ORTHO_SENTINEL_Z + 0.5f, center.z, 0.001f)

        val topLeft = ViewportProjection.toOrthoTranslation(viewport, 0f, 0f, orthoZ = 0.5f)
        assertEquals(-16f / 9f, topLeft.x, 0.001f)
        assertEquals(1f, topLeft.y, 0.001f)

        val bottomRight = ViewportProjection.toOrthoTranslation(viewport, 1920f, 1080f, orthoZ = 0.5f)
        assertEquals(16f / 9f, bottomRight.x, 0.001f)
        assertEquals(-1f, bottomRight.y, 0.001f)

        val mainZ = ViewportProjection.orthoZFor(zOrder = 20, overlayZBase = 500)
        val outlineZ = ViewportProjection.ORTHO_Z_MODEL3D_OUTLINE
        val modelZ = ViewportProjection.ORTHO_Z_MODEL3D
        val overlayZ = ViewportProjection.orthoZFor(zOrder = 501, overlayZBase = 500)
        val cursorZ = ViewportProjection.ORTHO_Z_CURSOR
        assertTrue(mainZ < outlineZ && outlineZ < modelZ && modelZ < overlayZ && overlayZ < cursorZ)
        assertTrue(ViewportProjection.orthoZFor(zOrder = 300, overlayZBase = 500) < outlineZ)
        assertTrue(ViewportProjection.orthoZFor(zOrder = 600, overlayZBase = 500) < cursorZ)

        val horiz = ViewportProjection.orthoLineGeometry(
            viewport = viewport,
            from = Vec2.of(420f, 540f),
            to = Vec2.of(1500f, 540f),
            thicknessPx = 3f,
            orthoZ = overlayZ,
        )
        assertEquals(1080f / 540f, horiz.lengthIso, 0.001f)
        assertEquals(3f / 540f, horiz.thicknessIso, 0.001f)
        assertEquals(0f, horiz.angleRad, 0.001f)
        assertEquals(0f, horiz.translation.y, 0.001f)
        assertEquals(ViewportProjection.ORTHO_SENTINEL_Z + overlayZ, horiz.translation.z, 0.001f)

        val diag = ViewportProjection.orthoLineGeometry(
            viewport = viewport,
            from = Vec2.of(0f, 0f),
            to = Vec2.of(1080f, 1080f),
            thicknessPx = 2f,
            orthoZ = overlayZ,
        )
        assertEquals(-(PI / 4).toFloat(), diag.angleRad, 0.001f)
    }

    @Test
    fun `ortho sentinel Z guarantees back-to-front translucent distance sorting across screen positions`() {
        val viewport = Viewport(1920f, 1080f, 0f)

        val lowerPanel = ViewportProjection.toOrthoTranslation(
            viewport,
            960f,
            1000f,
            ViewportProjection.orthoZFor(zOrder = 25, overlayZBase = 500),
        )
        val centerBackdrop = ViewportProjection.toOrthoTranslation(
            viewport,
            960f,
            540f,
            ViewportProjection.orthoZFor(zOrder = 501, overlayZBase = 500),
        )
        val centerDialog = ViewportProjection.toOrthoTranslation(
            viewport,
            960f,
            540f,
            ViewportProjection.orthoZFor(zOrder = 502, overlayZBase = 500),
        )

        // VertexSorting.byDistance draws larger dist^2 first (back-to-front)
        assertTrue(lowerPanel.lengthSquared() > centerBackdrop.lengthSquared())
        assertTrue(centerBackdrop.lengthSquared() > centerDialog.lengthSquared())

        // Even a single zOrder step beats extreme 32:9 ultrawide corner XY variance
        val zBase = ViewportProjection.orthoZFor(zOrder = 10, overlayZBase = 500)
        val zNext = ViewportProjection.orthoZFor(zOrder = 11, overlayZBase = 500)
        val centerCurrentZ = Vector3f(0f, 0f, ViewportProjection.ORTHO_SENTINEL_Z + zBase)
        val ultrawideCornerNextZ = Vector3f(3.56f, 1f, ViewportProjection.ORTHO_SENTINEL_Z + zNext)
        assertTrue(centerCurrentZ.lengthSquared() > ultrawideCornerNextZ.lengthSquared())

        // Fill (0), bordered overlay (+0.00125), and next zOrder (+0.004) remain distinct and strictly ordered in float32
        val basePos = ViewportProjection.toOrthoTranslation(viewport, 960f, 540f, ViewportProjection.ORTHO_Z_BASE)
        val borderPos = Vector3f(basePos.x, basePos.y, basePos.z + 0.00125f)
        val nextZPos = Vector3f(basePos.x, basePos.y, basePos.z + ViewportProjection.ORTHO_Z_STEP)
        assertTrue(basePos.z < borderPos.z && borderPos.z < nextZPos.z)
        assertTrue(basePos.lengthSquared() > borderPos.lengthSquared())
        assertTrue(borderPos.lengthSquared() > nextZPos.lengthSquared())
    }

    @Test
    fun `ShaderCodec encodeOutlineRgb332 round-trips outline colors within 3-3-2 precision`() {
        for (rgb in listOf(0xFFD166, 0x4AA8FF, 0xFFFFFF, 0x000000)) {
            val c = Rgba.hex(rgb)
            val pair = ShaderCodec.encodeOutlineRgb332(c.r(), c.g(), c.b())
            assertTrue(pair.blockLight in 0..15)
            assertTrue(pair.skyLight in 0..15)

            val [r, g, b] = ShaderCodec.decodeOutlineRgb332(pair.blockLight, pair.skyLight)
            assertEquals(c.r(), r, 1f / 7f + 0.001f)
            assertEquals(c.g(), g, 1f / 7f + 0.001f)
            assertEquals(c.b(), b, 1f / 3f + 0.001f)
        }
    }
}
