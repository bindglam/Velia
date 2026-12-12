package io.github.bindglam.velia.resource

object ShaderSources {

    const val PACK_MCMETA: String = """{
  "pack": {
    "pack_format": 104,
    "min_format": [84, 0],
    "max_format": [104, 0],
    "description": "Velia Core-Shader UI Resource Pack (MC 26.4)"
  }
}
"""

    const val POST_EFFECT_BACKDROP_BLUR_JSON: String = """{
  "targets": {
    "swap": {}
  },
  "passes": [
    {
      "vertex_shader": "minecraft:core/screentriangle",
      "fragment_shader": "velia:post/velia_blur_vignette",
      "inputs": [
        {
          "sampler_name": "In",
          "target": "minecraft:main",
          "bilinear": true
        },
        {
          "sampler_name": "Depth",
          "target": "minecraft:main",
          "use_depth_buffer": true
        }
      ],
      "output": "swap",
      "uniforms": {
        "VeliaBackdropConfig": [
          {
            "name": "BlurDir",
            "type": "vec2",
            "value": [ 1.0, 0.0 ]
          },
          {
            "name": "Radius",
            "type": "float",
            "value": 6.0
          },
          {
            "name": "Vignette",
            "type": "float",
            "value": 0.0
          }
        ]
      }
    },
    {
      "vertex_shader": "minecraft:core/screentriangle",
      "fragment_shader": "velia:post/velia_blur_vignette",
      "inputs": [
        {
          "sampler_name": "In",
          "target": "swap",
          "bilinear": true
        },
        {
          "sampler_name": "Depth",
          "target": "minecraft:main",
          "use_depth_buffer": true
        }
      ],
      "output": "minecraft:main",
      "uniforms": {
        "VeliaBackdropConfig": [
          {
            "name": "BlurDir",
            "type": "vec2",
            "value": [ 0.0, 1.0 ]
          },
          {
            "name": "Radius",
            "type": "float",
            "value": 6.0
          },
          {
            "name": "Vignette",
            "type": "float",
            "value": 0.6
          }
        ]
      }
    }
  ]
}
"""

    const val POST_VELIA_BLUR_VIGNETTE_FSH: String = """#version 330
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
    // MC 26.4 RenderPearl Reversed-Z: ortho UI is in [0.16, 0.94], world/sky is <= 0.10
    return depth > 0.10;
    #else
    return depth < 0.972;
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
"""

    const val VELIA_COMMON_GLSL: String = """float velia_sdRoundedBox(vec2 p, vec2 halfExtents, float radius) {
    vec2 q = abs(p) - halfExtents + vec2(radius);
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - radius;
}

bool velia_isOutsideScissor(float screenY, float screenHeight, float minYNorm, float maxYNorm) {
    float yTopDown = 1.0 - (screenY / max(screenHeight, 1.0));
    return yTopDown < minYNorm || yTopDown > maxYNorm;
}
"""

    const val ITEM_VSH: String = """#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:light.glsl>
#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>
#include <minecraft:sample_lightmap.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;
layout(location = 3) in ivec2 UV1;
layout(location = 4) in ivec2 UV2;
#ifdef GLINT_SPECIAL
layout(location = 5) in vec2 UV3;
#endif
layout(location = 6) in vec3 Normal;

#ifndef OIT_ALPHA_ONLY
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

layout(location = 0) out float sphericalVertexDistance;
layout(location = 1) out float cylindricalVertexDistance;
#endif
layout(location = 2) out vec4 vertexColor;
#ifndef OIT_ALPHA_ONLY
layout(location = 3) out vec4 lightMapColor;
layout(location = 4) out vec4 overlayColor;
#endif

layout(location = 5) out vec2 texCoord0;
#ifdef GLINT
layout(location = 6) out vec2 texCoordGlint;
#endif
layout(location = 7) out vec2 veliaLocalUv;
layout(location = 8) flat out vec4 veliaRawColor;
layout(location = 9) flat out ivec2 veliaLightCode;

void main() {
    bool isVeliaOrtho = (Position.y > 5000.0 && Position.y < 15000.0);
    bool isVeliaOutline = (Position.y > 15000.0 && Position.y < 25000.0);
    if (isVeliaOrtho || isVeliaOutline) {
        float sentinelY = isVeliaOutline ? 20000.0 : 10000.0;
        vec3 uiPos = vec3(Position.x, Position.y - sentinelY, Position.z);
        if (isVeliaOutline) {
            vec2 nXY = Normal.xy;
            float nLen = length(nXY);
            if (nLen > 0.001) {
                uiPos.xy += (nXY / nLen) * 0.010;
            }
        }
        float invAspect = abs(ProjMat[0][0] / max(abs(ProjMat[1][1]), 1e-5));
        float ySign = ProjMat[1][1] < 0.0 ? -1.0 : 1.0;
        float ndcX = uiPos.x * invAspect;
        float ndcY = uiPos.y * ySign;
        float ndcZ;
        if (ProjMat[3][2] > 0.0) {
            // Reversed-Z (MC 26.4 RenderPearl: near = 1.0, far = 0.0)
            ndcZ = clamp(0.12 + uiPos.z * 0.21, 0.10, 0.98);
        } else {
            // Standard-Z fallback
            float depth01 = clamp(0.88 - uiPos.z * 0.21, 0.02, 0.90);
            #ifdef RENDERPEARL_DEPTH_IS_ZERO_TO_ONE
            ndcZ = depth01;
            #else
            ndcZ = depth01 * 2.0 - 1.0;
            #endif
        }
        gl_Position = vec4(ndcX, ndcY, ndcZ, 1.0);

        #ifndef OIT_ALPHA_ONLY
        sphericalVertexDistance = 0.0;
        cylindricalVertexDistance = 0.0;
        #endif
    } else {
        gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

        #ifndef OIT_ALPHA_ONLY
        sphericalVertexDistance = fog_spherical_distance(Position);
        cylindricalVertexDistance = fog_cylindrical_distance(Position);
        #endif
    }

    vertexColor = minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, Color);
    #ifndef OIT_ALPHA_ONLY
    lightMapColor = sample_lightmap(Sampler2, UV2);
    overlayColor = texelFetch(Sampler1, UV1, 0);
    #endif

    texCoord0 = UV0;
    #ifdef GLINT
    #ifdef GLINT_SPECIAL
    texCoordGlint = (TextureMat * vec4(UV3, 0.0, 1.0)).xy;
    #else
    texCoordGlint = (TextureMat * vec4(UV0, 0.0, 1.0)).xy;
    #endif
    #endif

    int veliaCorner = gl_VertexIndex & 3;
    veliaLocalUv = vec2(
        (veliaCorner == 2 || veliaCorner == 3) ? 1.0 : 0.0,
        (veliaCorner == 1 || veliaCorner == 2) ? 1.0 : 0.0
    );
    veliaRawColor = Color;
    veliaLightCode = UV2 >> 4;
    if (isVeliaOutline) {
        veliaLightCode.x += 16;
    }
}
"""

    const val ITEM_FSH: String = """#version 330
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
"""

    const val TEXT_VSH: String = """#version 330
#extension GL_ARB_separate_shader_objects : require

#ifdef AFFECTED_BY_FOG_AND_LIGHT
#include <minecraft:fog.glsl>
#include <minecraft:sample_lightmap.glsl>
#endif

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;
layout(location = 2) in vec2 UV0;
#ifdef AFFECTED_BY_FOG_AND_LIGHT
layout(location = 3) in ivec2 UV2;
#endif

#ifdef AFFECTED_BY_FOG_AND_LIGHT
uniform sampler2D Sampler2;
layout(location = 0) out float sphericalVertexDistance;
layout(location = 1) out float cylindricalVertexDistance;
#endif

layout(location = 2) out vec4 vertexColor;
layout(location = 3) out vec2 texCoord0;

void main() {
#ifdef AFFECTED_BY_FOG_AND_LIGHT
    bool isVeliaOrtho = (Position.y > 5000.0 && Position.y < 15000.0);
    if (isVeliaOrtho) {
        vec3 uiPos = vec3(Position.x, Position.y - 10000.0, Position.z);
        float invAspect = abs(ProjMat[0][0] / max(abs(ProjMat[1][1]), 1e-5));
        float ySign = ProjMat[1][1] < 0.0 ? -1.0 : 1.0;
        float ndcX = uiPos.x * invAspect;
        float ndcY = uiPos.y * ySign;
        float ndcZ;
        if (ProjMat[3][2] > 0.0) {
            // Reversed-Z (MC 26.4 RenderPearl: near = 1.0, far = 0.0)
            ndcZ = clamp(0.12 + uiPos.z * 0.21, 0.10, 0.98);
        } else {
            // Standard-Z fallback
            float depth01 = clamp(0.88 - uiPos.z * 0.21, 0.02, 0.90);
            #ifdef RENDERPEARL_DEPTH_IS_ZERO_TO_ONE
            ndcZ = depth01;
            #else
            ndcZ = depth01 * 2.0 - 1.0;
            #endif
        }
        gl_Position = vec4(ndcX, ndcY, ndcZ, 1.0);
        sphericalVertexDistance = 0.0;
        cylindricalVertexDistance = 0.0;
    } else {
        gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
        sphericalVertexDistance = fog_spherical_distance(Position);
        cylindricalVertexDistance = fog_cylindrical_distance(Position);
    }
    vertexColor = Color * sample_lightmap(Sampler2, UV2);
#else
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    vertexColor = Color;
#endif
    texCoord0 = UV0;
}
"""

    const val TEXT_FSH: String = """#version 330
#extension GL_ARB_separate_shader_objects : require

#ifdef AFFECTED_BY_FOG_AND_LIGHT
#include <minecraft:fog.glsl>
#endif

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>

uniform sampler2D Sampler0;

#ifdef AFFECTED_BY_FOG_AND_LIGHT
layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
#endif

layout(location = 2) in vec4 vertexColor;
layout(location = 3) in vec2 texCoord0;

#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif

vec4 calculateFinalColor(vec4 color) {
    #ifdef AFFECTED_BY_FOG_AND_LIGHT
    color = apply_fog(color, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
    #endif

    #ifdef OIT_ACCUMULATE
    color = sampleColorForAccumulation(color);
    #endif

    return color;
}

void main() {
    #ifdef IS_GRAYSCALE
    vec4 texColor = texture(Sampler0, texCoord0).rrrr;
    #else
    vec4 texColor = texture(Sampler0, texCoord0);
    #endif

    vec4 color = texColor * vertexColor * ColorModulator;

    if (color.a < 0.1) {
        discard;
    }

    #ifdef OIT_ALPHA_ONLY
    executeAlphaOnlyPhase(gl_FragCoord.z, color.a);
    #else
    fragColor = calculateFinalColor(color);
    #endif
}
"""

    const val ITEM_DEF_CARRIER_JSON: String = """{
  "model": {
    "type": "minecraft:model",
    "model": "velia:item/ui/carrier"
  }
}
"""

    const val MODEL_CARRIER_JSON: String = """{
  "textures": {
    "particle": "velia:item/ui/sdf_quad"
  },
  "elements": []
}
"""

    const val ITEM_DEF_SDF_QUAD_JSON: String = """{
  "model": {
    "type": "minecraft:model",
    "model": "velia:item/ui/sdf_quad",
    "tints": [
      {
        "type": "minecraft:custom_model_data",
        "index": 0,
        "default": 16777215
      },
      {
        "type": "minecraft:custom_model_data",
        "index": 1,
        "default": 16777215
      },
      {
        "type": "minecraft:custom_model_data",
        "index": 2,
        "default": 16711680
      },
      {
        "type": "minecraft:custom_model_data",
        "index": 3,
        "default": 65280
      }
    ]
  }
}
"""

    const val MODEL_SDF_QUAD_JSON: String = """{
  "textures": {
    "quad": "velia:item/ui/sdf_quad",
    "particle": "velia:item/ui/sdf_quad"
  },
  "elements": [
    {
      "from": [0, 0, 8],
      "to": [16, 16, 8],
      "shade": false,
      "faces": {
        "south": { "uv": [0, 0, 16, 16], "texture": "#quad", "tintindex": 0 }
      }
    }
  ]
}
"""

    const val ITEM_DEF_SDF_QUAD_BORDERED_JSON: String = """{
  "model": {
    "type": "minecraft:model",
    "model": "velia:item/ui/sdf_quad_bordered",
    "tints": [
      {
        "type": "minecraft:custom_model_data",
        "index": 0,
        "default": 16777215
      },
      {
        "type": "minecraft:custom_model_data",
        "index": 1,
        "default": 16777215
      }
    ]
  }
}
"""

    const val MODEL_SDF_QUAD_BORDERED_JSON: String = """{
  "textures": {
    "quad": "velia:item/ui/sdf_quad",
    "border": "velia:item/ui/sdf_border",
    "particle": "velia:item/ui/sdf_quad"
  },
  "elements": [
    {
      "from": [0, 0, 8],
      "to": [16, 16, 8],
      "shade": false,
      "faces": {
        "south": { "uv": [0, 0, 16, 16], "texture": "#quad", "tintindex": 0 }
      }
    },
    {
      "from": [0, 0, 8.05],
      "to": [16, 16, 8.05],
      "shade": false,
      "faces": {
        "south": { "uv": [0, 0, 16, 16], "texture": "#border", "tintindex": 1 }
      }
    }
  ]
}
"""

    const val ITEM_DEF_SDF_GLOW_JSON: String = """{
  "model": {
    "type": "minecraft:model",
    "model": "velia:item/ui/sdf_glow",
    "tints": [
      {
        "type": "minecraft:custom_model_data",
        "index": 0,
        "default": 16777215
      }
    ]
  }
}
"""

    const val MODEL_SDF_GLOW_JSON: String = """{
  "textures": {
    "glow": "velia:item/ui/sdf_glow",
    "particle": "velia:item/ui/sdf_glow"
  },
  "elements": [
    {
      "from": [0, 0, 8],
      "to": [16, 16, 8],
      "shade": false,
      "faces": {
        "south": { "uv": [0, 0, 16, 16], "texture": "#glow", "tintindex": 0 }
      }
    }
  ]
}
"""

    const val ITEM_DEF_CURSOR_JSON: String = """{
  "model": {
    "type": "minecraft:model",
    "model": "velia:item/cursor/default"
  }
}
"""

    const val MODEL_CURSOR_JSON: String = """{
  "parent": "minecraft:item/generated",
  "textures": {
    "layer0": "velia:item/cursor/default"
  }
}
"""
}
