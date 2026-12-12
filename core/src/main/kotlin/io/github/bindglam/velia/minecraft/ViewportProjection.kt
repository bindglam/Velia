package io.github.bindglam.velia.minecraft

import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.layout.Viewport
import org.bukkit.Location
import org.joml.Quaternionf
import org.joml.Vector2f
import org.joml.Vector3f
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.tan

object ViewportProjection {
    const val DEFAULT_PLANE_DISTANCE: Float = 1.4f
    const val DEFAULT_VERTICAL_FOV_DEG: Float = 85f
    const val Z_STEP: Float = 0.0012f

    const val ORTHO_SENTINEL_Y: Float = 10000f
    const val ORTHO_OUTLINE_SENTINEL_Y: Float = 20000f
    const val ORTHO_Z_BASE: Float = 0.20f
    const val ORTHO_Z_STEP: Float = 0.004f
    const val ORTHO_Z_MODEL3D_OUTLINE: Float = 1.75f
    const val ORTHO_Z_MODEL3D: Float = 2.50f
    const val ORTHO_Z_OVERLAY_BASE: Float = 3.20f
    const val ORTHO_Z_CURSOR: Float = 3.90f

    data class CameraBasis(
        val origin: Vector3f,
        val forward: Vector3f,
        val right: Vector3f,
        val up: Vector3f,
        val planeWidth: Float,
        val planeHeight: Float,
        val planeDistance: Float,
        val yawDeg: Float,
        val pitchDeg: Float,
    )

    data class LineTransform(
        val worldCenter: Vector3f,
        val lengthWorld: Float,
        val thicknessWorld: Float,
        val angleRad: Float,
    )

    data class OrthoLineTransform(
        val translation: Vector3f,
        val lengthIso: Float,
        val thicknessIso: Float,
        val angleRad: Float,
    )

    fun basisFromLocation(
        eyeLocation: Location,
        viewport: Viewport,
        planeDistance: Float = DEFAULT_PLANE_DISTANCE,
        verticalFovDeg: Float = DEFAULT_VERTICAL_FOV_DEG,
    ): CameraBasis {
        val origin = Vector3f(
            eyeLocation.x.toFloat(),
            eyeLocation.y.toFloat(),
            eyeLocation.z.toFloat(),
        )
        return basisFromYawPitch(
            origin = origin,
            yawDeg = eyeLocation.yaw,
            pitchDeg = eyeLocation.pitch,
            viewport = viewport,
            planeDistance = planeDistance,
            verticalFovDeg = verticalFovDeg,
        )
    }

    fun basisFromYawPitch(
        origin: Vector3f,
        yawDeg: Float,
        pitchDeg: Float,
        viewport: Viewport,
        planeDistance: Float = DEFAULT_PLANE_DISTANCE,
        verticalFovDeg: Float = DEFAULT_VERTICAL_FOV_DEG,
    ): CameraBasis {
        val yawRad = Math.toRadians(yawDeg.toDouble())
        val pitchRad = Math.toRadians(pitchDeg.toDouble())

        // Minecraft forward vector: (-sin(yaw)*cos(pitch), -sin(pitch), cos(yaw)*cos(pitch))
        val cosPitch = cos(pitchRad)
        val forward = Vector3f(
            (-sin(yawRad) * cosPitch).toFloat(),
            (-sin(pitchRad)).toFloat(),
            (cos(yawRad) * cosPitch).toFloat(),
        ).normalize()

        // Screen-right in Minecraft view space (looking along forward, world up = +Y):
        // forward x worldUp gives screen-right
        val worldUp = Vector3f(0f, 1f, 0f)
        val right = Vector3f(forward).cross(worldUp)
        if (right.lengthSquared() < 1e-6f) {
            right.set(1f, 0f, 0f)
        } else {
            right.normalize()
        }
        val up = Vector3f(right).cross(forward).normalize()

        val aspect = viewport.logicalWidth() / viewport.logicalHeight()
        val planeHeight = (2.0 * planeDistance * tan(Math.toRadians(verticalFovDeg * 0.5))).toFloat()
        val planeWidth = planeHeight * aspect

        return CameraBasis(
            origin = Vector3f(origin),
            forward = forward,
            right = right,
            up = up,
            planeWidth = planeWidth,
            planeHeight = planeHeight,
            planeDistance = planeDistance,
            yawDeg = yawDeg,
            pitchDeg = pitchDeg,
        )
    }

    fun toWorldPosition(
        basis: CameraBasis,
        viewport: Viewport,
        screenX: Float,
        screenY: Float,
        zOrder: Int,
    ): Vector3f {
        val normX = (screenX / viewport.logicalWidth()) - 0.5f
        val normY = 0.5f - (screenY / viewport.logicalHeight())

        val depthOffset = basis.planeDistance - zOrder * Z_STEP
        val result = Vector3f(basis.origin)
        result.fma(depthOffset, basis.forward)
        result.fma(normX * basis.planeWidth, basis.right)
        result.fma(normY * basis.planeHeight, basis.up)
        return result
    }

    fun toPlaneSize(
        basis: CameraBasis,
        viewport: Viewport,
        widthPx: Float,
        heightPx: Float,
    ): Vector2f {
        return Vector2f(
            (widthPx / viewport.logicalWidth()) * basis.planeWidth,
            (heightPx / viewport.logicalHeight()) * basis.planeHeight,
        )
    }

    fun baseFacingQuaternion(basis: CameraBasis): Quaternionf {
        // Maps local -Z toward camera (-basis.forward), matching ItemDisplayRenderer's built-in 180-deg Y flip
        return Quaternionf().lookAlong(basis.forward, basis.up).conjugate()
    }

    fun textFacingQuaternion(basis: CameraBasis): Quaternionf {
        // TextDisplay front face is +Z with +X going right; rotate 180 deg around Y from baseFacingQuaternion
        return baseFacingQuaternion(basis).rotateY(Math.PI.toFloat())
    }

    fun lineGeometry(
        basis: CameraBasis,
        viewport: Viewport,
        from: Vec2,
        to: Vec2,
        thicknessPx: Float,
        zOrder: Int,
    ): LineTransform {
        val midX = (from.x() + to.x()) * 0.5f
        val midY = (from.y() + to.y()) * 0.5f
        val worldCenter = toWorldPosition(basis, viewport, midX, midY, zOrder)

        val dxPx = to.x() - from.x()
        val dyPx = to.y() - from.y()
        val dxWorld = (dxPx / viewport.logicalWidth()) * basis.planeWidth
        val dyWorld = (-dyPx / viewport.logicalHeight()) * basis.planeHeight
        val lengthWorld = hypot(dxWorld, dyWorld)
        val thicknessWorld = (thicknessPx / viewport.logicalHeight()) * basis.planeHeight
        val angleRad = atan2(dyWorld, dxWorld)

        return LineTransform(worldCenter, lengthWorld, thicknessWorld, angleRad)
    }

    fun toOrthoTranslation(viewport: Viewport, screenX: Float, screenY: Float, orthoZ: Float): Vector3f {
        val halfH = viewport.logicalHeight() * 0.5f
        val halfW = viewport.logicalWidth() * 0.5f
        return Vector3f((screenX - halfW) / halfH, ORTHO_SENTINEL_Y + (halfH - screenY) / halfH, orthoZ)
    }

    fun toOrthoSize(viewport: Viewport, widthPx: Float, heightPx: Float): Vector2f {
        val halfH = viewport.logicalHeight() * 0.5f
        return Vector2f(widthPx / halfH, heightPx / halfH)
    }

    fun orthoZFor(zOrder: Int, overlayZBase: Int = 500): Float {
        return if (zOrder >= overlayZBase) {
            ORTHO_Z_OVERLAY_BASE + (zOrder - overlayZBase) * ORTHO_Z_STEP
        } else {
            ORTHO_Z_BASE + zOrder * ORTHO_Z_STEP
        }
    }

    fun orthoLineGeometry(
        viewport: Viewport,
        from: Vec2,
        to: Vec2,
        thicknessPx: Float,
        orthoZ: Float,
    ): OrthoLineTransform {
        val midX = (from.x() + to.x()) * 0.5f
        val midY = (from.y() + to.y()) * 0.5f
        val halfH = viewport.logicalHeight() * 0.5f
        val dxIso = (to.x() - from.x()) / halfH
        val dyIso = (from.y() - to.y()) / halfH
        return OrthoLineTransform(
            translation = toOrthoTranslation(viewport, midX, midY, orthoZ),
            lengthIso = hypot(dxIso, dyIso),
            thicknessIso = thicknessPx / halfH,
            angleRad = atan2(dyIso, dxIso),
        )
    }
}
