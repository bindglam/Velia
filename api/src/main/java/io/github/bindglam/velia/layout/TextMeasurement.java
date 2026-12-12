package io.github.bindglam.velia.layout;

import io.github.bindglam.velia.geometry.Size2D;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Result of measuring logical text bounds, typically computed via heuristic width calculation without {@code java.awt.Font} or AWT dependencies.
 *
 * <p>논리 텍스트 경계 측정 결과 레코드로, 일반적으로 {@code java.awt.Font}나 AWT 의존성 없이 휴리스틱 너비 계산으로 산출됩니다.</p>
 *
 * @param size Measured logical bounding box size. / 측정된 논리 경계 상자 크기.
 * @param lineCount Number of wrapped or explicit lines, which must be {@code >= 0}. / 줄바꿈 또는 개행이 반영된 줄 수({@code >= 0}이어야 함).
 */
public record TextMeasurement(@NotNull Size2D size, int lineCount) {
    /**
     * Validates that {@code size} is non-null and {@code lineCount} is non-negative.
     *
     * <p>{@code size}가 null이 아니며 {@code lineCount}가 음수가 아닌지 검증합니다.</p>
     *
     * @throws NullPointerException if {@code size} is null. / {@code size}가 null인 경우.
     * @throws IllegalArgumentException if {@code lineCount < 0}. / {@code lineCount < 0}인 경우.
     */
    public TextMeasurement {
        Objects.requireNonNull(size, "size");
        if (lineCount < 0) {
            throw new IllegalArgumentException("lineCount must be >= 0: " + lineCount);
        }
    }
}
