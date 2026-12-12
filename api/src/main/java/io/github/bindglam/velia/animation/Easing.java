package io.github.bindglam.velia.animation;

@FunctionalInterface
public interface Easing {
    Easing LINEAR = t -> t;
    Easing EASE_IN_QUAD = t -> t * t;
    Easing EASE_OUT_QUAD = t -> 1f - (1f - t) * (1f - t);
    Easing EASE_IN_OUT_QUAD = t -> t < 0.5f ? 2f * t * t : 1f - (float) Math.pow(-2f * t + 2f, 2) / 2f;
    Easing EASE_IN_CUBIC = t -> t * t * t;
    Easing EASE_OUT_CUBIC = t -> 1f - (float) Math.pow(1f - t, 3);
    Easing EASE_IN_OUT_CUBIC = t -> t < 0.5f ? 4f * t * t * t : 1f - (float) Math.pow(-2f * t + 2f, 3) / 2f;
    Easing EASE_OUT_BACK = t -> {
        float c1 = 1.70158f;
        float c3 = c1 + 1f;
        return 1f + c3 * (float) Math.pow(t - 1f, 3) + c1 * (float) Math.pow(t - 1f, 2);
    };

    float apply(float t);
}
