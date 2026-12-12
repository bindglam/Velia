package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.reactive.ContextKey;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Non-visual wrapper element that provides a typed context value to its descendant subtree.
 * Inherits {@link Element#modifier()} returning {@link io.github.bindglam.velia.style.Modifier#empty()}
 * rather than storing an unused modifier field.
 *
 * <p>하위 트리에 타입이 지정된 컨텍스트 값을 제공하는 비시각적 래퍼 요소입니다.
 * 사용하지 않는 수정자 필드를 저장하지 않고 {@link io.github.bindglam.velia.style.Modifier#empty()}를 반환하는
 * {@link Element#modifier()}를 상속합니다.</p>
 *
 * @param <T> the type of the provided context value. / 제공되는 컨텍스트 값의 타입.
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param contextKey the context key under which the value is bound. / 값이 바인딩될 컨텍스트 키.
 * @param value the context value exposed to descendants. / 하위 요소에 노출되는 컨텍스트 값.
 * @param child the child element subtree receiving the provided context. / 제공된 컨텍스트를 전달받는 자식 요소 하위 트리.
 */
public record ContextProvider<T>(
        @Nullable String key,
        @NotNull ContextKey<T> contextKey,
        T value,
        @NotNull Element child
) implements Element {
    /**
     * Validates that {@code contextKey} and {@code child} are non-null.
     *
     * <p>{@code contextKey}와 {@code child}가 null이 아닌지 검증합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param contextKey the context key. / 컨텍스트 키.
     * @param value the context value. / 컨텍스트 값.
     * @param child the child element. / 자식 요소.
     */
    public ContextProvider {
        Objects.requireNonNull(contextKey, "contextKey");
        Objects.requireNonNull(child, "child");
    }

    /**
     * Creates an unkeyed {@link ContextProvider} binding {@code value} to {@code contextKey} around {@code child}.
     *
     * <p>{@code child} 주위에 {@code value}를 {@code contextKey}에 바인딩하는 키 없는 {@link ContextProvider}를 생성합니다.</p>
     *
     * @param <T> the type of the provided context value. / 제공되는 컨텍스트 값의 타입.
     * @param contextKey the context key to bind. / 바인딩할 컨텍스트 키.
     * @param value the context value to provide. / 제공할 컨텍스트 값.
     * @param child the wrapped child element. / 감쌀 자식 요소.
     * @return a new {@link ContextProvider}. / 새 {@link ContextProvider}.
     */
    public static <T> @NotNull ContextProvider<T> of(
            @NotNull ContextKey<T> contextKey,
            T value,
            @NotNull Element child
    ) {
        return new ContextProvider<>(null, contextKey, value, child);
    }
}
