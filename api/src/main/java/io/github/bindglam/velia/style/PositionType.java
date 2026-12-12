package io.github.bindglam.velia.style;

/**
 * Layout positioning mode for an element within its parent container.
 *
 * <p>부모 컨테이너 내에서 요소의 레이아웃 배치 모드입니다.</p>
 */
public enum PositionType {
    /**
     * Positioned according to normal parent flow layout.
     *
     * <p>일반적인 부모 흐름 레이아웃에 따라 배치됩니다.</p>
     */
    RELATIVE,
    /**
     * Positioned explicitly relative to the parent container via inset offsets, outside normal flow.
     *
     * <p>일반 흐름에서 벗어나 인셋 오프셋을 통해 부모 컨테이너 기준으로 명시적으로 배치됩니다.</p>
     */
    ABSOLUTE
}
