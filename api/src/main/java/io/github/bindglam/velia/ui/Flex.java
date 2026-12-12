package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.style.AlignItems;
import io.github.bindglam.velia.style.FlexDirection;
import io.github.bindglam.velia.style.JustifyContent;
import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Flexbox container element that arranges children along a primary {@code direction} with configurable
 * {@code justify}, {@code align}, and {@code gap}.
 * Flex-specific properties ({@code direction}, {@code justify}, {@code align}, {@code gap}) live on {@code Flex}
 * rather than on {@link Modifier}.
 *
 * <p>구성 가능한 {@code justify}, {@code align} 및 {@code gap}을 사용하여 주 {@code direction}을 따라
 * 자식 요소를 배치하는 플렉스박스 컨테이너 요소입니다.
 * 플렉스 전용 속성({@code direction}, {@code justify}, {@code align}, {@code gap})은
 * {@link Modifier}가 아닌 {@code Flex}에 직접 위치합니다.</p>
 *
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param modifier the styling and layout modifier applied to this container. / 이 컨테이너에 적용되는 스타일 및 레이아웃 수정자.
 * @param direction the flex main-axis direction. / 플렉스 주축 방향.
 * @param justify the main-axis child distribution mode. / 주축 자식 배치 방식.
 * @param align the cross-axis child alignment mode. / 교차축 자식 정렬 방식.
 * @param gap the spacing between adjacent children in logical pixels ({@code >= 0}). / 인접한 자식 요소 사이의 논리 픽셀 단위 간격({@code >= 0}).
 * @param children the immutable list of child elements. / 자식 요소들의 불변 목록.
 */
public record Flex(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull FlexDirection direction,
        @NotNull JustifyContent justify,
        @NotNull AlignItems align,
        float gap,
        @NotNull List<Element> children
) implements Element {
    /**
     * Validates required fields, checks that {@code gap} is finite and non-negative, and defensively copies {@code children}.
     *
     * <p>필수 필드를 검증하고 {@code gap}이 유한하며 음수가 아닌지 확인한 뒤 {@code children}을 방어적으로 복사합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
     * @param direction the flex main-axis direction. / 플렉스 주축 방향.
     * @param justify the main-axis distribution mode. / 주축 배치 방식.
     * @param align the cross-axis alignment mode. / 교차축 정렬 방식.
     * @param gap the spacing between children. / 자식 간 간격.
     * @param children the list of child elements. / 자식 요소 목록.
     * @throws IllegalArgumentException if {@code gap} is not finite or is less than {@code 0}. / {@code gap}이 유한하지 않거나 {@code 0}보다 작을 경우.
     */
    public Flex {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(direction, "direction");
        Objects.requireNonNull(justify, "justify");
        Objects.requireNonNull(align, "align");
        if (!Float.isFinite(gap) || gap < 0f) {
            throw new IllegalArgumentException("gap must be finite and >= 0: " + gap);
        }
        children = List.copyOf(children);
    }

    /**
     * Creates a {@link Builder} configured with {@link FlexDirection#ROW}.
     *
     * <p>{@link FlexDirection#ROW}로 구성된 {@link Builder}를 생성합니다.</p>
     *
     * @return a new row {@link Builder}. / 새 행 방향 {@link Builder}.
     */
    public static @NotNull Builder rowBuilder() {
        return new Builder(FlexDirection.ROW);
    }

    /**
     * Creates a {@link Builder} configured with {@link FlexDirection#COLUMN}.
     *
     * <p>{@link FlexDirection#COLUMN}으로 구성된 {@link Builder}를 생성합니다.</p>
     *
     * @return a new column {@link Builder}. / 새 열 방향 {@link Builder}.
     */
    public static @NotNull Builder columnBuilder() {
        return new Builder(FlexDirection.COLUMN);
    }

    /**
     * Creates a horizontal row {@link Flex} containing the specified {@code children}.
     *
     * <p>지정된 {@code children}을 포함하는 가로 행 {@link Flex}를 생성합니다.</p>
     *
     * @param children the child elements to arrange in a row. / 행으로 배치할 자식 요소들.
     * @return a new row {@link Flex}. / 새 행 {@link Flex}.
     */
    public static @NotNull Flex row(@NotNull Element... children) {
        return rowBuilder().children(children).build();
    }

    /**
     * Creates a vertical column {@link Flex} containing the specified {@code children}.
     *
     * <p>지정된 {@code children}을 포함하는 세로 열 {@link Flex}를 생성합니다.</p>
     *
     * @param children the child elements to arrange in a column. / 열로 배치할 자식 요소들.
     * @return a new column {@link Flex}. / 새 열 {@link Flex}.
     */
    public static @NotNull Flex column(@NotNull Element... children) {
        return columnBuilder().children(children).build();
    }

    /**
     * Creates a horizontal row {@link Flex} containing the specified list of {@code children}.
     *
     * <p>지정된 {@code children} 목록을 포함하는 가로 행 {@link Flex}를 생성합니다.</p>
     *
     * @param children the list of child elements to arrange in a row. / 행으로 배치할 자식 요소 목록.
     * @return a new row {@link Flex}. / 새 행 {@link Flex}.
     */
    public static @NotNull Flex row(@NotNull List<? extends Element> children) {
        return rowBuilder().children(children).build();
    }

    /**
     * Creates a vertical column {@link Flex} containing the specified list of {@code children}.
     *
     * <p>지정된 {@code children} 목록을 포함하는 세로 열 {@link Flex}를 생성합니다.</p>
     *
     * @param children the list of child elements to arrange in a column. / 열로 배치할 자식 요소 목록.
     * @return a new column {@link Flex}. / 새 열 {@link Flex}.
     */
    public static @NotNull Flex column(@NotNull List<? extends Element> children) {
        return columnBuilder().children(children).build();
    }

    /**
     * Returns a copy of this flex container with the specified reconciliation key.
     *
     * <p>지정된 재조정 키가 적용된 이 플렉스 컨테이너의 복사본을 반환합니다.</p>
     *
     * @param key the new reconciliation key, or {@code null}. / 새 재조정 키 또는 {@code null}.
     * @return a new {@link Flex} with the updated key. / 키가 업데이트된 새 {@link Flex}.
     */
    public @NotNull Flex key(@Nullable String key) {
        return new Flex(key, modifier, direction, justify, align, gap, children);
    }

    /**
     * Returns a copy of this flex container with the specified modifier.
     *
     * <p>지정된 수정자가 적용된 이 플렉스 컨테이너의 복사본을 반환합니다.</p>
     *
     * @param modifier the new modifier. / 새 수정자.
     * @return a new {@link Flex} with the updated modifier. / 수정자가 업데이트된 새 {@link Flex}.
     */
    public @NotNull Flex modifier(@NotNull Modifier modifier) {
        return new Flex(key, modifier, direction, justify, align, gap, children);
    }

    /**
     * Returns a copy of this flex container with the specified main-axis justification.
     *
     * <p>지정된 주축 배치 방식이 적용된 이 플렉스 컨테이너의 복사본을 반환합니다.</p>
     *
     * @param justify the new main-axis distribution mode. / 새 주축 배치 방식.
     * @return a new {@link Flex} with the updated justification. / 배치 방식이 업데이트된 새 {@link Flex}.
     */
    public @NotNull Flex justify(@NotNull JustifyContent justify) {
        return new Flex(key, modifier, direction, justify, align, gap, children);
    }

    /**
     * Returns a copy of this flex container with the specified cross-axis alignment.
     *
     * <p>지정된 교차축 정렬 방식이 적용된 이 플렉스 컨테이너의 복사본을 반환합니다.</p>
     *
     * @param align the new cross-axis alignment mode. / 새 교차축 정렬 방식.
     * @return a new {@link Flex} with the updated alignment. / 정렬 방식이 업데이트된 새 {@link Flex}.
     */
    public @NotNull Flex align(@NotNull AlignItems align) {
        return new Flex(key, modifier, direction, justify, align, gap, children);
    }

    /**
     * Returns a copy of this flex container with the specified child gap.
     *
     * <p>지정된 자식 간격이 적용된 이 플렉스 컨테이너의 복사본을 반환합니다.</p>
     *
     * @param gap the new spacing between adjacent children ({@code >= 0}). / 인접한 자식 요소 사이의 새 간격({@code >= 0}).
     * @return a new {@link Flex} with the updated gap. / 간격이 업데이트된 새 {@link Flex}.
     */
    public @NotNull Flex gap(float gap) {
        return new Flex(key, modifier, direction, justify, align, gap, children);
    }

    /**
     * Fluent builder for constructing {@link Flex} instances.
     * Defaults: {@code modifier = Modifier.empty()}, {@code justify = JustifyContent.START},
     * {@code align = AlignItems.START}, {@code gap = 0f}.
     *
     * <p>{@link Flex} 인스턴스를 생성하기 위한 빌더입니다.
     * 기본값: {@code modifier = Modifier.empty()}, {@code justify = JustifyContent.START},
     * {@code align = AlignItems.START}, {@code gap = 0f}.</p>
     */
    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private final FlexDirection direction;
        private JustifyContent justify = JustifyContent.START;
        private AlignItems align = AlignItems.START;
        private float gap = 0f;
        private final List<Element> children = new ArrayList<>();

        private Builder(@NotNull FlexDirection direction) {
            this.direction = direction;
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
         * Sets the modifier applied to the flex container.
         *
         * <p>플렉스 컨테이너에 적용할 수정자를 설정합니다.</p>
         *
         * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }

        /**
         * Sets the main-axis child distribution mode.
         *
         * <p>주축 자식 배치 방식을 설정합니다.</p>
         *
         * @param justify the main-axis distribution mode. / 주축 배치 방식.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder justify(@NotNull JustifyContent justify) { this.justify = Objects.requireNonNull(justify, "justify"); return this; }

        /**
         * Sets the cross-axis child alignment mode.
         *
         * <p>교차축 자식 정렬 방식을 설정합니다.</p>
         *
         * @param align the cross-axis alignment mode. / 교차축 정렬 방식.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder align(@NotNull AlignItems align) { this.align = Objects.requireNonNull(align, "align"); return this; }

        /**
         * Sets the spacing between adjacent children in logical pixels.
         *
         * <p>인접한 자식 요소 사이의 논리 픽셀 단위 간격을 설정합니다.</p>
         *
         * @param gap the spacing between children ({@code >= 0}). / 자식 간 간격({@code >= 0}).
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder gap(float gap) { this.gap = gap; return this; }

        /**
         * Appends a single child element to the flex container.
         *
         * <p>플렉스 컨테이너에 단일 자식 요소를 추가합니다.</p>
         *
         * @param child the child element to add. / 추가할 자식 요소.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder child(@NotNull Element child) { this.children.add(Objects.requireNonNull(child, "child")); return this; }

        /**
         * Appends multiple child elements to the flex container.
         *
         * <p>플렉스 컨테이너에 여러 자식 요소를 추가합니다.</p>
         *
         * @param children the child elements to add. / 추가할 자식 요소들.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder children(@NotNull Element... children) { Collections.addAll(this.children, children); return this; }

        /**
         * Appends a list of child elements to the flex container.
         *
         * <p>플렉스 컨테이너에 자식 요소 목록을 추가합니다.</p>
         *
         * @param children the list of child elements to add. / 추가할 자식 요소 목록.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder children(@NotNull List<? extends Element> children) { this.children.addAll(children); return this; }

        /**
         * Builds an immutable {@link Flex} instance from the configured values.
         *
         * <p>설정된 값으로 불변 {@link Flex} 인스턴스를 생성합니다.</p>
         *
         * @return the constructed {@link Flex}. / 생성된 {@link Flex}.
         */
        public @NotNull Flex build() {
            return new Flex(key, modifier, direction, justify, align, gap, children);
        }
    }
}
