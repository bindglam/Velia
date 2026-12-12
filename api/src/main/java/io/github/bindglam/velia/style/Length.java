package io.github.bindglam.velia.style;

import org.jetbrains.annotations.NotNull;

/**
 * Dimension or offset specification supporting pixel, percentage, automatic, and fractional units.
 *
 * <p>픽셀, 백분율, 자동 및 비율 단위를 지원하는 크기 또는 오프셋 명세입니다.</p>
 */
public sealed interface Length permits Length.Px, Length.Percent, Length.Auto, Length.Fraction {
    /**
     * Returns a zero-pixel length.
     *
     * <p>0픽셀 길이를 반환합니다.</p>
     *
     * @return Zero-pixel length instance. / 0픽셀 길이 인스턴스.
     */
    static @NotNull Px zero() {
        return Px.ZERO;
    }

    /**
     * Creates a fixed pixel length.
     *
     * <p>고정 픽셀 길이를 생성합니다.</p>
     *
     * @param value Finite length in pixels. / 픽셀 단위의 유한한 길이 값.
     * @return Pixel length instance. / 픽셀 길이 인스턴스.
     */
    static @NotNull Px px(float value) {
        return new Px(value);
    }

    /**
     * Creates a percentage length relative to the parent dimension.
     *
     * <p>부모 크기에 대한 백분율 길이를 생성합니다.</p>
     *
     * @param value Finite percentage value (for example {@code 50} for 50%). / 유한한 백분율 값(예: 50%는 {@code 50}).
     * @return Percentage length instance. / 백분율 길이 인스턴스.
     */
    static @NotNull Percent percent(float value) {
        return new Percent(value);
    }

    /**
     * Returns the automatic sizing length determined by content or layout rules.
     *
     * <p>콘텐츠 또는 레이아웃 규칙에 따라 결정되는 자동 크기 길이를 반환합니다.</p>
     *
     * @return Singleton automatic length instance. / 자동 길이 싱글턴 인스턴스.
     */
    static @NotNull Auto auto() {
        return Auto.INSTANCE;
    }

    /**
     * Returns a unit fractional length ({@code 1f}) filling available space.
     *
     * <p>사용 가능한 공간을 채우는 단위 비율 길이({@code 1f})를 반환합니다.</p>
     *
     * @return Unit fraction length instance. / 단위 비율 길이 인스턴스.
     */
    static @NotNull Fraction fill() {
        return Fraction.ONE;
    }

    /**
     * Creates a fractional length representing a share of remaining space.
     *
     * <p>남은 공간에 대한 비율을 나타내는 분수 길이를 생성합니다.</p>
     *
     * @param value Finite non-negative fraction weight. / 유한하며 0 이상인 비율 가중치.
     * @return Fraction length instance. / 비율 길이 인스턴스.
     */
    static @NotNull Fraction fraction(float value) {
        return new Fraction(value);
    }

    /**
     * Fixed pixel length.
     *
     * <p>고정 픽셀 길이입니다.</p>
     *
     * @param value Finite length in pixels. / 픽셀 단위의 유한한 길이 값.
     */
    record Px(float value) implements Length {
        /**
         * Shared zero-pixel length constant.
         *
         * <p>공유되는 0픽셀 길이 상수입니다.</p>
         */
        public static final Px ZERO = new Px(0f);

        /**
         * Validates that the pixel value is finite.
         *
         * <p>픽셀 값이 유한한지 검증합니다.</p>
         *
         * @throws IllegalArgumentException if {@code value} is not finite. / {@code value}가 유한하지 않은 경우.
         */
        public Px {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException("Length.Px value must be finite: " + value);
            }
        }
    }

    /**
     * Percentage length relative to the parent's available dimension.
     *
     * <p>부모의 사용 가능한 크기에 대한 백분율 길이입니다.</p>
     *
     * @param value Finite percentage value. / 유한한 백분율 값.
     */
    record Percent(float value) implements Length {
        /**
         * Validates that the percentage value is finite.
         *
         * <p>백분율 값이 유한한지 검증합니다.</p>
         *
         * @throws IllegalArgumentException if {@code value} is not finite. / {@code value}가 유한하지 않은 경우.
         */
        public Percent {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException("Length.Percent value must be finite: " + value);
            }
        }
    }

    /**
     * Automatic length resolved from intrinsic content size or layout constraints.
     *
     * <p>고유 콘텐츠 크기 또는 레이아웃 제약으로부터 결정되는 자동 길이입니다.</p>
     */
    record Auto() implements Length {
        /**
         * Singleton {@link Auto} length instance.
         *
         * <p>{@link Auto} 길이의 싱글턴 인스턴스입니다.</p>
         */
        public static final Auto INSTANCE = new Auto();
    }

    /**
     * Fractional length allocating a proportional share of available space.
     *
     * <p>사용 가능한 공간의 비례 몫을 할당하는 비율 길이입니다.</p>
     *
     * @param value Finite non-negative fraction weight. / 유한하며 0 이상인 비율 가중치.
     */
    record Fraction(float value) implements Length {
        /**
         * Unit fraction constant representing {@code 1f}.
         *
         * <p>{@code 1f}를 나타내는 단위 비율 상수입니다.</p>
         */
        public static final Fraction ONE = new Fraction(1f);

        /**
         * Validates that the fraction weight is finite and non-negative.
         *
         * <p>비율 가중치가 유한하며 음수가 아닌지 검증합니다.</p>
         *
         * @throws IllegalArgumentException if {@code value} is not finite or negative. / {@code value}가 유한하지 않거나 음수인 경우.
         */
        public Fraction {
            if (!Float.isFinite(value) || value < 0f) {
                throw new IllegalArgumentException("Length.Fraction value must be finite and >= 0: " + value);
            }
        }
    }
}
