package io.github.bindglam.velia.runtime;

import io.github.bindglam.velia.event.CloseReason;
import io.github.bindglam.velia.layout.Viewport;
import io.github.bindglam.velia.style.Theme;
import io.github.bindglam.velia.ui.View;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Immutable definition of a launchable Velia UI application, combining its root {@link View}, layout viewport,
 * theme, backdrop/cursor/input settings, and lifecycle callbacks.
 *
 * <p>루트 {@link View}, 레이아웃 뷰포트, 테마, 배경/커서/입력 설정 및 수명 주기 콜백을 결합한 실행 가능한 Velia UI 애플리케이션의 불변 정의입니다.</p>
 *
 * @param id       unique application identifier. / 애플리케이션 고유 식별자.
 * @param root     root {@link View} rendered for sessions of this app. / 이 앱의 세션에 렌더링할 루트 {@link View}.
 * @param viewport logical coordinate viewport used for layout and projection. / 레이아웃과 투영에 사용되는 논리 좌표 뷰포트.
 * @param theme    theme tokens provided to the root view hierarchy. / 루트 뷰 계층에 제공되는 테마 토큰.
 * @param backdrop backdrop blur, vignette, and tint configuration. / 배경 블러, 비네트 및 틴트 설정.
 * @param cursor   virtual cursor appearance and movement configuration. / 가상 커서 외형 및 이동 설정.
 * @param input    player input capture and interaction configuration. / 플레이어 입력 캡처 및 상호작용 설정.
 * @param onOpen   callback invoked when a session opens. / 세션이 열릴 때 호출되는 콜백.
 * @param onTick   callback invoked on each UI tick while the session is open. / 세션이 열린 동안 매 UI 틱마다 호출되는 콜백.
 * @param onClose  callback invoked when a session closes, receiving the session and {@link CloseReason}. / 세션이 닫힐 때 세션과 {@link CloseReason}을 전달받는 콜백.
 */
public record UiApp(
        @NotNull String id,
        @NotNull View root,
        @NotNull Viewport viewport,
        @NotNull Theme theme,
        @NotNull BackdropConfig backdrop,
        @NotNull CursorConfig cursor,
        @NotNull InputConfig input,
        @NotNull Consumer<UiSession> onOpen,
        @NotNull Consumer<UiSession> onTick,
        @NotNull BiConsumer<UiSession, CloseReason> onClose
) {
    /**
     * Validates that all {@link UiApp} components are non-null.
     *
     * <p>모든 {@link UiApp} 구성 요소가 null이 아닌지 검증합니다.</p>
     *
     * @param id       unique application identifier. / 애플리케이션 고유 식별자.
     * @param root     root {@link View} rendered for sessions. / 세션에 렌더링할 루트 {@link View}.
     * @param viewport logical coordinate viewport. / 논리 좌표 뷰포트.
     * @param theme    theme tokens for the UI tree. / UI 트리용 테마 토큰.
     * @param backdrop backdrop post-effect configuration. / 배경 포스트 이펙트 설정.
     * @param cursor   virtual cursor configuration. / 가상 커서 설정.
     * @param input    player input configuration. / 플레이어 입력 설정.
     * @param onOpen   session open callback. / 세션 열림 콜백.
     * @param onTick   session tick callback. / 세션 틱 콜백.
     * @param onClose  session close callback. / 세션 닫힘 콜백.
     */
    public UiApp {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(root, "root");
        Objects.requireNonNull(viewport, "viewport");
        Objects.requireNonNull(theme, "theme");
        Objects.requireNonNull(backdrop, "backdrop");
        Objects.requireNonNull(cursor, "cursor");
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(onOpen, "onOpen");
        Objects.requireNonNull(onTick, "onTick");
        Objects.requireNonNull(onClose, "onClose");
    }

    /**
     * Creates a new {@link Builder} for a {@link UiApp} with the required {@code id} and {@code root} view.
     *
     * <p>필수 {@code id}와 {@code root} 뷰를 지정하여 {@link UiApp}용 새 {@link Builder}를 생성합니다.</p>
     *
     * @param id   unique application identifier. / 애플리케이션 고유 식별자.
     * @param root root {@link View} of the application. / 애플리케이션의 루트 {@link View}.
     * @return new application builder. / 새 애플리케이션 빌더.
     */
    public static @NotNull Builder builder(@NotNull String id, @NotNull View root) {
        return new Builder(id, root);
    }

    /**
     * Fluent builder for {@link UiApp} using sensible defaults ({@link Viewport#FULL_HD}, {@link Theme#DEFAULT},
     * {@link BackdropConfig#DEFAULT}, {@link CursorConfig#DEFAULT}, and {@link InputConfig#DEFAULT}).
     *
     * <p>{@link Viewport#FULL_HD}, {@link Theme#DEFAULT}, {@link BackdropConfig#DEFAULT}, {@link CursorConfig#DEFAULT},
     * {@link InputConfig#DEFAULT} 기본값을 사용하여 {@link UiApp}을 구성하는 플루언트 빌더입니다.</p>
     */
    public static final class Builder {
        private final String id;
        private final View root;
        private Viewport viewport = Viewport.FULL_HD;
        private Theme theme = Theme.DEFAULT;
        private BackdropConfig backdrop = BackdropConfig.DEFAULT;
        private CursorConfig cursor = CursorConfig.DEFAULT;
        private InputConfig input = InputConfig.DEFAULT;
        private Consumer<UiSession> onOpen = session -> {};
        private Consumer<UiSession> onTick = session -> {};
        private BiConsumer<UiSession, CloseReason> onClose = (session, reason) -> {};

        private Builder(@NotNull String id, @NotNull View root) {
            this.id = Objects.requireNonNull(id, "id");
            this.root = Objects.requireNonNull(root, "root");
        }

        /**
         * Sets the logical viewport used by this application.
         *
         * <p>이 애플리케이션이 사용할 논리 뷰포트를 설정합니다.</p>
         *
         * @param viewport non-null viewport definition. / null이 아닌 뷰포트 정의.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder viewport(@NotNull Viewport viewport) { this.viewport = viewport; return this; }

        /**
         * Sets the theme applied to this application.
         *
         * <p>이 애플리케이션에 적용할 테마를 설정합니다.</p>
         *
         * @param theme non-null theme instance. / null이 아닌 테마 인스턴스.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder theme(@NotNull Theme theme) { this.theme = theme; return this; }

        /**
         * Sets the backdrop configuration for this application.
         *
         * <p>이 애플리케이션의 배경 설정을 지정합니다.</p>
         *
         * @param backdrop non-null backdrop configuration. / null이 아닌 배경 설정.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder backdrop(@NotNull BackdropConfig backdrop) { this.backdrop = backdrop; return this; }

        /**
         * Sets the virtual cursor configuration for this application.
         *
         * <p>이 애플리케이션의 가상 커서 설정을 지정합니다.</p>
         *
         * @param cursor non-null cursor configuration. / null이 아닌 커서 설정.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder cursor(@NotNull CursorConfig cursor) { this.cursor = cursor; return this; }

        /**
         * Sets the input configuration for this application.
         *
         * <p>이 애플리케이션의 입력 설정을 지정합니다.</p>
         *
         * @param input non-null input configuration. / null이 아닌 입력 설정.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder input(@NotNull InputConfig input) { this.input = input; return this; }

        /**
         * Sets the callback invoked when a session opens.
         *
         * <p>세션이 열릴 때 호출되는 콜백을 설정합니다.</p>
         *
         * @param onOpen non-null open handler. / null이 아닌 열림 핸들러.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder onOpen(@NotNull Consumer<UiSession> onOpen) { this.onOpen = onOpen; return this; }

        /**
         * Sets the callback invoked on every UI tick (runs on the serialized UI actor thread).
         *
         * <p>매 UI 틱마다 호출되는 콜백을 설정합니다(직렬화된 UI 액터 스레드에서 실행됨).</p>
         *
         * @param onTick non-null tick handler. / null이 아닌 틱 핸들러.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder onTick(@NotNull Consumer<UiSession> onTick) { this.onTick = onTick; return this; }

        /**
         * Sets the callback invoked when a session closes.
         *
         * <p>세션이 닫힐 때 호출되는 콜백을 설정합니다.</p>
         *
         * @param onClose non-null close handler receiving the session and {@link CloseReason}. / 세션과 {@link CloseReason}을 전달받는 null이 아닌 닫힘 핸들러.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder onClose(@NotNull BiConsumer<UiSession, CloseReason> onClose) { this.onClose = onClose; return this; }

        /**
         * Builds the immutable {@link UiApp} instance.
         *
         * <p>불변 {@link UiApp} 인스턴스를 생성합니다.</p>
         *
         * @return constructed UI application definition. / 생성된 UI 애플리케이션 정의.
         */
        public @NotNull UiApp build() {
            return new UiApp(id, root, viewport, theme, backdrop, cursor, input, onOpen, onTick, onClose);
        }
    }
}
