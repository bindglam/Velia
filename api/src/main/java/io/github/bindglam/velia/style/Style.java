package io.github.bindglam.velia.style;

import io.github.bindglam.velia.geometry.Insets;
import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Transform2D;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public final class Style {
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
    private final @Nullable FlexDirection flexDirection;
    private final @Nullable JustifyContent justifyContent;
    private final @Nullable AlignItems alignItems;
    private final @Nullable Float flexGrow;
    private final @Nullable Float flexShrink;
    private final @Nullable Float gap;
    private final @Nullable Overflow overflow;
    private final @Nullable Integer zIndex;
    private final @Nullable PointerEvents pointerEvents;

    private final @Nullable Rgba background;
    private final @Nullable Border border;
    private final @Nullable CornerRadius cornerRadius;
    private final @Nullable Shadow shadow;
    private final @Nullable Float opacity;
    private final @Nullable Transform2D transform;

    private final @Nullable Key font;
    private final @Nullable Float fontSize;
    private final @Nullable Float lineHeight;
    private final @Nullable Rgba textColor;
    private final @Nullable TextAlign textAlign;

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
        this.flexDirection = b.flexDirection;
        this.justifyContent = b.justifyContent;
        this.alignItems = b.alignItems;
        this.flexGrow = b.flexGrow;
        this.flexShrink = b.flexShrink;
        this.gap = b.gap;
        this.overflow = b.overflow;
        this.zIndex = b.zIndex;
        this.pointerEvents = b.pointerEvents;
        this.background = b.background;
        this.border = b.border;
        this.cornerRadius = b.cornerRadius;
        this.shadow = b.shadow;
        this.opacity = b.opacity;
        this.transform = b.transform;
        this.font = b.font;
        this.fontSize = b.fontSize;
        this.lineHeight = b.lineHeight;
        this.textColor = b.textColor;
        this.textAlign = b.textAlign;
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public @NotNull Builder toBuilder() {
        return new Builder(this);
    }

    public static @NotNull Style background(@NotNull Rgba color) {
        return builder().background(color).build();
    }

    public static @NotNull Style border(@NotNull Border border) {
        return builder().border(border).build();
    }

    public static @NotNull Style rounded(@NotNull CornerRadius cornerRadius) {
        return builder().cornerRadius(cornerRadius).build();
    }

    public static @NotNull Style opacity(float opacity) {
        return builder().opacity(opacity).build();
    }

    public static @NotNull Style transform(@NotNull Transform2D transform) {
        return builder().transform(transform).build();
    }

    public static @NotNull Style textColor(@NotNull Rgba textColor) {
        return builder().textColor(textColor).build();
    }

    public @NotNull Style merge(@NotNull Style override) {
        Objects.requireNonNull(override, "override");
        if (override == EMPTY) return this;
        if (this == EMPTY) return override;
        return new Builder(this).apply(override).build();
    }

    public @Nullable Length width() { return width; }
    public @Nullable Length height() { return height; }
    public @Nullable Length minWidth() { return minWidth; }
    public @Nullable Length maxWidth() { return maxWidth; }
    public @Nullable Length minHeight() { return minHeight; }
    public @Nullable Length maxHeight() { return maxHeight; }
    public @Nullable Insets margin() { return margin; }
    public @Nullable Insets padding() { return padding; }
    public @Nullable PositionType positionType() { return positionType; }
    public @Nullable Length top() { return top; }
    public @Nullable Length right() { return right; }
    public @Nullable Length bottom() { return bottom; }
    public @Nullable Length left() { return left; }
    public @Nullable FlexDirection flexDirection() { return flexDirection; }
    public @Nullable JustifyContent justifyContent() { return justifyContent; }
    public @Nullable AlignItems alignItems() { return alignItems; }
    public @Nullable Float flexGrow() { return flexGrow; }
    public @Nullable Float flexShrink() { return flexShrink; }
    public @Nullable Float gap() { return gap; }
    public @Nullable Overflow overflow() { return overflow; }
    public @Nullable Integer zIndex() { return zIndex; }
    public @Nullable PointerEvents pointerEvents() { return pointerEvents; }
    public @Nullable Rgba background() { return background; }
    public @Nullable Border border() { return border; }
    public @Nullable CornerRadius cornerRadius() { return cornerRadius; }
    public @Nullable Shadow shadow() { return shadow; }
    public @Nullable Float opacity() { return opacity; }
    public @Nullable Transform2D transform() { return transform; }
    public @Nullable Key font() { return font; }
    public @Nullable Float fontSize() { return fontSize; }
    public @Nullable Float lineHeight() { return lineHeight; }
    public @Nullable Rgba textColor() { return textColor; }
    public @Nullable TextAlign textAlign() { return textAlign; }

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
        private @Nullable FlexDirection flexDirection;
        private @Nullable JustifyContent justifyContent;
        private @Nullable AlignItems alignItems;
        private @Nullable Float flexGrow;
        private @Nullable Float flexShrink;
        private @Nullable Float gap;
        private @Nullable Overflow overflow;
        private @Nullable Integer zIndex;
        private @Nullable PointerEvents pointerEvents;
        private @Nullable Rgba background;
        private @Nullable Border border;
        private @Nullable CornerRadius cornerRadius;
        private @Nullable Shadow shadow;
        private @Nullable Float opacity;
        private @Nullable Transform2D transform;
        private @Nullable Key font;
        private @Nullable Float fontSize;
        private @Nullable Float lineHeight;
        private @Nullable Rgba textColor;
        private @Nullable TextAlign textAlign;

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
            this.flexDirection = s.flexDirection;
            this.justifyContent = s.justifyContent;
            this.alignItems = s.alignItems;
            this.flexGrow = s.flexGrow;
            this.flexShrink = s.flexShrink;
            this.gap = s.gap;
            this.overflow = s.overflow;
            this.zIndex = s.zIndex;
            this.pointerEvents = s.pointerEvents;
            this.background = s.background;
            this.border = s.border;
            this.cornerRadius = s.cornerRadius;
            this.shadow = s.shadow;
            this.opacity = s.opacity;
            this.transform = s.transform;
            this.font = s.font;
            this.fontSize = s.fontSize;
            this.lineHeight = s.lineHeight;
            this.textColor = s.textColor;
            this.textAlign = s.textAlign;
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
            if (o.flexDirection != null) this.flexDirection = o.flexDirection;
            if (o.justifyContent != null) this.justifyContent = o.justifyContent;
            if (o.alignItems != null) this.alignItems = o.alignItems;
            if (o.flexGrow != null) this.flexGrow = o.flexGrow;
            if (o.flexShrink != null) this.flexShrink = o.flexShrink;
            if (o.gap != null) this.gap = o.gap;
            if (o.overflow != null) this.overflow = o.overflow;
            if (o.zIndex != null) this.zIndex = o.zIndex;
            if (o.pointerEvents != null) this.pointerEvents = o.pointerEvents;
            if (o.background != null) this.background = o.background;
            if (o.border != null) this.border = o.border;
            if (o.cornerRadius != null) this.cornerRadius = o.cornerRadius;
            if (o.shadow != null) this.shadow = o.shadow;
            if (o.opacity != null) this.opacity = o.opacity;
            if (o.transform != null) this.transform = o.transform;
            if (o.font != null) this.font = o.font;
            if (o.fontSize != null) this.fontSize = o.fontSize;
            if (o.lineHeight != null) this.lineHeight = o.lineHeight;
            if (o.textColor != null) this.textColor = o.textColor;
            if (o.textAlign != null) this.textAlign = o.textAlign;
            return this;
        }

        public @NotNull Builder width(@Nullable Length width) { this.width = width; return this; }
        public @NotNull Builder height(@Nullable Length height) { this.height = height; return this; }
        public @NotNull Builder minWidth(@Nullable Length minWidth) { this.minWidth = minWidth; return this; }
        public @NotNull Builder maxWidth(@Nullable Length maxWidth) { this.maxWidth = maxWidth; return this; }
        public @NotNull Builder minHeight(@Nullable Length minHeight) { this.minHeight = minHeight; return this; }
        public @NotNull Builder maxHeight(@Nullable Length maxHeight) { this.maxHeight = maxHeight; return this; }
        public @NotNull Builder margin(@Nullable Insets margin) { this.margin = margin; return this; }
        public @NotNull Builder padding(@Nullable Insets padding) { this.padding = padding; return this; }
        public @NotNull Builder positionType(@Nullable PositionType positionType) { this.positionType = positionType; return this; }
        public @NotNull Builder top(@Nullable Length top) { this.top = top; return this; }
        public @NotNull Builder right(@Nullable Length right) { this.right = right; return this; }
        public @NotNull Builder bottom(@Nullable Length bottom) { this.bottom = bottom; return this; }
        public @NotNull Builder left(@Nullable Length left) { this.left = left; return this; }
        public @NotNull Builder flexDirection(@Nullable FlexDirection flexDirection) { this.flexDirection = flexDirection; return this; }
        public @NotNull Builder justifyContent(@Nullable JustifyContent justifyContent) { this.justifyContent = justifyContent; return this; }
        public @NotNull Builder alignItems(@Nullable AlignItems alignItems) { this.alignItems = alignItems; return this; }
        public @NotNull Builder flexGrow(@Nullable Float flexGrow) { this.flexGrow = flexGrow; return this; }
        public @NotNull Builder flexShrink(@Nullable Float flexShrink) { this.flexShrink = flexShrink; return this; }
        public @NotNull Builder gap(@Nullable Float gap) { this.gap = gap; return this; }
        public @NotNull Builder overflow(@Nullable Overflow overflow) { this.overflow = overflow; return this; }
        public @NotNull Builder zIndex(@Nullable Integer zIndex) { this.zIndex = zIndex; return this; }
        public @NotNull Builder pointerEvents(@Nullable PointerEvents pointerEvents) { this.pointerEvents = pointerEvents; return this; }
        public @NotNull Builder background(@Nullable Rgba background) { this.background = background; return this; }
        public @NotNull Builder border(@Nullable Border border) { this.border = border; return this; }
        public @NotNull Builder cornerRadius(@Nullable CornerRadius cornerRadius) { this.cornerRadius = cornerRadius; return this; }
        public @NotNull Builder shadow(@Nullable Shadow shadow) { this.shadow = shadow; return this; }
        public @NotNull Builder opacity(@Nullable Float opacity) { this.opacity = opacity; return this; }
        public @NotNull Builder transform(@Nullable Transform2D transform) { this.transform = transform; return this; }
        public @NotNull Builder font(@Nullable Key font) { this.font = font; return this; }
        public @NotNull Builder fontSize(@Nullable Float fontSize) { this.fontSize = fontSize; return this; }
        public @NotNull Builder lineHeight(@Nullable Float lineHeight) { this.lineHeight = lineHeight; return this; }
        public @NotNull Builder textColor(@Nullable Rgba textColor) { this.textColor = textColor; return this; }
        public @NotNull Builder textAlign(@Nullable TextAlign textAlign) { this.textAlign = textAlign; return this; }

        public @NotNull Style build() {
            return new Style(this);
        }
    }
}
