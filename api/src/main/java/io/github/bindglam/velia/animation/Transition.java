package io.github.bindglam.velia.animation;

import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Configures an animated transition for a set of {@link TransitionProperty} targets using an
 * {@link AnimationSpec} and an optional start delay.
 *
 * <p>{@link TransitionProperty#ALL} and {@link #all(AnimationSpec)} enable
 * {@link TransitionProperty#LAYOUT} transitions. For elements whose position or size changes
 * continuously via scrolling or pan/zoom, scope hover and selection transitions to visual
 * properties ({@link TransitionProperty#BACKGROUND}, {@link TransitionProperty#BORDER},
 * {@link TransitionProperty#OPACITY}, {@link TransitionProperty#TRANSFORM}) via
 * {@link #of(AnimationSpec, TransitionProperty...)}.</p>
 *
 * <p>{@link AnimationSpec}과 선택적 시작 지연을 사용하여 지정된 {@link TransitionProperty} 집합의
 * 애니메이션 전환을 구성합니다.</p>
 *
 * <p>{@link TransitionProperty#ALL} 및 {@link #all(AnimationSpec)}은
 * {@link TransitionProperty#LAYOUT} 전환을 활성화하므로, 스크롤이나 팬/줌으로 위치나 크기가
 * 연속적으로 변하는 요소에는 {@link #of(AnimationSpec, TransitionProperty...)}를 통해 시각 속성
 * ({@link TransitionProperty#BACKGROUND}, {@link TransitionProperty#BORDER},
 * {@link TransitionProperty#OPACITY}, {@link TransitionProperty#TRANSFORM})으로 범위를 제한해야 합니다.</p>
 *
 * @param properties immutable set of properties governed by this transition. / 이 전환이 적용되는 불변 속성 집합.
 * @param spec animation specification controlling interpolation. / 보간 방식을 제어하는 애니메이션 명세.
 * @param delayTicks delay in server ticks before the transition starts ({@code >= 0}). / 전환이 시작되기 전 대기할 서버 틱 수({@code >= 0}).
 */
public record Transition(
        @NotNull Set<TransitionProperty> properties,
        @NotNull AnimationSpec spec,
        int delayTicks
) {
    /**
     * Validates {@code delayTicks} and creates an immutable defensive copy of {@code properties}.
     *
     * <p>{@code delayTicks}를 검증하고 {@code properties}의 불변 방어 복사본을 생성합니다.</p>
     *
     * @throws IllegalArgumentException if {@code delayTicks < 0}. / {@code delayTicks < 0}인 경우.
     */
    public Transition {
        if (delayTicks < 0) {
            throw new IllegalArgumentException("delayTicks must be >= 0: " + delayTicks);
        }
        properties = Set.copyOf(properties);
    }

    /**
     * Returns a no-op transition targeting no properties with an instant specification.
     *
     * <p>대상 속성이 없고 즉시 완료되는 빈 전환을 반환합니다.</p>
     *
     * @return an empty {@link Transition}. / 빈 {@link Transition}.
     */
    public static @NotNull Transition none() {
        return new Transition(Set.of(), AnimationSpec.instant(), 0);
    }

    /**
     * Creates a transition matching {@link TransitionProperty#ALL}, including {@link TransitionProperty#LAYOUT}.
     *
     * <p>Avoid on continuously scrolled or panned elements to prevent layout interpolation lag; prefer
     * {@link #of(AnimationSpec, TransitionProperty...)} with visual properties instead.</p>
     *
     * <p>{@link TransitionProperty#LAYOUT}을 포함한 {@link TransitionProperty#ALL} 대상 전환을 생성합니다.</p>
     *
     * <p>레이아웃 보간 지연을 방지하려면 연속 스크롤 또는 팬/줌 대상 요소에서는 사용을 피하고
     * {@link #of(AnimationSpec, TransitionProperty...)}로 시각 속성만 지정하세요.</p>
     *
     * @param spec animation specification for all properties. / 모든 속성에 적용할 애니메이션 명세.
     * @return a {@link Transition} targeting {@link TransitionProperty#ALL}. / {@link TransitionProperty#ALL}을 대상으로 하는 {@link Transition}.
     */
    public static @NotNull Transition all(@NotNull AnimationSpec spec) {
        return new Transition(EnumSet.of(TransitionProperty.ALL), spec, 0);
    }

    /**
     * Creates a transition scoped to the specified {@code properties}, falling back to
     * {@link #all(AnimationSpec)} if no properties are supplied.
     *
     * <p>지정한 {@code properties}로 범위가 제한된 전환을 생성하며, 속성이 주어지지 않으면
     * {@link #all(AnimationSpec)}으로 대체합니다.</p>
     *
     * @param spec animation specification for the selected properties. / 선택된 속성에 적용할 애니메이션 명세.
     * @param properties properties to animate; empty varargs targets {@link TransitionProperty#ALL}. / 애니메이션할 속성 목록(비어 있으면 {@link TransitionProperty#ALL} 대상).
     * @return a configured {@link Transition}. / 구성된 {@link Transition}.
     */
    public static @NotNull Transition of(@NotNull AnimationSpec spec, @NotNull TransitionProperty... properties) {
        if (properties.length == 0) {
            return all(spec);
        }
        EnumSet<TransitionProperty> set = EnumSet.noneOf(TransitionProperty.class);
        Collections.addAll(set, properties);
        return new Transition(set, spec, 0);
    }

    /**
     * Returns a copy of this transition with the specified start delay in ticks.
     *
     * <p>지정한 틱 단위 시작 지연을 적용한 이 전환의 복사본을 반환합니다.</p>
     *
     * @param delayTicks delay in server ticks before starting (must be {@code >= 0}). / 시작 전 대기할 서버 틱 수({@code >= 0}이어야 함).
     * @return a new {@link Transition} with the updated delay. / 지연 시간이 변경된 새 {@link Transition}.
     */
    public @NotNull Transition withDelay(int delayTicks) {
        return new Transition(properties, spec, delayTicks);
    }
}
