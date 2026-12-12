package io.github.bindglam.velia.resource;

import io.github.bindglam.velia.reactive.Disposable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Manages building, caching, dirty-state tracking, and listener notifications for the generated Velia resource pack ZIP.
 *
 * <p>생성되는 Velia 리소스 팩 ZIP의 빌드, 캐시, 변경 여부 추적 및 빌드 완료 리스너 알림을 관리합니다.</p>
 */
public interface ResourcePackManager {
    /**
     * Returns the target filesystem path where the generated resource pack ZIP is written.
     *
     * <p>생성된 리소스 팩 ZIP 파일이 저장되는 대상 파일 시스템 경로를 반환합니다.</p>
     *
     * @return output ZIP file path. / 출력 ZIP 파일 경로.
     */
    @NotNull Path outputPath();

    /**
     * Returns metadata for the most recently built resource pack, or {@code null} if no build has completed yet.
     *
     * <p>가장 최근에 빌드된 리소스 팩의 메타데이터를 반환하며, 아직 빌드가 완료되지 않았으면 {@code null}을 반환합니다.</p>
     *
     * @return latest pack metadata, or {@code null}. / 최신 팩 메타데이터 또는 {@code null}.
     */
    @Nullable ResourcePackInfo currentPack();

    /**
     * Returns whether registered textures have changed since the last completed pack build.
     *
     * <p>마지막으로 완료된 팩 빌드 이후 등록된 텍스처에 변경이 발생했는지 여부를 반환합니다.</p>
     *
     * @return {@code true} if a rebuild is needed to reflect registry changes. / 레지스트리 변경 사항을 반영하기 위해 재빌드가 필요하면 {@code true}.
     */
    boolean isDirty();

    /**
     * Synchronously rebuilds the resource pack ZIP archive and notifies registered listeners.
     *
     * <p>리소스 팩 ZIP 아카이브를 동기적으로 재빌드하고 등록된 리스너들에게 알립니다.</p>
     *
     * @return metadata of the newly built resource pack. / 새로 빌드된 리소스 팩의 메타데이터.
     */
    @NotNull ResourcePackInfo rebuild();

    /**
     * Registers a listener invoked whenever a resource pack build finishes.
     *
     * <p>리소스 팩 빌드가 완료될 때마다 호출되는 리스너를 등록합니다.</p>
     *
     * @param listener consumer receiving the built {@link ResourcePackInfo}. / 빌드된 {@link ResourcePackInfo}를 전달받는 소비자.
     * @return disposable handle used to unregister the listener. / 리스너 등록을 해제하는 핸들.
     */
    @NotNull Disposable onPackBuilt(@NotNull Consumer<ResourcePackInfo> listener);
}
