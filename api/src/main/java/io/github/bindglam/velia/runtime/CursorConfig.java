package io.github.bindglam.velia.runtime;

import io.github.bindglam.velia.geometry.Vec2;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Virtual pointer cursor appearance and motion configuration for a Velia UI session.
 *
 * <p>Velia UI 세션의 가상 포인터 커서 외형과 이동 동작을 정의하는 설정입니다.</p>
 *
 * @param modelKey        item/texture key used to render the cursor, or {@code null} to hide the cursor visual. / 커서 렌더링에 사용할 아이템/텍스처 키(커서 표시를 숨기려면 {@code null}).
 * @param size            rendered cursor size in viewport pixels (finite and {@code > 0}). / 뷰포트 픽셀 단위의 커서 크기(유한하며 {@code > 0}).
 * @param sensitivity     cursor movement multiplier applied to player look deltas (finite and {@code > 0}). / 플레이어 시선 이동량에 곱해지는 커서 감도 배율(유한하며 {@code > 0}).
 * @param hotspot         offset within the cursor graphic representing the click point. / 클릭 지점을 나타내는 커서 그래픽 내부의 핫스팟 오프셋.
 * @param initialPosition initial viewport coordinates of the cursor when a session opens. / 세션이 열릴 때 커서의 초기 뷰포트 좌표.
 */
public record CursorConfig(
        @Nullable Key modelKey,
        float size,
        float sensitivity,
        @NotNull Vec2 hotspot,
        @NotNull Vec2 initialPosition
) {
    /**
     * Default cursor configuration produced by {@link #builder()}.
     *
     * <p>{@link #builder()}가 생성하는 기본 커서 설정입니다.</p>
     */
    public static final CursorConfig DEFAULT = builder().build();

    /**
     * Validates cursor dimensions, sensitivity, and non-null vector fields.
     *
     * <p>커서 크기, 감도 및 null이 아닌 벡터 필드를 검증합니다.</p>
     *
     * @param modelKey        item/texture key for the cursor visual, or {@code null}. / 커서 비주얼용 아이템/텍스처 키 또는 {@code null}.
     * @param size            finite cursor size ({@code > 0}). / 유한한 커서 크기({@code > 0}).
     * @param sensitivity     finite movement sensitivity ({@code > 0}). / 유한한 이동 감도({@code > 0}).
     * @param hotspot         non-null hotspot offset. / null이 아닌 핫스팟 오프셋.
     * @param initialPosition non-null starting viewport position. / null이 아닌 초기 뷰포트 위치.
     */
    public CursorConfig {
        if (!Float.isFinite(size) || size <= 0f) {
            throw new IllegalArgumentException("size must be finite and > 0: " + size);
        }
        if (!Float.isFinite(sensitivity) || sensitivity <= 0f) {
            throw new IllegalArgumentException("sensitivity must be finite and > 0: " + sensitivity);
        }
        Objects.requireNonNull(hotspot, "hotspot");
        Objects.requireNonNull(initialPosition, "initialPosition");
    }

    /**
     * Creates a new mutable {@link Builder} initialized with default cursor settings.
     *
     * <p>기본 커서 설정으로 초기화된 새 가변 {@link Builder}를 생성합니다.</p>
     *
     * @return new cursor configuration builder. / 새 커서 설정 빌더.
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for {@link CursorConfig}.
     *
     * <p>{@link CursorConfig}를 구성하기 위한 플루언트 빌더입니다.</p>
     */
    public static final class Builder {
        private @Nullable Key modelKey = Key.key("velia", "cursor/default");
        private float size = 24f;
        private float sensitivity = 1f;
        private Vec2 hotspot = Vec2.ZERO;
        private Vec2 initialPosition = new Vec2(960f, 540f);

        private Builder() {}

        /**
         * Sets the resource key used to render the cursor, or {@code null} to render no cursor visual.
         *
         * <p>커서 렌더링에 사용할 리소스 키를 설정하며, {@code null}이면 커서 그래픽을 표시하지 않습니다.</p>
         *
         * @param modelKey cursor item/texture key, or {@code null}. / 커서 아이템/텍스처 키 또는 {@code null}.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder modelKey(@Nullable Key modelKey) { this.modelKey = modelKey; return this; }

        /**
         * Sets the cursor size in viewport pixels.
         *
         * <p>뷰포트 픽셀 단위의 커서 크기를 설정합니다.</p>
         *
         * @param size finite size ({@code > 0}). / 유한한 크기({@code > 0}).
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder size(float size) { this.size = size; return this; }

        /**
         * Sets the cursor look-delta sensitivity multiplier.
         *
         * <p>커서 시선 이동 감도 배율을 설정합니다.</p>
         *
         * @param sensitivity finite sensitivity ({@code > 0}). / 유한한 감도({@code > 0}).
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder sensitivity(float sensitivity) { this.sensitivity = sensitivity; return this; }

        /**
         * Sets the hotspot offset within the cursor graphic.
         *
         * <p>커서 그래픽 내 핫스팟 오프셋을 설정합니다.</p>
         *
         * @param hotspot non-null hotspot vector. / null이 아닌 핫스팟 벡터.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder hotspot(@NotNull Vec2 hotspot) { this.hotspot = hotspot; return this; }

        /**
         * Sets the initial cursor position in viewport coordinates.
         *
         * <p>뷰포트 좌표 기준의 초기 커서 위치를 설정합니다.</p>
         *
         * @param initialPosition non-null initial position. / null이 아닌 초기 위치.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder initialPosition(@NotNull Vec2 initialPosition) { this.initialPosition = initialPosition; return this; }

        /**
         * Builds a validated {@link CursorConfig} instance.
         *
         * <p>검증된 {@link CursorConfig} 인스턴스를 생성합니다.</p>
         *
         * @return constructed cursor configuration. / 생성된 커서 설정.
         */
        public @NotNull CursorConfig build() {
            return new CursorConfig(modelKey, size, sensitivity, hotspot, initialPosition);
        }
    }
}
