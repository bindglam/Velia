package io.github.bindglam.velia.animation;

/**
 * Properties of a UI node that can be interpolated by a {@link Transition}.
 *
 * <p>{@link Transition}으로 보간할 수 있는 UI 노드의 속성 유형입니다.</p>
 */
public enum TransitionProperty {
    /**
     * Wildcard targeting every transitionable property, including {@link #LAYOUT}.
     * Avoid on continuously scrolled or panned elements.
     *
     * <p>{@link #LAYOUT}을 포함한 모든 전환 가능 속성을 대상으로 하는 와일드카드입니다.
     * 연속 스크롤 또는 팬/줌 대상 요소에서는 사용을 피해야 합니다.</p>
     */
    ALL,
    /**
     * Computed layout bounds (position and size).
     *
     * <p>계산된 레이아웃 경계(위치 및 크기)입니다.</p>
     */
    LAYOUT,
    /**
     * Visual opacity factor.
     *
     * <p>시각적 불투명도 계수입니다.</p>
     */
    OPACITY,
    /**
     * Background fill color.
     *
     * <p>배경 채우기 색상입니다.</p>
     */
    BACKGROUND,
    /**
     * Border color and stroke appearance.
     *
     * <p>테두리 색상 및 외곽선 표현입니다.</p>
     */
    BORDER,
    /**
     * 2D transform (translation, scale, and rotation).
     *
     * <p>2D 변환(이동, 크기 조절 및 회전)입니다.</p>
     */
    TRANSFORM,
    /**
     * Shared color fallback matching background and border color transitions.
     *
     * <p>배경 및 테두리 색상 전환에 공통으로 일치하는 색상 속성입니다.</p>
     */
    COLOR
}
