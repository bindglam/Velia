package io.github.bindglam.velia.layout;

import io.github.bindglam.velia.geometry.Size2D;
import org.jetbrains.annotations.NotNull;

/**
 * Strategy interface defining how a container {@link LayoutNode} measures and arranges its children.
 *
 * <p>컨테이너 {@link LayoutNode}가 자식을 측정하고 배치하는 방식을 정의하는 전략 인터페이스입니다.</p>
 */
@FunctionalInterface
public interface LayoutPolicy {
    /**
     * Performs layout measurement and positioning for {@code container} under {@code constraints}.
     *
     * <p>{@code constraints} 조건에서 {@code container}의 레이아웃 측정 및 배치를 수행합니다.</p>
     *
     * @param container Container node being laid out. / 레이아웃을 수행할 컨테이너 노드.
     * @param constraints Constraints applied to the container. / 컨테이너에 적용되는 제약 조건.
     * @return Resulting {@link Size2D} of the container. / 컨테이너의 최종 {@link Size2D}.
     */
    @NotNull Size2D layout(@NotNull LayoutNode container, @NotNull BoxConstraints constraints);
}
