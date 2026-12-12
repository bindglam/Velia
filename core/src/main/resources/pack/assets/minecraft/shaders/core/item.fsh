#version 330
#extension GL_ARB_separate_shader_objects : require

#ifdef GLINT
#include <minecraft:globals.glsl>
#endif
#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>
#include <minecraft:velia_common.glsl>

uniform sampler2D Sampler0;

#ifdef GLINT
uniform sampler2D GlintSampler;
#endif

#ifndef OIT_ALPHA_ONLY
layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
#endif
layout(location = 2) in vec4 vertexColor;
#ifndef OIT_ALPHA_ONLY
layout(location = 3) in vec4 lightMapColor;
layout(location = 4) in vec4 overlayColor;
#endif
layout(location = 5) in vec2 texCoord0;
#ifdef GLINT
layout(location = 6) in vec2 texCoordGlint;
#endif
layout(location = 7) in vec2 veliaLocalUv;
layout(location = 8) flat in vec4 veliaRawColor;
layout(location = 9) flat in ivec2 veliaLightCode;

#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif

#ifndef OIT_ALPHA_ONLY
vec4 calculateFinalColor(vec4 color) {
    color.rgb = mix(overlayColor.rgb, color.rgb, overlayColor.a);
    color *= lightMapColor;

    #ifdef GLINT
    vec4 glintColor = GlintAlpha * texture(GlintSampler, texCoordGlint);
    color.rgb += glintColor.rgb * glintColor.rgb;
    #endif

    color = apply_fog(color, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);

    #ifdef OIT_ACCUMULATE
    color = sampleColorForAccumulation(color);
    #endif

    return color;
}
#endif

void main() {
    if (veliaLightCode.x >= 16) {
        vec4 tex = texture(Sampler0, texCoord0);
        if (tex.a < 0.1) {
            discard;
        }
        int bx = veliaLightCode.x - 16;
        int by = veliaLightCode.y;
        float r = float((bx >> 1) & 7) / 7.0;
        float g = float((by >> 1) & 7) / 7.0;
        float b = float(((bx & 1) << 1) | (by & 1)) / 3.0;
        vec4 outlineColor = vec4(vec3(r, g, b) * ColorModulator.rgb, ColorModulator.a);
        #ifdef OIT_ALPHA_ONLY
        executeAlphaOnlyPhase(gl_FragCoord.z, outlineColor.a);
        #else
        #ifdef OIT_ACCUMULATE
        outlineColor = sampleColorForAccumulation(outlineColor);
        #endif
        fragColor = outlineColor;
        #endif
        return;
    }

    vec4 rawTex = textureLod(Sampler0, texCoord0, 0.0);
    bool isVeliaMarker = abs(rawTex.a - (254.0 / 255.0)) < 0.003
        && rawTex.r > 0.99
        && rawTex.g > 0.99
        && rawTex.b > (250.5 / 255.0)
        && rawTex.b < (253.5 / 255.0);

    if (isVeliaMarker) {
        int mode = int(floor(rawTex.b * 255.0 + 0.5));
        vec2 duvX = vec2(dFdx(veliaLocalUv.x), dFdy(veliaLocalUv.x));
        vec2 duvY = vec2(dFdx(veliaLocalUv.y), dFdy(veliaLocalUv.y));
        vec2 quadSizePx = vec2(
            1.0 / max(length(duvX), 1e-5),
            1.0 / max(length(duvY), 1e-5)
        );
        vec2 halfExtentsPx = quadSizePx * 0.5;
        vec2 pPx = (veliaLocalUv - vec2(0.5)) * quadSizePx;

        float fillAlpha = clamp(float(veliaLightCode.x) / 15.0, 0.0, 1.0);
        float radiusPx = (veliaLightCode.y >= 15)
            ? min(halfExtentsPx.x, halfExtentsPx.y)
            : min(float(veliaLightCode.y) * 2.0, min(halfExtentsPx.x, halfExtentsPx.y));

        float outAlpha = 0.0;
        if (mode == 253) {
            float d = velia_sdRoundedBox(pPx, halfExtentsPx, radiusPx);
            float shapeMask = 1.0 - smoothstep(-0.75, 0.75, d);
            outAlpha = fillAlpha * shapeMask;
        } else if (mode == 252) {
            float d = velia_sdRoundedBox(pPx, halfExtentsPx, radiusPx);
            float borderWidthPx = 1.75;
            float outerMask = 1.0 - smoothstep(-0.75, 0.75, d);
            float innerMask = smoothstep(-borderWidthPx - 0.75, -borderWidthPx + 0.75, d);
            outAlpha = outerMask * innerMask;
        } else {
            vec2 normP = (veliaLocalUv - vec2(0.5)) * 2.0;
            float dist = length(normP);
            float glowMask = smoothstep(1.0, 0.0, dist);
            glowMask = glowMask * glowMask;
            outAlpha = fillAlpha * glowMask;
        }

        if (outAlpha < 0.005) {
            discard;
        }

        vec4 sdfColor = vec4(veliaRawColor.rgb * ColorModulator.rgb, outAlpha * ColorModulator.a);
        #ifdef OIT_ALPHA_ONLY
        executeAlphaOnlyPhase(gl_FragCoord.z, sdfColor.a);
        #else
        #ifdef OIT_ACCUMULATE
        sdfColor = sampleColorForAccumulation(sdfColor);
        #endif
        fragColor = sdfColor;
        #endif
        return;
    }

    vec4 color = texture(Sampler0, texCoord0);
    #ifdef ALPHA_CUTOUT
    if (color.a < ALPHA_CUTOUT) {
        discard;
    }
    #endif

    color *= vertexColor * ColorModulator;

    #ifdef GLINT
    color.a = max(color.a, GlintAlpha);
    #endif

    #ifdef OIT_ALPHA_ONLY
    executeAlphaOnlyPhase(gl_FragCoord.z, color.a);
    #else
    fragColor = calculateFinalColor(color);
    #endif
}
