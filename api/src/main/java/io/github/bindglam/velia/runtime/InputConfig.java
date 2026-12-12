package io.github.bindglam.velia.runtime;

import org.jetbrains.annotations.NotNull;

public record InputConfig(
        boolean closeOnSneak,
        boolean lockMovement,
        boolean hideFirstPersonHand,
        boolean dragUsesItemUsePacket,
        float dragThresholdPx
) {
    public static final InputConfig DEFAULT = builder().build();

    public InputConfig {
        if (!Float.isFinite(dragThresholdPx) || dragThresholdPx < 0f) {
            throw new IllegalArgumentException("dragThresholdPx must be finite and >= 0: " + dragThresholdPx);
        }
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private boolean closeOnSneak = true;
        private boolean lockMovement = true;
        private boolean hideFirstPersonHand = true;
        private boolean dragUsesItemUsePacket = true;
        private float dragThresholdPx = 3f;

        private Builder() {}

        public @NotNull Builder closeOnSneak(boolean closeOnSneak) { this.closeOnSneak = closeOnSneak; return this; }
        public @NotNull Builder lockMovement(boolean lockMovement) { this.lockMovement = lockMovement; return this; }
        public @NotNull Builder hideFirstPersonHand(boolean hideFirstPersonHand) { this.hideFirstPersonHand = hideFirstPersonHand; return this; }
        public @NotNull Builder dragUsesItemUsePacket(boolean dragUsesItemUsePacket) { this.dragUsesItemUsePacket = dragUsesItemUsePacket; return this; }
        public @NotNull Builder dragThresholdPx(float dragThresholdPx) { this.dragThresholdPx = dragThresholdPx; return this; }

        public @NotNull InputConfig build() {
            return new InputConfig(closeOnSneak, lockMovement, hideFirstPersonHand, dragUsesItemUsePacket, dragThresholdPx);
        }
    }
}
