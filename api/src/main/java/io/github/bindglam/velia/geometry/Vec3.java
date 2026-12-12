package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

/**
 * Immutable 3D vector with finite floating-point coordinates.
 *
 * <p>유한한 부동소수점 좌표를 가지는 불변 3D 벡터 레코드입니다.</p>
 *
 * @param x X component, which must be finite. / X 성분(유한해야 함).
 * @param y Y component, which must be finite. / Y 성분(유한해야 함).
 * @param z Z component, which must be finite. / Z 성분(유한해야 함).
 */
public record Vec3(float x, float y, float z) {
    /**
     * Zero vector {@code (0, 0, 0)}.
     *
     * <p>영벡터 {@code (0, 0, 0)} 상수입니다.</p>
     */
    public static final Vec3 ZERO = new Vec3(0f, 0f, 0f);

    /**
     * Vector {@code (1, 1, 1)}.
     *
     * <p>모든 성분이 1인 벡터 {@code (1, 1, 1)} 상수입니다.</p>
     */
    public static final Vec3 ONE = new Vec3(1f, 1f, 1f);

    /**
     * Unit vector along the X axis {@code (1, 0, 0)}.
     *
     * <p>X축 방향 단위 벡터 {@code (1, 0, 0)} 상수입니다.</p>
     */
    public static final Vec3 UNIT_X = new Vec3(1f, 0f, 0f);

    /**
     * Unit vector along the Y axis {@code (0, 1, 0)}.
     *
     * <p>Y축 방향 단위 벡터 {@code (0, 1, 0)} 상수입니다.</p>
     */
    public static final Vec3 UNIT_Y = new Vec3(0f, 1f, 0f);

    /**
     * Unit vector along the Z axis {@code (0, 0, 1)}.
     *
     * <p>Z축 방향 단위 벡터 {@code (0, 0, 1)} 상수입니다.</p>
     */
    public static final Vec3 UNIT_Z = new Vec3(0f, 0f, 1f);

    /**
     * Validates that all three coordinates are finite floating-point numbers.
     *
     * <p>세 좌표가 모두 유한한 부동소수점 수인지 검증합니다.</p>
     *
     * @throws IllegalArgumentException if any coordinate is NaN or infinite. / 좌표 중 NaN 또는 무한대가 있는 경우.
     */
    public Vec3 {
        if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)) {
            throw new IllegalArgumentException("Vec3 components must be finite: (" + x + ", " + y + ", " + z + ")");
        }
    }

    /**
     * Creates a {@link Vec3} from the given coordinates.
     *
     * <p>지정된 좌표로부터 {@link Vec3}를 생성합니다.</p>
     *
     * @param x X component. / X 성분.
     * @param y Y component. / Y 성분.
     * @param z Z component. / Z 성분.
     * @return New {@link Vec3} instance. / 새로운 {@link Vec3} 인스턴스.
     * @throws IllegalArgumentException if any coordinate is not finite. / 좌표 중 유한하지 않은 값이 있는 경우.
     */
    public static @NotNull Vec3 of(float x, float y, float z) {
        return new Vec3(x, y, z);
    }

    /**
     * Returns the vector sum {@code this + other}.
     *
     * <p>벡터 합 {@code this + other}을 반환합니다.</p>
     *
     * @param other Vector to add. / 더할 벡터.
     * @return Sum vector. / 합 벡터.
     */
    public @NotNull Vec3 add(@NotNull Vec3 other) {
        return new Vec3(x + other.x, y + other.y, z + other.z);
    }

    /**
     * Returns this vector offset by {@code (dx, dy, dz)}.
     *
     * <p>이 벡터에 {@code (dx, dy, dz)}를 더한 결과를 반환합니다.</p>
     *
     * @param dx Delta X. / X 변화량.
     * @param dy Delta Y. / Y 변화량.
     * @param dz Delta Z. / Z 변화량.
     * @return Offset vector. / 오프셋이 더해진 벡터.
     */
    public @NotNull Vec3 add(float dx, float dy, float dz) {
        return new Vec3(x + dx, y + dy, z + dz);
    }

    /**
     * Returns the vector difference {@code this - other}.
     *
     * <p>벡터 차 {@code this - other}를 반환합니다.</p>
     *
     * @param other Vector to subtract. / 뺄 벡터.
     * @return Difference vector. / 차 벡터.
     */
    public @NotNull Vec3 sub(@NotNull Vec3 other) {
        return new Vec3(x - other.x, y - other.y, z - other.z);
    }

    /**
     * Returns this vector multiplied uniformly by {@code factor}.
     *
     * <p>이 벡터에 스칼라 {@code factor}를 곱한 결과를 반환합니다.</p>
     *
     * @param factor Scalar multiplier. / 스칼라 배율.
     * @return Scaled vector. / 배율이 적용된 벡터.
     */
    public @NotNull Vec3 scale(float factor) {
        return new Vec3(x * factor, y * factor, z * factor);
    }

    /**
     * Linearly interpolates toward {@code target} by factor {@code t}.
     *
     * <p>보간 계수 {@code t}만큼 {@code target} 방향으로 선형 보간합니다.</p>
     *
     * @param target Target vector. / 목표 벡터.
     * @param t Interpolation factor. / 보간 계수.
     * @return Interpolated {@link Vec3}. / 보간된 {@link Vec3}.
     */
    public @NotNull Vec3 lerp(@NotNull Vec3 target, float t) {
        return new Vec3(
                x + (target.x - x) * t,
                y + (target.y - y) * t,
                z + (target.z - z) * t
        );
    }

    /**
     * Returns the Euclidean length of this vector.
     *
     * <p>이 벡터의 유클리드 길이(크기)를 반환합니다.</p>
     *
     * @return Vector length. / 벡터 길이.
     */
    public float length() {
        return (float) Math.sqrt((double) x * x + (double) y * y + (double) z * z);
    }
}
