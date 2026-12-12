package io.github.bindglam.velia.layout;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

public interface TextMetricsProvider {
    @NotNull TextMeasurement measure(
            @NotNull Component text,
            float fontSize,
            float lineHeight,
            float maxWidth
    );
}
