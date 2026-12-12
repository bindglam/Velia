package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Base sealed interface for all nodes in a Velia declarative UI tree.
 * Non-visual wrapper elements ({@link EmptyElement}, {@link ContextProvider}, {@link OverlayPortal})
 * inherit the default {@link #modifier()} returning {@link Modifier#empty()} rather than storing unused fields.
 *
 * <p>Velia 선언형 UI 트리의 모든 노드에 대한 최상위 봉인 인터페이스입니다.
 * 비시각적 래퍼 요소({@link EmptyElement}, {@link ContextProvider}, {@link OverlayPortal})는
 * 불필요한 필드를 저장하지 않고 {@link Modifier#empty()}를 반환하는 기본 {@link #modifier()}를 상속합니다.</p>
 */
public sealed interface Element permits
        EmptyElement,
        ViewElement,
        ContextProvider,
        Box,
        Flex,
        Stack,
        ScrollArea,
        Text,
        ItemIcon,
        Image,
        Model3D,
        Callout,
        OverlayPortal {

    /**
     * Returns the optional reconciliation key used to identify this element across rebuilds.
     *
     * <p>리빌드 간 이 요소를 식별하는 데 사용되는 선택적 재조정 키를 반환합니다.</p>
     *
     * @return the reconciliation key, or {@code null} if unkeyed. / 재조정 키. 키가 없으면 {@code null}.
     */
    @Nullable String key();

    /**
     * Returns the styling and layout modifier applied to this element.
     *
     * <p>이 요소에 적용되는 스타일 및 레이아웃 수정자를 반환합니다.</p>
     *
     * @return the element modifier, defaulting to {@link Modifier#empty()}. / 요소 수정자. 기본값은 {@link Modifier#empty()}입니다.
     */
    default @NotNull Modifier modifier() {
        return Modifier.empty();
    }

    /**
     * Returns the singleton empty placeholder element.
     *
     * <p>단일 빈 자리 표시자 요소를 반환합니다.</p>
     *
     * @return the {@link EmptyElement} singleton instance. / {@link EmptyElement} 싱글톤 인스턴스.
     */
    static @NotNull EmptyElement empty() {
        return EmptyElement.INSTANCE;
    }

    /**
     * Wraps a {@link View} in an unkeyed {@link ViewElement} with an empty modifier.
     *
     * <p>키가 없고 빈 수정자를 가진 {@link ViewElement}로 {@link View}를 감쌉니다.</p>
     *
     * @param view the view component to wrap. / 감쌀 뷰 컴포넌트.
     * @return a new {@link ViewElement}. / 새 {@link ViewElement}.
     */
    static @NotNull ViewElement of(@NotNull View view) {
        return new ViewElement(null, Modifier.empty(), view);
    }

    /**
     * Wraps a {@link View} in a keyed {@link ViewElement} with an empty modifier.
     *
     * <p>지정된 키와 빈 수정자를 가진 {@link ViewElement}로 {@link View}를 감쌉니다.</p>
     *
     * @param key the reconciliation key for the element. / 요소의 재조정 키.
     * @param view the view component to wrap. / 감쌀 뷰 컴포넌트.
     * @return a new keyed {@link ViewElement}. / 키가 지정된 새 {@link ViewElement}.
     */
    static @NotNull ViewElement of(@NotNull String key, @NotNull View view) {
        return new ViewElement(key, Modifier.empty(), view);
    }
}
