package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Vec2;
import io.github.bindglam.velia.geometry.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Sealed specification of a 2D screen target point resolved during layout or 3D projection,
 * used by elements such as {@link Callout}.
 *
 * <p>{@link Callout} 등의 요소에서 사용되는, 레이아웃 또는 3D 투영 중 결정되는 2D 화면 목표 지점에 대한 봉인된 명세입니다.</p>
 */
public sealed interface ProjectedAnchor permits
        ProjectedAnchor.ScreenPoint,
        ProjectedAnchor.ElementAnchor,
        ProjectedAnchor.ModelPartAnchor {

    /**
     * Creates an anchor targeting fixed 2D screen coordinates.
     *
     * <p>고정된 2D 화면 좌표를 대상으로 하는 앵커를 생성합니다.</p>
     *
     * @param point the screen-space coordinates. / 화면 공간 좌표.
     * @return a new {@link ScreenPoint} anchor. / 새 {@link ScreenPoint} 앵커.
     */
    static @NotNull ScreenPoint screen(@NotNull Vec2 point) {
        return new ScreenPoint(point);
    }

    /**
     * Creates an anchor targeting a normalized point inside the bounds of a keyed element.
     *
     * <p>키가 지정된 요소 경계 내의 정규화된 지점을 대상으로 하는 앵커를 생성합니다.</p>
     *
     * @param elementKey the key of the target element. / 대상 요소의 키.
     * @param normalizedPoint normalized coordinates within the element bounds. / 요소 경계 내의 정규화된 좌표.
     * @return a new {@link ElementAnchor}. / 새 {@link ElementAnchor}.
     */
    static @NotNull ElementAnchor element(@NotNull String elementKey, @NotNull Vec2 normalizedPoint) {
        return new ElementAnchor(elementKey, normalizedPoint);
    }

    /**
     * Creates an anchor projecting a local 3D offset on a {@link ModelPart} inside a keyed {@link Model3D}.
     *
     * <p>키가 지정된 {@link Model3D} 내부의 {@link ModelPart} 위 로컬 3D 오프셋을 투영하는 앵커를 생성합니다.</p>
     *
     * @param modelElementKey the key of the owning {@link Model3D} element. / 소유 {@link Model3D} 요소의 키.
     * @param partId the identifier of the target {@link ModelPart}. / 대상 {@link ModelPart}의 식별자.
     * @param localOffset the offset in the part's local 3D space. / 파츠의 로컬 3D 공간에서의 오프셋.
     * @return a new {@link ModelPartAnchor}. / 새 {@link ModelPartAnchor}.
     */
    static @NotNull ModelPartAnchor modelPart(
            @NotNull String modelElementKey,
            @NotNull String partId,
            @NotNull Vec3 localOffset
    ) {
        return new ModelPartAnchor(modelElementKey, partId, localOffset);
    }

    /**
     * Creates an anchor projecting the origin ({@link Vec3#ZERO}) of a {@link ModelPart} inside a keyed {@link Model3D}.
     *
     * <p>키가 지정된 {@link Model3D} 내부의 {@link ModelPart} 원점({@link Vec3#ZERO})을 투영하는 앵커를 생성합니다.</p>
     *
     * @param modelElementKey the key of the owning {@link Model3D} element. / 소유 {@link Model3D} 요소의 키.
     * @param partId the identifier of the target {@link ModelPart}. / 대상 {@link ModelPart}의 식별자.
     * @return a new {@link ModelPartAnchor} with zero local offset. / 로컬 오프셋이 0인 새 {@link ModelPartAnchor}.
     */
    static @NotNull ModelPartAnchor modelPart(@NotNull String modelElementKey, @NotNull String partId) {
        return new ModelPartAnchor(modelElementKey, partId, Vec3.ZERO);
    }

    /**
     * Anchor at fixed 2D screen coordinates.
     *
     * <p>고정된 2D 화면 좌표의 앵커입니다.</p>
     *
     * @param point the screen-space point. / 화면 공간 지점.
     */
    record ScreenPoint(@NotNull Vec2 point) implements ProjectedAnchor {
        /**
         * Validates that {@code point} is non-null.
         *
         * <p>{@code point}가 null이 아닌지 검증합니다.</p>
         *
         * @param point the screen-space point. / 화면 공간 지점.
         */
        public ScreenPoint {
            Objects.requireNonNull(point, "point");
        }
    }

    /**
     * Anchor positioned at a normalized point inside a keyed UI element's laid-out bounds.
     *
     * <p>키가 지정된 UI 요소의 레이아웃 경계 내 정규화된 지점에 위치하는 앵커입니다.</p>
     *
     * @param elementKey the reconciliation key of the target element. / 대상 요소의 재조정 키.
     * @param normalizedPoint normalized coordinates relative to the element's bounds. / 요소 경계 기준의 정규화 좌표.
     */
    record ElementAnchor(@NotNull String elementKey, @NotNull Vec2 normalizedPoint) implements ProjectedAnchor {
        /**
         * Validates that {@code elementKey} and {@code normalizedPoint} are non-null.
         *
         * <p>{@code elementKey}와 {@code normalizedPoint}가 null이 아닌지 검증합니다.</p>
         *
         * @param elementKey the target element key. / 대상 요소 키.
         * @param normalizedPoint normalized coordinates inside the element. / 요소 내부의 정규화 좌표.
         */
        public ElementAnchor {
            Objects.requireNonNull(elementKey, "elementKey");
            Objects.requireNonNull(normalizedPoint, "normalizedPoint");
        }
    }

    /**
     * Anchor projected from a local 3D point on a specific {@link ModelPart} within a keyed {@link Model3D}.
     *
     * <p>키가 지정된 {@link Model3D} 내 특정 {@link ModelPart}의 로컬 3D 지점에서 투영되는 앵커입니다.</p>
     *
     * @param modelElementKey the reconciliation key of the {@link Model3D} element. / {@link Model3D} 요소의 재조정 키.
     * @param partId the identifier of the target {@link ModelPart}. / 대상 {@link ModelPart}의 식별자.
     * @param localOffset offset in the part's local 3D coordinates. / 파츠의 로컬 3D 좌표계 오프셋.
     */
    record ModelPartAnchor(
            @NotNull String modelElementKey,
            @NotNull String partId,
            @NotNull Vec3 localOffset
    ) implements ProjectedAnchor {
        /**
         * Validates that {@code modelElementKey}, {@code partId}, and {@code localOffset} are non-null.
         *
         * <p>{@code modelElementKey}, {@code partId}, {@code localOffset}이 null이 아닌지 검증합니다.</p>
         *
         * @param modelElementKey the {@link Model3D} element key. / {@link Model3D} 요소 키.
         * @param partId the target part identifier. / 대상 파츠 식별자.
         * @param localOffset the local 3D offset. / 로컬 3D 오프셋.
         */
        public ModelPartAnchor {
            Objects.requireNonNull(modelElementKey, "modelElementKey");
            Objects.requireNonNull(partId, "partId");
            Objects.requireNonNull(localOffset, "localOffset");
        }
    }
}
