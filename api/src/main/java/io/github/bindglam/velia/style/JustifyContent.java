package io.github.bindglam.velia.style;

/**
 * Main-axis distribution options for children inside a flex, box, or stack container.
 *
 * <p>플렉스, 박스 또는 스택 컨테이너 내부 자식 요소의 주축 배치 정렬 옵션입니다.</p>
 */
public enum JustifyContent {
    /**
     * Packs children toward the start of the main axis.
     *
     * <p>자식 요소를 주축의 시작 지점에 모아 배치합니다.</p>
     */
    START,
    /**
     * Centers children along the main axis.
     *
     * <p>자식 요소를 주축의 중앙에 배치합니다.</p>
     */
    CENTER,
    /**
     * Packs children toward the end of the main axis.
     *
     * <p>자식 요소를 주축의 끝 지점에 모아 배치합니다.</p>
     */
    END,
    /**
     * Distributes children evenly with the first at the start and the last at the end.
     *
     * <p>첫 번째 요소는 시작, 마지막 요소는 끝에 두고 사이 간격을 균등하게 배분합니다.</p>
     */
    SPACE_BETWEEN,
    /**
     * Distributes children evenly with equal half-sized space around outer edges.
     *
     * <p>모든 요소 주위에 균등한 여백을 두고 배치하며 양 끝 여백은 사이 간격의 절반이 됩니다.</p>
     */
    SPACE_AROUND,
    /**
     * Distributes children with equal spacing between all items and container edges.
     *
     * <p>모든 요소 사이와 컨테이너 양 끝 간격이 모두 동일하도록 배치합니다.</p>
     */
    SPACE_EVENLY
}
