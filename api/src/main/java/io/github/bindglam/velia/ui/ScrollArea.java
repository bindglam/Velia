package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.reactive.MutableState;
import io.github.bindglam.velia.style.Modifier;
import io.github.bindglam.velia.style.ScrollbarStyle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Scrollable viewport container that clips and scrolls a single {@code child} element
 * vertically and/or horizontally.
 *
 * <p>단일 {@code child} 요소를 세로 및/또는 가로 방향으로 클리핑하고 스크롤하는 스크롤 가능한 뷰포트 컨테이너입니다.</p>
 *
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param modifier the styling and layout modifier applied to this scroll area. / 이 스크롤 영역에 적용되는 스타일 및 레이아웃 수정자.
 * @param vertical whether vertical scrolling is enabled. / 세로 스크롤 활성화 여부.
 * @param horizontal whether horizontal scrolling is enabled. / 가로 스크롤 활성화 여부.
 * @param wheelStep scroll delta in logical pixels per wheel step ({@code >= 0}). / 휠 한 단계당 논리 픽셀 단위의 스크롤 이동량({@code >= 0}).
 * @param scrollbar visual configuration for the scrollbar. / 스크롤바의 시각적 설정.
 * @param scrollOffset optional externally controlled reactive scroll offset state. / 외부에서 제어할 수 있는 선택적 반응형 스크롤 오프셋 상태.
 * @param child the single scrollable child element. / 스크롤할 단일 자식 요소.
 */
public record ScrollArea(
        @Nullable String key,
        @NotNull Modifier modifier,
        boolean vertical,
        boolean horizontal,
        float wheelStep,
        @NotNull ScrollbarStyle scrollbar,
        @Nullable MutableState<Float> scrollOffset,
        @NotNull Element child
) implements Element {
    /**
     * Validates required fields and ensures {@code wheelStep} is finite and non-negative.
     *
     * <p>필수 필드를 검증하고 {@code wheelStep}이 유한하며 음수가 아닌지 확인합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
     * @param vertical whether vertical scrolling is enabled. / 세로 스크롤 활성화 여부.
     * @param horizontal whether horizontal scrolling is enabled. / 가로 스크롤 활성화 여부.
     * @param wheelStep scroll delta per wheel step. / 휠 한 단계당 스크롤 이동량.
     * @param scrollbar scrollbar visual style. / 스크롤바 시각적 스타일.
     * @param scrollOffset optional reactive scroll offset state. / 선택적 반응형 스크롤 오프셋 상태.
     * @param child the child element. / 자식 요소.
     * @throws IllegalArgumentException if {@code wheelStep} is not finite or is less than {@code 0}. / {@code wheelStep}이 유한하지 않거나 {@code 0}보다 작을 경우.
     */
    public ScrollArea {
        Objects.requireNonNull(modifier, "modifier");
        if (!Float.isFinite(wheelStep) || wheelStep < 0f) {
            throw new IllegalArgumentException("wheelStep must be finite and >= 0: " + wheelStep);
        }
        Objects.requireNonNull(scrollbar, "scrollbar");
        Objects.requireNonNull(child, "child");
    }

    /**
     * Creates a new {@link Builder} wrapping the given {@code child} element.
     *
     * <p>지정된 {@code child} 요소를 감싸는 새 {@link Builder}를 생성합니다.</p>
     *
     * @param child the child element to scroll. / 스크롤할 자식 요소.
     * @return a new {@link Builder}. / 새 {@link Builder}.
     */
    public static @NotNull Builder builder(@NotNull Element child) {
        return new Builder(child);
    }

    /**
     * Returns a copy of this scroll area with the specified reconciliation key.
     *
     * <p>지정된 재조정 키가 적용된 이 스크롤 영역의 복사본을 반환합니다.</p>
     *
     * @param key the new reconciliation key, or {@code null}. / 새 재조정 키 또는 {@code null}.
     * @return a new {@link ScrollArea} with the updated key. / 키가 업데이트된 새 {@link ScrollArea}.
     */
    public @NotNull ScrollArea key(@Nullable String key) {
        return new ScrollArea(key, modifier, vertical, horizontal, wheelStep, scrollbar, scrollOffset, child);
    }

    /**
     * Returns a copy of this scroll area with the specified modifier.
     *
     * <p>지정된 수정자가 적용된 이 스크롤 영역의 복사본을 반환합니다.</p>
     *
     * @param modifier the new modifier. / 새 수정자.
     * @return a new {@link ScrollArea} with the updated modifier. / 수정자가 업데이트된 새 {@link ScrollArea}.
     */
    public @NotNull ScrollArea modifier(@NotNull Modifier modifier) {
        return new ScrollArea(key, modifier, vertical, horizontal, wheelStep, scrollbar, scrollOffset, child);
    }

    /**
     * Fluent builder for constructing {@link ScrollArea} instances.
     * Defaults: {@code modifier = Modifier.empty()}, {@code vertical = true}, {@code horizontal = false},
     * {@code wheelStep = 28f}, {@code scrollbar = ScrollbarStyle.DEFAULT}, {@code scrollOffset = null}.
     *
     * <p>{@link ScrollArea} 인스턴스를 생성하기 위한 빌더입니다.
     * 기본값: {@code modifier = Modifier.empty()}, {@code vertical = true}, {@code horizontal = false},
     * {@code wheelStep = 28f}, {@code scrollbar = ScrollbarStyle.DEFAULT}, {@code scrollOffset = null}.</p>
     */
    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private boolean vertical = true;
        private boolean horizontal = false;
        private float wheelStep = 28f;
        private ScrollbarStyle scrollbar = ScrollbarStyle.DEFAULT;
        private @Nullable MutableState<Float> scrollOffset;
        private Element child;

        private Builder(@NotNull Element child) {
            this.child = Objects.requireNonNull(child, "child");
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
         * Sets the modifier applied to the scroll area.
         *
         * <p>스크롤 영역에 적용할 수정자를 설정합니다.</p>
         *
         * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }

        /**
         * Enables or disables vertical scrolling.
         *
         * <p>세로 스크롤을 활성화하거나 비활성화합니다.</p>
         *
         * @param vertical {@code true} to allow vertical scrolling. / 세로 스크롤을 허용하려면 {@code true}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder vertical(boolean vertical) { this.vertical = vertical; return this; }

        /**
         * Enables or disables horizontal scrolling.
         *
         * <p>가로 스크롤을 활성화하거나 비활성화합니다.</p>
         *
         * @param horizontal {@code true} to allow horizontal scrolling. / 가로 스크롤을 허용하려면 {@code true}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder horizontal(boolean horizontal) { this.horizontal = horizontal; return this; }

        /**
         * Sets the scroll step per wheel tick in logical pixels.
         *
         * <p>휠 틱당 논리 픽셀 단위의 스크롤 이동량을 설정합니다.</p>
         *
         * @param wheelStep the scroll step ({@code >= 0}). / 스크롤 이동량({@code >= 0}).
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder wheelStep(float wheelStep) { this.wheelStep = wheelStep; return this; }

        /**
         * Sets the visual style of the scrollbar.
         *
         * <p>스크롤바의 시각적 스타일을 설정합니다.</p>
         *
         * @param scrollbar the scrollbar style. / 스크롤바 스타일.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder scrollbar(@NotNull ScrollbarStyle scrollbar) { this.scrollbar = scrollbar; return this; }

        /**
         * Sets an optional reactive {@link MutableState} bound to the scroll offset.
         *
         * <p>스크롤 오프셋에 바인딩할 선택적 반응형 {@link MutableState}를 설정합니다.</p>
         *
         * @param scrollOffset the reactive scroll offset state, or {@code null}. / 반응형 스크롤 오프셋 상태 또는 {@code null}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder scrollOffset(@Nullable MutableState<Float> scrollOffset) { this.scrollOffset = scrollOffset; return this; }

        /**
         * Replaces the scrolled child element.
         *
         * <p>스크롤할 자식 요소를 교체합니다.</p>
         *
         * @param child the child element. / 자식 요소.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder child(@NotNull Element child) { this.child = Objects.requireNonNull(child, "child"); return this; }

        /**
         * Builds an immutable {@link ScrollArea} instance from the configured values.
         *
         * <p>설정된 값으로 불변 {@link ScrollArea} 인스턴스를 생성합니다.</p>
         *
         * @return the constructed {@link ScrollArea}. / 생성된 {@link ScrollArea}.
         */
        public @NotNull ScrollArea build() {
            return new ScrollArea(key, modifier, vertical, horizontal, wheelStep, scrollbar, scrollOffset, child);
        }
    }
}
