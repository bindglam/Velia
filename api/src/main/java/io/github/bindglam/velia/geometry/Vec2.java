package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

/**
 * Immutable 2D vector with finite floating-point coordinates.
 *
 * <p>유한한 부동소수점 좌표를 가지는 불변 2D 벡터 레코드입니다.</p>
 *
 * @param x X component, which must be finite. / X 성분(유한해야 함).
 * @param y Y component, which must be finite. / Y 성분(유한해야 함).
 */
public record Vec2(float x, float y) {
    /**
     * Zero vector {@code (0, 0)}.
     *
     * <p>영벡터 {@code (0, 0)} 상수입니다.</p>
     */
    public static final Vec2 ZERO = new Vec2(0f, 0f);

    /**
     * Unit-axis vector {@code (1, 1)}.
     *
     * <p>단위 성분 벡터 {@code (1, 1)} 상수입니다.</p>
     */
    public static final Vec2 ONE = new Vec2(1f, 1f);

    /**
     * Validates that both coordinates are finite floating-point numbers.
     *
     * <p>두 좌표가 모두 유한한 부동소수점 수인지 검증합니다.</p>
     *
     * @throws IllegalArgumentException if {@code x} or {@code y} is NaN or infinite. / {@code x} 또는 {@code y}가 NaN이거나 무한대인 경우.
     */
    public Vec2 {
        if (!Float.isFinite(x) || !Float.isFinite(y)) {
            throw new IllegalArgumentException("Vec2 components must be finite: (" + x + ", " + y + ")");
        }
    }

    /**
     * Creates a {@link Vec2} from the given coordinates.
     *
     * <p>지정된 좌표로부터 {@link Vec2}를 생성합니다.</p>
     *
     * @param x X component. / X 성분.
     * @param y Y component. / Y 성분.
     * @return New {@link Vec2} instance. / 새로운 {@link Vec2} 인스턴스.
     * @throws IllegalArgumentException if either coordinate is not finite. / 좌표 중 유한하지 않은 값이 있는 경우.
     */
    public static @NotNull Vec2 of(float x, float y) {
        return new Vec2(x, y);
    }

    /**
     * Returns the vector sum {@code this + other}.
     *
     * <p>벡터 합 {@code this + other}을 반환합니다.</p>
     *
     * @param other Vector to add. / 더할 벡터.
     * @return Sum vector. / 합 벡터.
     */
    public @NotNull Vec2 add(@NotNull Vec2 other) {
        return new Vec2(x + other.x, y + other.y);
    }

    /**
     * Returns this vector offset by {@code (dx, dy)}.
     *
     * <p>이 벡터에 {@code (dx, dy)}를 더한 결과를 반환합니다.</p>
     *
     * @param dx Delta X. / X 변화량.
     * @param dy Delta Y. / Y 변화량.
     * @return Offset vector. / 오프셋이 더해진 벡터.
     */
    public @NotNull Vec2 add(float dx, float dy) {
        return new Vec2(x + dx, y + dy);
    }

    /**
     * Returns the vector difference {@code this - other}.
     *
     * <p>벡터 차 {@code this - other}를 반환합니다.</p>
     *
     * @param other Vector to subtract. / 뺄 벡터.
     * @return Difference vector. / 차 벡터.
     */
    public @NotNull Vec2 sub(@NotNull Vec2 other) {
        return new Vec2(x - other.x, y - other.y);
    }

    /**
     * Returns this vector multiplied uniformly by {@code factor}.
     *
     * <p>이 벡터에 스칼라 {@code factor}를 곱한 결과를 반환합니다.</p>
     *
     * @param factor Scalar multiplier. / 스칼라 배율.
     * @return Scaled vector. / 배율이 적용된 벡터.
     */
    public @NotNull Vec2 scale(float factor) {
        return new Vec2(x * factor, y * factor);
    }

    /**
     * Linearly interpolates toward {@code target} by factor {@code t}.
     *
     * <p>보간 계수 {@code t}만큼 {@code target} 방향으로 선형 보간합니다.</p>
     *
     * @param target Target vector. / 목표 벡터.
     * @param t Interpolation factor. / 보간 계수.
     * @return Interpolated {@link Vec2}. / 보간된 {@link Vec2}.
     */
    public @NotNull Vec2 lerp(@NotNull Vec2 target, float t) {
        return new Vec2(x + (target.x - x) * t, y + (target.y - y) * t);
    }

    /**
     * Returns the Euclidean length of this vector.
     *
     * <p>이 벡터의 유클리드 길이(크기)를 반환합니다.</p>
     *
     * @return Vector length. / 벡터 길이.
     */
    public float length() {
        return (float) Math.hypot(x, y);
    }

    /**
     * Returns the Euclidean distance from this vector to {@code other}.
     *
     * <p>이 벡터에서 {@code other}까지의 유클리드 거리를 반환합니다.</p>
     *
     * @param other Destination point/vector. / 대상 점/벡터.
     * @return Euclidean distance. / 유클리드 거리.
     */
    public float distanceTo(@NotNull Vec2 other) {
        return (float) Math.hypot(other.x - x, other.y - y);
    }
}
