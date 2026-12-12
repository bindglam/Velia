package io.github.bindglam.velia.style;

/**
 * Cross-axis alignment options for children inside a flex, box, or stack container.
 *
 * <p>플렉스, 박스 또는 스택 컨테이너 내부 자식 요소의 교차축 정렬 옵션입니다.</p>
 */
public enum AlignItems {
    /**
     * Aligns children to the start of the cross axis.
     *
     * <p>자식 요소를 교차축의 시작 지점에 정렬합니다.</p>
     */
    START,
    /**
     * Centers children along the cross axis.
     *
     * <p>자식 요소를 교차축의 중앙에 정렬합니다.</p>
     */
    CENTER,
    /**
     * Aligns children to the end of the cross axis.
     *
     * <p>자식 요소를 교차축의 끝 지점에 정렬합니다.</p>
     */
    END,
    /**
     * Stretches children to fill the container along the cross axis.
     *
     * <p>자식 요소를 교차축을 따라 컨테이너 크기에 맞게 늘립니다.</p>
     */
    STRETCH
}
