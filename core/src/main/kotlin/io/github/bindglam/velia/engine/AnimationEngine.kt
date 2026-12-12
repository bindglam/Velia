package io.github.bindglam.velia.engine

import io.github.bindglam.velia.animation.AnimationSpec
import io.github.bindglam.velia.animation.Transition
import io.github.bindglam.velia.animation.TransitionProperty
import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Transform2D
import io.github.bindglam.velia.geometry.Vec3
import io.github.bindglam.velia.render.DirtyFlags
import io.github.bindglam.velia.runtime.BackdropConfig
import io.github.bindglam.velia.ui.Model3D
import kotlin.math.abs

class AnimatedValue<T>(
    initial: T,
    private val lerpFn: (T, T, Float) -> T,
) {
    var current: T = initial
        private set
    var target: T = initial
        private set
    var active: Boolean = false
        private set

    private var start: T = initial
    private var spec: AnimationSpec = AnimationSpec.instant()
    private var delayRemaining: Int = 0
    private var elapsedTicks: Int = 0
    private var springProgress: Float = 1f
    private var springVelocity: Float = 0f

    fun setTarget(nextTarget: T, transition: Transition?) {
        if (nextTarget == target) return

        val s = transition?.spec()
        if (s == null || (s is AnimationSpec.TweenSpec && s.durationTicks() == 0)) {
            start = nextTarget
            current = nextTarget
            target = nextTarget
            active = false
            return
        }

        start = current
        target = nextTarget
        spec = s
        delayRemaining = transition.delayTicks()
        elapsedTicks = 0
        springProgress = 0f
        springVelocity = 0f
        active = true
    }

    fun step(): Boolean {
        if (!active) return false

        if (delayRemaining > 0) {
            delayRemaining--
            return true
        }

        when (val s = spec) {
            is AnimationSpec.TweenSpec -> {
                elapsedTicks++
                val duration = s.durationTicks().coerceAtLeast(1)
                val rawT = (elapsedTicks.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                val easedT = s.easing().apply(rawT)
                current = lerpFn(start, target, easedT)
                if (elapsedTicks >= duration) {
                    current = target
                    active = false
                }
            }

            is AnimationSpec.SpringSpec -> {
                val dt = 1f / 20f
                val force = -s.stiffness() * (springProgress - 1f) - s.damping() * springVelocity
                val acc = force / s.mass()
                springVelocity += acc * dt
                springProgress += springVelocity * dt
                current = lerpFn(start, target, springProgress)

                if (abs(1f - springProgress) < 0.001f && abs(springVelocity) < 0.001f) {
                    springProgress = 1f
                    springVelocity = 0f
                    current = target
                    active = false
                }
            }
        }
        return true
    }
}

class AnimationEngine {
    data class TickResult(
        val anyAnimated: Boolean,
        val backdropProgress: Float,
    )

    fun tick(
        root: UiNode,
        overlays: List<UiNode>,
        backdrop: BackdropConfig,
        currentBackdropProgress: Float,
    ): TickResult {
        var anyAnimated = false

        var nextBackdropProgress = currentBackdropProgress
        if (backdrop.enabled() && currentBackdropProgress < 1f) {
            nextBackdropProgress = if (backdrop.fadeTicks() <= 0) {
                1f
            } else {
                (currentBackdropProgress + 1f / backdrop.fadeTicks().toFloat()).coerceAtMost(1f)
            }
            anyAnimated = true
        }

        if (tickNode(root)) {
            anyAnimated = true
        }
        for (overlay in overlays) {
            if (tickNode(overlay)) {
                anyAnimated = true
            }
        }

        return TickResult(anyAnimated, nextBackdropProgress)
    }

    private fun tickNode(node: UiNode): Boolean {
        var changed = false
        val transitions = node.element.modifier().transitions()
        val style = node.resolvedStyle

        // 1. Bounds implicit transition
        val layoutTransition = findTransition(transitions, TransitionProperty.LAYOUT)
        if (layoutTransition != null) {
            val anim = node.animatedBounds ?: AnimatedValue(node.bounds) { a, b, t -> a.lerp(b, t) }
                .also { node.animatedBounds = it }
            anim.setTarget(node.bounds, layoutTransition)
            if (anim.step()) {
                changed = true
            }
        } else {
            node.animatedBounds = null
        }

        // 2. Background implicit transition
        val targetBg = style.background() ?: Rgba.TRANSPARENT
        val bgTransition = findTransition(transitions, TransitionProperty.BACKGROUND, TransitionProperty.COLOR)
        if (bgTransition != null) {
            val anim = node.animatedBackground ?: AnimatedValue(targetBg) { a, b, t -> a.lerp(b, t) }
                .also { node.animatedBackground = it }
            anim.setTarget(targetBg, bgTransition)
            if (anim.step()) {
                changed = true
            }
        } else {
            node.animatedBackground = null
        }

        // 3. Border color implicit transition
        val targetBorderColor = style.border()?.color() ?: Rgba.TRANSPARENT
        val borderTransition = findTransition(transitions, TransitionProperty.BORDER, TransitionProperty.COLOR)
        if (borderTransition != null) {
            val anim = node.animatedBorderColor ?: AnimatedValue(targetBorderColor) { a, b, t -> a.lerp(b, t) }
                .also { node.animatedBorderColor = it }
            anim.setTarget(targetBorderColor, borderTransition)
            if (anim.step()) {
                changed = true
            }
        } else {
            node.animatedBorderColor = null
        }

        // 4. Opacity implicit transition
        val targetOpacity = style.opacity() ?: 1f
        val opacityTransition = findTransition(transitions, TransitionProperty.OPACITY)
        if (opacityTransition != null) {
            val anim = node.animatedOpacity ?: AnimatedValue(targetOpacity) { a, b, t ->
                (a + (b - a) * t).coerceIn(0f, 1f)
            }.also { node.animatedOpacity = it }
            anim.setTarget(targetOpacity, opacityTransition)
            if (anim.step()) {
                changed = true
            }
        } else {
            node.animatedOpacity = null
        }

        // 5. Transform2D implicit transition
        val targetTransform = style.transform() ?: Transform2D.IDENTITY
        val transformTransition = findTransition(transitions, TransitionProperty.TRANSFORM)
        if (transformTransition != null) {
            val anim = node.animatedTransform ?: AnimatedValue(targetTransform) { a, b, t -> a.lerp(b, t) }
                .also { node.animatedTransform = it }
            anim.setTarget(targetTransform, transformTransition)
            if (anim.step()) {
                changed = true
            }
        } else {
            node.animatedTransform = null
        }

        // 6. Model3D continuous spin
        val elem = node.element
        if (elem is Model3D && elem.spinVelocity() != Vec3.ZERO) {
            node.currentRotation = node.currentRotation.add(elem.spinVelocity())
            changed = true
        }

        if (changed) {
            node.markDirty(DirtyFlags.PAINT)
        }

        for (child in node.children) {
            if (tickNode(child)) {
                changed = true
            }
        }
        return changed
    }

    private fun findTransition(
        transitions: List<Transition>,
        vararg candidates: TransitionProperty,
    ): Transition? {
        if (transitions.isEmpty()) return null
        var fallbackAll: Transition? = null
        for (tr in transitions) {
            val props = tr.properties()
            for (c in candidates) {
                if (props.contains(c)) {
                    return tr
                }
            }
            if (props.contains(TransitionProperty.ALL)) {
                fallbackAll = tr
            }
        }
        return fallbackAll
    }
}
