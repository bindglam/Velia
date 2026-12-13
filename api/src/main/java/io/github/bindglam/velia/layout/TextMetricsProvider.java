package io.github.bindglam.velia.layout;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

/**
 * Provides logical text bounds measurement for Adventure {@link Component} instances using bundled Minecraft font glyph metrics without {@code java.awt.Font} or AWT dependencies.
 *
 * <p>{@code java.awt.Font}나 AWT 의존성 없이 번들된 마인크래프트 글꼴 글리프 메트릭을 사용하여 Adventure {@link Component}의 논리 텍스트 경계를 측정하는 인터페이스입니다.</p>
 */
public interface TextMetricsProvider {
    /**
     * Measures the logical bounding size and line count of {@code text} under the given typography and wrapping parameters.
     *
     * <p>지정된 글꼴 크기, 줄 높이 및 최대 너비 조건에서 {@code text}의 논리 경계 크기와 줄 수를 측정합니다.</p>
     *
     * @param text Adventure text component to measure. / 측정할 Adventure 텍스트 컴포넌트.
     * @param fontSize Logical font size. / 논리 글꼴 크기.
     * @param lineHeight Line height multiplier or spacing value used during measurement. / 측정에 사용되는 줄 높이 값.
     * @param maxWidth Maximum available width for line wrapping. / 줄바꿈에 사용할 최대 가용 너비.
     * @return Measured {@link TextMeasurement}. / 측정된 {@link TextMeasurement}.
     */
    @NotNull TextMeasurement measure(
            @NotNull Component text,
            float fontSize,
            float lineHeight,
            float maxWidth
    );
}
