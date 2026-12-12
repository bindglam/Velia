package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

/**
 * Immutable directional edge insets representing top, right, bottom, and left spacing in logical UI units.
 *
 * <p>논리 UI 단위로 상단, 우측, 하단, 좌측 여백을 나타내는 불변 방향별 인셋 레코드입니다.</p>
 *
 * @param top Top inset value, which must be finite. / 상단 여백 값(유한해야 함).
 * @param right Right inset value, which must be finite. / 우측 여백 값(유한해야 함).
 * @param bottom Bottom inset value, which must be finite. / 하단 여백 값(유한해야 함).
 * @param left Left inset value, which must be finite. / 좌측 여백 값(유한해야 함).
 */
public record Insets(float top, float right, float bottom, float left) {
    /**
     * Zero insets with all four edges set to {@code 0}.
     *
     * <p>네 방향 모두 {@code 0}으로 설정된 빈 여백 상수입니다.</p>
     */
    public static final Insets ZERO = new Insets(0f, 0f, 0f, 0f);

    /**
     * Validates that all inset components are finite floating-point numbers.
     *
     * <p>모든 여백 구성 요소가 유한한 부동소수점 수인지 검증합니다.</p>
     *
     * @throws IllegalArgumentException if any inset component is NaN or infinite. / 여백 구성 요소 중 NaN 또는 무한대가 있는 경우.
     */
    public Insets {
        if (!Float.isFinite(top) || !Float.isFinite(right) || !Float.isFinite(bottom) || !Float.isFinite(left)) {
            throw new IllegalArgumentException("Insets components must be finite");
        }
    }

    /**
     * Creates uniform insets with the same value on all four sides.
     *
     * <p>네 방향 모두 동일한 값을 가지는 균일 여백을 생성합니다.</p>
     *
     * @param value Inset value applied to top, right, bottom, and left. / 상하좌우에 적용할 여백 값.
     * @return New uniform {@link Insets} instance. / 새로운 균일 {@link Insets} 인스턴스.
     * @throws IllegalArgumentException if {@code value} is not finite. / {@code value}가 유한하지 않은 경우.
     */
    public static @NotNull Insets all(float value) {
        return new Insets(value, value, value, value);
    }

    /**
     * Creates symmetric insets with matching vertical and horizontal values.
     *
     * <p>수직 및 수평 방향이 대칭인 여백을 생성합니다.</p>
     *
     * @param vertical Inset value applied to both top and bottom edges. / 상단과 하단에 적용할 여백 값.
     * @param horizontal Inset value applied to both left and right edges. / 좌측과 우측에 적용할 여백 값.
     * @return New symmetric {@link Insets} instance. / 새로운 대칭 {@link Insets} 인스턴스.
     * @throws IllegalArgumentException if either value is not finite. / 두 값 중 유한하지 않은 값이 있는 경우.
     */
    public static @NotNull Insets symmetric(float vertical, float horizontal) {
        return new Insets(vertical, horizontal, vertical, horizontal);
    }

    /**
     * Creates insets with explicit values for each edge.
     *
     * <p>각 방향에 대해 명시적인 값으로 여백을 생성합니다.</p>
     *
     * @param top Top inset value. / 상단 여백 값.
     * @param right Right inset value. / 우측 여백 값.
     * @param bottom Bottom inset value. / 하단 여백 값.
     * @param left Left inset value. / 좌측 여백 값.
     * @return New {@link Insets} instance. / 새로운 {@link Insets} 인스턴스.
     * @throws IllegalArgumentException if any value is not finite. / 값 중 유한하지 않은 값이 있는 경우.
     */
    public static @NotNull Insets of(float top, float right, float bottom, float left) {
        return new Insets(top, right, bottom, left);
    }

    /**
     * Returns the combined horizontal inset ({@code left + right}).
     *
     * <p>수평 여백의 합({@code left + right})을 반환합니다.</p>
     *
     * @return Sum of left and right insets. / 좌측과 우측 여백의 합.
     */
    public float horizontal() {
        return left + right;
    }

    /**
     * Returns the combined vertical inset ({@code top + bottom}).
     *
     * <p>수직 여백의 합({@code top + bottom})을 반환합니다.</p>
     *
     * @return Sum of top and bottom insets. / 상단과 하단 여백의 합.
     */
    public float vertical() {
        return top + bottom;
    }
}
