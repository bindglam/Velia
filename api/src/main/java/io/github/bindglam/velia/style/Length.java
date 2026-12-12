package io.github.bindglam.velia.style;

import org.jetbrains.annotations.NotNull;

public sealed interface Length permits Length.Px, Length.Percent, Length.Auto, Length.Fraction {
    static @NotNull Px zero() {
        return Px.ZERO;
    }

    static @NotNull Px px(float value) {
        return new Px(value);
    }

    static @NotNull Percent percent(float value) {
        return new Percent(value);
    }

    static @NotNull Auto auto() {
        return Auto.INSTANCE;
    }

    static @NotNull Fraction fill() {
        return Fraction.ONE;
    }

    static @NotNull Fraction fraction(float value) {
        return new Fraction(value);
    }

    record Px(float value) implements Length {
        public static final Px ZERO = new Px(0f);

        public Px {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException("Length.Px value must be finite: " + value);
            }
        }
    }

    record Percent(float value) implements Length {
        public Percent {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException("Length.Percent value must be finite: " + value);
            }
        }
    }

    record Auto() implements Length {
        public static final Auto INSTANCE = new Auto();
    }

    record Fraction(float value) implements Length {
        public static final Fraction ONE = new Fraction(1f);

        public Fraction {
            if (!Float.isFinite(value) || value < 0f) {
                throw new IllegalArgumentException("Length.Fraction value must be finite and >= 0: " + value);
            }
        }
    }
}
