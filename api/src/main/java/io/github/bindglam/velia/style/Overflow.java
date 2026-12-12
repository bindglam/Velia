package io.github.bindglam.velia.style;

/**
 * Behavior for content extending beyond an element's layout bounds.
 *
 * <p>요소의 레이아웃 경계를 벗어나는 콘텐츠의 처리 방식입니다.</p>
 */
public enum Overflow {
    /**
     * Renders overflowing content outside the element bounds without clipping.
     *
     * <p>클리핑 없이 요소 경계 바깥의 초과 콘텐츠를 그대로 렌더링합니다.</p>
     */
    VISIBLE,
    /**
     * Clips content that extends outside the element bounds.
     *
     * <p>요소 경계를 벗어나는 콘텐츠를 잘라냅니다.</p>
     */
    HIDDEN,
    /**
     * Clips overflowing content and allows scrolling within the element bounds.
     *
     * <p>초과 콘텐츠를 잘라내고 요소 경계 내에서 스크롤할 수 있도록 합니다.</p>
     */
    SCROLL
}
