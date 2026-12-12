package io.github.bindglam.velia.render;

import io.github.bindglam.velia.layout.TextMetricsProvider;
import io.github.bindglam.velia.runtime.UiSession;
import org.jetbrains.annotations.NotNull;

/**
 * Backend contract responsible for mounting sessions, committing rendered {@link RenderFrame}
 * snapshots, unmounting sessions, and supplying text measurement metrics.
 *
 * <p>세션 마운트, {@link RenderFrame} 스냅샷 커밋, 세션 언마운트 및 텍스트 메트릭 제공을 담당하는
 * 렌더링 백엔드 인터페이스입니다.</p>
 */
public interface RenderBackend {
    /**
     * Initializes backend state and display resources for a newly opened UI session.
     *
     * <p>새로 열린 UI 세션을 위한 백엔드 상태와 디스플레이 리소스를 초기화합니다.</p>
     *
     * @param session the UI session being mounted. / 마운트할 UI 세션.
     */
    void mount(@NotNull UiSession session);

    /**
     * Applies and presents a rendered UI frame for the given session.
     *
     * <p>지정한 세션에 대해 렌더링된 UI 프레임을 적용하고 표시합니다.</p>
     *
     * @param session the target UI session. / 대상 UI 세션.
     * @param frame the {@link RenderFrame} snapshot to commit. / 커밋할 {@link RenderFrame} 스냅샷.
     */
    void commit(@NotNull UiSession session, @NotNull RenderFrame frame);

    /**
     * Tears down backend resources associated with a closed UI session.
     *
     * <p>종료된 UI 세션과 연결된 백엔드 리소스를 정리합니다.</p>
     *
     * @param session the UI session being unmounted. / 언마운트할 UI 세션.
     */
    void unmount(@NotNull UiSession session);

    /**
     * Returns the text metrics provider used during layout to measure text bounds.
     *
     * <p>레이아웃 단계에서 텍스트 크기를 측정할 때 사용하는 텍스트 메트릭 제공자를 반환합니다.</p>
     *
     * @return the {@link TextMetricsProvider} instance. / {@link TextMetricsProvider} 인스턴스.
     */
    @NotNull TextMetricsProvider textMetrics();
}
