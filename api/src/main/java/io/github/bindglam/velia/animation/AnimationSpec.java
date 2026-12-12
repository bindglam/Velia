package io.github.bindglam.velia.animation;

import org.jetbrains.annotations.NotNull;

public sealed interface AnimationSpec permits AnimationSpec.TweenSpec, AnimationSpec.SpringSpec {
    static @NotNull TweenSpec instant() {
        return new TweenSpec(0, Easing.LINEAR);
    }

    static @NotNull TweenSpec tween(int durationTicks) {
        return new TweenSpec(durationTicks, Easing.EASE_OUT_CUBIC);
    }

    static @NotNull TweenSpec tween(int durationTicks, @NotNull Easing easing) {
        return new TweenSpec(durationTicks, easing);
    }

    static @NotNull SpringSpec spring(float stiffness, float damping) {
        return new SpringSpec(stiffness, damping, 1f);
    }

    static @NotNull SpringSpec spring(float stiffness, float damping, float mass) {
        return new SpringSpec(stiffness, damping, mass);
    }

    record TweenSpec(int durationTicks, @NotNull Easing easing) implements AnimationSpec {
        public TweenSpec {
            if (durationTicks < 0) {
                throw new IllegalArgumentException("durationTicks must be >= 0: " + durationTicks);
            }
        }
    }

    record SpringSpec(float stiffness, float damping, float mass) implements AnimationSpec {
        public SpringSpec {
            if (!Float.isFinite(stiffness) || stiffness <= 0f) {
                throw new IllegalArgumentException("stiffness must be > 0: " + stiffness);
            }
            if (!Float.isFinite(damping) || damping < 0f) {
                throw new IllegalArgumentException("damping must be >= 0: " + damping);
            }
            if (!Float.isFinite(mass) || mass <= 0f) {
                throw new IllegalArgumentException("mass must be > 0: " + mass);
            }
        }
    }
}
