package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Rgba;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Outline highlight configuration for 3D models or UI parts.
 *
 * <p>3D 모델 또는 UI 파트에 적용되는 외곽선 강조 설정입니다.</p>
 *
 * @param enabled Whether the outline is enabled. / 외곽선 활성화 여부.
 * @param color Outline color. / 외곽선 색상.
 * @param thickness Outline thickness, finite and {@code >= 0}. / 외곽선 두께(유한하며 0 이상).
 * @param useVanillaGlow Whether to use Minecraft's vanilla entity glow effect instead of a shader outline. / 셰이더 외곽선 대신 마인크래프트 바닐라 발광 효과를 사용할지 여부.
 */
public record OutlineStyle(
        boolean enabled,
        @NotNull Rgba color,
        float thickness,
        boolean useVanillaGlow
) {
    /**
     * Disabled outline constant.
     *
     * <p>비활성화된 외곽선 상수입니다.</p>
     */
    public static final OutlineStyle NONE = new OutlineStyle(false, Rgba.TRANSPARENT, 0f, false);

    /**
     * Validates outline color and thickness.
     *
     * <p>외곽선 색상과 두께의 유효성을 검증합니다.</p>
     *
     * @throws NullPointerException if {@code color} is {@code null}. / {@code color}가 {@code null}인 경우.
     * @throws IllegalArgumentException if {@code thickness} is not finite or negative. / {@code thickness}가 유한하지 않거나 음수인 경우.
     */
    public OutlineStyle {
        Objects.requireNonNull(color, "color");
        if (!Float.isFinite(thickness) || thickness < 0f) {
            throw new IllegalArgumentException("thickness must be finite and >= 0: " + thickness);
        }
    }

    /**
     * Creates an enabled outline style using vanilla glow.
     *
     * <p>바닐라 발광 효과를 사용하는 활성화된 외곽선 스타일을 생성합니다.</p>
     *
     * @param color Outline color. / 외곽선 색상.
     * @param thickness Outline thickness, finite and {@code >= 0}. / 외곽선 두께(유한하며 0 이상).
     * @return Enabled vanilla-glow outline style. / 활성화된 바닐라 발광 외곽선 스타일.
     */
    public static @NotNull OutlineStyle of(@NotNull Rgba color, float thickness) {
        return new OutlineStyle(true, color, thickness, true);
    }

    /**
     * Creates an enabled shader-based outline style without vanilla glow.
     *
     * <p>바닐라 발광 효과 없이 셰이더 기반 외곽선을 사용하는 스타일을 생성합니다.</p>
     *
     * @param color Outline color. / 외곽선 색상.
     * @param thickness Outline thickness, finite and {@code >= 0}. / 외곽선 두께(유한하며 0 이상).
     * @return Enabled shader outline style. / 활성화된 셰이더 외곽선 스타일.
     */
    public static @NotNull OutlineStyle shader(@NotNull Rgba color, float thickness) {
        return new OutlineStyle(true, color, thickness, false);
    }
}
