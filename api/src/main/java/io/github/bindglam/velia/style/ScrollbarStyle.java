package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Rgba;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Visual and sizing configuration for scrollbars rendered on scrollable containers.
 *
 * <p>스크롤 가능한 컨테이너에 렌더링되는 스크롤바의 시각 및 크기 설정입니다.</p>
 *
 * @param visible Whether the scrollbar is visible. / 스크롤바 표시 여부.
 * @param width Scrollbar track width in pixels, finite and {@code >= 0}. / 스크롤바 트랙 너비(픽셀, 유한하며 0 이상).
 * @param minThumbLength Minimum scrollbar thumb length in pixels, finite and {@code >= 0}. / 스크롤바 썸(thumb)의 최소 길이(픽셀, 유한하며 0 이상).
 * @param thumbRadius Corner radius of the scrollbar thumb. / 스크롤바 썸의 모서리 반경.
 * @param trackColor Background color of the scrollbar track. / 스크롤바 트랙의 배경 색상.
 * @param thumbColor Default color of the scrollbar thumb. / 스크롤바 썸의 기본 색상.
 * @param thumbHoverColor Color of the scrollbar thumb when hovered. / 마우스 오버 시 스크롤바 썸의 색상.
 * @param thumbDragColor Color of the scrollbar thumb while being dragged. / 드래그 중일 때 스크롤바 썸의 색상.
 */
public record ScrollbarStyle(
        boolean visible,
        float width,
        float minThumbLength,
        @NotNull CornerRadius thumbRadius,
        @NotNull Rgba trackColor,
        @NotNull Rgba thumbColor,
        @NotNull Rgba thumbHoverColor,
        @NotNull Rgba thumbDragColor
) {
    /**
     * Default scrollbar style instance.
     *
     * <p>기본 스크롤바 스타일 인스턴스입니다.</p>
     */
    public static final ScrollbarStyle DEFAULT = builder().build();

    /**
     * Validates scrollbar dimensions and non-null color and radius properties.
     *
     * <p>스크롤바 크기와 null이 아닌 색상 및 모서리 반경 속성의 유효성을 검증합니다.</p>
     *
     * @throws IllegalArgumentException if {@code width} or {@code minThumbLength} is not finite or negative. / {@code width} 또는 {@code minThumbLength}가 유한하지 않거나 음수인 경우.
     * @throws NullPointerException if any object component is {@code null}. / 객체 컴포넌트 중 {@code null}이 있는 경우.
     */
    public ScrollbarStyle {
        if (!Float.isFinite(width) || width < 0f) {
            throw new IllegalArgumentException("width must be finite and >= 0: " + width);
        }
        if (!Float.isFinite(minThumbLength) || minThumbLength < 0f) {
            throw new IllegalArgumentException("minThumbLength must be finite and >= 0: " + minThumbLength);
        }
        Objects.requireNonNull(thumbRadius, "thumbRadius");
        Objects.requireNonNull(trackColor, "trackColor");
        Objects.requireNonNull(thumbColor, "thumbColor");
        Objects.requireNonNull(thumbHoverColor, "thumbHoverColor");
        Objects.requireNonNull(thumbDragColor, "thumbDragColor");
    }

    /**
     * Creates a new {@link Builder} initialized with default scrollbar values.
     *
     * <p>기본 스크롤바 값으로 초기화된 새 {@link Builder}를 생성합니다.</p>
     *
     * @return New scrollbar style builder. / 새 스크롤바 스타일 빌더.
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for constructing {@link ScrollbarStyle} instances.
     *
     * <p>{@link ScrollbarStyle} 인스턴스를 생성하기 위한 가변 빌더입니다.</p>
     */
    public static final class Builder {
        private boolean visible = true;
        private float width = 6f;
        private float minThumbLength = 24f;
        private CornerRadius thumbRadius = CornerRadius.all(3f);
        private Rgba trackColor = Rgba.hex(0x0D1321, 0.45f);
        private Rgba thumbColor = Rgba.hex(0x7F8EA3, 0.7f);
        private Rgba thumbHoverColor = Rgba.hex(0xA6B5C9, 0.9f);
        private Rgba thumbDragColor = Rgba.hex(0xFFB84D, 1f);

        private Builder() {
        }

        /**
         * Sets whether the scrollbar is visible.
         *
         * <p>스크롤바 표시 여부를 설정합니다.</p>
         *
         * @param visible Whether the scrollbar is visible. / 스크롤바 표시 여부.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder visible(boolean visible) {
            this.visible = visible;
            return this;
        }

        /**
         * Sets the scrollbar width in pixels.
         *
         * <p>픽셀 단위의 스크롤바 너비를 설정합니다.</p>
         *
         * @param width Scrollbar width in pixels, finite and {@code >= 0}. / 픽셀 단위의 스크롤바 너비(유한하며 0 이상).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder width(float width) {
            this.width = width;
            return this;
        }

        /**
         * Sets the minimum thumb length in pixels.
         *
         * <p>픽셀 단위의 최소 썸 길이를 설정합니다.</p>
         *
         * @param minThumbLength Minimum thumb length in pixels, finite and {@code >= 0}. / 픽셀 단위의 최소 썸 길이(유한하며 0 이상).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder minThumbLength(float minThumbLength) {
            this.minThumbLength = minThumbLength;
            return this;
        }

        /**
         * Sets the corner radius of the scrollbar thumb.
         *
         * <p>스크롤바 썸의 모서리 반경을 설정합니다.</p>
         *
         * @param thumbRadius Thumb corner radius. / 썸 모서리 반경.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder thumbRadius(@NotNull CornerRadius thumbRadius) {
            this.thumbRadius = thumbRadius;
            return this;
        }

        /**
         * Sets the scrollbar track background color.
         *
         * <p>스크롤바 트랙의 배경 색상을 설정합니다.</p>
         *
         * @param trackColor Track color. / 트랙 색상.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder trackColor(@NotNull Rgba trackColor) {
            this.trackColor = trackColor;
            return this;
        }

        /**
         * Sets the default scrollbar thumb color.
         *
         * <p>스크롤바 썸의 기본 색상을 설정합니다.</p>
         *
         * @param thumbColor Thumb color. / 썸 색상.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder thumbColor(@NotNull Rgba thumbColor) {
            this.thumbColor = thumbColor;
            return this;
        }

        /**
         * Sets the scrollbar thumb color when hovered.
         *
         * <p>마우스 오버 시 스크롤바 썸 색상을 설정합니다.</p>
         *
         * @param thumbHoverColor Hovered thumb color. / 마우스 오버 썸 색상.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder thumbHoverColor(@NotNull Rgba thumbHoverColor) {
            this.thumbHoverColor = thumbHoverColor;
            return this;
        }

        /**
         * Sets the scrollbar thumb color while dragging.
         *
         * <p>드래그 중 스크롤바 썸 색상을 설정합니다.</p>
         *
         * @param thumbDragColor Dragged thumb color. / 드래그 썸 색상.
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder thumbDragColor(@NotNull Rgba thumbDragColor) {
            this.thumbDragColor = thumbDragColor;
            return this;
        }

        /**
         * Builds an immutable {@link ScrollbarStyle} from this builder's properties.
         *
         * <p>이 빌더의 속성으로부터 불변 {@link ScrollbarStyle}을 생성합니다.</p>
         *
         * @return Built scrollbar style. / 생성된 스크롤바 스타일.
         */
        public @NotNull ScrollbarStyle build() {
            return new ScrollbarStyle(
                    visible,
                    width,
                    minThumbLength,
                    thumbRadius,
                    trackColor,
                    thumbColor,
                    thumbHoverColor,
                    thumbDragColor
            );
        }
    }
}
