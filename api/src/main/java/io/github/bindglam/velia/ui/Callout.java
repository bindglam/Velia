package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Vec2;
import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Annotation element that renders a marker dot at a {@link ProjectedAnchor} and connects it
 * via a leader line to a {@code content} element offset from the anchor.
 *
 * <p>{@link ProjectedAnchor} 위치에 마커 점을 렌더링하고, 앵커로부터 오프셋된 {@code content} 요소까지
 * 지시선으로 연결하는 주석 요소입니다.</p>
 *
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param modifier the styling and layout modifier applied to this callout. / 이 콜아웃에 적용되는 스타일 및 레이아웃 수정자.
 * @param anchor the target screen or projected anchor point. / 대상 화면 또는 투영 앵커 지점.
 * @param offset the 2D offset from the resolved anchor to the {@code content} element. / 계산된 앵커에서 {@code content} 요소까지의 2D 오프셋.
 * @param dotColor the color of the anchor marker dot. / 앵커 마커 점의 색상.
 * @param dotRadius the radius of the anchor marker dot ({@code >= 0}). / 앵커 마커 점의 반경({@code >= 0}).
 * @param lineColor the color of the connecting leader line. / 연결 지시선의 색상.
 * @param lineWidth the stroke width of the connecting leader line ({@code >= 0}). / 연결 지시선의 두께({@code >= 0}).
 * @param content the element displayed at the callout endpoint. / 콜아웃 끝점에 표시되는 요소.
 */
public record Callout(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull ProjectedAnchor anchor,
        @NotNull Vec2 offset,
        @NotNull Rgba dotColor,
        float dotRadius,
        @NotNull Rgba lineColor,
        float lineWidth,
        @NotNull Element content
) implements Element {
    /**
     * Validates required fields and ensures {@code dotRadius} and {@code lineWidth} are finite and non-negative.
     *
     * <p>필수 필드를 검증하고 {@code dotRadius}와 {@code lineWidth}가 유한하며 음수가 아닌지 확인합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
     * @param anchor the target projected anchor. / 대상 투영 앵커.
     * @param offset the 2D offset to {@code content}. / {@code content}까지의 2D 오프셋.
     * @param dotColor marker dot color. / 마커 점 색상.
     * @param dotRadius marker dot radius ({@code >= 0}). / 마커 점 반경({@code >= 0}).
     * @param lineColor leader line color. / 지시선 색상.
     * @param lineWidth leader line width ({@code >= 0}). / 지시선 두께({@code >= 0}).
     * @param content the callout content element. / 콜아웃 콘텐츠 요소.
     * @throws IllegalArgumentException if {@code dotRadius} or {@code lineWidth} is not finite or is less than {@code 0}. / {@code dotRadius} 또는 {@code lineWidth}가 유한하지 않거나 {@code 0}보다 작을 경우.
     */
    public Callout {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(anchor, "anchor");
        Objects.requireNonNull(offset, "offset");
        Objects.requireNonNull(dotColor, "dotColor");
        if (!Float.isFinite(dotRadius) || dotRadius < 0f) {
            throw new IllegalArgumentException("dotRadius must be finite and >= 0: " + dotRadius);
        }
        Objects.requireNonNull(lineColor, "lineColor");
        if (!Float.isFinite(lineWidth) || lineWidth < 0f) {
            throw new IllegalArgumentException("lineWidth must be finite and >= 0: " + lineWidth);
        }
        Objects.requireNonNull(content, "content");
    }

    /**
     * Creates a new {@link Builder} targeting {@code anchor} and displaying {@code content}.
     *
     * <p>{@code anchor}를 대상으로 하고 {@code content}를 표시하는 새 {@link Builder}를 생성합니다.</p>
     *
     * @param anchor the target projected anchor. / 대상 투영 앵커.
     * @param content the element displayed at the callout endpoint. / 콜아웃 끝점에 표시할 요소.
     * @return a new {@link Builder}. / 새 {@link Builder}.
     */
    public static @NotNull Builder builder(@NotNull ProjectedAnchor anchor, @NotNull Element content) {
        return new Builder(anchor, content);
    }

    /**
     * Returns a copy of this callout with the specified reconciliation key.
     *
     * <p>지정된 재조정 키가 적용된 이 콜아웃의 복사본을 반환합니다.</p>
     *
     * @param key the new reconciliation key, or {@code null}. / 새 재조정 키 또는 {@code null}.
     * @return a new {@link Callout} with the updated key. / 키가 업데이트된 새 {@link Callout}.
     */
    public @NotNull Callout key(@Nullable String key) {
        return new Callout(key, modifier, anchor, offset, dotColor, dotRadius, lineColor, lineWidth, content);
    }

    /**
     * Returns a copy of this callout with the specified modifier.
     *
     * <p>지정된 수정자가 적용된 이 콜아웃의 복사본을 반환합니다.</p>
     *
     * @param modifier the new modifier. / 새 수정자.
     * @return a new {@link Callout} with the updated modifier. / 수정자가 업데이트된 새 {@link Callout}.
     */
    public @NotNull Callout modifier(@NotNull Modifier modifier) {
        return new Callout(key, modifier, anchor, offset, dotColor, dotRadius, lineColor, lineWidth, content);
    }

    /**
     * Fluent builder for constructing {@link Callout} instances.
     * Defaults: {@code modifier = Modifier.empty()}, {@code offset = new Vec2(72f, -12f)},
     * {@code dotColor = Rgba.hex(0xFFB84D)}, {@code dotRadius = 3.5f},
     * {@code lineColor = Rgba.hex(0xFFB84D, 0.9f)}, {@code lineWidth = 1.5f}.
     *
     * <p>{@link Callout} 인스턴스를 생성하기 위한 빌더입니다.
     * 기본값: {@code modifier = Modifier.empty()}, {@code offset = new Vec2(72f, -12f)},
     * {@code dotColor = Rgba.hex(0xFFB84D)}, {@code dotRadius = 3.5f},
     * {@code lineColor = Rgba.hex(0xFFB84D, 0.9f)}, {@code lineWidth = 1.5f}.</p>
     */
    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private final ProjectedAnchor anchor;
        private Vec2 offset = new Vec2(72f, -12f);
        private Rgba dotColor = Rgba.hex(0xFFB84D);
        private float dotRadius = 3.5f;
        private Rgba lineColor = Rgba.hex(0xFFB84D, 0.9f);
        private float lineWidth = 1.5f;
        private Element content;

        private Builder(@NotNull ProjectedAnchor anchor, @NotNull Element content) {
            this.anchor = Objects.requireNonNull(anchor, "anchor");
            this.content = Objects.requireNonNull(content, "content");
        }

        /**
         * Sets the optional reconciliation key.
         *
         * <p>선택적 재조정 키를 설정합니다.</p>
         *
         * @param key the reconciliation key, or {@code null}. / 재조정 키 또는 {@code null}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }

        /**
         * Sets the modifier applied to the callout.
         *
         * <p>콜아웃에 적용할 수정자를 설정합니다.</p>
         *
         * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }

        /**
         * Sets the 2D offset from the resolved anchor point to the {@code content} element.
         *
         * <p>계산된 앵커 지점에서 {@code content} 요소까지의 2D 오프셋을 설정합니다.</p>
         *
         * @param offset the 2D offset vector. / 2D 오프셋 벡터.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder offset(@NotNull Vec2 offset) { this.offset = offset; return this; }

        /**
         * Configures the marker dot color and radius at the anchor point.
         *
         * <p>앵커 지점의 마커 점 색상과 반경을 설정합니다.</p>
         *
         * @param color the dot color. / 점 색상.
         * @param radius the dot radius ({@code >= 0}). / 점 반경({@code >= 0}).
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder dot(@NotNull Rgba color, float radius) { this.dotColor = color; this.dotRadius = radius; return this; }

        /**
         * Configures the connecting leader line color and width.
         *
         * <p>연결 지시선의 색상과 두께를 설정합니다.</p>
         *
         * @param color the line color. / 선 색상.
         * @param width the line width ({@code >= 0}). / 선 두께({@code >= 0}).
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder line(@NotNull Rgba color, float width) { this.lineColor = color; this.lineWidth = width; return this; }

        /**
         * Replaces the element displayed at the callout endpoint.
         *
         * <p>콜아웃 끝점에 표시할 요소를 교체합니다.</p>
         *
         * @param content the callout content element. / 콜아웃 콘텐츠 요소.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder content(@NotNull Element content) { this.content = Objects.requireNonNull(content, "content"); return this; }

        /**
         * Builds an immutable {@link Callout} instance from the configured values.
         *
         * <p>설정된 값으로 불변 {@link Callout} 인스턴스를 생성합니다.</p>
         *
         * @return the constructed {@link Callout}. / 생성된 {@link Callout}.
         */
        public @NotNull Callout build() {
            return new Callout(key, modifier, anchor, offset, dotColor, dotRadius, lineColor, lineWidth, content);
        }
    }
}
