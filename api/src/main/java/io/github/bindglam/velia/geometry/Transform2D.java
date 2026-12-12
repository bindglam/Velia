package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

/**
 * Immutable 2D affine transform components for UI elements: translation, scale, rotation in degrees, and normalized pivot origin.
 *
 * <p>UI 요소의 평행 이동, 배율, 도(degree) 단위 회전 및 정규화 기준점을 나타내는 불변 2D 변환 레코드입니다.</p>
 *
 * @param translation 2D translation offset. / 2D 평행 이동 오프셋.
 * @param scale 2D scale factors. / 2D 배율 계수.
 * @param rotationDegrees Rotation angle in degrees, which must be finite. / 도(degree) 단위 회전 각도(유한해야 함).
 * @param origin Pivot origin for rotation and scaling (defaults to {@code (0.5, 0.5)} in {@link #IDENTITY}). / 회전 및 배율 적용 기준점({@link #IDENTITY}에서는 {@code (0.5, 0.5)}).
 */
public record Transform2D(
        @NotNull Vec2 translation,
        @NotNull Vec2 scale,
        float rotationDegrees,
        @NotNull Vec2 origin
) {
    /**
     * Identity 2D transform with zero translation, unit scale, {@code 0} rotation, and center origin {@code (0.5, 0.5)}.
     *
     * <p>이동 없음, 단위 배율, {@code 0}도 회전, 중심 기준점 {@code (0.5, 0.5)}를 가지는 항등 2D 변환 상수입니다.</p>
     */
    public static final Transform2D IDENTITY = new Transform2D(Vec2.ZERO, Vec2.ONE, 0f, new Vec2(0.5f, 0.5f));

    /**
     * Validates that {@code rotationDegrees} is finite.
     *
     * <p>{@code rotationDegrees}가 유한한 값인지 검증합니다.</p>
     *
     * @throws IllegalArgumentException if {@code rotationDegrees} is NaN or infinite. / {@code rotationDegrees}가 NaN 또는 무한대인 경우.
     */
    public Transform2D {
        if (!Float.isFinite(rotationDegrees)) {
            throw new IllegalArgumentException("rotationDegrees must be finite");
        }
    }

    /**
     * Returns a copy of this transform with the given translation.
     *
     * <p>지정된 평행 이동 값으로 교체된 변환 복사본을 반환합니다.</p>
     *
     * @param translation New translation vector. / 새 평행 이동 벡터.
     * @return Updated {@link Transform2D}. / 갱신된 {@link Transform2D}.
     */
    public @NotNull Transform2D withTranslation(@NotNull Vec2 translation) {
        return new Transform2D(translation, scale, rotationDegrees, origin);
    }

    /**
     * Returns a copy of this transform with the given scale factors.
     *
     * <p>지정된 배율 값으로 교체된 변환 복사본을 반환합니다.</p>
     *
     * @param scale New scale vector. / 새 배율 벡터.
     * @return Updated {@link Transform2D}. / 갱신된 {@link Transform2D}.
     */
    public @NotNull Transform2D withScale(@NotNull Vec2 scale) {
        return new Transform2D(translation, scale, rotationDegrees, origin);
    }

    /**
     * Returns a copy of this transform with the given rotation angle in degrees.
     *
     * <p>지정된 도(degree) 단위 회전 각도로 교체된 변환 복사본을 반환합니다.</p>
     *
     * @param rotationDegrees New rotation angle in degrees. / 도(degree) 단위의 새 회전 각도.
     * @return Updated {@link Transform2D}. / 갱신된 {@link Transform2D}.
     * @throws IllegalArgumentException if {@code rotationDegrees} is not finite. / {@code rotationDegrees}가 유한하지 않은 경우.
     */
    public @NotNull Transform2D withRotationDegrees(float rotationDegrees) {
        return new Transform2D(translation, scale, rotationDegrees, origin);
    }

    /**
     * Returns a copy of this transform with the given pivot origin.
     *
     * <p>지정된 기준점으로 교체된 변환 복사본을 반환합니다.</p>
     *
     * @param origin New pivot origin vector. / 새 기준점 벡터.
     * @return Updated {@link Transform2D}. / 갱신된 {@link Transform2D}.
     */
    public @NotNull Transform2D withOrigin(@NotNull Vec2 origin) {
        return new Transform2D(translation, scale, rotationDegrees, origin);
    }

    /**
     * Linearly interpolates translation, scale, rotation, and origin toward {@code target} by factor {@code t}.
     *
     * <p>평행 이동, 배율, 회전 및 기준점을 보간 계수 {@code t}만큼 {@code target} 방향으로 선형 보간합니다.</p>
     *
     * @param target Target transform. / 목표 변환.
     * @param t Interpolation factor. / 보간 계수.
     * @return Interpolated {@link Transform2D}. / 보간된 {@link Transform2D}.
     */
    public @NotNull Transform2D lerp(@NotNull Transform2D target, float t) {
        return new Transform2D(
                translation.lerp(target.translation, t),
                scale.lerp(target.scale, t),
                rotationDegrees + (target.rotationDegrees - rotationDegrees) * t,
                origin.lerp(target.origin, t)
        );
    }
}
