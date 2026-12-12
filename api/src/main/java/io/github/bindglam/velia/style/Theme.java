package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.reactive.ContextKey;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Design token theme record providing default colors, typography size, corner radius, and scrollbar styling.
 *
 * <p>기본 색상, 타이포그래피 크기, 모서리 반경 및 스크롤바 스타일을 제공하는 디자인 토큰 테마 레코드입니다.</p>
 *
 * @param defaultFontSize Default font size in pixels, finite and {@code > 0}. / 기본 글꼴 크기(픽셀, 유한하며 0보다 큼).
 * @param surfaceColor Default surface background color. / 기본 표면 배경 색상.
 * @param surfaceHoverColor Hovered surface background color. / 마우스 오버 시 표면 배경 색상.
 * @param accentColor Accent highlight color. / 강조 포인트 색상.
 * @param textPrimary Primary text color. / 기본 텍스트 색상.
 * @param textSecondary Secondary text color. / 보조 텍스트 색상.
 * @param borderColor Default border color. / 기본 테두리 색상.
 * @param cornerRadius Default corner radius. / 기본 모서리 반경.
 * @param scrollbarStyle Default scrollbar style. / 기본 스크롤바 스타일.
 */
public record Theme(
        float defaultFontSize,
        @NotNull Rgba surfaceColor,
        @NotNull Rgba surfaceHoverColor,
        @NotNull Rgba accentColor,
        @NotNull Rgba textPrimary,
        @NotNull Rgba textSecondary,
        @NotNull Rgba borderColor,
        @NotNull CornerRadius cornerRadius,
        @NotNull ScrollbarStyle scrollbarStyle
) {
    /**
     * Default Velia theme instance.
     *
     * <p>기본 Velia 테마 인스턴스입니다.</p>
     */
    public static final Theme DEFAULT = builder().build();

    /**
     * Reactive context key used to provide and consume {@link Theme} across UI subtrees.
     *
     * <p>UI 하위 트리 전반에 걸쳐 {@link Theme}을 제공하고 소비하는 데 사용되는 반응형 컨텍스트 키입니다.</p>
     */
    public static final ContextKey<Theme> CONTEXT_KEY = ContextKey.of("velia:theme", DEFAULT);

    /**
     * Validates theme font size and non-null visual tokens.
     *
     * <p>테마의 글꼴 크기와 null이 아닌 시각 토큰의 유효성을 검증합니다.</p>
     *
     * @throws IllegalArgumentException if {@code defaultFontSize} is not finite or {@code <= 0}. / {@code defaultFontSize}가 유한하지 않거나 0 이하인 경우.
     * @throws NullPointerException if any object component is {@code null}. / 객체 컴포넌트 중 {@code null}이 있는 경우.
     */
    public Theme {
        if (!Float.isFinite(defaultFontSize) || defaultFontSize <= 0f) {
            throw new IllegalArgumentException("defaultFontSize must be finite and > 0: " + defaultFontSize);
        }
        Objects.requireNonNull(surfaceColor, "surfaceColor");
        Objects.requireNonNull(surfaceHoverColor, "surfaceHoverColor");
        Objects.requireNonNull(accentColor, "accentColor");
        Objects.requireNonNull(textPrimary, "textPrimary");
        Objects.requireNonNull(textSecondary, "textSecondary");
        Objects.requireNonNull(borderColor, "borderColor");
        Objects.requireNonNull(cornerRadius, "cornerRadius");
        Objects.requireNonNull(scrollbarStyle, "scrollbarStyle");
    }

    /**
     * Creates a new {@link Builder} initialized with default theme values.
     *
     * <p>기본 테마 값으로 초기화된 새 {@link Builder}를 생성합니다.</p>
     *
     * @return New theme builder. / 새 테마 빌더.
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for constructing {@link Theme} instances.
     *
     * <p>{@link Theme} 인스턴스를 생성하기 위한 가변 빌더입니다.</p>
     */
    public static final class Builder {
        private float defaultFontSize = 14f;
        private Rgba surfaceColor = Rgba.hex(0x16213E, 0.85f);
        private Rgba surfaceHoverColor = Rgba.hex(0x23355E, 0.92f);
        private Rgba accentColor = Rgba.hex(0xFFB84D);
        private Rgba textPrimary = Rgba.WHITE;
        private Rgba textSecondary = Rgba.hex(0x9BA9C2);
        private Rgba borderColor = Rgba.hex(0x304570, 0.8f);
        private CornerRadius cornerRadius = CornerRadius.all(10f);
        private ScrollbarStyle scrollbarStyle = ScrollbarStyle.DEFAULT;

        private Builder() {}

        /**
         * Sets the default font size in pixels.
         *
         * <p>픽셀 단위의 기본 글꼴 크기를 설정합니다.</p>
         *
         * @param defaultFontSize Default font size in pixels, finite and {@code > 0}. / 픽셀 단위의 기본 글꼴 크기(유한하며 0보다 큼).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder defaultFontSize(float defaultFontSize) { this.defaultFontSize = defaultFontSize; return this; }

        /**
         * Sets the default surface background color.
         *
         * <p>기본 표면 배경 색상을 설정합니다.</p>
         *
         * @param surfaceColor Surface color. / 표면 색상.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder surfaceColor(@NotNull Rgba surfaceColor) { this.surfaceColor = surfaceColor; return this; }

        /**
         * Sets the hovered surface background color.
         *
         * <p>마우스 오버 시 표면 배경 색상을 설정합니다.</p>
         *
         * @param surfaceHoverColor Hovered surface color. / 마우스 오버 표면 색상.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder surfaceHoverColor(@NotNull Rgba surfaceHoverColor) { this.surfaceHoverColor = surfaceHoverColor; return this; }

        /**
         * Sets the accent highlight color.
         *
         * <p>강조 포인트 색상을 설정합니다.</p>
         *
         * @param accentColor Accent color. / 강조 색상.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder accentColor(@NotNull Rgba accentColor) { this.accentColor = accentColor; return this; }

        /**
         * Sets the primary text color.
         *
         * <p>기본 텍스트 색상을 설정합니다.</p>
         *
         * @param textPrimary Primary text color. / 기본 텍스트 색상.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder textPrimary(@NotNull Rgba textPrimary) { this.textPrimary = textPrimary; return this; }

        /**
         * Sets the secondary text color.
         *
         * <p>보조 텍스트 색상을 설정합니다.</p>
         *
         * @param textSecondary Secondary text color. / 보조 텍스트 색상.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder textSecondary(@NotNull Rgba textSecondary) { this.textSecondary = textSecondary; return this; }

        /**
         * Sets the default border color.
         *
         * <p>기본 테두리 색상을 설정합니다.</p>
         *
         * @param borderColor Border color. / 테두리 색상.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder borderColor(@NotNull Rgba borderColor) { this.borderColor = borderColor; return this; }

        /**
         * Sets the default corner radius.
         *
         * <p>기본 모서리 반경을 설정합니다.</p>
         *
         * @param cornerRadius Corner radius. / 모서리 반경.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder cornerRadius(@NotNull CornerRadius cornerRadius) { this.cornerRadius = cornerRadius; return this; }

        /**
         * Sets the default scrollbar style.
         *
         * <p>기본 스크롤바 스타일을 설정합니다.</p>
         *
         * @param scrollbarStyle Scrollbar style. / 스크롤바 스타일.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder scrollbarStyle(@NotNull ScrollbarStyle scrollbarStyle) { this.scrollbarStyle = scrollbarStyle; return this; }

        /**
         * Builds an immutable {@link Theme} from this builder's properties.
         *
         * <p>이 빌더의 속성으로부터 불변 {@link Theme}을 생성합니다.</p>
         *
         * @return Built theme instance. / 생성된 테마 인스턴스.
         */
        public @NotNull Theme build() {
            return new Theme(
                    defaultFontSize,
                    surfaceColor,
                    surfaceHoverColor,
                    accentColor,
                    textPrimary,
                    textSecondary,
                    borderColor,
                    cornerRadius,
                    scrollbarStyle
            );
        }
    }
}
