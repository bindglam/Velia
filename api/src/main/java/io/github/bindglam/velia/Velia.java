package io.github.bindglam.velia;

import io.github.bindglam.velia.resource.ResourcePackManager;
import io.github.bindglam.velia.resource.ResourceRegistry;
import io.github.bindglam.velia.runtime.UiManager;
import org.jetbrains.annotations.NotNull;

/**
 * Core entry point of the Velia UI framework, exposing session management, resource registration,
 * and resource pack management.
 *
 * <p>Velia UI 프레임워크의 핵심 진입점으로, 세션 관리, 리소스 등록 및 리소스 팩 관리를 제공합니다.</p>
 */
public interface Velia {
    /**
     * Returns the UI manager used to open, query, and close player UI sessions.
     *
     * <p>플레이어 UI 세션을 열고 조회하며 종료하는 UI 매니저를 반환합니다.</p>
     *
     * @return the active {@link UiManager} instance. / 활성화된 {@link UiManager} 인스턴스.
     */
    @NotNull UiManager ui();

    /**
     * Returns the resource registry used by plugins to register UI textures.
     *
     * <p>플러그인이 UI 텍스처를 등록할 때 사용하는 리소스 레지스트리를 반환합니다.</p>
     *
     * @return the {@link ResourceRegistry} instance. / {@link ResourceRegistry} 인스턴스.
     */
    @NotNull ResourceRegistry resources();

    /**
     * Returns the resource pack manager that builds and tracks the generated Velia resource pack.
     *
     * <p>생성된 Velia 리소스 팩을 빌드하고 상태를 추적하는 리소스 팩 매니저를 반환합니다.</p>
     *
     * @return the {@link ResourcePackManager} instance. / {@link ResourcePackManager} 인스턴스.
     */
    @NotNull ResourcePackManager packs();
}
