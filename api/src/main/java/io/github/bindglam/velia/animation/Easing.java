package io.github.bindglam.velia.animation;

/**
 * Functional curve mapping normalized animation progress {@code t} in {@code [0, 1]} to an
 * interpolated output factor.
 *
 * <p>{@code [0, 1]} 범위의 정규화된 애니메이션 진행률 {@code t}를 보간 계수로 변환하는 함수형 이징 곡선입니다.</p>
 */
@FunctionalInterface
public interface Easing {
    /**
     * Linear easing with constant velocity ({@code f(t) = t}).
     *
     * <p>일정한 속도로 진행되는 선형 이징입니다({@code f(t) = t}).</p>
     */
    Easing LINEAR = t -> t;

    /**
     * Quadratic ease-in curve accelerating from zero velocity.
     *
     * <p>0의 속도에서 가속하며 시작하는 2차 ease-in 곡선입니다.</p>
     */
    Easing EASE_IN_QUAD = t -> t * t;

    /**
     * Quadratic ease-out curve decelerating to zero velocity.
     *
     * <p>0의 속도로 감속하며 끝나는 2차 ease-out 곡선입니다.</p>
     */
    Easing EASE_OUT_QUAD = t -> 1f - (1f - t) * (1f - t);

    /**
     * Quadratic ease-in-out curve accelerating then decelerating symmetrically.
     *
     * <p>전반부에서 가속하고 후반부에서 대칭적으로 감속하는 2차 ease-in-out 곡선입니다.</p>
     */
    Easing EASE_IN_OUT_QUAD = t -> t < 0.5f ? 2f * t * t : 1f - (float) Math.pow(-2f * t + 2f, 2) / 2f;

    /**
     * Cubic ease-in curve accelerating steeply from zero velocity.
     *
     * <p>0의 속도에서 가파르게 가속하며 시작하는 3차 ease-in 곡선입니다.</p>
     */
    Easing EASE_IN_CUBIC = t -> t * t * t;

    /**
     * Cubic ease-out curve decelerating smoothly to zero velocity.
     *
     * <p>0의 속도로 부드럽게 감속하며 끝나는 3차 ease-out 곡선입니다.</p>
     */
    Easing EASE_OUT_CUBIC = t -> 1f - (float) Math.pow(1f - t, 3);

    /**
     * Cubic ease-in-out curve accelerating then decelerating symmetrically.
     *
     * <p>전반부에서 가속하고 후반부에서 대칭적으로 감속하는 3차 ease-in-out 곡선입니다.</p>
     */
    Easing EASE_IN_OUT_CUBIC = t -> t < 0.5f ? 4f * t * t * t : 1f - (float) Math.pow(-2f * t + 2f, 3) / 2f;

    /**
     * Back ease-out curve that slightly overshoots {@code 1.0} before settling.
     *
     * <p>{@code 1.0}을 약간 초과(overshoot)한 뒤 안착하는 back ease-out 곡선입니다.</p>
     */
    Easing EASE_OUT_BACK = t -> {
        float c1 = 1.70158f;
        float c3 = c1 + 1f;
        return 1f + c3 * (float) Math.pow(t - 1f, 3) + c1 * (float) Math.pow(t - 1f, 2);
    };

    /**
     * Evaluates this easing curve at normalized progress {@code t}.
     *
     * <p>정규화된 진행률 {@code t}에 대해 이 이징 곡선 값을 계산합니다.</p>
     *
     * @param t normalized progress typically in {@code [0, 1]}. / 일반적으로 {@code [0, 1]} 범위의 정규화된 진행률.
     * @return the eased interpolation factor. / 계산된 이징 보간 계수.
     */
    float apply(float t);
}
