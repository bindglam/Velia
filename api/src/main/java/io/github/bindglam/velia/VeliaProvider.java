package io.github.bindglam.velia;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Static service locator providing access to the active {@link Velia} runtime instance.
 *
 * <p>활성화된 {@link Velia} 런타임 인스턴스에 접근하기 위한 정적 서비스 로케이터입니다.</p>
 */
public final class VeliaProvider {
    private static @Nullable Velia instance = null;

    private VeliaProvider() {
        throw new UnsupportedOperationException();
    }

    /**
     * Returns the currently registered {@link Velia} instance.
     *
     * <p>현재 등록된 {@link Velia} 인스턴스를 반환합니다.</p>
     *
     * @return the active {@link Velia} instance. / 활성화된 {@link Velia} 인스턴스.
     * @throws IllegalStateException if Velia has not been initialized yet. / Velia가 아직 초기화되지 않은 경우.
     */
    public static @NotNull Velia get() {
        if(VeliaProvider.instance == null)
            throw new IllegalStateException("Not initialized");
        return VeliaProvider.instance;
    }

    /**
     * Registers the active {@link Velia} implementation during plugin startup.
     *
     * <p>플러그인 시작 시 활성화된 {@link Velia} 구현체를 등록합니다.</p>
     *
     * @param velia the {@link Velia} instance to register. / 등록할 {@link Velia} 인스턴스.
     * @throws IllegalStateException if an instance is already registered. / 이미 인스턴스가 등록되어 있는 경우.
     */
    @ApiStatus.Internal
    static void register(@NotNull Velia velia) {
        if(VeliaProvider.instance != null)
            throw new IllegalStateException("Already initialized");
        VeliaProvider.instance = velia;
    }

    /**
     * Unregisters the active {@link Velia} implementation during plugin shutdown.
     *
     * <p>플러그인 종료 시 등록된 {@link Velia} 구현체를 해제합니다.</p>
     *
     * @throws IllegalStateException if no instance is currently registered. / 현재 등록된 인스턴스가 없는 경우.
     */
    @ApiStatus.Internal
    static void unregister() {
        if(VeliaProvider.instance == null)
            throw new IllegalStateException("Not initialized");
        VeliaProvider.instance = null;
    }
}
