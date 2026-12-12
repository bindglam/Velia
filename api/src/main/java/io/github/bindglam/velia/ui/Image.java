package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Rect;
import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.style.Modifier;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Visual element that renders a registered texture identified by a resource {@link Key},
 * with optional normalized UV cropping and multiplicative color tint.
 *
 * <p>리소스 {@link Key}로 식별되는 등록된 텍스처를 렌더링하는 시각적 요소입니다.
 * 선택적인 정규화 UV 크롭 및 색상 틴트를 지원합니다.</p>
 *
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param modifier the styling and layout modifier applied to this image. / 이 이미지에 적용되는 스타일 및 레이아웃 수정자.
 * @param texture the resource key of the registered texture or item model to render. / 렌더링할 등록된 텍스처 또는 아이템 모델의 리소스 키.
 * @param uv the normalized UV rectangle ({@code [0, 1]}) sampling the texture. / 텍스처를 샘플링하는 정규화 UV 사각형({@code [0, 1]}).
 * @param tint optional multiplicative tint color, or {@code null} for no tint. / 선택적 승산 틴트 색상. 틴트를 적용하지 않을 경우 {@code null}.
 */
public record Image(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull Key texture,
        @NotNull Rect uv,
        @Nullable Rgba tint
) implements Element {
    /**
     * Normalized UV rectangle covering the full texture {@code (0, 0, 1, 1)}.
     *
     * <p>전체 텍스처 영역 {@code (0, 0, 1, 1)}을 덮는 정규화 UV 사각형입니다.</p>
     */
    public static final Rect FULL_UV = new Rect(0f, 0f, 1f, 1f);

    /**
     * Validates that {@code modifier}, {@code texture}, and {@code uv} are non-null.
     *
     * <p>{@code modifier}, {@code texture}, {@code uv}가 null이 아닌지 검증합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
     * @param texture the texture resource key. / 텍스처 리소스 키.
     * @param uv the normalized UV rectangle. / 정규화 UV 사각형.
     * @param tint optional tint color. / 선택적 틴트 색상.
     */
    public Image {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(texture, "texture");
        Objects.requireNonNull(uv, "uv");
    }

    /**
     * Creates an {@link Image} displaying the full texture with no tint and an empty modifier.
     *
     * <p>틴트와 수정자 없이 전체 텍스처를 표시하는 {@link Image}를 생성합니다.</p>
     *
     * @param texture the texture resource key. / 텍스처 리소스 키.
     * @return a new {@link Image}. / 새 {@link Image}.
     */
    public static @NotNull Image of(@NotNull Key texture) {
        return new Image(null, Modifier.empty(), texture, FULL_UV, null);
    }

    /**
     * Creates a new {@link Builder} targeting the given {@code texture}.
     *
     * <p>지정된 {@code texture}를 대상으로 하는 새 {@link Builder}를 생성합니다.</p>
     *
     * @param texture the texture resource key. / 텍스처 리소스 키.
     * @return a new {@link Builder}. / 새 {@link Builder}.
     */
    public static @NotNull Builder builder(@NotNull Key texture) {
        return new Builder(texture);
    }

    /**
     * Returns a copy of this image with the specified reconciliation key.
     *
     * <p>지정된 재조정 키가 적용된 이 이미지의 복사본을 반환합니다.</p>
     *
     * @param key the new reconciliation key, or {@code null}. / 새 재조정 키 또는 {@code null}.
     * @return a new {@link Image} with the updated key. / 키가 업데이트된 새 {@link Image}.
     */
    public @NotNull Image key(@Nullable String key) {
        return new Image(key, modifier, texture, uv, tint);
    }

    /**
     * Returns a copy of this image with the specified modifier.
     *
     * <p>지정된 수정자가 적용된 이 이미지의 복사본을 반환합니다.</p>
     *
     * @param modifier the new modifier. / 새 수정자.
     * @return a new {@link Image} with the updated modifier. / 수정자가 업데이트된 새 {@link Image}.
     */
    public @NotNull Image modifier(@NotNull Modifier modifier) {
        return new Image(key, modifier, texture, uv, tint);
    }

    /**
     * Fluent builder for constructing {@link Image} instances.
     * Defaults: {@code modifier = Modifier.empty()}, {@code uv = FULL_UV}, {@code tint = null}.
     *
     * <p>{@link Image} 인스턴스를 생성하기 위한 빌더입니다.
     * 기본값: {@code modifier = Modifier.empty()}, {@code uv = FULL_UV}, {@code tint = null}.</p>
     */
    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private Key texture;
        private Rect uv = FULL_UV;
        private @Nullable Rgba tint;

        private Builder(@NotNull Key texture) {
            this.texture = Objects.requireNonNull(texture, "texture");
        }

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
         * Sets the modifier applied to the image.
         *
         * <p>이미지에 적용할 수정자를 설정합니다.</p>
         *
         * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }

        /**
         * Replaces the texture resource key.
         *
         * <p>텍스처 리소스 키를 교체합니다.</p>
         *
         * @param texture the texture resource key. / 텍스처 리소스 키.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder texture(@NotNull Key texture) { this.texture = Objects.requireNonNull(texture, "texture"); return this; }

        /**
         * Sets the normalized UV crop rectangle.
         *
         * <p>정규화 UV 크롭 사각형을 설정합니다.</p>
         *
         * @param uv the normalized UV rectangle. / 정규화 UV 사각형.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder uv(@NotNull Rect uv) { this.uv = uv; return this; }

        /**
         * Sets an optional color tint applied to the image.
         *
         * <p>이미지에 적용할 선택적 색상 틴트를 설정합니다.</p>
         *
         * @param tint the tint color, or {@code null} for no tint. / 틴트 색상. 틴트 없음은 {@code null}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder tint(@Nullable Rgba tint) { this.tint = tint; return this; }

        /**
         * Builds an immutable {@link Image} instance from the configured values.
         *
         * <p>설정된 값으로 불변 {@link Image} 인스턴스를 생성합니다.</p>
         *
         * @return the constructed {@link Image}. / 생성된 {@link Image}.
         */
        public @NotNull Image build() {
            return new Image(key, modifier, texture, uv, tint);
        }
    }
}
