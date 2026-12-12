package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

/**
 * Immutable 3D transform components consisting of translation, Euler rotation in degrees, and scale.
 *
 * <p>평행 이동, 도(degree) 단위 오일러 회전 및 배율로 구성된 불변 3D 변환 레코드입니다.</p>
 *
 * @param translation 3D translation vector. / 3D 평행 이동 벡터.
 * @param rotationDegrees Euler rotation angles in degrees around X, Y, and Z axes. / X, Y, Z축 기준 도(degree) 단위 오일러 회전 각도.
 * @param scale 3D scale factors. / 3D 배율 계수.
 */
public record Transform3D(
        @NotNull Vec3 translation,
        @NotNull Vec3 rotationDegrees,
        @NotNull Vec3 scale
) {
    /**
     * Identity 3D transform with zero translation, zero rotation, and unit scale.
     *
     * <p>이동 없음, 회전 없음, 단위 배율을 가지는 항등 3D 변환 상수입니다.</p>
     */
    public static final Transform3D IDENTITY = new Transform3D(Vec3.ZERO, Vec3.ZERO, Vec3.ONE);

    /**
     * Returns a copy of this transform with the given 3D translation.
     *
     * <p>지정된 3D 평행 이동 값으로 교체된 변환 복사본을 반환합니다.</p>
     *
     * @param translation New 3D translation vector. / 새 3D 평행 이동 벡터.
     * @return Updated {@link Transform3D}. / 갱신된 {@link Transform3D}.
     */
    public @NotNull Transform3D withTranslation(@NotNull Vec3 translation) {
        return new Transform3D(translation, rotationDegrees, scale);
    }

    /**
     * Returns a copy of this transform with the given Euler rotation angles in degrees.
     *
     * <p>지정된 도(degree) 단위 오일러 회전 각도로 교체된 변환 복사본을 반환합니다.</p>
     *
     * @param rotationDegrees New Euler rotation angles in degrees. / 도(degree) 단위의 새 오일러 회전 각도.
     * @return Updated {@link Transform3D}. / 갱신된 {@link Transform3D}.
     */
    public @NotNull Transform3D withRotationDegrees(@NotNull Vec3 rotationDegrees) {
        return new Transform3D(translation, rotationDegrees, scale);
    }

    /**
     * Returns a copy of this transform with the given 3D scale factors.
     *
     * <p>지정된 3D 배율 값으로 교체된 변환 복사본을 반환합니다.</p>
     *
     * @param scale New 3D scale vector. / 새 3D 배율 벡터.
     * @return Updated {@link Transform3D}. / 갱신된 {@link Transform3D}.
     */
    public @NotNull Transform3D withScale(@NotNull Vec3 scale) {
        return new Transform3D(translation, rotationDegrees, scale);
    }

    /**
     * Linearly interpolates translation, rotation, and scale toward {@code target} by factor {@code t}.
     *
     * <p>평행 이동, 회전 및 배율을 보간 계수 {@code t}만큼 {@code target} 방향으로 선형 보간합니다.</p>
     *
     * @param target Target 3D transform. / 목표 3D 변환.
     * @param t Interpolation factor. / 보간 계수.
     * @return Interpolated {@link Transform3D}. / 보간된 {@link Transform3D}.
     */
    public @NotNull Transform3D lerp(@NotNull Transform3D target, float t) {
        return new Transform3D(
                translation.lerp(target.translation, t),
                rotationDegrees.lerp(target.rotationDegrees, t),
                scale.lerp(target.scale, t)
        );
    }
}
