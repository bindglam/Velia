float velia_sdRoundedBox(vec2 p, vec2 halfExtents, float radius) {
    vec2 q = abs(p) - halfExtents + vec2(radius);
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - radius;
}

bool velia_isOutsideScissor(float screenY, float screenHeight, float minYNorm, float maxYNorm) {
    float yTopDown = 1.0 - (screenY / max(screenHeight, 1.0));
    return yTopDown < minYNorm || yTopDown > maxYNorm;
}
