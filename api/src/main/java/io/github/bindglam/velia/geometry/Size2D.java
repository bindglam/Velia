package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

/**
 * Immutable 2D size with finite, non-negative width and height.
 *
 * <p>유한하며 음수가 아닌 너비와 높이를 가지는 불변 2D 크기 레코드입니다.</p>
 *
 * @param width Width in logical units, which must be finite and {@code >= 0}. / 논리 단위 너비(유한하고 {@code >= 0}이어야 함).
 * @param height Height in logical units, which must be finite and {@code >= 0}. / 논리 단위 높이(유한하고 {@code >= 0}이어야 함).
 */
public record Size2D(float width, float height) {
    /**
     * Zero size {@code (0, 0)}.
     *
     * <p>크기가 {@code (0, 0)}인 상수입니다.</p>
     */
    public static final Size2D ZERO = new Size2D(0f, 0f);

    /**
     * Validates that both width and height are finite and non-negative.
     *
     * <p>너비와 높이가 모두 유한하고 음수가 아닌지 검증합니다.</p>
     *
     * @throws IllegalArgumentException if either dimension is not finite or negative. / 너비 또는 높이가 유한하지 않거나 음수인 경우.
     */
    public Size2D {
        if (!Float.isFinite(width) || !Float.isFinite(height) || width < 0f || height < 0f) {
            throw new IllegalArgumentException("Size2D must be finite and non-negative: (" + width + ", " + height + ")");
        }
    }

    /**
     * Creates a {@link Size2D} with the given dimensions.
     *
     * <p>지정된 치수로 {@link Size2D}를 생성합니다.</p>
     *
     * @param width Non-negative finite width. / 음수가 아닌 유한한 너비.
     * @param height Non-negative finite height. / 음수가 아닌 유한한 높이.
     * @return New {@link Size2D} instance. / 새로운 {@link Size2D} 인스턴스.
     * @throws IllegalArgumentException if either dimension is invalid. / 치수 중 유효하지 않은 값이 있는 경우.
     */
    public static @NotNull Size2D of(float width, float height) {
        return new Size2D(width, height);
    }

    /**
     * Returns whether this size has zero area ({@code width <= 0 || height <= 0}).
     *
     * <p>이 크기의 면적이 0인지({@code width <= 0 || height <= 0}) 여부를 반환합니다.</p>
     *
     * @return {@code true} if width or height is less than or equal to {@code 0}. / 너비 또는 높이가 {@code 0} 이하이면 {@code true}.
     */
    public boolean isEmpty() {
        return width <= 0f || height <= 0f;
    }
}
