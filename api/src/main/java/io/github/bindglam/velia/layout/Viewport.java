package io.github.bindglam.velia.layout;

import io.github.bindglam.velia.geometry.Size2D;

/**
 * Represents logical UI screen dimensions and safe-area margin used as the root layout coordinate space ({@code 1920x1080} default via {@link #FULL_HD}).
 *
 * <p>루트 레이아웃 좌표 공간으로 사용되는 논리 UI 화면 크기 및 안전 여백을 나타내며, 기본값({@link #FULL_HD})은 {@code 1920x1080}입니다.</p>
 *
 * @param logicalWidth Logical viewport width, which must be finite and {@code > 0}. / 논리 뷰포트 너비(유한하고 {@code > 0}이어야 함).
 * @param logicalHeight Logical viewport height, which must be finite and {@code > 0}. / 논리 뷰포트 높이(유한하고 {@code > 0}이어야 함).
 * @param safeMargin Non-negative finite safe margin inset around the viewport edges. / 뷰포트 가장자리의 음수가 아닌 유한한 안전 여백.
 */
public record Viewport(
        float logicalWidth,
        float logicalHeight,
        float safeMargin
) {
    /**
     * Default Full HD logical viewport ({@code 1920x1080}) with zero safe margin.
     *
     * <p>안전 여백이 0인 기본 Full HD 논리 뷰포트({@code 1920x1080}) 상수입니다.</p>
     */
    public static final Viewport FULL_HD = new Viewport(1920f, 1080f, 0f);

    /**
     * Validates that logical dimensions are finite and positive, and that {@code safeMargin} is finite and non-negative.
     *
     * <p>논리 크기가 유한한 양수이며 {@code safeMargin}이 유한하고 음수가 아닌지 검증합니다.</p>
     *
     * @throws IllegalArgumentException if any dimension is non-positive/non-finite or {@code safeMargin < 0} or non-finite. / 크기가 양수가 아니거나 유한하지 않거나, {@code safeMargin < 0}이거나 유한하지 않은 경우.
     */
    public Viewport {
        if (!Float.isFinite(logicalWidth) || logicalWidth <= 0f) {
            throw new IllegalArgumentException("logicalWidth must be finite and > 0: " + logicalWidth);
        }
        if (!Float.isFinite(logicalHeight) || logicalHeight <= 0f) {
            throw new IllegalArgumentException("logicalHeight must be finite and > 0: " + logicalHeight);
        }
        if (!Float.isFinite(safeMargin) || safeMargin < 0f) {
            throw new IllegalArgumentException("safeMargin must be finite and >= 0: " + safeMargin);
        }
    }

    /**
     * Returns the logical viewport dimensions as a {@link Size2D}.
     *
     * <p>논리 뷰포트 크기를 {@link Size2D}로 반환합니다.</p>
     *
     * @return Viewport {@link Size2D} ({@code logicalWidth} by {@code logicalHeight}). / 뷰포트 {@link Size2D} ({@code logicalWidth} x {@code logicalHeight}).
     */
    public Size2D size() {
        return new Size2D(logicalWidth, logicalHeight);
    }
}
