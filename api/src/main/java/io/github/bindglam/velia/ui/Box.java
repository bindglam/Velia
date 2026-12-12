package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.layout.LayoutPolicy;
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
 * Container element that lays out its children within a box using {@code justify}, {@code align},
 * and an optional {@link LayoutPolicy}.
 * Alignment properties ({@code justify}, {@code align}) live on {@code Box} rather than on {@link Modifier}.
 *
 * <p>{@code justify}, {@code align} 및 선택적 {@link LayoutPolicy}를 사용하여 박스 내부에 자식 요소를 배치하는 컨테이너 요소입니다.
 * 정렬 속성({@code justify}, {@code align})은 {@link Modifier}가 아닌 {@code Box}에 직접 위치합니다.</p>
 *
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param modifier the styling and layout modifier applied to this box. / 이 박스에 적용되는 스타일 및 레이아웃 수정자.
 * @param justify the main-axis child distribution mode. / 주축 자식 배치 방식.
 * @param align the cross-axis child alignment mode. / 교차축 자식 정렬 방식.
 * @param layoutPolicy the optional custom layout policy, or {@code null} for default box layout. / 선택적 사용자 정의 레이아웃 정책. 기본 박스 레이아웃을 사용할 경우 {@code null}.
 * @param children the immutable list of child elements. / 자식 요소들의 불변 목록.
 */
public record Box(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull JustifyContent justify,
        @NotNull AlignItems align,
        @Nullable LayoutPolicy layoutPolicy,
        @NotNull List<Element> children
) implements Element {
    /**
     * Validates required fields and defensively copies {@code children}.
     *
     * <p>필수 필드를 검증하고 {@code children}을 방어적으로 복사합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
     * @param justify the main-axis child distribution mode. / 주축 자식 배치 방식.
     * @param align the cross-axis child alignment mode. / 교차축 자식 정렬 방식.
     * @param layoutPolicy the optional custom layout policy. / 선택적 사용자 정의 레이아웃 정책.
     * @param children the list of child elements. / 자식 요소 목록.
     */
    public Box {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(justify, "justify");
        Objects.requireNonNull(align, "align");
        children = List.copyOf(children);
    }

    /**
     * Creates a new {@link Builder} initialized with default box settings.
     *
     * <p>기본 박스 설정으로 초기화된 새 {@link Builder}를 생성합니다.</p>
     *
     * @return a new {@link Builder}. / 새 {@link Builder}.
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Creates a {@link Box} with default settings containing the given {@code children}.
     *
     * <p>지정된 {@code children}을 포함하고 기본 설정을 사용하는 {@link Box}를 생성합니다.</p>
     *
     * @param children the child elements to include. / 포함할 자식 요소들.
     * @return a new {@link Box}. / 새 {@link Box}.
     */
    public static @NotNull Box of(@NotNull Element... children) {
        return builder().children(children).build();
    }

    /**
     * Creates an empty {@link Box} with default settings and no children.
     *
     * <p>자식이 없고 기본 설정을 사용하는 빈 {@link Box}를 생성합니다.</p>
     *
     * @return an empty {@link Box}. / 빈 {@link Box}.
     */
    public static @NotNull Box empty() {
        return builder().build();
    }

    /**
     * Returns a copy of this box with the specified reconciliation key.
     *
     * <p>지정된 재조정 키가 적용된 이 박스의 복사본을 반환합니다.</p>
     *
     * @param key the new reconciliation key, or {@code null}. / 새 재조정 키 또는 {@code null}.
     * @return a new {@link Box} with the updated key. / 키가 업데이트된 새 {@link Box}.
     */
    public @NotNull Box key(@Nullable String key) {
        return new Box(key, modifier, justify, align, layoutPolicy, children);
    }

    /**
     * Returns a copy of this box with the specified modifier.
     *
     * <p>지정된 수정자가 적용된 이 박스의 복사본을 반환합니다.</p>
     *
     * @param modifier the new modifier. / 새 수정자.
     * @return a new {@link Box} with the updated modifier. / 수정자가 업데이트된 새 {@link Box}.
     */
    public @NotNull Box modifier(@NotNull Modifier modifier) {
        return new Box(key, modifier, justify, align, layoutPolicy, children);
    }

    /**
     * Returns a copy of this box with the specified main-axis justification.
     *
     * <p>지정된 주축 배치 방식이 적용된 이 박스의 복사본을 반환합니다.</p>
     *
     * @param justify the new main-axis distribution mode. / 새 주축 배치 방식.
     * @return a new {@link Box} with the updated justification. / 배치 방식이 업데이트된 새 {@link Box}.
     */
    public @NotNull Box justify(@NotNull JustifyContent justify) {
        return new Box(key, modifier, justify, align, layoutPolicy, children);
    }

    /**
     * Returns a copy of this box with the specified cross-axis alignment.
     *
     * <p>지정된 교차축 정렬 방식이 적용된 이 박스의 복사본을 반환합니다.</p>
     *
     * @param align the new cross-axis alignment mode. / 새 교차축 정렬 방식.
     * @return a new {@link Box} with the updated alignment. / 정렬 방식이 업데이트된 새 {@link Box}.
     */
    public @NotNull Box align(@NotNull AlignItems align) {
        return new Box(key, modifier, justify, align, layoutPolicy, children);
    }

    /**
     * Fluent builder for constructing {@link Box} instances.
     * Defaults: {@code modifier = Modifier.empty()}, {@code justify = JustifyContent.START},
     * {@code align = AlignItems.START}, {@code layoutPolicy = null}.
     *
     * <p>{@link Box} 인스턴스를 생성하기 위한 빌더입니다.
     * 기본값: {@code modifier = Modifier.empty()}, {@code justify = JustifyContent.START},
     * {@code align = AlignItems.START}, {@code layoutPolicy = null}.</p>
     */
    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private JustifyContent justify = JustifyContent.START;
        private AlignItems align = AlignItems.START;
        private @Nullable LayoutPolicy layoutPolicy;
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
         * Sets the modifier applied to the box.
         *
         * <p>박스에 적용할 수정자를 설정합니다.</p>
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
         * Sets an optional custom layout policy for arranging children.
         *
         * <p>자식 배치를 위한 선택적 사용자 정의 레이아웃 정책을 설정합니다.</p>
         *
         * @param layoutPolicy the custom layout policy, or {@code null}. / 사용자 정의 레이아웃 정책 또는 {@code null}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder layoutPolicy(@Nullable LayoutPolicy layoutPolicy) { this.layoutPolicy = layoutPolicy; return this; }

        /**
         * Appends a single child element to the box.
         *
         * <p>박스에 단일 자식 요소를 추가합니다.</p>
         *
         * @param child the child element to add. / 추가할 자식 요소.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder child(@NotNull Element child) { this.children.add(Objects.requireNonNull(child, "child")); return this; }

        /**
         * Appends multiple child elements to the box.
         *
         * <p>박스에 여러 자식 요소를 추가합니다.</p>
         *
         * @param children the child elements to add. / 추가할 자식 요소들.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder children(@NotNull Element... children) { Collections.addAll(this.children, children); return this; }

        /**
         * Appends a list of child elements to the box.
         *
         * <p>박스에 자식 요소 목록을 추가합니다.</p>
         *
         * @param children the list of child elements to add. / 추가할 자식 요소 목록.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder children(@NotNull List<? extends Element> children) { this.children.addAll(children); return this; }

        /**
         * Builds an immutable {@link Box} instance from the configured values.
         *
         * <p>설정된 값으로 불변 {@link Box} 인스턴스를 생성합니다.</p>
         *
         * @return the constructed {@link Box}. / 생성된 {@link Box}.
         */
        public @NotNull Box build() {
            return new Box(key, modifier, justify, align, layoutPolicy, children);
        }
    }
}
