package io.github.bindglam.velia.animation;

import org.jetbrains.annotations.NotNull;

/**
 * Defines how an animated property interpolates over time, either as a duration-based tween
 * ({@link TweenSpec}) or a physics-based spring ({@link SpringSpec}).
 *
 * <p>애니메이션 대상 속성이 시간에 따라 보간되는 방식을 정의하며,
 * 기간 기반 트윈({@link TweenSpec}) 또는 물리 기반 스프링({@link SpringSpec})으로 표현됩니다.</p>
 */
public sealed interface AnimationSpec permits AnimationSpec.TweenSpec, AnimationSpec.SpringSpec {
    /**
     * Creates an instant animation specification with zero duration and linear easing.
     *
     * <p>지속 시간이 0틱이고 선형 이징을 사용하는 즉시 완료 애니메이션 명세를 생성합니다.</p>
     *
     * @return a zero-duration {@link TweenSpec}. / 지속 시간이 0인 {@link TweenSpec}.
     */
    static @NotNull TweenSpec instant() {
        return new TweenSpec(0, Easing.LINEAR);
    }

    /**
     * Creates a duration-based tween specification using {@link Easing#EASE_OUT_CUBIC}.
     *
     * <p>{@link Easing#EASE_OUT_CUBIC} 이징을 사용하는 기간 기반 트윈 명세를 생성합니다.</p>
     *
     * @param durationTicks animation duration in server ticks (must be {@code >= 0}). / 서버 틱 단위의 애니메이션 지속 시간({@code >= 0}이어야 함).
     * @return a new {@link TweenSpec}. / 새 {@link TweenSpec}.
     */
    static @NotNull TweenSpec tween(int durationTicks) {
        return new TweenSpec(durationTicks, Easing.EASE_OUT_CUBIC);
    }

    /**
     * Creates a duration-based tween specification with the given easing curve.
     *
     * <p>지정한 이징 곡선을 사용하는 기간 기반 트윈 명세를 생성합니다.</p>
     *
     * @param durationTicks animation duration in server ticks (must be {@code >= 0}). / 서버 틱 단위의 애니메이션 지속 시간({@code >= 0}이어야 함).
     * @param easing the easing curve applied to normalized progress. / 정규화된 진행률에 적용할 이징 곡선.
     * @return a new {@link TweenSpec}. / 새 {@link TweenSpec}.
     */
    static @NotNull TweenSpec tween(int durationTicks, @NotNull Easing easing) {
        return new TweenSpec(durationTicks, easing);
    }

    /**
     * Creates a damped spring animation specification with default mass {@code 1.0f}.
     *
     * <p>기본 질량 {@code 1.0f}를 사용하는 감쇠 스프링 애니메이션 명세를 생성합니다.</p>
     *
     * @param stiffness spring stiffness constant (must be finite and {@code > 0}). / 스프링 강성 상수(유한하며 {@code > 0}이어야 함).
     * @param damping spring damping coefficient (must be finite and {@code >= 0}). / 스프링 감쇠 계수(유한하며 {@code >= 0}이어야 함).
     * @return a new {@link SpringSpec}. / 새 {@link SpringSpec}.
     */
    static @NotNull SpringSpec spring(float stiffness, float damping) {
        return new SpringSpec(stiffness, damping, 1f);
    }

    /**
     * Creates a damped spring animation specification with custom stiffness, damping, and mass.
     *
     * <p>강성, 감쇠, 질량을 직접 지정하여 감쇠 스프링 애니메이션 명세를 생성합니다.</p>
     *
     * @param stiffness spring stiffness constant (must be finite and {@code > 0}). / 스프링 강성 상수(유한하며 {@code > 0}이어야 함).
     * @param damping spring damping coefficient (must be finite and {@code >= 0}). / 스프링 감쇠 계수(유한하며 {@code >= 0}이어야 함).
     * @param mass simulated mass (must be finite and {@code > 0}). / 시뮬레이션 질량(유한하며 {@code > 0}이어야 함).
     * @return a new {@link SpringSpec}. / 새 {@link SpringSpec}.
     */
    static @NotNull SpringSpec spring(float stiffness, float damping, float mass) {
        return new SpringSpec(stiffness, damping, mass);
    }

    /**
     * Duration-based tween specification that interpolates with an {@link Easing} curve.
     *
     * <p>{@link Easing} 곡선을 사용하여 지정된 틱 동안 보간하는 트윈 애니메이션 명세입니다.</p>
     *
     * @param durationTicks animation duration in server ticks ({@code >= 0}). / 서버 틱 단위의 애니메이션 지속 시간({@code >= 0}).
     * @param easing easing function applied over the tween duration. / 트윈 지속 시간 동안 적용할 이징 함수.
     */
    record TweenSpec(int durationTicks, @NotNull Easing easing) implements AnimationSpec {
        /**
         * Validates that {@code durationTicks} is non-negative.
         *
         * <p>{@code durationTicks}가 음수가 아닌지 검증합니다.</p>
         *
         * @throws IllegalArgumentException if {@code durationTicks < 0}. / {@code durationTicks < 0}인 경우.
         */
        public TweenSpec {
            if (durationTicks < 0) {
                throw new IllegalArgumentException("durationTicks must be >= 0: " + durationTicks);
            }
        }
    }

    /**
     * Physics-based damped spring specification driven by stiffness, damping, and mass.
     *
     * <p>강성, 감쇠 및 질량으로 구동되는 물리 기반 감쇠 스프링 애니메이션 명세입니다.</p>
     *
     * @param stiffness spring stiffness constant (finite and {@code > 0}). / 스프링 강성 상수(유한하며 {@code > 0}).
     * @param damping spring damping coefficient (finite and {@code >= 0}). / 스프링 감쇠 계수(유한하며 {@code >= 0}).
     * @param mass simulated mass (finite and {@code > 0}). / 시뮬레이션 질량(유한하며 {@code > 0}).
     */
    record SpringSpec(float stiffness, float damping, float mass) implements AnimationSpec {
        /**
         * Validates that stiffness, damping, and mass are finite and within valid physical bounds.
         *
         * <p>강성, 감쇠 및 질량이 유한하며 유효한 물리적 범위 내에 있는지 검증합니다.</p>
         *
         * @throws IllegalArgumentException if any parameter is non-finite or out of range. / 매개변수가 유한하지 않거나 허용 범위를 벗어난 경우.
         */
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
