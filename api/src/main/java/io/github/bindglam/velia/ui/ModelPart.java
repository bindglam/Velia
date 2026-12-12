package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.event.EventListenerBinding;
import io.github.bindglam.velia.event.EventPhase;
import io.github.bindglam.velia.event.UiEvent;
import io.github.bindglam.velia.event.UiEventHandler;
import io.github.bindglam.velia.geometry.Transform3D;
import io.github.bindglam.velia.geometry.Vec3;
import io.github.bindglam.velia.style.OutlineStyle;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Individual part within a {@link Model3D}, backed by either a Bukkit {@link ItemStack} or a resource {@link Key},
 * with local transformation, hitbox bounds, outline styles, and part-specific interaction listeners.
 *
 * <p>로컬 변환, 히트박스 범위, 외곽선 스타일 및 파츠별 상호작용 리스너를 포함하여
 * Bukkit {@link ItemStack} 또는 리소스 {@link Key}로 표현되는 {@link Model3D} 내 개별 파츠입니다.</p>
 *
 * @param id unique identifier of this part within its parent model. / 부모 모델 내에서 이 파츠의 고유 식별자.
 * @param item optional Bukkit item stack rendered for this part, or {@code null} when using {@code modelKey}. / 이 파츠에 렌더링할 선택적 Bukkit 아이템 스택. {@code modelKey}를 사용하는 경우 {@code null}.
 * @param modelKey optional resource key of the item model or texture, or {@code null} when using {@code item}. / 아이템 모델 또는 텍스처의 선택적 리소스 키. {@code item}을 사용하는 경우 {@code null}.
 * @param localTransform 3D transform relative to the parent {@link Model3D}. / 부모 {@link Model3D} 기준의 로컬 3D 변환.
 * @param hitboxSize dimensions of the raycast hitbox in local space. / 로컬 공간에서의 레이캐스트 히트박스 크기.
 * @param hitboxOffset center offset of the raycast hitbox relative to the part origin. / 파츠 원점 기준 레이캐스트 히트박스의 중심 오프셋.
 * @param normalOutline outline style rendered when the part is not hovered. / 파츠에 호버되지 않았을 때 렌더링되는 외곽선 스타일.
 * @param hoverOutline outline style rendered when the part is hovered. / 파츠에 호버되었을 때 렌더링되는 외곽선 스타일.
 * @param eventListeners immutable list of event listener bindings attached to this part. / 이 파츠에 연결된 이벤트 리스너 바인딩의 불변 목록.
 */
public record ModelPart(
        @NotNull String id,
        @Nullable ItemStack item,
        @Nullable Key modelKey,
        @NotNull Transform3D localTransform,
        @NotNull Vec3 hitboxSize,
        @NotNull Vec3 hitboxOffset,
        @NotNull OutlineStyle normalOutline,
        @NotNull OutlineStyle hoverOutline,
        @NotNull List<EventListenerBinding<?>> eventListeners
) {
    /**
     * Validates required fields, ensures at least one of {@code item} or {@code modelKey} is provided,
     * clones {@code item} if present, and defensively copies {@code eventListeners}.
     *
     * <p>필수 필드를 검증하고 {@code item} 또는 {@code modelKey} 중 하나 이상이 제공되었는지 확인하며,
     * {@code item}이 있으면 복제하고 {@code eventListeners}를 방어적으로 복사합니다.</p>
     *
     * @param id unique part identifier. / 고유 파츠 식별자.
     * @param item optional Bukkit item stack. / 선택적 Bukkit 아이템 스택.
     * @param modelKey optional resource key. / 선택적 리소스 키.
     * @param localTransform local 3D transform. / 로컬 3D 변환.
     * @param hitboxSize hitbox dimensions. / 히트박스 크기.
     * @param hitboxOffset hitbox center offset. / 히트박스 중심 오프셋.
     * @param normalOutline default outline style. / 기본 외곽선 스타일.
     * @param hoverOutline hover outline style. / 호버 외곽선 스타일.
     * @param eventListeners event listener bindings. / 이벤트 리스너 바인딩 목록.
     * @throws IllegalArgumentException if both {@code item} and {@code modelKey} are {@code null}. / {@code item}과 {@code modelKey}가 모두 {@code null}인 경우.
     */
    public ModelPart {
        Objects.requireNonNull(id, "id");
        if (item == null && modelKey == null) {
            throw new IllegalArgumentException("ModelPart requires either item or modelKey: " + id);
        }
        item = item != null ? item.clone() : null;
        Objects.requireNonNull(localTransform, "localTransform");
        Objects.requireNonNull(hitboxSize, "hitboxSize");
        Objects.requireNonNull(hitboxOffset, "hitboxOffset");
        Objects.requireNonNull(normalOutline, "normalOutline");
        Objects.requireNonNull(hoverOutline, "hoverOutline");
        eventListeners = List.copyOf(eventListeners);
    }

    /**
     * Returns a defensive clone of the part's {@link ItemStack}, or {@code null} if none is set.
     *
     * <p>파츠의 {@link ItemStack} 방어적 복사본을 반환하며, 설정되지 않은 경우 {@code null}을 반환합니다.</p>
     *
     * @return a cloned {@link ItemStack}, or {@code null}. / 복제된 {@link ItemStack} 또는 {@code null}.
     */
    @Override
    public @Nullable ItemStack item() {
        return item != null ? item.clone() : null;
    }

    /**
     * Creates a new {@link Builder} for a part with the specified {@code id}.
     *
     * <p>지정된 {@code id}를 가진 파츠용 새 {@link Builder}를 생성합니다.</p>
     *
     * @param id unique part identifier. / 고유 파츠 식별자.
     * @return a new {@link Builder}. / 새 {@link Builder}.
     */
    public static @NotNull Builder builder(@NotNull String id) {
        return new Builder(id);
    }

    /**
     * Fluent builder for constructing {@link ModelPart} instances.
     * Defaults: {@code localTransform = Transform3D.IDENTITY}, {@code hitboxSize = Vec3.ONE},
     * {@code hitboxOffset = Vec3.ZERO}, {@code normalOutline = OutlineStyle.NONE},
     * {@code hoverOutline = OutlineStyle.NONE}.
     *
     * <p>{@link ModelPart} 인스턴스를 생성하기 위한 빌더입니다.
     * 기본값: {@code localTransform = Transform3D.IDENTITY}, {@code hitboxSize = Vec3.ONE},
     * {@code hitboxOffset = Vec3.ZERO}, {@code normalOutline = OutlineStyle.NONE},
     * {@code hoverOutline = OutlineStyle.NONE}.</p>
     */
    public static final class Builder {
        private final String id;
        private @Nullable ItemStack item;
        private @Nullable Key modelKey;
        private Transform3D localTransform = Transform3D.IDENTITY;
        private Vec3 hitboxSize = Vec3.ONE;
        private Vec3 hitboxOffset = Vec3.ZERO;
        private OutlineStyle normalOutline = OutlineStyle.NONE;
        private OutlineStyle hoverOutline = OutlineStyle.NONE;
        private final List<EventListenerBinding<?>> eventListeners = new ArrayList<>();

        private Builder(@NotNull String id) {
            this.id = Objects.requireNonNull(id, "id");
        }

        /**
         * Sets the Bukkit {@link ItemStack} rendered for this part (defensively cloned).
         *
         * <p>이 파츠에 렌더링할 Bukkit {@link ItemStack}을 설정합니다(방어적으로 복제됨).</p>
         *
         * @param item the item stack to display. / 표시할 아이템 스택.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder item(@NotNull ItemStack item) {
            this.item = Objects.requireNonNull(item, "item").clone();
            return this;
        }

        /**
         * Sets the resource {@link Key} of the model or texture rendered for this part.
         *
         * <p>이 파츠에 렌더링할 모델 또는 텍스처의 리소스 {@link Key}를 설정합니다.</p>
         *
         * @param modelKey the resource key. / 리소스 키.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder model(@NotNull Key modelKey) {
            this.modelKey = Objects.requireNonNull(modelKey, "modelKey");
            return this;
        }

        /**
         * Sets the 3D transform of this part relative to its parent {@link Model3D}.
         *
         * <p>부모 {@link Model3D} 기준의 3D 변환을 설정합니다.</p>
         *
         * @param localTransform the local 3D transform. / 로컬 3D 변환.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder localTransform(@NotNull Transform3D localTransform) {
            this.localTransform = localTransform;
            return this;
        }

        /**
         * Sets the raycast hitbox size and center offset for pointer interaction.
         *
         * <p>포인터 상호작용을 위한 레이캐스트 히트박스 크기와 중심 오프셋을 설정합니다.</p>
         *
         * @param size the hitbox dimensions. / 히트박스 크기.
         * @param offset the hitbox center offset. / 히트박스 중심 오프셋.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder hitbox(@NotNull Vec3 size, @NotNull Vec3 offset) {
            this.hitboxSize = size;
            this.hitboxOffset = offset;
            return this;
        }

        /**
         * Sets the outline style displayed when the part is not hovered.
         *
         * <p>파츠에 호버되지 않았을 때 표시되는 외곽선 스타일을 설정합니다.</p>
         *
         * @param normalOutline the default outline style. / 기본 외곽선 스타일.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder normalOutline(@NotNull OutlineStyle normalOutline) {
            this.normalOutline = normalOutline;
            return this;
        }

        /**
         * Sets the outline style displayed when the part is hovered.
         *
         * <p>파츠에 호버되었을 때 표시되는 외곽선 스타일을 설정합니다.</p>
         *
         * @param hoverOutline the hover outline style. / 호버 외곽선 스타일.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder hoverOutline(@NotNull OutlineStyle hoverOutline) {
            this.hoverOutline = hoverOutline;
            return this;
        }

        /**
         * Registers a target-phase handler for {@link UiEvent.PartHoverEnter} on this part.
         *
         * <p>이 파츠의 {@link UiEvent.PartHoverEnter}에 대한 타겟 단계 핸들러를 등록합니다.</p>
         *
         * @param handler the hover-enter event handler. / 호버 진입 이벤트 핸들러.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder onHoverEnter(@NotNull UiEventHandler<UiEvent.PartHoverEnter> handler) {
            eventListeners.add(EventListenerBinding.of(UiEvent.PartHoverEnter.class, EventPhase.TARGET, handler));
            return this;
        }

        /**
         * Registers a target-phase handler for {@link UiEvent.PartHoverExit} on this part.
         *
         * <p>이 파츠의 {@link UiEvent.PartHoverExit}에 대한 타겟 단계 핸들러를 등록합니다.</p>
         *
         * @param handler the hover-exit event handler. / 호버 이탈 이벤트 핸들러.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder onHoverExit(@NotNull UiEventHandler<UiEvent.PartHoverExit> handler) {
            eventListeners.add(EventListenerBinding.of(UiEvent.PartHoverExit.class, EventPhase.TARGET, handler));
            return this;
        }

        /**
         * Registers a target-phase handler for {@link UiEvent.PartClick} on this part.
         *
         * <p>이 파츠의 {@link UiEvent.PartClick}에 대한 타겟 단계 핸들러를 등록합니다.</p>
         *
         * @param handler the click event handler. / 클릭 이벤트 핸들러.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder onClick(@NotNull UiEventHandler<UiEvent.PartClick> handler) {
            eventListeners.add(EventListenerBinding.of(UiEvent.PartClick.class, EventPhase.TARGET, handler));
            return this;
        }

        /**
         * Builds an immutable {@link ModelPart} instance from the configured values.
         *
         * <p>설정된 값으로 불변 {@link ModelPart} 인스턴스를 생성합니다.</p>
         *
         * @return the constructed {@link ModelPart}. / 생성된 {@link ModelPart}.
         */
        public @NotNull ModelPart build() {
            return new ModelPart(
                    id,
                    item,
                    modelKey,
                    localTransform,
                    hitboxSize,
                    hitboxOffset,
                    normalOutline,
                    hoverOutline,
                    eventListeners
            );
        }
    }
}
