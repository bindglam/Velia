package io.github.bindglam.velia.render;

import io.github.bindglam.velia.geometry.Rect;
import io.github.bindglam.velia.layout.Viewport;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable snapshot of a single painted UI frame delivered to a {@link RenderBackend}.
 *
 * <p>{@link RenderBackend}로 전달되는 단일 UI 프레임의 불변 스냅샷입니다.</p>
 *
 * @param frameNumber monotonically increasing zero-based frame sequence number ({@code >= 0}). / 0부터 단조 증가하는 프레임 순번({@code >= 0}).
 * @param viewport logical screen-space viewport used to lay out this frame. / 이 프레임 레이아웃에 사용된 논리 화면 공간 뷰포트.
 * @param primitives ordered list of screen-space ortho {@link RenderPrimitive} items to draw. / 그릴 화면 공간 직교(ortho) {@link RenderPrimitive} 목록.
 * @param layoutBounds immutable map from element keys to computed layout {@link Rect} bounds. / 요소 키별 계산된 레이아웃 {@link Rect} 경계의 불변 맵.
 */
public record RenderFrame(
        long frameNumber,
        @NotNull Viewport viewport,
        @NotNull List<RenderPrimitive> primitives,
        @NotNull Map<String, Rect> layoutBounds
) {
    /**
     * Validates frame invariants and creates immutable copies of {@code primitives} and {@code layoutBounds}.
     *
     * <p>프레임 불변식을 검증하고 {@code primitives} 및 {@code layoutBounds}의 불변 복사본을 생성합니다.</p>
     *
     * @throws IllegalArgumentException if {@code frameNumber < 0}. / {@code frameNumber < 0}인 경우.
     * @throws NullPointerException if {@code viewport}, {@code primitives}, or {@code layoutBounds} is {@code null}. / {@code viewport}, {@code primitives}, {@code layoutBounds} 중 하나라도 {@code null}인 경우.
     */
    public RenderFrame {
        if (frameNumber < 0) {
            throw new IllegalArgumentException("frameNumber must be >= 0: " + frameNumber);
        }
        Objects.requireNonNull(viewport, "viewport");
        primitives = List.copyOf(primitives);
        layoutBounds = Map.copyOf(layoutBounds);
    }
}
