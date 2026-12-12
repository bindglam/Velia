package io.github.bindglam.velia.layout;

import io.github.bindglam.velia.geometry.Insets;
import io.github.bindglam.velia.geometry.Size2D;
import org.jetbrains.annotations.NotNull;

/**
 * Immutable minimum and maximum width/height constraints passed down during UI layout measurement.
 *
 * <p>UI 레이아웃 크기 측정 시 하위로 전달되는 불변 최소/최대 너비 및 높이 제약 조건 레코드입니다.</p>
 *
 * @param minWidth Minimum width, which must be finite and {@code >= 0}. / 최소 너비(유한하고 {@code >= 0}이어야 함).
 * @param maxWidth Maximum width, which must be non-NaN and {@code >= minWidth} (may be {@link Float#POSITIVE_INFINITY}). / 최대 너비(NaN이 아니고 {@code >= minWidth}여야 하며 {@link Float#POSITIVE_INFINITY} 허용).
 * @param minHeight Minimum height, which must be finite and {@code >= 0}. / 최소 높이(유한하고 {@code >= 0}이어야 함).
 * @param maxHeight Maximum height, which must be non-NaN and {@code >= minHeight} (may be {@link Float#POSITIVE_INFINITY}). / 최대 높이(NaN이 아니고 {@code >= minHeight}여야 하며 {@link Float#POSITIVE_INFINITY} 허용).
 */
public record BoxConstraints(
        float minWidth,
        float maxWidth,
        float minHeight,
        float maxHeight
) {
    /**
     * Validates constraint bounds so minimum values are finite and non-negative and maximum values are not NaN and at least their minimums.
     *
     * <p>최소값이 유한하며 음수가 아니고, 최대값이 NaN이 아니며 최소값 이상인지 검증합니다.</p>
     *
     * @throws IllegalArgumentException if any bound violates the constraint invariants. / 경계 값이 제약 조건 불변식을 위반한 경우.
     */
    public BoxConstraints {
        if (!Float.isFinite(minWidth) || minWidth < 0f) {
            throw new IllegalArgumentException("minWidth must be finite and >= 0: " + minWidth);
        }
        if (Float.isNaN(maxWidth) || maxWidth < minWidth) {
            throw new IllegalArgumentException("maxWidth must be >= minWidth: " + maxWidth + " < " + minWidth);
        }
        if (!Float.isFinite(minHeight) || minHeight < 0f) {
            throw new IllegalArgumentException("minHeight must be finite and >= 0: " + minHeight);
        }
        if (Float.isNaN(maxHeight) || maxHeight < minHeight) {
            throw new IllegalArgumentException("maxHeight must be >= minHeight: " + maxHeight + " < " + minHeight);
        }
    }

    /**
     * Creates tight constraints requiring the exact specified width and height.
     *
     * <p>지정된 너비와 높이에 정확히 일치해야 하는 고정(tight) 제약을 생성합니다.</p>
     *
     * @param width Exact required width. / 요구되는 정확한 너비.
     * @param height Exact required height. / 요구되는 정확한 높이.
     * @return Tight {@link BoxConstraints}. / 고정된 {@link BoxConstraints}.
     * @throws IllegalArgumentException if either dimension is invalid. / 치수 중 유효하지 않은 값이 있는 경우.
     */
    public static @NotNull BoxConstraints tight(float width, float height) {
        return new BoxConstraints(width, width, height, height);
    }

    /**
     * Creates tight constraints requiring the exact specified {@link Size2D}.
     *
     * <p>지정된 {@link Size2D}에 정확히 일치해야 하는 고정(tight) 제약을 생성합니다.</p>
     *
     * @param size Exact required size. / 요구되는 정확한 크기.
     * @return Tight {@link BoxConstraints}. / 고정된 {@link BoxConstraints}.
     */
    public static @NotNull BoxConstraints tight(@NotNull Size2D size) {
        return tight(size.width(), size.height());
    }

    /**
     * Creates loose constraints allowing any size from {@code 0} up to the given maximum dimensions.
     *
     * <p>{@code 0}부터 지정된 최대 치수까지 허용하는 느슨한(loose) 제약을 생성합니다.</p>
     *
     * @param maxWidth Maximum allowed width. / 허용되는 최대 너비.
     * @param maxHeight Maximum allowed height. / 허용되는 최대 높이.
     * @return Loose {@link BoxConstraints}. / 느슨한 {@link BoxConstraints}.
     * @throws IllegalArgumentException if either maximum is invalid. / 최대 치수 중 유효하지 않은 값이 있는 경우.
     */
    public static @NotNull BoxConstraints loose(float maxWidth, float maxHeight) {
        return new BoxConstraints(0f, maxWidth, 0f, maxHeight);
    }

    /**
     * Creates completely unbounded constraints from {@code 0} to {@link Float#POSITIVE_INFINITY} on both axes.
     *
     * <p>두 축 모두 {@code 0}부터 {@link Float#POSITIVE_INFINITY}까지 제한이 없는 제약을 생성합니다.</p>
     *
     * @return Unbounded {@link BoxConstraints}. / 무제한 {@link BoxConstraints}.
     */
    public static @NotNull BoxConstraints unbounded() {
        return new BoxConstraints(0f, Float.POSITIVE_INFINITY, 0f, Float.POSITIVE_INFINITY);
    }

    /**
     * Clamps the given {@code size} to satisfy these minimum and maximum bounds.
     *
     * <p>주어진 {@code size}를 이 제약의 최소/최대 범위 내로 제한합니다.</p>
     *
     * @param size Candidate size. / 후보 크기.
     * @return Constrained {@link Size2D}. / 제약이 적용된 {@link Size2D}.
     */
    public @NotNull Size2D constrain(@NotNull Size2D size) {
        float w = Math.clamp(size.width(), minWidth, maxWidth);
        float h = Math.clamp(size.height(), minHeight, maxHeight);
        return new Size2D(w, h);
    }

    /**
     * Reduces these constraints by {@code insets}, preserving infinite maxima and clamping minima to {@code 0}.
     *
     * <p>{@code insets}만큼 이 제약을 축소하며, 무한 최대값은 유지하고 최소값은 {@code 0} 이상으로 고정합니다.</p>
     *
     * @param insets Insets to subtract from the available bounds. / 사용 가능한 경계에서 뺄 여백.
     * @return Deflated {@link BoxConstraints}. / 여백이 차감된 {@link BoxConstraints}.
     */
    public @NotNull BoxConstraints deflate(@NotNull Insets insets) {
        float horiz = insets.horizontal();
        float vert = insets.vertical();
        float nMinW = Math.max(0f, minWidth - horiz);
        float nMaxW = Float.isInfinite(maxWidth) ? Float.POSITIVE_INFINITY : Math.max(nMinW, maxWidth - horiz);
        float nMinH = Math.max(0f, minHeight - vert);
        float nMaxH = Float.isInfinite(maxHeight) ? Float.POSITIVE_INFINITY : Math.max(nMinH, maxHeight - vert);
        return new BoxConstraints(nMinW, nMaxW, nMinH, nMaxH);
    }

    /**
     * Returns whether both width and height have equal minimum and maximum bounds.
     *
     * <p>너비와 높이 모두 최소값과 최대값이 동일한 고정 제약인지 여부를 반환합니다.</p>
     *
     * @return {@code true} if {@code minWidth == maxWidth && minHeight == maxHeight}. / {@code minWidth == maxWidth && minHeight == maxHeight}이면 {@code true}.
     */
    public boolean isTight() {
        return minWidth == maxWidth && minHeight == maxHeight;
    }

    /**
     * Returns whether {@code maxWidth} is finite.
     *
     * <p>{@code maxWidth}가 유한한지 여부를 반환합니다.</p>
     *
     * @return {@code true} if width is bounded by a finite maximum. / 너비 상한이 유한하면 {@code true}.
     */
    public boolean hasBoundedWidth() {
        return Float.isFinite(maxWidth);
    }

    /**
     * Returns whether {@code maxHeight} is finite.
     *
     * <p>{@code maxHeight}가 유한한지 여부를 반환합니다.</p>
     *
     * @return {@code true} if height is bounded by a finite maximum. / 높이 상한이 유한하면 {@code true}.
     */
    public boolean hasBoundedHeight() {
        return Float.isFinite(maxHeight);
    }
}
