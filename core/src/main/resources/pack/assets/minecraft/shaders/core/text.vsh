#version 330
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
