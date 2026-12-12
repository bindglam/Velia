package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Vec2;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Drop shadow effect parameters applied behind a styled element.
 *
 * <p>스타일이 적용된 요소 뒤에 그려지는 그림자 효과 매개변수입니다.</p>
 *
 * @param color Shadow color. / 그림자 색상.
 * @param offset Shadow offset in pixels. / 픽셀 단위의 그림자 오프셋.
 * @param blurRadius Blur radius in pixels, finite and {@code >= 0}. / 픽셀 단위의 흐림 반경(유한하며 0 이상).
 * @param spread Spread expansion in pixels, finite. / 픽셀 단위의 확장 크기(유한한 값).
 */
public record Shadow(
        @NotNull Rgba color,
        @NotNull Vec2 offset,
        float blurRadius,
        float spread
) {
    /**
     * Shadow constant representing no visible shadow.
     *
     * <p>표시되는 그림자가 없음을 나타내는 상수입니다.</p>
     */
    public static final Shadow NONE = new Shadow(Rgba.TRANSPARENT, Vec2.ZERO, 0f, 0f);

    /**
     * Validates shadow color, offset, blur radius, and spread.
     *
     * <p>그림자 색상, 오프셋, 흐림 반경 및 확장 값의 유효성을 검증합니다.</p>
     *
     * @throws NullPointerException if {@code color} or {@code offset} is {@code null}. / {@code color} 또는 {@code offset}이 {@code null}인 경우.
     * @throws IllegalArgumentException if {@code blurRadius} is not finite or negative, or {@code spread} is not finite. / {@code blurRadius}가 유한하지 않거나 음수이거나 {@code spread}가 유한하지 않은 경우.
     */
    public Shadow {
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(offset, "offset");
        if (!Float.isFinite(blurRadius) || blurRadius < 0f) {
            throw new IllegalArgumentException("blurRadius must be finite and >= 0: " + blurRadius);
        }
        if (!Float.isFinite(spread)) {
            throw new IllegalArgumentException("spread must be finite: " + spread);
        }
    }

    /**
     * Creates a centered shadow with zero offset and zero spread.
     *
     * <p>오프셋과 확장이 0인 중앙 그림자를 생성합니다.</p>
     *
     * @param color Shadow color. / 그림자 색상.
     * @param blurRadius Blur radius in pixels, finite and {@code >= 0}. / 픽셀 단위의 흐림 반경(유한하며 0 이상).
     * @return Created shadow instance. / 생성된 그림자 인스턴스.
     */
    public static @NotNull Shadow of(@NotNull Rgba color, float blurRadius) {
        return new Shadow(color, Vec2.ZERO, blurRadius, 0f);
    }

    /**
     * Creates a shadow with explicit color, offset, blur radius, and spread.
     *
     * <p>색상, 오프셋, 흐림 반경 및 확장을 지정하여 그림자를 생성합니다.</p>
     *
     * @param color Shadow color. / 그림자 색상.
     * @param offset Shadow offset in pixels. / 픽셀 단위의 그림자 오프셋.
     * @param blurRadius Blur radius in pixels, finite and {@code >= 0}. / 픽셀 단위의 흐림 반경(유한하며 0 이상).
     * @param spread Spread expansion in pixels, finite. / 픽셀 단위의 확장 크기(유한한 값).
     * @return Created shadow instance. / 생성된 그림자 인스턴스.
     */
    public static @NotNull Shadow of(@NotNull Rgba color, @NotNull Vec2 offset, float blurRadius, float spread) {
        return new Shadow(color, offset, blurRadius, spread);
    }
}
