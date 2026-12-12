package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

/**
 * Immutable RGBA color with normalized floating-point channels in the range {@code [0, 1]}.
 *
 * <p>{@code [0, 1]} 범위의 정규화된 부동소수점 채널을 사용하는 불변 RGBA 색상 레코드입니다.</p>
 *
 * @param r Red channel in {@code [0, 1]}. / {@code [0, 1]} 범위의 빨강 채널.
 * @param g Green channel in {@code [0, 1]}. / {@code [0, 1]} 범위의 초록 채널.
 * @param b Blue channel in {@code [0, 1]}. / {@code [0, 1]} 범위의 파랑 채널.
 * @param a Alpha channel in {@code [0, 1]}. / {@code [0, 1]} 범위의 알파 채널.
 */
public record Rgba(float r, float g, float b, float a) {
    /**
     * Fully transparent black color {@code (0, 0, 0, 0)}.
     *
     * <p>완전 투명한 검정색 {@code (0, 0, 0, 0)} 상수입니다.</p>
     */
    public static final Rgba TRANSPARENT = new Rgba(0f, 0f, 0f, 0f);

    /**
     * Opaque white color {@code (1, 1, 1, 1)}.
     *
     * <p>불투명한 흰색 {@code (1, 1, 1, 1)} 상수입니다.</p>
     */
    public static final Rgba WHITE = new Rgba(1f, 1f, 1f, 1f);

    /**
     * Opaque black color {@code (0, 0, 0, 1)}.
     *
     * <p>불투명한 검정색 {@code (0, 0, 0, 1)} 상수입니다.</p>
     */
    public static final Rgba BLACK = new Rgba(0f, 0f, 0f, 1f);

    /**
     * Validates that every color channel is finite and within {@code [0, 1]}.
     *
     * <p>모든 색상 채널이 유한하며 {@code [0, 1]} 범위 내에 있는지 검증합니다.</p>
     *
     * @throws IllegalArgumentException if any channel is not finite or outside {@code [0, 1]}. / 채널이 유한하지 않거나 {@code [0, 1]} 범위를 벗어난 경우.
     */
    public Rgba {
        validateChannel("r", r);
        validateChannel("g", g);
        validateChannel("b", b);
        validateChannel("a", a);
    }

    private static void validateChannel(String name, float value) {
        if (!Float.isFinite(value) || value < 0f || value > 1f) {
            throw new IllegalArgumentException("Rgba channel '" + name + "' must be within [0, 1]: " + value);
        }
    }

    /**
     * Creates an {@link Rgba} color from normalized {@code [0, 1]} channel values.
     *
     * <p>정규화된 {@code [0, 1]} 채널 값으로 {@link Rgba} 색상을 생성합니다.</p>
     *
     * @param r Red channel in {@code [0, 1]}. / 빨강 채널({@code [0, 1]}).
     * @param g Green channel in {@code [0, 1]}. / 초록 채널({@code [0, 1]}).
     * @param b Blue channel in {@code [0, 1]}. / 파랑 채널({@code [0, 1]}).
     * @param a Alpha channel in {@code [0, 1]}. / 알파 채널({@code [0, 1]}).
     * @return New {@link Rgba} color. / 새로운 {@link Rgba} 색상.
     * @throws IllegalArgumentException if any channel is outside {@code [0, 1]} or not finite. / 채널이 {@code [0, 1]} 범위를 벗어나거나 유한하지 않은 경우.
     */
    public static @NotNull Rgba of(float r, float g, float b, float a) {
        return new Rgba(r, g, b, a);
    }

    /**
     * Creates an opaque {@link Rgba} color from 8-bit {@code 0..255} RGB components (clamped).
     *
     * <p>범위가 고정되는 8비트 {@code 0..255} RGB 값으로부터 불투명한 {@link Rgba} 색상을 생성합니다.</p>
     *
     * @param r Red channel ({@code 0..255}). / 빨강 채널({@code 0..255}).
     * @param g Green channel ({@code 0..255}). / 초록 채널({@code 0..255}).
     * @param b Blue channel ({@code 0..255}). / 파랑 채널({@code 0..255}).
     * @return New opaque {@link Rgba} color. / 새로운 불투명 {@link Rgba} 색상.
     */
    public static @NotNull Rgba rgb(int r, int g, int b) {
        return rgba(r, g, b, 255);
    }

    /**
     * Creates an {@link Rgba} color from 8-bit {@code 0..255} RGBA components (clamped).
     *
     * <p>범위가 고정되는 8비트 {@code 0..255} RGBA 값으로부터 {@link Rgba} 색상을 생성합니다.</p>
     *
     * @param r Red channel ({@code 0..255}). / 빨강 채널({@code 0..255}).
     * @param g Green channel ({@code 0..255}). / 초록 채널({@code 0..255}).
     * @param b Blue channel ({@code 0..255}). / 파랑 채널({@code 0..255}).
     * @param a Alpha channel ({@code 0..255}). / 알파 채널({@code 0..255}).
     * @return New {@link Rgba} color. / 새로운 {@link Rgba} 색상.
     */
    public static @NotNull Rgba rgba(int r, int g, int b, int a) {
        return new Rgba(clampByte(r) / 255f, clampByte(g) / 255f, clampByte(b) / 255f, clampByte(a) / 255f);
    }

    /**
     * Creates an opaque {@link Rgba} color from a packed {@code 0xRRGGBB} integer.
     *
     * <p>패킹된 {@code 0xRRGGBB} 정수로부터 불투명한 {@link Rgba} 색상을 생성합니다.</p>
     *
     * @param rgb Packed RGB color integer. / 패킹된 RGB 색상 정수.
     * @return New opaque {@link Rgba} color. / 새로운 불투명 {@link Rgba} 색상.
     */
    public static @NotNull Rgba hex(int rgb) {
        return hex(rgb, 1f);
    }

    /**
     * Creates an {@link Rgba} color from a packed {@code 0xRRGGBB} integer and explicit normalized alpha.
     *
     * <p>패킹된 {@code 0xRRGGBB} 정수와 명시적 정규화 알파 값으로 {@link Rgba} 색상을 생성합니다.</p>
     *
     * @param rgb Packed RGB color integer. / 패킹된 RGB 색상 정수.
     * @param alpha Alpha channel in {@code [0, 1]}. / {@code [0, 1]} 범위의 알파 채널.
     * @return New {@link Rgba} color. / 새로운 {@link Rgba} 색상.
     * @throws IllegalArgumentException if {@code alpha} is outside {@code [0, 1]} or not finite. / {@code alpha}가 {@code [0, 1]} 범위를 벗어나거나 유한하지 않은 경우.
     */
    public static @NotNull Rgba hex(int rgb, float alpha) {
        float r = ((rgb >>> 16) & 0xFF) / 255f;
        float g = ((rgb >>> 8) & 0xFF) / 255f;
        float b = (rgb & 0xFF) / 255f;
        return new Rgba(r, g, b, alpha);
    }

    /**
     * Creates an {@link Rgba} color from a packed {@code 0xAARRGGBB} integer.
     *
     * <p>패킹된 {@code 0xAARRGGBB} 정수로부터 {@link Rgba} 색상을 생성합니다.</p>
     *
     * @param argb Packed ARGB color integer. / 패킹된 ARGB 색상 정수.
     * @return New {@link Rgba} color. / 새로운 {@link Rgba} 색상.
     */
    public static @NotNull Rgba argb(int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255f;
        return hex(argb, a);
    }

    /**
     * Returns a copy of this color with the specified normalized alpha value.
     *
     * <p>지정된 정규화 알파 값으로 교체된 이 색상의 복사본을 반환합니다.</p>
     *
     * @param alpha New alpha channel in {@code [0, 1]}. / {@code [0, 1]} 범위의 새 알파 채널.
     * @return New {@link Rgba} color with updated alpha. / 알파가 변경된 새로운 {@link Rgba} 색상.
     * @throws IllegalArgumentException if {@code alpha} is outside {@code [0, 1]} or not finite. / {@code alpha}가 {@code [0, 1]} 범위를 벗어나거나 유한하지 않은 경우.
     */
    public @NotNull Rgba withAlpha(float alpha) {
        return new Rgba(r, g, b, alpha);
    }

    /**
     * Packs this color into a 32-bit {@code 0xAARRGGBB} integer.
     *
     * <p>이 색상을 32비트 {@code 0xAARRGGBB} 정수로 패킹합니다.</p>
     *
     * @return Packed ARGB integer. / 패킹된 ARGB 정수.
     */
    public int toArgb() {
        int ia = Math.round(a * 255f) & 0xFF;
        int ir = Math.round(r * 255f) & 0xFF;
        int ig = Math.round(g * 255f) & 0xFF;
        int ib = Math.round(b * 255f) & 0xFF;
        return (ia << 24) | (ir << 16) | (ig << 8) | ib;
    }

    /**
     * Packs the RGB channels of this color into a 24-bit {@code 0xRRGGBB} integer, omitting alpha.
     *
     * <p>알파를 제외하고 이 색상의 RGB 채널을 24비트 {@code 0xRRGGBB} 정수로 패킹합니다.</p>
     *
     * @return Packed 24-bit RGB integer. / 패킹된 24비트 RGB 정수.
     */
    public int toRgb24() {
        int ir = Math.round(r * 255f) & 0xFF;
        int ig = Math.round(g * 255f) & 0xFF;
        int ib = Math.round(b * 255f) & 0xFF;
        return (ir << 16) | (ig << 8) | ib;
    }

    /**
     * Linearly interpolates toward {@code target} by factor {@code t}, clamping channels to {@code [0, 1]}.
     *
     * <p>보간 계수 {@code t}만큼 {@code target} 방향으로 선형 보간하며, 각 채널을 {@code [0, 1]} 범위로 고정합니다.</p>
     *
     * @param target Target color. / 목표 색상.
     * @param t Interpolation factor. / 보간 계수.
     * @return Interpolated {@link Rgba} color. / 보간된 {@link Rgba} 색상.
     */
    public @NotNull Rgba lerp(@NotNull Rgba target, float t) {
        return new Rgba(
                clamp01(r + (target.r - r) * t),
                clamp01(g + (target.g - g) * t),
                clamp01(b + (target.b - b) * t),
                clamp01(a + (target.a - a) * t)
        );
    }

    private static int clampByte(int v) {
        return Math.clamp(v, 0, 255);
    }

    private static float clamp01(float v) {
        return Math.clamp(v, 0f, 1f);
    }
}
