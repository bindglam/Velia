package io.github.bindglam.velia.render;

import io.github.bindglam.velia.geometry.Rect;
import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Transform2D;
import io.github.bindglam.velia.geometry.Transform3D;
import io.github.bindglam.velia.geometry.Vec2;
import io.github.bindglam.velia.style.Border;
import io.github.bindglam.velia.style.CornerRadius;
import io.github.bindglam.velia.style.OutlineStyle;
import io.github.bindglam.velia.style.Shadow;
import io.github.bindglam.velia.style.TextAlign;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public sealed interface RenderPrimitive permits
        RenderPrimitive.Backdrop,
        RenderPrimitive.ClipPush,
        RenderPrimitive.ClipPop,
        RenderPrimitive.RoundedRect,
        RenderPrimitive.Text,
        RenderPrimitive.Item,
        RenderPrimitive.Texture,
        RenderPrimitive.Model3DPart,
        RenderPrimitive.Line,
        RenderPrimitive.Dot,
        RenderPrimitive.Cursor {

    record Backdrop(
            float blurRadius,
            float vignetteStrength,
            @NotNull Rgba tint,
            float progress
    ) implements RenderPrimitive {
        public Backdrop {
            Objects.requireNonNull(tint, "tint");
        }
    }

    record ClipPush(@NotNull Rect bounds, @NotNull CornerRadius radius) implements RenderPrimitive {
        public ClipPush {
            Objects.requireNonNull(bounds, "bounds");
            Objects.requireNonNull(radius, "radius");
        }
    }

    record ClipPop() implements RenderPrimitive {
        public static final ClipPop INSTANCE = new ClipPop();
    }

    record RoundedRect(
            @NotNull String nodeId,
            @NotNull Rect bounds,
            @NotNull CornerRadius radius,
            @NotNull Rgba fillColor,
            @NotNull Border border,
            @NotNull Shadow shadow,
            float opacity,
            @NotNull Transform2D transform,
            int zOrder
    ) implements RenderPrimitive {
        public RoundedRect {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(bounds, "bounds");
            Objects.requireNonNull(radius, "radius");
            Objects.requireNonNull(fillColor, "fillColor");
            Objects.requireNonNull(border, "border");
            Objects.requireNonNull(shadow, "shadow");
            Objects.requireNonNull(transform, "transform");
        }
    }

    record Text(
            @NotNull String nodeId,
            @NotNull Rect bounds,
            @NotNull net.kyori.adventure.text.Component content,
            @NotNull Key font,
            float fontSize,
            float lineHeight,
            @NotNull Rgba color,
            @NotNull TextAlign align,
            float opacity,
            int zOrder
    ) implements RenderPrimitive {
        public Text {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(bounds, "bounds");
            Objects.requireNonNull(content, "content");
            Objects.requireNonNull(font, "font");
            Objects.requireNonNull(color, "color");
            Objects.requireNonNull(align, "align");
        }
    }

    record Item(
            @NotNull String nodeId,
            @NotNull Rect bounds,
            @NotNull ItemStack item,
            @Nullable Rgba tint,
            float opacity,
            int zOrder
    ) implements RenderPrimitive {
        public Item {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(bounds, "bounds");
            Objects.requireNonNull(item, "item");
            item = item.clone();
        }

        @Override
        public @NotNull ItemStack item() {
            return item.clone();
        }
    }

    record Texture(
            @NotNull String nodeId,
            @NotNull Rect bounds,
            @NotNull Key texture,
            @NotNull Rect uv,
            @Nullable Rgba tint,
            float opacity,
            int zOrder
    ) implements RenderPrimitive {
        public Texture {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(bounds, "bounds");
            Objects.requireNonNull(texture, "texture");
            Objects.requireNonNull(uv, "uv");
        }
    }

    record Model3DPart(
            @NotNull String nodeId,
            @NotNull String partId,
            @NotNull Rect viewportBounds,
            @Nullable ItemStack item,
            @Nullable Key modelKey,
            @NotNull Transform3D transform,
            @NotNull OutlineStyle outline,
            int zOrder
    ) implements RenderPrimitive {
        public Model3DPart {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(partId, "partId");
            Objects.requireNonNull(viewportBounds, "viewportBounds");
            item = item != null ? item.clone() : null;
            Objects.requireNonNull(transform, "transform");
            Objects.requireNonNull(outline, "outline");
        }

        @Override
        public @Nullable ItemStack item() {
            return item != null ? item.clone() : null;
        }
    }

    record Line(
            @NotNull String nodeId,
            @NotNull Vec2 from,
            @NotNull Vec2 to,
            @NotNull Rgba color,
            float thickness,
            int zOrder
    ) implements RenderPrimitive {
        public Line {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(from, "from");
            Objects.requireNonNull(to, "to");
            Objects.requireNonNull(color, "color");
        }
    }

    record Dot(
            @NotNull String nodeId,
            @NotNull Vec2 center,
            float radius,
            @NotNull Rgba color,
            int zOrder
    ) implements RenderPrimitive {
        public Dot {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(center, "center");
            Objects.requireNonNull(color, "color");
        }
    }

    record Cursor(
            @NotNull Vec2 position,
            @Nullable Key modelKey,
            float size,
            @NotNull Vec2 hotspot
    ) implements RenderPrimitive {
        public Cursor {
            Objects.requireNonNull(position, "position");
            Objects.requireNonNull(hotspot, "hotspot");
        }
    }
}
