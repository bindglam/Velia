package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.style.Modifier;
import io.github.bindglam.velia.style.TextAlign;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Visual element that renders an Adventure {@link Component} with wrapping, line-limit, and typography options.
 * Text-specific properties ({@code fontSize}, {@code lineHeight}, {@code color}, {@code align}) live on {@code Text}
 * rather than on {@link Modifier}.
 *
 * <p>줄 바꿈, 최대 줄 수 및 타이포그래피 옵션과 함께 Adventure {@link Component}를 렌더링하는 시각적 요소입니다.
 * 텍스트 전용 속성({@code fontSize}, {@code lineHeight}, {@code color}, {@code align})은
 * {@link Modifier}가 아닌 {@code Text}에 직접 위치합니다.</p>
 *
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param modifier the styling and layout modifier applied to this text element. / 이 텍스트 요소에 적용되는 스타일 및 레이아웃 수정자.
 * @param content the Adventure text component to display. / 표시할 Adventure 텍스트 컴포넌트.
 * @param wrap whether lines wrap within available width. / 사용 가능한 너비 내에서 줄 바꿈을 수행할지 여부.
 * @param maxLines maximum number of rendered lines ({@code 0} for unlimited). / 렌더링할 최대 줄 수({@code 0}이면 무제한).
 * @param fontSize optional font size override ({@code > 0}), or {@code null} to inherit theme/default size. / 선택적 글꼴 크기 재정의({@code > 0}). 테마 또는 기본 크기를 상속하려면 {@code null}.
 * @param lineHeight optional line height override ({@code > 0}), or {@code null} for default line height. / 선택적 줄 높이 재정의({@code > 0}). 기본 줄 높이를 사용하려면 {@code null}.
 * @param color optional base text color override, or {@code null} to use component/theme color. / 선택적 기본 텍스트 색상 재정의. 컴포넌트 또는 테마 색상을 사용하려면 {@code null}.
 * @param align horizontal text alignment within the element bounds. / 요소 경계 내에서의 가로 텍스트 정렬.
 */
public record Text(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull Component content,
        boolean wrap,
        int maxLines,
        @Nullable Float fontSize,
        @Nullable Float lineHeight,
        @Nullable Rgba color,
        @NotNull TextAlign align
) implements Element {
    /**
     * Validates required fields and numeric constraints for {@code maxLines}, {@code fontSize}, and {@code lineHeight}.
     *
     * <p>필수 필드와 {@code maxLines}, {@code fontSize}, {@code lineHeight}의 숫자 제약을 검증합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
     * @param content the Adventure text component. / Adventure 텍스트 컴포넌트.
     * @param wrap whether line wrapping is enabled. / 줄 바꿈 활성화 여부.
     * @param maxLines maximum number of lines ({@code >= 0}). / 최대 줄 수({@code >= 0}).
     * @param fontSize optional font size ({@code > 0}). / 선택적 글꼴 크기({@code > 0}).
     * @param lineHeight optional line height ({@code > 0}). / 선택적 줄 높이({@code > 0}).
     * @param color optional base color. / 선택적 기본 색상.
     * @param align horizontal text alignment. / 가로 텍스트 정렬.
     * @throws IllegalArgumentException if {@code maxLines < 0}, or if non-null {@code fontSize} or {@code lineHeight} is not finite or {@code <= 0}. / {@code maxLines < 0}이거나, null이 아닌 {@code fontSize} 또는 {@code lineHeight}가 유한하지 않거나 {@code <= 0}인 경우.
     */
    public Text {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(content, "content");
        if (maxLines < 0) {
            throw new IllegalArgumentException("maxLines must be >= 0 (0 = unlimited): " + maxLines);
        }
        if (fontSize != null && (!Float.isFinite(fontSize) || fontSize <= 0f)) {
            throw new IllegalArgumentException("fontSize must be finite and > 0: " + fontSize);
        }
        if (lineHeight != null && (!Float.isFinite(lineHeight) || lineHeight <= 0f)) {
            throw new IllegalArgumentException("lineHeight must be finite and > 0: " + lineHeight);
        }
        Objects.requireNonNull(align, "align");
    }

    /**
     * Creates a {@link Text} element displaying {@code content} with default settings.
     *
     * <p>기본 설정으로 {@code content}를 표시하는 {@link Text} 요소를 생성합니다.</p>
     *
     * @param content the Adventure component to display. / 표시할 Adventure 컴포넌트.
     * @return a new {@link Text} element. / 새 {@link Text} 요소.
     */
    public static @NotNull Text of(@NotNull Component content) {
        return new Text(null, Modifier.empty(), content, true, 0, null, null, null, TextAlign.LEFT);
    }

    /**
     * Creates a {@link Text} element from a plain string wrapped in {@link Component#text(String)}.
     *
     * <p>{@link Component#text(String)}으로 감싼 일반 문자열로부터 {@link Text} 요소를 생성합니다.</p>
     *
     * @param plainText the plain text string to display. / 표시할 일반 텍스트 문자열.
     * @return a new {@link Text} element. / 새 {@link Text} 요소.
     */
    public static @NotNull Text of(@NotNull String plainText) {
        return of(Component.text(plainText));
    }

    /**
     * Creates a new {@link Builder} initialized with the given {@code content}.
     *
     * <p>지정된 {@code content}로 초기화된 새 {@link Builder}를 생성합니다.</p>
     *
     * @param content the initial text component. / 초기 텍스트 컴포넌트.
     * @return a new {@link Builder}. / 새 {@link Builder}.
     */
    public static @NotNull Builder builder(@NotNull Component content) {
        return new Builder(content);
    }

    /**
     * Returns a copy of this text element with the specified reconciliation key.
     *
     * <p>지정된 재조정 키가 적용된 이 텍스트 요소의 복사본을 반환합니다.</p>
     *
     * @param key the new reconciliation key, or {@code null}. / 새 재조정 키 또는 {@code null}.
     * @return a new {@link Text} with the updated key. / 키가 업데이트된 새 {@link Text}.
     */
    public @NotNull Text key(@Nullable String key) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    /**
     * Returns a copy of this text element with the specified modifier.
     *
     * <p>지정된 수정자가 적용된 이 텍스트 요소의 복사본을 반환합니다.</p>
     *
     * @param modifier the new modifier. / 새 수정자.
     * @return a new {@link Text} with the updated modifier. / 수정자가 업데이트된 새 {@link Text}.
     */
    public @NotNull Text modifier(@NotNull Modifier modifier) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    /**
     * Returns a copy of this text element with line wrapping enabled or disabled.
     *
     * <p>줄 바꿈 활성화 여부가 업데이트된 이 텍스트 요소의 복사본을 반환합니다.</p>
     *
     * @param wrap {@code true} to wrap text across lines. / 줄 바꿈을 적용하려면 {@code true}.
     * @return a new {@link Text} with the updated wrapping setting. / 줄 바꿈 설정이 업데이트된 새 {@link Text}.
     */
    public @NotNull Text wrap(boolean wrap) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    /**
     * Returns a copy of this text element with the specified maximum line count.
     *
     * <p>지정된 최대 줄 수가 적용된 이 텍스트 요소의 복사본을 반환합니다.</p>
     *
     * @param maxLines the maximum number of lines ({@code 0} for unlimited). / 최대 줄 수({@code 0}이면 무제한).
     * @return a new {@link Text} with the updated line limit. / 최대 줄 수가 업데이트된 새 {@link Text}.
     */
    public @NotNull Text maxLines(int maxLines) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    /**
     * Returns a copy of this text element with the specified font size.
     *
     * <p>지정된 글꼴 크기가 적용된 이 텍스트 요소의 복사본을 반환합니다.</p>
     *
     * @param fontSize the font size ({@code > 0}). / 글꼴 크기({@code > 0}).
     * @return a new {@link Text} with the updated font size. / 글꼴 크기가 업데이트된 새 {@link Text}.
     */
    public @NotNull Text fontSize(float fontSize) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    /**
     * Returns a copy of this text element with the specified line height.
     *
     * <p>지정된 줄 높이가 적용된 이 텍스트 요소의 복사본을 반환합니다.</p>
     *
     * @param lineHeight the line height ({@code > 0}). / 줄 높이({@code > 0}).
     * @return a new {@link Text} with the updated line height. / 줄 높이가 업데이트된 새 {@link Text}.
     */
    public @NotNull Text lineHeight(float lineHeight) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    /**
     * Returns a copy of this text element with the specified base color.
     *
     * <p>지정된 기본 색상이 적용된 이 텍스트 요소의 복사본을 반환합니다.</p>
     *
     * @param color the base text color, or {@code null} to inherit. / 기본 텍스트 색상. 상속하려면 {@code null}.
     * @return a new {@link Text} with the updated color. / 색상이 업데이트된 새 {@link Text}.
     */
    public @NotNull Text color(@Nullable Rgba color) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    /**
     * Returns a copy of this text element with the specified horizontal alignment.
     *
     * <p>지정된 가로 정렬이 적용된 이 텍스트 요소의 복사본을 반환합니다.</p>
     *
     * @param align the horizontal text alignment. / 가로 텍스트 정렬.
     * @return a new {@link Text} with the updated alignment. / 정렬이 업데이트된 새 {@link Text}.
     */
    public @NotNull Text align(@NotNull TextAlign align) {
        return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
    }

    /**
     * Fluent builder for constructing {@link Text} instances.
     * Defaults: {@code modifier = Modifier.empty()}, {@code wrap = true}, {@code maxLines = 0},
     * {@code fontSize = null}, {@code lineHeight = null}, {@code color = null}, {@code align = TextAlign.LEFT}.
     *
     * <p>{@link Text} 인스턴스를 생성하기 위한 빌더입니다.
     * 기본값: {@code modifier = Modifier.empty()}, {@code wrap = true}, {@code maxLines = 0},
     * {@code fontSize = null}, {@code lineHeight = null}, {@code color = null}, {@code align = TextAlign.LEFT}.</p>
     */
    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private Component content;
        private boolean wrap = true;
        private int maxLines = 0;
        private @Nullable Float fontSize;
        private @Nullable Float lineHeight;
        private @Nullable Rgba color;
        private TextAlign align = TextAlign.LEFT;

        private Builder(@NotNull Component content) {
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
         * Sets the modifier applied to the text element.
         *
         * <p>텍스트 요소에 적용할 수정자를 설정합니다.</p>
         *
         * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }

        /**
         * Replaces the Adventure text component to render.
         *
         * <p>렌더링할 Adventure 텍스트 컴포넌트를 교체합니다.</p>
         *
         * @param content the text component. / 텍스트 컴포넌트.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder content(@NotNull Component content) { this.content = Objects.requireNonNull(content, "content"); return this; }

        /**
         * Sets whether lines wrap within available width.
         *
         * <p>사용 가능한 너비 내에서 줄 바꿈을 수행할지 설정합니다.</p>
         *
         * @param wrap {@code true} to enable line wrapping. / 줄 바꿈을 활성화하려면 {@code true}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder wrap(boolean wrap) { this.wrap = wrap; return this; }

        /**
         * Sets the maximum number of lines to render.
         *
         * <p>렌더링할 최대 줄 수를 설정합니다.</p>
         *
         * @param maxLines the maximum line count ({@code 0} for unlimited). / 최대 줄 수({@code 0}이면 무제한).
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder maxLines(int maxLines) { this.maxLines = maxLines; return this; }

        /**
         * Sets an optional font size override.
         *
         * <p>선택적 글꼴 크기 재정의를 설정합니다.</p>
         *
         * @param fontSize the font size ({@code > 0}), or {@code null} to inherit. / 글꼴 크기({@code > 0}) 또는 상속 시 {@code null}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder fontSize(@Nullable Float fontSize) { this.fontSize = fontSize; return this; }

        /**
         * Sets an optional line height override.
         *
         * <p>선택적 줄 높이 재정의를 설정합니다.</p>
         *
         * @param lineHeight the line height ({@code > 0}), or {@code null} for default. / 줄 높이({@code > 0}) 또는 기본값 사용 시 {@code null}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder lineHeight(@Nullable Float lineHeight) { this.lineHeight = lineHeight; return this; }

        /**
         * Sets an optional base color override.
         *
         * <p>선택적 기본 색상 재정의를 설정합니다.</p>
         *
         * @param color the base color, or {@code null} to inherit. / 기본 색상 또는 상속 시 {@code null}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder color(@Nullable Rgba color) { this.color = color; return this; }

        /**
         * Sets the horizontal text alignment.
         *
         * <p>가로 텍스트 정렬을 설정합니다.</p>
         *
         * @param align the horizontal text alignment. / 가로 텍스트 정렬.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder align(@NotNull TextAlign align) { this.align = Objects.requireNonNull(align, "align"); return this; }

        /**
         * Builds an immutable {@link Text} instance from the configured values.
         *
         * <p>설정된 값으로 불변 {@link Text} 인스턴스를 생성합니다.</p>
         *
         * @return the constructed {@link Text}. / 생성된 {@link Text}.
         */
        public @NotNull Text build() {
            return new Text(key, modifier, content, wrap, maxLines, fontSize, lineHeight, color, align);
        }
    }
}
