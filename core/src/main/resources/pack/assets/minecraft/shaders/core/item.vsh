#version 330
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
    bool isVeliaOrtho = (Position.z < -2000.0 && Position.z > -6000.0);
    bool isVeliaOutline = (Position.z < -6000.0 && Position.z > -10000.0);
    if (isVeliaOrtho || isVeliaOutline) {
        float sentinelZ = isVeliaOutline ? -8000.0 : -4000.0;
        vec3 uiPos = vec3(Position.x, Position.y, Position.z - sentinelZ);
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
            ndcZ = clamp(0.980 + uiPos.z * 0.0048, 0.979, 0.9995);
        } else {
            // Standard-Z fallback
            float depth01 = clamp(0.020 - uiPos.z * 0.0048, 0.0005, 0.021);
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
