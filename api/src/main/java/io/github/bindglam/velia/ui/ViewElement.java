package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Element node that hosts a {@link View} component within the declarative UI tree.
 *
 * <p>선언형 UI 트리 내에서 {@link View} 컴포넌트를 호스팅하는 요소 노드입니다.</p>
 *
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param modifier the styling and layout modifier applied to the view element. / 뷰 요소에 적용되는 스타일 및 레이아웃 수정자.
 * @param view the view component to mount and build. / 마운트 및 빌드할 뷰 컴포넌트.
 */
public record ViewElement(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull View view
) implements Element {
    /**
     * Validates that {@code modifier} and {@code view} are non-null.
     *
     * <p>{@code modifier}와 {@code view}가 null이 아닌지 검증합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
     * @param view the view component. / 뷰 컴포넌트.
     */
    public ViewElement {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(view, "view");
    }

    /**
     * Returns a copy of this view element with the specified reconciliation key.
     *
     * <p>지정된 재조정 키가 적용된 이 뷰 요소의 복사본을 반환합니다.</p>
     *
     * @param key the new reconciliation key, or {@code null}. / 새 재조정 키 또는 {@code null}.
     * @return a new {@link ViewElement} with the updated key. / 키가 업데이트된 새 {@link ViewElement}.
     */
    public @NotNull ViewElement key(@Nullable String key) {
        return new ViewElement(key, modifier, view);
    }

    /**
     * Returns a copy of this view element with the specified modifier.
     *
     * <p>지정된 수정자가 적용된 이 뷰 요소의 복사본을 반환합니다.</p>
     *
     * @param modifier the new modifier. / 새 수정자.
     * @return a new {@link ViewElement} with the updated modifier. / 수정자가 업데이트된 새 {@link ViewElement}.
     */
    public @NotNull ViewElement modifier(@NotNull Modifier modifier) {
        return new ViewElement(key, modifier, view);
    }
}
