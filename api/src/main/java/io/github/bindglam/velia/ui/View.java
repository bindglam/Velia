package io.github.bindglam.velia.ui;

import org.jetbrains.annotations.NotNull;

/**
 * Component abstraction that builds an {@link Element} subtree from a {@link BuildContext}.
 *
 * <p>{@link BuildContext}를 사용하여 {@link Element} 하위 트리를 생성하는 컴포넌트 추상화입니다.</p>
 */
@FunctionalInterface
public interface View {
    /**
     * Builds the element subtree represented by this view.
     *
     * <p>이 뷰가 나타내는 요소 하위 트리를 빌드합니다.</p>
     *
     * @param context the build context for reading state, context values, and session info. / 상태, 컨텍스트 값 및 세션 정보를 읽기 위한 빌드 컨텍스트.
     * @return the root element produced by this view. / 이 뷰가 생성한 루트 요소.
     */
    @NotNull Element build(@NotNull BuildContext context);

    /**
     * Lifecycle callback invoked when this view is mounted into a UI tree.
     *
     * <p>이 뷰가 UI 트리에 마운트될 때 호출되는 수명 주기 콜백입니다.</p>
     *
     * @param context the build context for this view instance. / 이 뷰 인스턴스의 빌드 컨텍스트.
     */
    default void onMount(@NotNull BuildContext context) {
    }

    /**
     * Lifecycle callback invoked when this view is unmounted from a UI tree.
     *
     * <p>이 뷰가 UI 트리에서 언마운트될 때 호출되는 수명 주기 콜백입니다.</p>
     *
     * @param context the build context for this view instance. / 이 뷰 인스턴스의 빌드 컨텍스트.
     */
    default void onUnmount(@NotNull BuildContext context) {
    }
}
