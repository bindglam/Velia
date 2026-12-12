#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:globals.glsl>

uniform sampler2D InSampler;
uniform sampler2D DepthSampler;

layout(std140) uniform VeliaBackdropConfig {
    vec2 BlurDir;
    float Radius;
    float Vignette;
};

layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

bool velia_isForegroundUi(float depth) {
    #ifdef RENDERPEARL_DEPTH_IS_ZERO_TO_ONE
    // MC 26.4 RenderPearl Reversed-Z: ortho UI is in [0.980, 0.9995], world/sky is <= 0.978
    return depth > 0.978;
    #else
    return depth < 0.022;
    #endif
}

void main() {
    float centerDepth = texture(DepthSampler, texCoord).r;
    if (velia_isForegroundUi(centerDepth)) {
        fragColor = texture(InSampler, texCoord);
        return;
    }

    vec2 texel = 1.0 / max(ScreenSize, vec2(1.0));
    vec4 accum = vec4(0.0);
    float totalWeight = 0.0;
    int r = int(clamp(Radius, 0.0, 12.0));

    for (int i = -12; i <= 12; i++) {
        if (abs(i) > r) continue;
        float w = 1.0 - (abs(float(i)) / max(float(r) + 1.0, 1.0));
        vec2 sampleUv = clamp(texCoord + BlurDir * texel * float(i), vec2(0.001), vec2(0.999));
        float sampleDepth = texture(DepthSampler, sampleUv).r;
        if (!velia_isForegroundUi(sampleDepth)) {
            accum += texture(InSampler, sampleUv) * w;
            totalWeight += w;
        }
    }

    vec4 color = totalWeight > 0.0 ? (accum / totalWeight) : texture(InSampler, texCoord);

    if (Vignette > 0.0) {
        vec2 centered = texCoord - vec2(0.5);
        float dist = length(centered) * 1.41421356;
        float vig = smoothstep(0.35, 1.05, dist) * clamp(Vignette, 0.0, 1.0);
        color.rgb *= (1.0 - vig * 0.72);
    }

    fragColor = color;
}
