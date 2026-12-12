package io.github.bindglam.velia.engine

import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.geometry.Transform3D
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.geometry.Vec3
import io.github.bindglam.velia.ui.ModelPart
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan

object Model3DMath {
    private const val CAMERA_DISTANCE = 3.5f
    private const val FOV_Y_RAD = 45.0 * Math.PI / 180.0

    data class RayHit(
        val part: ModelPart,
        val localHitPoint: Vec3,
        val distance: Float,
    )

    fun combineTransform(base: Transform3D, currentRotation: Vec3, part: Transform3D): Transform3D {
        val combinedRot = currentRotation.add(part.rotationDegrees())
        val rotatedPartTranslation = rotateEuler(
            Vec3.of(
                part.translation().x() * base.scale().x(),
                part.translation().y() * base.scale().y(),
                part.translation().z() * base.scale().z(),
            ),
            currentRotation,
        )
        return Transform3D(
            base.translation().add(rotatedPartTranslation),
            combinedRot,
            Vec3.of(
                base.scale().x() * part.scale().x(),
                base.scale().y() * part.scale().y(),
                base.scale().z() * part.scale().z(),
            ),
        )
    }

    fun project(
        localPoint: Vec3,
        partTransform: Transform3D,
        modelTransform: Transform3D,
        viewportBounds: Rect,
    ): Vec2 {
        val worldPoint = localToWorld(localPoint, partTransform, modelTransform)
        return projectWorld(worldPoint, viewportBounds)
    }

    fun projectWorld(worldPoint: Vec3, viewportBounds: Rect): Vec2 {
        val width = max(1f, viewportBounds.width())
        val height = max(1f, viewportBounds.height())
        val aspect = width / height
        val f = (1.0 / tan(FOV_Y_RAD * 0.5)).toFloat()

        // Camera sits at (0, 0, +CAMERA_DISTANCE) looking toward -Z
        val depth = max(0.1f, CAMERA_DISTANCE - worldPoint.z())
        val ndcX = (worldPoint.x() * f / aspect) / depth
        val ndcY = (worldPoint.y() * f) / depth

        val screenX = viewportBounds.x() + (ndcX * 0.5f + 0.5f) * width
        val screenY = viewportBounds.y() + (0.5f - ndcY * 0.5f) * height
        return Vec2.of(screenX, screenY)
    }

    fun raycastPart(
        screenPos: Vec2,
        viewportBounds: Rect,
        parts: List<ModelPart>,
        modelTransform: Transform3D,
    ): RayHit? {
        if (!viewportBounds.contains(screenPos) || viewportBounds.width() <= 0f || viewportBounds.height() <= 0f) {
            return null
        }

        val width = viewportBounds.width()
        val height = viewportBounds.height()
        val aspect = width / height
        val tanHalfFov = tan(FOV_Y_RAD * 0.5).toFloat()

        val ndcX = ((screenPos.x() - viewportBounds.x()) / width) * 2f - 1f
        val ndcY = 1f - ((screenPos.y() - viewportBounds.y()) / height) * 2f

        val rayOriginWorld = Vec3.of(0f, 0f, CAMERA_DISTANCE)
        val rayDirRaw = Vec3.of(ndcX * aspect * tanHalfFov, ndcY * tanHalfFov, -1f)
        val rayDirWorld = normalize(rayDirRaw)

        var closest: RayHit? = null
        for (part in parts) {
            val localOrigin = worldToLocalPoint(rayOriginWorld, part.localTransform(), modelTransform)
            val localDir = worldToLocalDir(rayDirWorld, part.localTransform(), modelTransform)

            val half = part.hitboxSize().scale(0.5f)
            val center = part.hitboxOffset()
            val minB = center.sub(half)
            val maxB = center.add(half)

            val tHit = intersectAabb(localOrigin, localDir, minB, maxB) ?: continue
            val localHit = localOrigin.add(localDir.scale(tHit))
            val worldHit = localToWorld(localHit, part.localTransform(), modelTransform)
            val worldDist = worldHit.sub(rayOriginWorld).length()

            if (closest == null || worldDist < closest.distance) {
                closest = RayHit(part, localHit, worldDist)
            }
        }
        return closest
    }

    private fun localToWorld(local: Vec3, part: Transform3D, model: Transform3D): Vec3 {
        val scaledPart = Vec3.of(
            local.x() * part.scale().x(),
            local.y() * part.scale().y(),
            local.z() * part.scale().z(),
        )
        val rotatedPart = rotateEuler(scaledPart, part.rotationDegrees()).add(part.translation())
        val scaledModel = Vec3.of(
            rotatedPart.x() * model.scale().x(),
            rotatedPart.y() * model.scale().y(),
            rotatedPart.z() * model.scale().z(),
        )
        return rotateEuler(scaledModel, model.rotationDegrees()).add(model.translation())
    }

    private fun worldToLocalPoint(world: Vec3, part: Transform3D, model: Transform3D): Vec3 {
        val unTranslatedModel = world.sub(model.translation())
        val unRotatedModel = inverseRotateEuler(unTranslatedModel, model.rotationDegrees())
        val unScaledModel = Vec3.of(
            safeDiv(unRotatedModel.x(), model.scale().x()),
            safeDiv(unRotatedModel.y(), model.scale().y()),
            safeDiv(unRotatedModel.z(), model.scale().z()),
        )
        val unTranslatedPart = unScaledModel.sub(part.translation())
        val unRotatedPart = inverseRotateEuler(unTranslatedPart, part.rotationDegrees())
        return Vec3.of(
            safeDiv(unRotatedPart.x(), part.scale().x()),
            safeDiv(unRotatedPart.y(), part.scale().y()),
            safeDiv(unRotatedPart.z(), part.scale().z()),
        )
    }

    private fun worldToLocalDir(worldDir: Vec3, part: Transform3D, model: Transform3D): Vec3 {
        val unRotatedModel = inverseRotateEuler(worldDir, model.rotationDegrees())
        val unScaledModel = Vec3.of(
            safeDiv(unRotatedModel.x(), model.scale().x()),
            safeDiv(unRotatedModel.y(), model.scale().y()),
            safeDiv(unRotatedModel.z(), model.scale().z()),
        )
        val unRotatedPart = inverseRotateEuler(unScaledModel, part.rotationDegrees())
        return Vec3.of(
            safeDiv(unRotatedPart.x(), part.scale().x()),
            safeDiv(unRotatedPart.y(), part.scale().y()),
            safeDiv(unRotatedPart.z(), part.scale().z()),
        )
    }

    fun rotateEuler(v: Vec3, deg: Vec3): Vec3 {
        // Apply X -> Y -> Z rotation
        val rx = Math.toRadians(deg.x().toDouble())
        val ry = Math.toRadians(deg.y().toDouble())
        val rz = Math.toRadians(deg.z().toDouble())

        var x = v.x().toDouble()
        var y = v.y().toDouble()
        var z = v.z().toDouble()

        if (rx != 0.0) {
            val c = cos(rx)
            val s = sin(rx)
            val ny = y * c - z * s
            val nz = y * s + z * c
            y = ny
            z = nz
        }
        if (ry != 0.0) {
            val c = cos(ry)
            val s = sin(ry)
            val nx = x * c + z * s
            val nz = -x * s + z * c
            x = nx
            z = nz
        }
        if (rz != 0.0) {
            val c = cos(rz)
            val s = sin(rz)
            val nx = x * c - y * s
            val ny = x * s + y * c
            x = nx
            y = ny
        }
        return Vec3.of(x.toFloat(), y.toFloat(), z.toFloat())
    }

    private fun inverseRotateEuler(v: Vec3, deg: Vec3): Vec3 {
        // Inverse of X -> Y -> Z is (-Z) -> (-Y) -> (-X)
        val rx = Math.toRadians(-deg.x().toDouble())
        val ry = Math.toRadians(-deg.y().toDouble())
        val rz = Math.toRadians(-deg.z().toDouble())

        var x = v.x().toDouble()
        var y = v.y().toDouble()
        var z = v.z().toDouble()

        if (rz != 0.0) {
            val c = cos(rz)
            val s = sin(rz)
            val nx = x * c - y * s
            val ny = x * s + y * c
            x = nx
            y = ny
        }
        if (ry != 0.0) {
            val c = cos(ry)
            val s = sin(ry)
            val nx = x * c + z * s
            val nz = -x * s + z * c
            x = nx
            z = nz
        }
        if (rx != 0.0) {
            val c = cos(rx)
            val s = sin(rx)
            val ny = y * c - z * s
            val nz = y * s + z * c
            y = ny
            z = nz
        }
        return Vec3.of(x.toFloat(), y.toFloat(), z.toFloat())
    }

    private fun intersectAabb(origin: Vec3, dir: Vec3, minB: Vec3, maxB: Vec3): Float? {
        var tmin = 0f
        var tmax = Float.POSITIVE_INFINITY

        val o = floatArrayOf(origin.x(), origin.y(), origin.z())
        val d = floatArrayOf(dir.x(), dir.y(), dir.z())
        val mn = floatArrayOf(minB.x(), minB.y(), minB.z())
        val mx = floatArrayOf(maxB.x(), maxB.y(), maxB.z())

        for (i in 0..2) {
            if (abs(d[i]) < 1e-6f) {
                if (o[i] < mn[i] || o[i] > mx[i]) {
                    return null
                }
            } else {
                val invD = 1f / d[i]
                var t1 = (mn[i] - o[i]) * invD
                var t2 = (mx[i] - o[i]) * invD
                if (t1 > t2) {
                    val tmp = t1
                    t1 = t2
                    t2 = tmp
                }
                tmin = max(tmin, t1)
                tmax = min(tmax, t2)
                if (tmin > tmax) {
                    return null
                }
            }
        }
        return tmin
    }

    private fun normalize(v: Vec3): Vec3 {
        val len = v.length()
        return if (len <= 1e-6f) Vec3.of(0f, 0f, -1f) else v.scale(1f / len)
    }

    private fun safeDiv(num: Float, den: Float): Float {
        return if (abs(den) < 1e-6f) num else num / den
    }
}
