package io.github.bindglam.velia.runtime;

import io.github.bindglam.velia.geometry.Rgba;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Configuration for the post-effect backdrop blur, vignette, tint, and fade transition behind a Velia UI session.
 *
 * <p>Velia UI 세션 뒤편에 적용되는 포스트 이펙트 배경 블러, 비네트, 틴트 및 페이드 전환 설정입니다.</p>
 *
 * @param enabled          whether the backdrop post-effect is active. / 배경 포스트 이펙트 활성화 여부.
 * @param blurRadius       blur radius in shader units (finite and {@code >= 0}). / 셰이더 단위의 블러 반경(유한하며 {@code >= 0}).
 * @param vignetteStrength vignette darkening intensity within {@code [0, 1]}. / {@code [0, 1]} 범위의 비네트 어둡기 강도.
 * @param tint             full-screen tint color overlaid on the blurred world. / 블러 처리된 월드 위에 덮이는 전체 화면 틴트 색상.
 * @param fadeTicks        number of ticks over which the backdrop fades in ({@code >= 0}). / 배경이 페이드 인되는 틱 수({@code >= 0}).
 */
public record BackdropConfig(
        boolean enabled,
        float blurRadius,
        float vignetteStrength,
        @NotNull Rgba tint,
        int fadeTicks
) {
    /**
     * Disabled backdrop configuration with zero blur, zero vignette, transparent tint, and zero fade ticks.
     *
     * <p>블러 0, 비네트 0, 투명 틴트, 페이드 0틱으로 비활성화된 배경 설정입니다.</p>
     */
    public static final BackdropConfig NONE = new BackdropConfig(false, 0f, 0f, Rgba.TRANSPARENT, 0);

    /**
     * Default backdrop configuration produced by {@link #builder()}.
     *
     * <p>{@link #builder()}가 생성하는 기본 배경 설정입니다.</p>
     */
    public static final BackdropConfig DEFAULT = builder().build();

    /**
     * Validates numeric bounds and non-null {@code tint} for the backdrop configuration.
     *
     * <p>배경 설정의 수치 범위와 null이 아닌 {@code tint}를 검증합니다.</p>
     *
     * @param enabled          whether the backdrop post-effect is active. / 배경 포스트 이펙트 활성화 여부.
     * @param blurRadius       finite blur radius ({@code >= 0}). / 유한한 블러 반경({@code >= 0}).
     * @param vignetteStrength vignette strength within {@code [0, 1]}. / {@code [0, 1]} 범위의 비네트 강도.
     * @param tint             non-null tint color. / null이 아닌 틴트 색상.
     * @param fadeTicks        non-negative fade-in duration in ticks. / 음수가 아닌 페이드 인 틱 수.
     */
    public BackdropConfig {
        if (!Float.isFinite(blurRadius) || blurRadius < 0f) {
            throw new IllegalArgumentException("blurRadius must be finite and >= 0: " + blurRadius);
        }
        if (!Float.isFinite(vignetteStrength) || vignetteStrength < 0f || vignetteStrength > 1f) {
            throw new IllegalArgumentException("vignetteStrength must be within [0, 1]: " + vignetteStrength);
        }
        Objects.requireNonNull(tint, "tint");
        if (fadeTicks < 0) {
            throw new IllegalArgumentException("fadeTicks must be >= 0: " + fadeTicks);
        }
    }

    /**
     * Creates a new mutable {@link Builder} initialized with Velia's default backdrop values.
     *
     * <p>Velia의 기본 배경 값으로 초기화된 새 가변 {@link Builder}를 생성합니다.</p>
     *
     * @return new backdrop configuration builder. / 새 배경 설정 빌더.
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for {@link BackdropConfig}.
     *
     * <p>{@link BackdropConfig}를 구성하기 위한 플루언트 빌더입니다.</p>
     */
    public static final class Builder {
        private boolean enabled = true;
        private float blurRadius = 6f;
        private float vignetteStrength = 0.6f;
        private Rgba tint = Rgba.hex(0x060A14, 0.35f);
        private int fadeTicks = 4;

        private Builder() {}

        /**
         * Enables or disables the backdrop post-effect.
         *
         * <p>배경 포스트 이펙트의 활성화 여부를 설정합니다.</p>
         *
         * @param enabled {@code true} to enable the backdrop. / 배경을 활성화하려면 {@code true}.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder enabled(boolean enabled) { this.enabled = enabled; return this; }

        /**
         * Sets the backdrop blur radius.
         *
         * <p>배경 블러 반경을 설정합니다.</p>
         *
         * @param blurRadius finite blur radius ({@code >= 0}). / 유한한 블러 반경({@code >= 0}).
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder blurRadius(float blurRadius) { this.blurRadius = blurRadius; return this; }

        /**
         * Sets the vignette darkening strength in {@code [0, 1]}.
         *
         * <p>{@code [0, 1]} 범위의 비네트 어둡기 강도를 설정합니다.</p>
         *
         * @param vignetteStrength vignette strength within {@code [0, 1]}. / {@code [0, 1]} 범위의 비네트 강도.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder vignetteStrength(float vignetteStrength) { this.vignetteStrength = vignetteStrength; return this; }

        /**
         * Sets the backdrop overlay tint color.
         *
         * <p>배경 오버레이 틴트 색상을 설정합니다.</p>
         *
         * @param tint non-null tint color. / null이 아닌 틴트 색상.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder tint(@NotNull Rgba tint) { this.tint = tint; return this; }

        /**
         * Sets the fade-in duration in server ticks.
         *
         * <p>서버 틱 단위의 페이드 인 지속 시간을 설정합니다.</p>
         *
         * @param fadeTicks non-negative tick count. / 음수가 아닌 틱 수.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder fadeTicks(int fadeTicks) { this.fadeTicks = fadeTicks; return this; }

        /**
         * Builds a validated {@link BackdropConfig} instance.
         *
         * <p>검증된 {@link BackdropConfig} 인스턴스를 생성합니다.</p>
         *
         * @return constructed backdrop configuration. / 생성된 배경 설정.
         */
        public @NotNull BackdropConfig build() {
            return new BackdropConfig(enabled, blurRadius, vignetteStrength, tint, fadeTicks);
        }
    }
}
