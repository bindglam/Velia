package io.github.bindglam.velia.resource;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/**
 * Registry for plugin-contributed UI textures packaged by Velia's resource pack generator.
 *
 * <p>This registry is intentionally scoped strictly to {@link TextureAsset} entries paired with {@link AssetSource} data;
 * 3D models and broader pack merging are handled externally by server resource packs or third-party pack plugins.</p>
 *
 * <p>Velia 리소스 팩 생성기가 패키징할 플러그인 제공 UI 텍스처를 등록하는 레지스트리입니다.
 * 이 레지스트리는 {@link AssetSource}와 결합된 {@link TextureAsset} 항목만을 다루도록 의도적으로 범위가 제한되어 있으며,
 * 3D 모델 및 서버 전체 팩 병합은 외부 리소스 팩이나 서드파티 팩 플러그인이 담당합니다.</p>
 */
public interface ResourceRegistry {
    /**
     * Registers or replaces a {@link TextureAsset} under its {@link TextureAsset#key()}.
     *
     * <p>{@link TextureAsset#key()}를 기준으로 {@link TextureAsset}을 등록하거나 교체합니다.</p>
     *
     * @param texture texture asset to register. / 등록할 텍스처 에셋.
     */
    void registerTexture(@NotNull TextureAsset texture);

    /**
     * Unregisters the texture associated with the given key, if present.
     *
     * <p>지정된 키에 연결된 텍스처가 있으면 등록을 해제합니다.</p>
     *
     * @param key texture resource key to remove. / 제거할 텍스처 리소스 키.
     * @return {@code true} if an existing texture was removed. / 기존 텍스처가 제거되었으면 {@code true}.
     */
    boolean unregisterTexture(@NotNull Key key);

    /**
     * Looks up a registered texture asset by its key.
     *
     * <p>키로 등록된 텍스처 에셋을 조회합니다.</p>
     *
     * @param key texture resource key. / 텍스처 리소스 키.
     * @return registered texture asset, or {@code null} if absent. / 등록된 텍스처 에셋(없으면 {@code null}).
     */
    @Nullable TextureAsset texture(@NotNull Key key);

    /**
     * Returns an unmodifiable view or snapshot of all currently registered texture assets.
     *
     * <p>현재 등록된 모든 텍스처 에셋의 컬렉션을 반환합니다.</p>
     *
     * @return collection of registered texture assets. / 등록된 텍스처 에셋 컬렉션.
     */
    @NotNull Collection<TextureAsset> textures();
}
