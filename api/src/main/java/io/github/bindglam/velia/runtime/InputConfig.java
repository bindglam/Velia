package io.github.bindglam.velia.runtime;

import org.jetbrains.annotations.NotNull;

/**
 * Player input capture, camera locking, and pointer drag configuration for a Velia UI session.
 *
 * <p>Velia UI 세션의 플레이어 입력 가로채기, 카메라 잠금 및 포인터 드래그 동작을 정의하는 설정입니다.</p>
 *
 * @param closeOnSneak          whether pressing sneak closes the active UI session. / 웅크리기 입력 시 활성 UI 세션을 닫을지 여부.
 * @param lockMovement          whether player movement and view rotation are locked while the UI is open. / UI가 열린 동안 플레이어 이동과 시야 회전을 잠글지 여부.
 * @param hideFirstPersonHand   whether the player's first-person hand/item rendering is hidden during the session. / 세션 동안 플레이어의 1인칭 손/아이템 렌더링을 숨길지 여부.
 * @param dragUsesItemUsePacket whether continuous right-click item-use packets drive pointer drag gestures. / 연속 우클릭 아이템 사용 패킷으로 포인터 드래그 제스처를 처리할지 여부.
 * @param dragThresholdPx       minimum cursor travel in viewport pixels before a press transitions into a drag ({@code >= 0}). / 누름 상태가 드래그로 전환되기 위한 최소 커서 이동 거리(뷰포트 픽셀 단위, {@code >= 0}).
 */
public record InputConfig(
        boolean closeOnSneak,
        boolean lockMovement,
        boolean hideFirstPersonHand,
        boolean dragUsesItemUsePacket,
        float dragThresholdPx
) {
    /**
     * Default input configuration produced by {@link #builder()}.
     *
     * <p>{@link #builder()}가 생성하는 기본 입력 설정입니다.</p>
     */
    public static final InputConfig DEFAULT = builder().build();

    /**
     * Validates that {@code dragThresholdPx} is finite and non-negative.
     *
     * <p>{@code dragThresholdPx}가 유한하며 0 이상인지 검증합니다.</p>
     *
     * @param closeOnSneak          whether sneak closes the session. / 웅크리기로 세션 종료 여부.
     * @param lockMovement          whether movement is locked while open. / 세션 중 이동 잠금 여부.
     * @param hideFirstPersonHand   whether the first-person hand is hidden. / 1인칭 손 숨김 여부.
     * @param dragUsesItemUsePacket whether right-click item-use packets control dragging. / 아이템 사용 패킷 기반 드래그 사용 여부.
     * @param dragThresholdPx       finite drag threshold in pixels ({@code >= 0}). / 픽셀 단위의 유한한 드래그 임계값({@code >= 0}).
     */
    public InputConfig {
        if (!Float.isFinite(dragThresholdPx) || dragThresholdPx < 0f) {
            throw new IllegalArgumentException("dragThresholdPx must be finite and >= 0: " + dragThresholdPx);
        }
    }

    /**
     * Creates a new mutable {@link Builder} initialized with default input settings.
     *
     * <p>기본 입력 설정으로 초기화된 새 가변 {@link Builder}를 생성합니다.</p>
     *
     * @return new input configuration builder. / 새 입력 설정 빌더.
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for {@link InputConfig}.
     *
     * <p>{@link InputConfig}를 구성하기 위한 플루언트 빌더입니다.</p>
     */
    public static final class Builder {
        private boolean closeOnSneak = true;
        private boolean lockMovement = true;
        private boolean hideFirstPersonHand = true;
        private boolean dragUsesItemUsePacket = true;
        private float dragThresholdPx = 3f;

        private Builder() {}

        /**
         * Sets whether pressing sneak closes the session.
         *
         * <p>웅크리기 입력 시 세션을 닫을지 여부를 설정합니다.</p>
         *
         * @param closeOnSneak {@code true} to close on sneak. / 웅크리기로 닫으려면 {@code true}.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder closeOnSneak(boolean closeOnSneak) { this.closeOnSneak = closeOnSneak; return this; }

        /**
         * Sets whether player movement is locked while the session is open.
         *
         * <p>세션이 열린 동안 플레이어 이동을 잠글지 여부를 설정합니다.</p>
         *
         * @param lockMovement {@code true} to lock movement. / 이동을 잠그려면 {@code true}.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder lockMovement(boolean lockMovement) { this.lockMovement = lockMovement; return this; }

        /**
         * Sets whether the first-person hand is hidden during the session.
         *
         * <p>세션 동안 1인칭 손을 숨길지 여부를 설정합니다.</p>
         *
         * @param hideFirstPersonHand {@code true} to hide the first-person hand. / 1인칭 손을 숨기려면 {@code true}.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder hideFirstPersonHand(boolean hideFirstPersonHand) { this.hideFirstPersonHand = hideFirstPersonHand; return this; }

        /**
         * Sets whether item-use packets are used to track sustained drag input.
         *
         * <p>지속 드래그 입력 추적에 아이템 사용 패킷을 사용할지 여부를 설정합니다.</p>
         *
         * @param dragUsesItemUsePacket {@code true} to use item-use packets for dragging. / 드래그에 아이템 사용 패킷을 사용하려면 {@code true}.
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder dragUsesItemUsePacket(boolean dragUsesItemUsePacket) { this.dragUsesItemUsePacket = dragUsesItemUsePacket; return this; }

        /**
         * Sets the pointer movement threshold in viewport pixels before a drag starts.
         *
         * <p>드래그가 시작되기 전 필요한 뷰포트 픽셀 단위의 포인터 이동 임계값을 설정합니다.</p>
         *
         * @param dragThresholdPx finite threshold in pixels ({@code >= 0}). / 픽셀 단위의 유한한 임계값({@code >= 0}).
         * @return this builder. / 이 빌더 인스턴스.
         */
        public @NotNull Builder dragThresholdPx(float dragThresholdPx) { this.dragThresholdPx = dragThresholdPx; return this; }

        /**
         * Builds a validated {@link InputConfig} instance.
         *
         * <p>검증된 {@link InputConfig} 인스턴스를 생성합니다.</p>
         *
         * @return constructed input configuration. / 생성된 입력 설정.
         */
        public @NotNull InputConfig build() {
            return new InputConfig(closeOnSneak, lockMovement, hideFirstPersonHand, dragUsesItemUsePacket, dragThresholdPx);
        }
    }
}
