package io.github.bindglam.velia.render;

/**
 * Pipeline invalidation flags marking which stages need to be recomputed for a UI node.
 *
 * <p>UI 노드에서 어떤 렌더링 파이프라인 단계를 다시 계산해야 하는지 표시하는 변경 추적 플래그입니다.</p>
 */
public enum DirtyFlags {
    /**
     * Marks the node subtree for element-to-node reconciliation.
     *
     * <p>노드 하위 트리의 요소-노드 재조정(reconciliation)이 필요함을 표시합니다.</p>
     */
    RECONCILE,
    /**
     * Marks the node for layout measurement and positioning.
     *
     * <p>노드의 레이아웃 크기 측정 및 배치가 필요함을 표시합니다.</p>
     */
    LAYOUT,
    /**
     * Marks the node for re-emitting {@link RenderPrimitive} draw commands.
     *
     * <p>노드의 {@link RenderPrimitive} 그리기 명령을 다시 생성해야 함을 표시합니다.</p>
     */
    PAINT,
    /**
     * Marks the node's transform state as dirty.
     *
     * <p>노드의 변환 상태가 변경되어 갱신이 필요함을 표시합니다.</p>
     */
    TRANSFORM,
    /**
     * Marks the node's clipping region as dirty.
     *
     * <p>노드의 클리핑 영역이 변경되어 갱신이 필요함을 표시합니다.</p>
     */
    CLIP
}
