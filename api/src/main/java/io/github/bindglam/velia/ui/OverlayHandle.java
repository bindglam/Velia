package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.reactive.Disposable;
import org.jetbrains.annotations.NotNull;

/**
 * Handle for managing an active overlay created via {@link BuildContext#showOverlay(Element)}.
 * Calling {@link #dispose()} removes the overlay from the session.
 *
 * <p>{@link BuildContext#showOverlay(Element)}를 통해 생성된 활성 오버레이를 관리하기 위한 핸들입니다.
 * {@link #dispose()}를 호출하면 세션에서 오버레이가 제거됩니다.</p>
 */
public interface OverlayHandle extends Disposable {
    /**
     * Replaces the element tree rendered inside this overlay.
     *
     * <p>이 오버레이 내부에 렌더링되는 요소 트리를 교체합니다.</p>
     *
     * @param element the new root element for the overlay. / 오버레이의 새 루트 요소.
     */
    void update(@NotNull Element element);

    /**
     * Returns whether this overlay is still active and has not been disposed.
     *
     * <p>이 오버레이가 아직 활성 상태이며 해제되지 않았는지 여부를 반환합니다.</p>
     *
     * @return {@code true} if the overlay is active. / 오버레이가 활성 상태이면 {@code true}.
     */
    boolean isActive();
}
