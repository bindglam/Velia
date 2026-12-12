package io.github.bindglam.velia.style;

import org.jetbrains.annotations.NotNull;

/**
 * Per-corner rounding radii in pixels for rectangular elements.
 *
 * <p>사각형 요소의 각 모서리에 적용되는 픽셀 단위 둥글기 반경입니다.</p>
 *
 * @param topLeft Top-left corner radius in pixels. / 좌측 상단 모서리 반경(픽셀).
 * @param topRight Top-right corner radius in pixels. / 우측 상단 모서리 반경(픽셀).
 * @param bottomRight Bottom-right corner radius in pixels. / 우측 하단 모서리 반경(픽셀).
 * @param bottomLeft Bottom-left corner radius in pixels. / 좌측 하단 모서리 반경(픽셀).
 */
public record CornerRadius(float topLeft, float topRight, float bottomRight, float bottomLeft) {
    /**
     * Corner radius with all four corners set to zero.
     *
     * <p>네 모서리의 반경이 모두 0인 상수입니다.</p>
     */
    public static final CornerRadius ZERO = new CornerRadius(0f, 0f, 0f, 0f);

    /**
     * Validates that all four corner radii are finite and non-negative.
     *
     * <p>네 모서리 반경이 모두 유한하며 음수가 아닌지 검증합니다.</p>
     *
     * @throws IllegalArgumentException if any corner radius is not finite or negative. / 모서리 반경 중 유한하지 않거나 음수인 값이 있는 경우.
     */
    public CornerRadius {
        validate("topLeft", topLeft);
        validate("topRight", topRight);
        validate("bottomRight", bottomRight);
        validate("bottomLeft", bottomLeft);
    }

    private static void validate(String name, float v) {
        if (!Float.isFinite(v) || v < 0f) {
            throw new IllegalArgumentException("CornerRadius '" + name + "' must be finite and >= 0: " + v);
        }
    }

    /**
     * Creates a uniform corner radius applied to all four corners.
     *
     * <p>네 모서리 모두에 동일한 반경을 적용한 인스턴스를 생성합니다.</p>
     *
     * @param radius Uniform corner radius in pixels, finite and {@code >= 0}. / 모든 모서리에 적용할 반경(픽셀, 유한하며 0 이상).
     * @return Created corner radius instance. / 생성된 모서리 반경 인스턴스.
     */
    public static @NotNull CornerRadius all(float radius) {
        return new CornerRadius(radius, radius, radius, radius);
    }

    /**
     * Creates a corner radius with explicit values for each corner.
     *
     * <p>각 모서리별 반경을 지정하여 인스턴스를 생성합니다.</p>
     *
     * @param topLeft Top-left corner radius in pixels. / 좌측 상단 모서리 반경(픽셀).
     * @param topRight Top-right corner radius in pixels. / 우측 상단 모서리 반경(픽셀).
     * @param bottomRight Bottom-right corner radius in pixels. / 우측 하단 모서리 반경(픽셀).
     * @param bottomLeft Bottom-left corner radius in pixels. / 좌측 하단 모서리 반경(픽셀).
     * @return Created corner radius instance. / 생성된 모서리 반경 인스턴스.
     */
    public static @NotNull CornerRadius of(float topLeft, float topRight, float bottomRight, float bottomLeft) {
        return new CornerRadius(topLeft, topRight, bottomRight, bottomLeft);
    }
}
