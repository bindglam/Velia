package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.reactive.ContextKey;
import io.github.bindglam.velia.reactive.Disposable;
import io.github.bindglam.velia.reactive.MutableState;
import io.github.bindglam.velia.reactive.State;
import io.github.bindglam.velia.runtime.UiSession;
import io.github.bindglam.velia.style.Theme;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Context passed to {@link View#build(BuildContext)} and lifecycle hooks for accessing session state,
 * inherited context values, reactive state, cleanup registration, and overlays.
 *
 * <p>{@link View#build(BuildContext)} 및 수명 주기 훅에 전달되어 세션 상태, 상속된 컨텍스트 값,
 * 반응형 상태, 정리 등록 및 오버레이에 접근할 수 있도록 하는 컨텍스트입니다.</p>
 */
public interface BuildContext {
    /**
     * Returns the active UI session associated with this build.
     *
     * <p>이 빌드와 연결된 활성 UI 세션을 반환합니다.</p>
     *
     * @return the current {@link UiSession}. / 현재 {@link UiSession}.
     */
    @NotNull UiSession session();

    /**
     * Returns the current {@link Theme} from the context tree using {@link Theme#CONTEXT_KEY}.
     *
     * <p>{@link Theme#CONTEXT_KEY}를 사용하여 컨텍스트 트리에서 현재 {@link Theme}을 반환합니다.</p>
     *
     * @return the active {@link Theme}. / 활성 {@link Theme}.
     */
    default @NotNull Theme theme() {
        return require(Theme.CONTEXT_KEY);
    }

    /**
     * Looks up an inherited value provided by an ancestor {@link ContextProvider} for the given key.
     *
     * <p>상위 {@link ContextProvider}가 제공한 지정된 키의 상속된 값을 조회합니다.</p>
     *
     * @param <T> the value type of the context key. / 컨텍스트 키의 값 타입.
     * @param key the context key to look up. / 조회할 컨텍스트 키.
     * @return the provided value, or {@code null} if not present in the ancestor chain. / 제공된 값. 상위 체인에 없으면 {@code null}.
     */
    <T> @Nullable T get(@NotNull ContextKey<T> key);

    /**
     * Returns an inherited value for the given key, throwing if no matching provider exists.
     *
     * <p>지정된 키의 상속된 값을 반환하며, 일치하는 제공자가 없으면 예외를 발생시킵니다.</p>
     *
     * @param <T> the value type of the context key. / 컨텍스트 키의 값 타입.
     * @param key the context key to require. / 필수로 조회할 컨텍스트 키.
     * @return the provided non-null value. / 제공된 null이 아닌 값.
     */
    <T> @NotNull T require(@NotNull ContextKey<T> key);

    /**
     * Reads the current value of {@code state} and subscribes this view to rebuild when it changes.
     *
     * <p>{@code state}의 현재 값을 읽고 값이 변경될 때 이 뷰가 리빌드되도록 구독합니다.</p>
     *
     * @param <T> the state value type. / 상태 값 타입.
     * @param state the reactive state to read and watch. / 읽고 관찰할 반응형 상태.
     * @return the current state value. / 현재 상태 값.
     */
    <T> T watch(@NotNull State<T> state);

    /**
     * Returns a {@link MutableState} persisted across rebuilds of this view under the given {@code id}.
     *
     * <p>지정된 {@code id} 아래에서 이 뷰의 리빌드 간 유지되는 {@link MutableState}를 반환합니다.</p>
     *
     * @param <T> the state value type. / 상태 값 타입.
     * @param id the state identifier scoped to this view instance. / 이 뷰 인스턴스에 범위가 지정된 상태 식별자.
     * @param initialValue supplier invoked on first creation to produce the initial value. / 최초 생성 시 초기값을 생성하기 위해 호출되는 공급자.
     * @return the remembered mutable state instance. / 기억된 가변 상태 인스턴스.
     */
    <T> @NotNull MutableState<T> rememberState(@NotNull String id, @NotNull Supplier<T> initialValue);

    /**
     * Registers a {@link Disposable} resource to be disposed when this view unmounts.
     *
     * <p>이 뷰가 언마운트될 때 해제될 {@link Disposable} 리소스를 등록합니다.</p>
     *
     * @param disposable the cleanup callback to run on unmount. / 언마운트 시 실행할 정리 콜백.
     */
    void onDispose(@NotNull Disposable disposable);

    /**
     * Displays an overlay element above the session UI and returns a handle to update or close it.
     *
     * <p>세션 UI 위에 오버레이 요소를 표시하고 이를 업데이트하거나 닫을 수 있는 핸들을 반환합니다.</p>
     *
     * @param element the root element of the overlay. / 오버레이의 루트 요소.
     * @return an active {@link OverlayHandle}. / 활성 {@link OverlayHandle}.
     */
    @NotNull OverlayHandle showOverlay(@NotNull Element element);
}
