package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Transform3D;
import io.github.bindglam.velia.geometry.Vec3;
import io.github.bindglam.velia.style.Modifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Interactive 3D model element composed of {@link ModelPart} entries with a base transform,
 * continuous spin velocity, drag-to-rotate support, and optional ambient glow.
 *
 * <p>기본 변환, 연속 회전 속도, 드래그 회전 지원 및 선택적 주변 발광을 포함하는
 * {@link ModelPart} 항목들로 구성된 대화형 3D 모델 요소입니다.</p>
 *
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param modifier the styling and layout modifier applied to this model viewport. / 이 모델 뷰포트에 적용되는 스타일 및 레이아웃 수정자.
 * @param parts the immutable list of parts forming the 3D model. / 3D 모델을 구성하는 파츠의 불변 목록.
 * @param baseTransform the base 3D transformation applied to the whole model. / 전체 모델에 적용되는 기본 3D 변환.
 * @param spinVelocity continuous angular spin velocity per axis. / 축별 연속 각회전 속도.
 * @param dragToRotate whether dragging the model rotates it interactively. / 모델을 드래그하여 회전할 수 있는지 여부.
 * @param ambientGlow optional ambient glow color behind the model, or {@code null} for none. / 모델 뒤의 선택적 주변 발광 색상. 없음은 {@code null}.
 * @param ambientGlowRadius radius of the ambient glow effect ({@code >= 0}). / 주변 발광 효과의 반경({@code >= 0}).
 */
public record Model3D(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull List<ModelPart> parts,
        @NotNull Transform3D baseTransform,
        @NotNull Vec3 spinVelocity,
        boolean dragToRotate,
        @Nullable Rgba ambientGlow,
        float ambientGlowRadius
) implements Element {
    /**
     * Validates required fields, defensively copies {@code parts}, and checks {@code ambientGlowRadius}.
     *
     * <p>필수 필드를 검증하고 {@code parts}를 방어적으로 복사하며 {@code ambientGlowRadius}를 확인합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
     * @param parts the list of model parts. / 모델 파츠 목록.
     * @param baseTransform the base 3D transform. / 기본 3D 변환.
     * @param spinVelocity continuous spin velocity. / 연속 회전 속도.
     * @param dragToRotate whether drag-to-rotate is enabled. / 드래그 회전 활성화 여부.
     * @param ambientGlow optional ambient glow color. / 선택적 주변 발광 색상.
     * @param ambientGlowRadius ambient glow radius ({@code >= 0}). / 주변 발광 반경({@code >= 0}).
     * @throws IllegalArgumentException if {@code ambientGlowRadius} is not finite or is less than {@code 0}. / {@code ambientGlowRadius}가 유한하지 않거나 {@code 0}보다 작을 경우.
     */
    public Model3D {
        Objects.requireNonNull(modifier, "modifier");
        parts = List.copyOf(parts);
        Objects.requireNonNull(baseTransform, "baseTransform");
        Objects.requireNonNull(spinVelocity, "spinVelocity");
        if (!Float.isFinite(ambientGlowRadius) || ambientGlowRadius < 0f) {
            throw new IllegalArgumentException("ambientGlowRadius must be finite and >= 0: " + ambientGlowRadius);
        }
    }

    /**
     * Creates a new {@link Builder} initialized with default 3D model settings.
     *
     * <p>기본 3D 모델 설정으로 초기화된 새 {@link Builder}를 생성합니다.</p>
     *
     * @return a new {@link Builder}. / 새 {@link Builder}.
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Returns a copy of this 3D model element with the specified reconciliation key.
     *
     * <p>지정된 재조정 키가 적용된 이 3D 모델 요소의 복사본을 반환합니다.</p>
     *
     * @param key the new reconciliation key, or {@code null}. / 새 재조정 키 또는 {@code null}.
     * @return a new {@link Model3D} with the updated key. / 키가 업데이트된 새 {@link Model3D}.
     */
    public @NotNull Model3D key(@Nullable String key) {
        return new Model3D(key, modifier, parts, baseTransform, spinVelocity, dragToRotate, ambientGlow, ambientGlowRadius);
    }

    /**
     * Returns a copy of this 3D model element with the specified modifier.
     *
     * <p>지정된 수정자가 적용된 이 3D 모델 요소의 복사본을 반환합니다.</p>
     *
     * @param modifier the new modifier. / 새 수정자.
     * @return a new {@link Model3D} with the updated modifier. / 수정자가 업데이트된 새 {@link Model3D}.
     */
    public @NotNull Model3D modifier(@NotNull Modifier modifier) {
        return new Model3D(key, modifier, parts, baseTransform, spinVelocity, dragToRotate, ambientGlow, ambientGlowRadius);
    }

    /**
     * Fluent builder for constructing {@link Model3D} instances.
     * Defaults: {@code modifier = Modifier.empty()}, {@code baseTransform = Transform3D.IDENTITY},
     * {@code spinVelocity = Vec3.ZERO}, {@code dragToRotate = false}, {@code ambientGlow = null},
     * {@code ambientGlowRadius = 0f}.
     *
     * <p>{@link Model3D} 인스턴스를 생성하기 위한 빌더입니다.
     * 기본값: {@code modifier = Modifier.empty()}, {@code baseTransform = Transform3D.IDENTITY},
     * {@code spinVelocity = Vec3.ZERO}, {@code dragToRotate = false}, {@code ambientGlow = null},
     * {@code ambientGlowRadius = 0f}.</p>
     */
    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private final List<ModelPart> parts = new ArrayList<>();
        private Transform3D baseTransform = Transform3D.IDENTITY;
        private Vec3 spinVelocity = Vec3.ZERO;
        private boolean dragToRotate = false;
        private @Nullable Rgba ambientGlow;
        private float ambientGlowRadius = 0f;

        private Builder() {}

        /**
         * Sets the optional reconciliation key.
         *
         * <p>선택적 재조정 키를 설정합니다.</p>
         *
         * @param key the reconciliation key, or {@code null}. / 재조정 키 또는 {@code null}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder key(@Nullable String key) { this.key = key; return this; }

        /**
         * Sets the modifier applied to the 3D model viewport.
         *
         * <p>3D 모델 뷰포트에 적용할 수정자를 설정합니다.</p>
         *
         * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }

        /**
         * Appends a single {@link ModelPart} to this model.
         *
         * <p>이 모델에 단일 {@link ModelPart}를 추가합니다.</p>
         *
         * @param part the model part to add. / 추가할 모델 파츠.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder part(@NotNull ModelPart part) { this.parts.add(Objects.requireNonNull(part, "part")); return this; }

        /**
         * Appends a list of {@link ModelPart} entries to this model.
         *
         * <p>이 모델에 {@link ModelPart} 목록을 추가합니다.</p>
         *
         * @param parts the list of model parts to add. / 추가할 모델 파츠 목록.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder parts(@NotNull List<ModelPart> parts) { this.parts.addAll(parts); return this; }

        /**
         * Sets the base 3D transformation applied to the model.
         *
         * <p>모델에 적용할 기본 3D 변환을 설정합니다.</p>
         *
         * @param baseTransform the base 3D transform. / 기본 3D 변환.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder baseTransform(@NotNull Transform3D baseTransform) { this.baseTransform = baseTransform; return this; }

        /**
         * Sets the continuous angular spin velocity per axis.
         *
         * <p>축별 연속 각회전 속도를 설정합니다.</p>
         *
         * @param spinVelocity the spin velocity vector. / 회전 속도 벡터.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder spinVelocity(@NotNull Vec3 spinVelocity) { this.spinVelocity = spinVelocity; return this; }

        /**
         * Enables or disables interactive drag-to-rotate behavior.
         *
         * <p>대화형 드래그 회전을 활성화하거나 비활성화합니다.</p>
         *
         * @param dragToRotate {@code true} to allow dragging to rotate the model. / 드래그로 모델을 회전할 수 있게 하려면 {@code true}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder dragToRotate(boolean dragToRotate) { this.dragToRotate = dragToRotate; return this; }

        /**
         * Configures an optional ambient glow effect behind the 3D model.
         *
         * <p>3D 모델 뒤의 선택적 주변 발광 효과를 설정합니다.</p>
         *
         * @param color the glow color, or {@code null} to disable. / 발광 색상. 비활성화하려면 {@code null}.
         * @param radius the glow radius ({@code >= 0}). / 발광 반경({@code >= 0}).
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder ambientGlow(@Nullable Rgba color, float radius) { this.ambientGlow = color; this.ambientGlowRadius = radius; return this; }

        /**
         * Builds an immutable {@link Model3D} instance from the configured values.
         *
         * <p>설정된 값으로 불변 {@link Model3D} 인스턴스를 생성합니다.</p>
         *
         * @return the constructed {@link Model3D}. / 생성된 {@link Model3D}.
         */
        public @NotNull Model3D build() {
            return new Model3D(key, modifier, parts, baseTransform, spinVelocity, dragToRotate, ambientGlow, ambientGlowRadius);
        }
    }
}
