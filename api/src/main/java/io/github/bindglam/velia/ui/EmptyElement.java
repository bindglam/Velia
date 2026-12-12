package io.github.bindglam.velia.ui;

import org.jetbrains.annotations.Nullable;

/**
 * Non-visual placeholder element that renders nothing and occupies no layout space.
 * Inherits {@link Element#modifier()} returning {@link io.github.bindglam.velia.style.Modifier#empty()}
 * rather than storing an unused modifier field.
 *
 * <p>아무것도 렌더링하지 않고 레이아웃 공간도 차지하지 않는 비시각적 자리 표시자 요소입니다.
 * 사용하지 않는 수정자 필드를 저장하지 않고 {@link io.github.bindglam.velia.style.Modifier#empty()}를 반환하는
 * {@link Element#modifier()}를 상속합니다.</p>
 */
public final class EmptyElement implements Element {
    /**
     * Singleton instance of {@link EmptyElement}.
     *
     * <p>{@link EmptyElement}의 싱글톤 인스턴스입니다.</p>
     */
    public static final EmptyElement INSTANCE = new EmptyElement();

    private EmptyElement() {
    }

    /**
     * Always returns {@code null} because the singleton empty element cannot be keyed.
     *
     * <p>싱글톤 빈 요소는 키를 가질 수 없으므로 항상 {@code null}을 반환합니다.</p>
     *
     * @return always {@code null}. / 항상 {@code null}.
     */
    @Override
    public @Nullable String key() {
        return null;
    }
}
