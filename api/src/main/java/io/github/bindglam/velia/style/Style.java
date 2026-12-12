package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Insets;
import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Transform2D;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Immutable bag of cross-element layout and visual style properties.
 *
 * <p>Holds shared layout properties ({@code width}, {@code height}, min/max bounds, {@code margin},
 * {@code padding}, {@code positionType}, insets, {@code flexGrow}, {@code flexShrink}, {@code overflow},
 * {@code zIndex}, {@code pointerEvents}) and visual properties ({@code background}, {@code border},
 * {@code cornerRadius}, {@code shadow}, {@code opacity}, {@code transform}). Element-specific properties
 * reside on their owning elements (such as {@code Text}, {@code Flex}, {@code Box}, and {@code Stack}).</p>
 *
 * <p>여러 UI 요소에 공통으로 적용되는 레이아웃 속성({@code width}, {@code height}, 최소/최대 크기, {@code margin},
 * {@code padding}, {@code positionType}, 인셋, {@code flexGrow}, {@code flexShrink}, {@code overflow},
 * {@code zIndex}, {@code pointerEvents})과 시각 속성({@code background}, {@code border},
 * {@code cornerRadius}, {@code shadow}, {@code opacity}, {@code transform})을 담는 불변 스타일 객체입니다.
 * 요소별 고유 속성은 각 요소({@code Text}, {@code Flex}, {@code Box}, {@code Stack} 등)에 정의됩니다.</p>
 */
public final class Style {
    /**
     * Empty style with all properties unset ({@code null}).
     *
     * <p>모든 속성이 설정되지 않은({@code null}) 빈 스타일 상수입니다.</p>
     */
    public static final Style EMPTY = builder().build();

    private final @Nullable Length width;
    private final @Nullable Length height;
    private final @Nullable Length minWidth;
    private final @Nullable Length maxWidth;
    private final @Nullable Length minHeight;
    private final @Nullable Length maxHeight;
    private final @Nullable Insets margin;
    private final @Nullable Insets padding;
    private final @Nullable PositionType positionType;
    private final @Nullable Length top;
    private final @Nullable Length right;
    private final @Nullable Length bottom;
    private final @Nullable Length left;
    private final @Nullable Float flexGrow;
    private final @Nullable Float flexShrink;
    private final @Nullable Overflow overflow;
    private final @Nullable Integer zIndex;
    private final @Nullable PointerEvents pointerEvents;

    private final @Nullable Rgba background;
    private final @Nullable Border border;
    private final @Nullable CornerRadius cornerRadius;
    private final @Nullable Shadow shadow;
    private final @Nullable Float opacity;
    private final @Nullable Transform2D transform;

    private Style(Builder b) {
        this.width = b.width;
        this.height = b.height;
        this.minWidth = b.minWidth;
        this.maxWidth = b.maxWidth;
        this.minHeight = b.minHeight;
        this.maxHeight = b.maxHeight;
        this.margin = b.margin;
        this.padding = b.padding;
        this.positionType = b.positionType;
        this.top = b.top;
        this.right = b.right;
        this.bottom = b.bottom;
        this.left = b.left;
        this.flexGrow = b.flexGrow;
        this.flexShrink = b.flexShrink;
        this.overflow = b.overflow;
        this.zIndex = b.zIndex;
        this.pointerEvents = b.pointerEvents;
        this.background = b.background;
        this.border = b.border;
        this.cornerRadius = b.cornerRadius;
        this.shadow = b.shadow;
        this.opacity = b.opacity;
        this.transform = b.transform;
    }

    /**
     * Creates a new empty {@link Builder}.
     *
     * <p>비어 있는 새 {@link Builder}를 생성합니다.</p>
     *
     * @return New style builder. / 새 스타일 빌더.
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new {@link Builder} initialized with this style's properties.
     *
     * <p>이 스타일의 속성으로 초기화된 새 {@link Builder}를 생성합니다.</p>
     *
     * @return Pre-populated style builder. / 현재 속성이 채워진 스타일 빌더.
     */
    public @NotNull Builder toBuilder() {
        return new Builder(this);
    }

    /**
     * Creates a style with only the background color set.
     *
     * <p>배경 색상만 설정된 스타일을 생성합니다.</p>
     *
     * @param color Background color. / 배경 색상.
     * @return Style with the background color applied. / 배경 색상이 적용된 스타일.
     */
    public static @NotNull Style background(@NotNull Rgba color) {
        return builder().background(color).build();
    }

    /**
     * Creates a style with only the border set.
     *
     * <p>테두리만 설정된 스타일을 생성합니다.</p>
     *
     * @param border Border definition. / 테두리 정의.
     * @return Style with the border applied. / 테두리가 적용된 스타일.
     */
    public static @NotNull Style border(@NotNull Border border) {
        return builder().border(border).build();
    }

    /**
     * Creates a style with only the corner radius set.
     *
     * <p>모서리 반경만 설정된 스타일을 생성합니다.</p>
     *
     * @param cornerRadius Corner radius definition. / 모서리 반경 정의.
     * @return Style with the corner radius applied. / 모서리 반경이 적용된 스타일.
     */
    public static @NotNull Style rounded(@NotNull CornerRadius cornerRadius) {
        return builder().cornerRadius(cornerRadius).build();
    }

    /**
     * Creates a style with only the opacity set.
     *
     * <p>불투명도만 설정된 스타일을 생성합니다.</p>
     *
     * @param opacity Opacity factor. / 불투명도 값.
     * @return Style with the opacity applied. / 불투명도가 적용된 스타일.
     */
    public static @NotNull Style opacity(float opacity) {
        return builder().opacity(opacity).build();
    }

    /**
     * Creates a style with only the 2D transform set.
     *
     * <p>2D 변환만 설정된 스타일을 생성합니다.</p>
     *
     * @param transform 2D transform definition. / 2D 변환 정의.
     * @return Style with the transform applied. / 변환이 적용된 스타일.
     */
    public static @NotNull Style transform(@NotNull Transform2D transform) {
        return builder().transform(transform).build();
    }

    /**
     * Merges this style with an override style, preferring non-{@code null} properties from {@code override}.
     *
     * <p>이 스타일과 오버라이드 스타일을 병합하며, {@code override}에서 {@code null}이 아닌 속성을 우선 적용합니다.</p>
     *
     * @param override Override style to apply on top of this style. / 이 스타일 위에 덮어쓸 오버라이드 스타일.
     * @return Merged style instance. / 병합된 스타일 인스턴스.
     */
    public @NotNull Style merge(@NotNull Style override) {
        Objects.requireNonNull(override, "override");
        if (override == EMPTY) return this;
        if (this == EMPTY) return override;
        return new Builder(this).apply(override).build();
    }

    /**
     * Returns the preferred width, or {@code null} if unset.
     *
     * <p>설정된 너비를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Preferred width, or {@code null}. / 너비 또는 {@code null}.
     */
    public @Nullable Length width() { return width; }

    /**
     * Returns the preferred height, or {@code null} if unset.
     *
     * <p>설정된 높이를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Preferred height, or {@code null}. / 높이 또는 {@code null}.
     */
    public @Nullable Length height() { return height; }

    /**
     * Returns the minimum width constraint, or {@code null} if unset.
     *
     * <p>최소 너비 제약을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Minimum width, or {@code null}. / 최소 너비 또는 {@code null}.
     */
    public @Nullable Length minWidth() { return minWidth; }

    /**
     * Returns the maximum width constraint, or {@code null} if unset.
     *
     * <p>최대 너비 제약을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Maximum width, or {@code null}. / 최대 너비 또는 {@code null}.
     */
    public @Nullable Length maxWidth() { return maxWidth; }

    /**
     * Returns the minimum height constraint, or {@code null} if unset.
     *
     * <p>최소 높이 제약을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Minimum height, or {@code null}. / 최소 높이 또는 {@code null}.
     */
    public @Nullable Length minHeight() { return minHeight; }

    /**
     * Returns the maximum height constraint, or {@code null} if unset.
     *
     * <p>최대 높이 제약을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Maximum height, or {@code null}. / 최대 높이 또는 {@code null}.
     */
    public @Nullable Length maxHeight() { return maxHeight; }

    /**
     * Returns the outer margin insets, or {@code null} if unset.
     *
     * <p>외부 여백(margin) 인셋을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Margin insets, or {@code null}. / 여백 인셋 또는 {@code null}.
     */
    public @Nullable Insets margin() { return margin; }

    /**
     * Returns the inner padding insets, or {@code null} if unset.
     *
     * <p>내부 안쪽 여백(padding) 인셋을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Padding insets, or {@code null}. / 안쪽 여백 인셋 또는 {@code null}.
     */
    public @Nullable Insets padding() { return padding; }

    /**
     * Returns the layout position type, or {@code null} if unset.
     *
     * <p>레이아웃 배치 타입을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Position type, or {@code null}. / 배치 타입 또는 {@code null}.
     */
    public @Nullable PositionType positionType() { return positionType; }

    /**
     * Returns the top inset offset, or {@code null} if unset.
     *
     * <p>상단 인셋 오프셋을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Top offset, or {@code null}. / 상단 오프셋 또는 {@code null}.
     */
    public @Nullable Length top() { return top; }

    /**
     * Returns the right inset offset, or {@code null} if unset.
     *
     * <p>우측 인셋 오프셋을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Right offset, or {@code null}. / 우측 오프셋 또는 {@code null}.
     */
    public @Nullable Length right() { return right; }

    /**
     * Returns the bottom inset offset, or {@code null} if unset.
     *
     * <p>하단 인셋 오프셋을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Bottom offset, or {@code null}. / 하단 오프셋 또는 {@code null}.
     */
    public @Nullable Length bottom() { return bottom; }

    /**
     * Returns the left inset offset, or {@code null} if unset.
     *
     * <p>좌측 인셋 오프셋을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Left offset, or {@code null}. / 좌측 오프셋 또는 {@code null}.
     */
    public @Nullable Length left() { return left; }

    /**
     * Returns the flex grow factor, or {@code null} if unset.
     *
     * <p>플렉스 확장(grow) 계수를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Flex grow factor, or {@code null}. / 플렉스 확장 계수 또는 {@code null}.
     */
    public @Nullable Float flexGrow() { return flexGrow; }

    /**
     * Returns the flex shrink factor, or {@code null} if unset.
     *
     * <p>플렉스 축소(shrink) 계수를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Flex shrink factor, or {@code null}. / 플렉스 축소 계수 또는 {@code null}.
     */
    public @Nullable Float flexShrink() { return flexShrink; }

    /**
     * Returns the overflow handling mode, or {@code null} if unset.
     *
     * <p>오버플로 처리 모드를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Overflow mode, or {@code null}. / 오버플로 모드 또는 {@code null}.
     */
    public @Nullable Overflow overflow() { return overflow; }

    /**
     * Returns the stacking z-index, or {@code null} if unset.
     *
     * <p>쌓임 순서(z-index)를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Z-index, or {@code null}. / z-index 또는 {@code null}.
     */
    public @Nullable Integer zIndex() { return zIndex; }

    /**
     * Returns the pointer events mode, or {@code null} if unset.
     *
     * <p>포인터 이벤트 참여 모드를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Pointer events mode, or {@code null}. / 포인터 이벤트 모드 또는 {@code null}.
     */
    public @Nullable PointerEvents pointerEvents() { return pointerEvents; }

    /**
     * Returns the background color, or {@code null} if unset.
     *
     * <p>배경 색상을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Background color, or {@code null}. / 배경 색상 또는 {@code null}.
     */
    public @Nullable Rgba background() { return background; }

    /**
     * Returns the border definition, or {@code null} if unset.
     *
     * <p>테두리 정의를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Border definition, or {@code null}. / 테두리 정의 또는 {@code null}.
     */
    public @Nullable Border border() { return border; }

    /**
     * Returns the corner radius definition, or {@code null} if unset.
     *
     * <p>모서리 반경 정의를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Corner radius, or {@code null}. / 모서리 반경 또는 {@code null}.
     */
    public @Nullable CornerRadius cornerRadius() { return cornerRadius; }

    /**
     * Returns the drop shadow definition, or {@code null} if unset.
     *
     * <p>그림자 정의를 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Drop shadow, or {@code null}. / 그림자 정의 또는 {@code null}.
     */
    public @Nullable Shadow shadow() { return shadow; }

    /**
     * Returns the opacity multiplier, or {@code null} if unset.
     *
     * <p>불투명도 배율을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return Opacity value, or {@code null}. / 불투명도 값 또는 {@code null}.
     */
    public @Nullable Float opacity() { return opacity; }

    /**
     * Returns the 2D transform, or {@code null} if unset.
     *
     * <p>2D 변환을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return 2D transform, or {@code null}. / 2D 변환 또는 {@code null}.
     */
    public @Nullable Transform2D transform() { return transform; }

    /**
     * Mutable builder for constructing {@link Style} instances.
     *
     * <p>{@link Style} 인스턴스를 생성하기 위한 가변 빌더입니다.</p>
     */
    public static final class Builder {
        private @Nullable Length width;
        private @Nullable Length height;
        private @Nullable Length minWidth;
        private @Nullable Length maxWidth;
        private @Nullable Length minHeight;
        private @Nullable Length maxHeight;
        private @Nullable Insets margin;
        private @Nullable Insets padding;
        private @Nullable PositionType positionType;
        private @Nullable Length top;
        private @Nullable Length right;
        private @Nullable Length bottom;
        private @Nullable Length left;
        private @Nullable Float flexGrow;
        private @Nullable Float flexShrink;
        private @Nullable Overflow overflow;
        private @Nullable Integer zIndex;
        private @Nullable PointerEvents pointerEvents;
        private @Nullable Rgba background;
        private @Nullable Border border;
        private @Nullable CornerRadius cornerRadius;
        private @Nullable Shadow shadow;
        private @Nullable Float opacity;
        private @Nullable Transform2D transform;

        private Builder() {}

        private Builder(Style s) {
            this.width = s.width;
            this.height = s.height;
            this.minWidth = s.minWidth;
            this.maxWidth = s.maxWidth;
            this.minHeight = s.minHeight;
            this.maxHeight = s.maxHeight;
            this.margin = s.margin;
            this.padding = s.padding;
            this.positionType = s.positionType;
            this.top = s.top;
            this.right = s.right;
            this.bottom = s.bottom;
            this.left = s.left;
            this.flexGrow = s.flexGrow;
            this.flexShrink = s.flexShrink;
            this.overflow = s.overflow;
            this.zIndex = s.zIndex;
            this.pointerEvents = s.pointerEvents;
            this.background = s.background;
            this.border = s.border;
            this.cornerRadius = s.cornerRadius;
            this.shadow = s.shadow;
            this.opacity = s.opacity;
            this.transform = s.transform;
        }

        private Builder apply(Style o) {
            if (o.width != null) this.width = o.width;
            if (o.height != null) this.height = o.height;
            if (o.minWidth != null) this.minWidth = o.minWidth;
            if (o.maxWidth != null) this.maxWidth = o.maxWidth;
            if (o.minHeight != null) this.minHeight = o.minHeight;
            if (o.maxHeight != null) this.maxHeight = o.maxHeight;
            if (o.margin != null) this.margin = o.margin;
            if (o.padding != null) this.padding = o.padding;
            if (o.positionType != null) this.positionType = o.positionType;
            if (o.top != null) this.top = o.top;
            if (o.right != null) this.right = o.right;
            if (o.bottom != null) this.bottom = o.bottom;
            if (o.left != null) this.left = o.left;
            if (o.flexGrow != null) this.flexGrow = o.flexGrow;
            if (o.flexShrink != null) this.flexShrink = o.flexShrink;
            if (o.overflow != null) this.overflow = o.overflow;
            if (o.zIndex != null) this.zIndex = o.zIndex;
            if (o.pointerEvents != null) this.pointerEvents = o.pointerEvents;
            if (o.background != null) this.background = o.background;
            if (o.border != null) this.border = o.border;
            if (o.cornerRadius != null) this.cornerRadius = o.cornerRadius;
            if (o.shadow != null) this.shadow = o.shadow;
            if (o.opacity != null) this.opacity = o.opacity;
            if (o.transform != null) this.transform = o.transform;
            return this;
        }

        /**
         * Sets the preferred width.
         *
         * <p>선호 너비를 설정합니다.</p>
         *
         * @param width Preferred width, or {@code null} to unset. / 선호 너비(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder width(@Nullable Length width) { this.width = width; return this; }

        /**
         * Sets the preferred height.
         *
         * <p>선호 높이를 설정합니다.</p>
         *
         * @param height Preferred height, or {@code null} to unset. / 선호 높이(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder height(@Nullable Length height) { this.height = height; return this; }

        /**
         * Sets the minimum width constraint.
         *
         * <p>최소 너비 제약을 설정합니다.</p>
         *
         * @param minWidth Minimum width, or {@code null} to unset. / 최소 너비(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder minWidth(@Nullable Length minWidth) { this.minWidth = minWidth; return this; }

        /**
         * Sets the maximum width constraint.
         *
         * <p>최대 너비 제약을 설정합니다.</p>
         *
         * @param maxWidth Maximum width, or {@code null} to unset. / 최대 너비(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder maxWidth(@Nullable Length maxWidth) { this.maxWidth = maxWidth; return this; }

        /**
         * Sets the minimum height constraint.
         *
         * <p>최소 높이 제약을 설정합니다.</p>
         *
         * @param minHeight Minimum height, or {@code null} to unset. / 최소 높이(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder minHeight(@Nullable Length minHeight) { this.minHeight = minHeight; return this; }

        /**
         * Sets the maximum height constraint.
         *
         * <p>최대 높이 제약을 설정합니다.</p>
         *
         * @param maxHeight Maximum height, or {@code null} to unset. / 최대 높이(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder maxHeight(@Nullable Length maxHeight) { this.maxHeight = maxHeight; return this; }

        /**
         * Sets the outer margin insets.
         *
         * <p>외부 여백(margin) 인셋을 설정합니다.</p>
         *
         * @param margin Margin insets, or {@code null} to unset. / 여백 인셋(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder margin(@Nullable Insets margin) { this.margin = margin; return this; }

        /**
         * Sets the inner padding insets.
         *
         * <p>내부 안쪽 여백(padding) 인셋을 설정합니다.</p>
         *
         * @param padding Padding insets, or {@code null} to unset. / 안쪽 여백 인셋(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder padding(@Nullable Insets padding) { this.padding = padding; return this; }

        /**
         * Sets the layout positioning mode.
         *
         * <p>레이아웃 배치 모드를 설정합니다.</p>
         *
         * @param positionType Position type, or {@code null} to unset. / 배치 타입(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder positionType(@Nullable PositionType positionType) { this.positionType = positionType; return this; }

        /**
         * Sets the top inset offset.
         *
         * <p>상단 인셋 오프셋을 설정합니다.</p>
         *
         * @param top Top offset, or {@code null} to unset. / 상단 오프셋(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder top(@Nullable Length top) { this.top = top; return this; }

        /**
         * Sets the right inset offset.
         *
         * <p>우측 인셋 오프셋을 설정합니다.</p>
         *
         * @param right Right offset, or {@code null} to unset. / 우측 오프셋(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder right(@Nullable Length right) { this.right = right; return this; }

        /**
         * Sets the bottom inset offset.
         *
         * <p>하단 인셋 오프셋을 설정합니다.</p>
         *
         * @param bottom Bottom offset, or {@code null} to unset. / 하단 오프셋(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder bottom(@Nullable Length bottom) { this.bottom = bottom; return this; }

        /**
         * Sets the left inset offset.
         *
         * <p>좌측 인셋 오프셋을 설정합니다.</p>
         *
         * @param left Left offset, or {@code null} to unset. / 좌측 오프셋(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder left(@Nullable Length left) { this.left = left; return this; }

        /**
         * Sets the flex grow factor.
         *
         * <p>플렉스 확장(grow) 계수를 설정합니다.</p>
         *
         * @param flexGrow Flex grow factor, or {@code null} to unset. / 플렉스 확장 계수(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder flexGrow(@Nullable Float flexGrow) { this.flexGrow = flexGrow; return this; }

        /**
         * Sets the flex shrink factor.
         *
         * <p>플렉스 축소(shrink) 계수를 설정합니다.</p>
         *
         * @param flexShrink Flex shrink factor, or {@code null} to unset. / 플렉스 축소 계수(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder flexShrink(@Nullable Float flexShrink) { this.flexShrink = flexShrink; return this; }

        /**
         * Sets the overflow handling mode.
         *
         * <p>오버플로 처리 모드를 설정합니다.</p>
         *
         * @param overflow Overflow mode, or {@code null} to unset. / 오버플로 모드(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder overflow(@Nullable Overflow overflow) { this.overflow = overflow; return this; }

        /**
         * Sets the stacking z-index.
         *
         * <p>쌓임 순서(z-index)를 설정합니다.</p>
         *
         * @param zIndex Z-index, or {@code null} to unset. / z-index(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder zIndex(@Nullable Integer zIndex) { this.zIndex = zIndex; return this; }

        /**
         * Sets the pointer events hit-testing mode.
         *
         * <p>포인터 이벤트 적중 테스트 모드를 설정합니다.</p>
         *
         * @param pointerEvents Pointer events mode, or {@code null} to unset. / 포인터 이벤트 모드(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder pointerEvents(@Nullable PointerEvents pointerEvents) { this.pointerEvents = pointerEvents; return this; }

        /**
         * Sets the background color.
         *
         * <p>배경 색상을 설정합니다.</p>
         *
         * @param background Background color, or {@code null} to unset. / 배경 색상(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder background(@Nullable Rgba background) { this.background = background; return this; }

        /**
         * Sets the border definition.
         *
         * <p>테두리 정의를 설정합니다.</p>
         *
         * @param border Border definition, or {@code null} to unset. / 테두리 정의(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder border(@Nullable Border border) { this.border = border; return this; }

        /**
         * Sets the corner radius definition.
         *
         * <p>모서리 반경 정의를 설정합니다.</p>
         *
         * @param cornerRadius Corner radius, or {@code null} to unset. / 모서리 반경(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder cornerRadius(@Nullable CornerRadius cornerRadius) { this.cornerRadius = cornerRadius; return this; }

        /**
         * Sets the drop shadow definition.
         *
         * <p>그림자 정의를 설정합니다.</p>
         *
         * @param shadow Drop shadow, or {@code null} to unset. / 그림자 정의(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder shadow(@Nullable Shadow shadow) { this.shadow = shadow; return this; }

        /**
         * Sets the opacity multiplier.
         *
         * <p>불투명도 배율을 설정합니다.</p>
         *
         * @param opacity Opacity value, or {@code null} to unset. / 불투명도 값(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder opacity(@Nullable Float opacity) { this.opacity = opacity; return this; }

        /**
         * Sets the 2D transform.
         *
         * <p>2D 변환을 설정합니다.</p>
         *
         * @param transform 2D transform, or {@code null} to unset. / 2D 변환(해제하려면 {@code null}).
         * @return This builder. / 이 빌더.
         */
        public @NotNull Builder transform(@Nullable Transform2D transform) { this.transform = transform; return this; }

        /**
         * Builds an immutable {@link Style} from this builder's current properties.
         *
         * <p>이 빌더의 현재 속성으로부터 불변 {@link Style}을 생성합니다.</p>
         *
         * @return Built style instance. / 생성된 스타일 인스턴스.
         */
        public @NotNull Style build() {
            return new Style(this);
        }
    }
}
