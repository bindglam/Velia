package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.style.AlignItems;
import io.github.bindglam.velia.style.JustifyContent;
import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Layered container element that stacks its children within shared bounds, positioned using {@code justify} and {@code align}.
 * Alignment properties ({@code justify}, {@code align}) live on {@code Stack} rather than on {@link Modifier}.
 *
 * <p>{@code justify}와 {@code align}을 사용하여 동일한 경계 내에 자식 요소를 겹쳐 배치하는 레이어드 컨테이너 요소입니다.
 * 정렬 속성({@code justify}, {@code align})은 {@link Modifier}가 아닌 {@code Stack}에 직접 위치합니다.</p>
 *
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param modifier the styling and layout modifier applied to this stack. / 이 스택에 적용되는 스타일 및 레이아웃 수정자.
 * @param justify the horizontal child alignment mode. / 가로 방향 자식 정렬 방식.
 * @param align the vertical child alignment mode. / 세로 방향 자식 정렬 방식.
 * @param children the immutable list of stacked child elements in paint order. / 그리기 순서대로 겹쳐진 자식 요소들의 불변 목록.
 */
public record Stack(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull JustifyContent justify,
        @NotNull AlignItems align,
        @NotNull List<Element> children
) implements Element {
    /**
     * Validates required fields and defensively copies {@code children}.
     *
     * <p>필수 필드를 검증하고 {@code children}을 방어적으로 복사합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
     * @param justify the horizontal child alignment mode. / 가로 방향 자식 정렬 방식.
     * @param align the vertical child alignment mode. / 세로 방향 자식 정렬 방식.
     * @param children the list of child elements. / 자식 요소 목록.
     */
    public Stack {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(justify, "justify");
        Objects.requireNonNull(align, "align");
        children = List.copyOf(children);
    }

    /**
     * Creates a new {@link Builder} initialized with default stack settings.
     *
     * <p>기본 스택 설정으로 초기화된 새 {@link Builder}를 생성합니다.</p>
     *
     * @return a new {@link Builder}. / 새 {@link Builder}.
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Creates a {@link Stack} with default settings containing the given {@code children}.
     *
     * <p>지정된 {@code children}을 포함하고 기본 설정을 사용하는 {@link Stack}을 생성합니다.</p>
     *
     * @param children the child elements to stack. / 겹쳐 배치할 자식 요소들.
     * @return a new {@link Stack}. / 새 {@link Stack}.
     */
    public static @NotNull Stack of(@NotNull Element... children) {
        return builder().children(children).build();
    }

    /**
     * Returns a copy of this stack with the specified reconciliation key.
     *
     * <p>지정된 재조정 키가 적용된 이 스택의 복사본을 반환합니다.</p>
     *
     * @param key the new reconciliation key, or {@code null}. / 새 재조정 키 또는 {@code null}.
     * @return a new {@link Stack} with the updated key. / 키가 업데이트된 새 {@link Stack}.
     */
    public @NotNull Stack key(@Nullable String key) {
        return new Stack(key, modifier, justify, align, children);
    }

    /**
     * Returns a copy of this stack with the specified modifier.
     *
     * <p>지정된 수정자가 적용된 이 스택의 복사본을 반환합니다.</p>
     *
     * @param modifier the new modifier. / 새 수정자.
     * @return a new {@link Stack} with the updated modifier. / 수정자가 업데이트된 새 {@link Stack}.
     */
    public @NotNull Stack modifier(@NotNull Modifier modifier) {
        return new Stack(key, modifier, justify, align, children);
    }

    /**
     * Returns a copy of this stack with the specified horizontal alignment.
     *
     * <p>지정된 가로 정렬 방식이 적용된 이 스택의 복사본을 반환합니다.</p>
     *
     * @param justify the new horizontal child alignment mode. / 새 가로 방향 자식 정렬 방식.
     * @return a new {@link Stack} with the updated justification. / 정렬 방식이 업데이트된 새 {@link Stack}.
     */
    public @NotNull Stack justify(@NotNull JustifyContent justify) {
        return new Stack(key, modifier, justify, align, children);
    }

    /**
     * Returns a copy of this stack with the specified vertical alignment.
     *
     * <p>지정된 세로 정렬 방식이 적용된 이 스택의 복사본을 반환합니다.</p>
     *
     * @param align the new vertical child alignment mode. / 새 세로 방향 자식 정렬 방식.
     * @return a new {@link Stack} with the updated alignment. / 정렬 방식이 업데이트된 새 {@link Stack}.
     */
    public @NotNull Stack align(@NotNull AlignItems align) {
        return new Stack(key, modifier, justify, align, children);
    }

    /**
     * Fluent builder for constructing {@link Stack} instances.
     * Defaults: {@code modifier = Modifier.empty()}, {@code justify = JustifyContent.START},
     * {@code align = AlignItems.START}.
     *
     * <p>{@link Stack} 인스턴스를 생성하기 위한 빌더입니다.
     * 기본값: {@code modifier = Modifier.empty()}, {@code justify = JustifyContent.START},
     * {@code align = AlignItems.START}.</p>
     */
    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private JustifyContent justify = JustifyContent.START;
        private AlignItems align = AlignItems.START;
        private final List<Element> children = new ArrayList<>();

        private Builder() {}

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
         * Sets the modifier applied to the stack.
         *
         * <p>스택에 적용할 수정자를 설정합니다.</p>
         *
         * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }

        /**
         * Sets the horizontal child alignment mode.
         *
         * <p>가로 방향 자식 정렬 방식을 설정합니다.</p>
         *
         * @param justify the horizontal child alignment mode. / 가로 방향 자식 정렬 방식.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder justify(@NotNull JustifyContent justify) { this.justify = Objects.requireNonNull(justify, "justify"); return this; }

        /**
         * Sets the vertical child alignment mode.
         *
         * <p>세로 방향 자식 정렬 방식을 설정합니다.</p>
         *
         * @param align the vertical child alignment mode. / 세로 방향 자식 정렬 방식.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder align(@NotNull AlignItems align) { this.align = Objects.requireNonNull(align, "align"); return this; }

        /**
         * Appends a single child element to the stack.
         *
         * <p>스택에 단일 자식 요소를 추가합니다.</p>
         *
         * @param child the child element to add. / 추가할 자식 요소.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder child(@NotNull Element child) { this.children.add(Objects.requireNonNull(child, "child")); return this; }

        /**
         * Appends multiple child elements to the stack.
         *
         * <p>스택에 여러 자식 요소를 추가합니다.</p>
         *
         * @param children the child elements to add. / 추가할 자식 요소들.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder children(@NotNull Element... children) { Collections.addAll(this.children, children); return this; }

        /**
         * Appends a list of child elements to the stack.
         *
         * <p>스택에 자식 요소 목록을 추가합니다.</p>
         *
         * @param children the list of child elements to add. / 추가할 자식 요소 목록.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder children(@NotNull List<? extends Element> children) { this.children.addAll(children); return this; }

        /**
         * Builds an immutable {@link Stack} instance from the configured values.
         *
         * <p>설정된 값으로 불변 {@link Stack} 인스턴스를 생성합니다.</p>
         *
         * @return the constructed {@link Stack}. / 생성된 {@link Stack}.
         */
        public @NotNull Stack build() {
            return new Stack(key, modifier, justify, align, children);
        }
    }
}
