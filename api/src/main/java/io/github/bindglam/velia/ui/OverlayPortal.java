package io.github.bindglam.velia.ui;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Non-visual wrapper element that portals its {@code child} into an overlay rendering layer.
 * Inherits {@link Element#modifier()} returning {@link io.github.bindglam.velia.style.Modifier#empty()}
 * rather than storing an unused modifier field.
 *
 * <p>{@code child}를 오버레이 렌더링 레이어로 포탈링하는 비시각적 래퍼 요소입니다.
 * 사용하지 않는 수정자 필드를 저장하지 않고 {@link io.github.bindglam.velia.style.Modifier#empty()}를 반환하는
 * {@link Element#modifier()}를 상속합니다.</p>
 *
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param layer the overlay z-ordering layer offset. / 오버레이 Z-순서 레이어 오프셋.
 * @param child the child element rendered inside the overlay layer. / 오버레이 레이어 내부에 렌더링할 자식 요소.
 */
public record OverlayPortal(
        @Nullable String key,
        int layer,
        @NotNull Element child
) implements Element {
    /**
     * Validates that {@code child} is non-null.
     *
     * <p>{@code child}가 null이 아닌지 검증합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param layer the overlay layer offset. / 오버레이 레이어 오프셋.
     * @param child the child element. / 자식 요소.
     */
    public OverlayPortal {
        Objects.requireNonNull(child, "child");
    }

    /**
     * Creates an unkeyed {@link OverlayPortal} on layer {@code 0}.
     *
     * <p>레이어 {@code 0}에 키 없는 {@link OverlayPortal}을 생성합니다.</p>
     *
     * @param child the element to render in the overlay layer. / 오버레이 레이어에 렌더링할 요소.
     * @return a new {@link OverlayPortal} on layer {@code 0}. / 레이어 {@code 0}의 새 {@link OverlayPortal}.
     */
    public static @NotNull OverlayPortal of(@NotNull Element child) {
        return new OverlayPortal(null, 0, child);
    }

    /**
     * Creates an unkeyed {@link OverlayPortal} on the specified {@code layer}.
     *
     * <p>지정된 {@code layer}에 키 없는 {@link OverlayPortal}을 생성합니다.</p>
     *
     * @param layer the overlay layer offset. / 오버레이 레이어 오프셋.
     * @param child the element to render in the overlay layer. / 오버레이 레이어에 렌더링할 요소.
     * @return a new {@link OverlayPortal}. / 새 {@link OverlayPortal}.
     */
    public static @NotNull OverlayPortal of(int layer, @NotNull Element child) {
        return new OverlayPortal(null, layer, child);
    }

    /**
     * Returns a copy of this portal with the specified reconciliation key.
     *
     * <p>지정된 재조정 키가 적용된 이 포탈의 복사본을 반환합니다.</p>
     *
     * @param key the new reconciliation key, or {@code null}. / 새 재조정 키 또는 {@code null}.
     * @return a new {@link OverlayPortal} with the updated key. / 키가 업데이트된 새 {@link OverlayPortal}.
     */
    public @NotNull OverlayPortal key(@Nullable String key) {
        return new OverlayPortal(key, layer, child);
    }
}
