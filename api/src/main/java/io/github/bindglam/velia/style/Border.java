package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Rgba;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Border stroke width and color applied around an element's bounds.
 *
 * <p>요소의 경계 주위에 적용되는 테두리 두께와 색상입니다.</p>
 *
 * @param width Border thickness in pixels, finite and {@code >= 0}. / 픽셀 단위의 테두리 두께(유한하며 0 이상).
 * @param color Border color. / 테두리 색상.
 */
public record Border(float width, @NotNull Rgba color) {
    /**
     * Border constant representing no visible border.
     *
     * <p>표시되는 테두리가 없음을 나타내는 상수입니다.</p>
     */
    public static final Border NONE = new Border(0f, Rgba.TRANSPARENT);

    /**
     * Validates border width and color.
     *
     * <p>테두리 두께와 색상의 유효성을 검증합니다.</p>
     *
     * @throws IllegalArgumentException if {@code width} is not finite or negative. / {@code width}가 유한하지 않거나 음수인 경우.
     * @throws NullPointerException if {@code color} is {@code null}. / {@code color}가 {@code null}인 경우.
     */
    public Border {
        if (!Float.isFinite(width) || width < 0f) {
            throw new IllegalArgumentException("Border width must be finite and >= 0: " + width);
        }
        Objects.requireNonNull(color, "color");
    }

    /**
     * Creates a border with the given width and color.
     *
     * <p>지정한 두께와 색상으로 테두리를 생성합니다.</p>
     *
     * @param width Border thickness in pixels, finite and {@code >= 0}. / 픽셀 단위의 테두리 두께(유한하며 0 이상).
     * @param color Border color. / 테두리 색상.
     * @return Created border instance. / 생성된 테두리 인스턴스.
     */
    public static @NotNull Border of(float width, @NotNull Rgba color) {
        return new Border(width, color);
    }
}
