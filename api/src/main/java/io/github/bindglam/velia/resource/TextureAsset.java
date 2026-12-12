package io.github.bindglam.velia.resource;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Immutable descriptor for a PNG texture registered in {@link ResourceRegistry}.
 *
 * <p>Factory methods such as {@link #of(Key, AssetSource)} set {@code generateItemModel = true} by default so flat item and
 * model JSON files are generated automatically for UI images, cursors, and flat model parts, whereas
 * {@link #raw(Key, AssetSource)} sets {@code generateItemModel = false} to skip JSON generation.</p>
 *
 * <p>{@link ResourceRegistry}에 등록되는 PNG 텍스처의 불변 서술자입니다.
 * {@link #of(Key, AssetSource)} 계열 팩토리는 기본값으로 {@code generateItemModel = true}를 설정하여 UI 이미지·커서·평면 모델용
 * 아이템/모델 JSON을 자동 생성하며, {@link #raw(Key, AssetSource)}는 {@code generateItemModel = false}로 JSON 생성을 건너뜁니다.</p>
 *
 * @param key               namespaced Adventure key identifying the texture (for example {@code myplugin:ui/icon}). / 텍스처를 식별하는 네임스페이스 포함 Adventure 키(예: {@code myplugin:ui/icon}).
 * @param source            lazy {@link AssetSource} supplying PNG bytes. / PNG 바이트를 제공하는 지연 {@link AssetSource}.
 * @param generateItemModel whether to generate flat Minecraft item and model JSON definitions alongside the texture. / 텍스처와 함께 평면 마인크래프트 아이템 및 모델 JSON 정의를 생성할지 여부.
 */
public record TextureAsset(
        @NotNull Key key,
        @NotNull AssetSource source,
        boolean generateItemModel
) {
    /**
     * Validates that {@code key} and {@code source} are non-null.
     *
     * <p>{@code key}와 {@code source}가 null이 아닌지 검증합니다.</p>
     *
     * @param key               namespaced texture key. / 네임스페이스 포함 텍스처 키.
     * @param source            texture byte source. / 텍스처 바이트 소스.
     * @param generateItemModel whether to generate flat item and model JSON definitions. / 평면 아이템 및 모델 JSON 정의 생성 여부.
     */
    public TextureAsset {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(source, "source");
    }

    /**
     * Creates a texture asset with {@code generateItemModel = true} backed by the given {@link AssetSource}.
     *
     * <p>지정된 {@link AssetSource}를 사용하며 {@code generateItemModel = true}가 설정된 텍스처 에셋을 생성합니다.</p>
     *
     * @param key    namespaced texture key. / 네임스페이스 포함 텍스처 키.
     * @param source texture byte source. / 텍스처 바이트 소스.
     * @return texture asset with automatic item/model JSON generation enabled. / 자동 아이템/모델 JSON 생성이 활성화된 텍스처 에셋.
     */
    public static @NotNull TextureAsset of(@NotNull Key key, @NotNull AssetSource source) {
        return new TextureAsset(key, source, true);
    }

    /**
     * Creates a texture asset with explicit control over item/model JSON generation.
     *
     * <p>아이템/모델 JSON 생성 여부를 직접 지정하여 텍스처 에셋을 생성합니다.</p>
     *
     * @param key               namespaced texture key. / 네임스페이스 포함 텍스처 키.
     * @param source            texture byte source. / 텍스처 바이트 소스.
     * @param generateItemModel {@code true} to generate flat item and model JSON definitions, {@code false} to emit only the PNG. / 평면 아이템 및 모델 JSON을 생성하려면 {@code true}, PNG만 포함하려면 {@code false}.
     * @return configured texture asset. / 구성된 텍스처 에셋.
     */
    public static @NotNull TextureAsset of(@NotNull Key key, @NotNull AssetSource source, boolean generateItemModel) {
        return new TextureAsset(key, source, generateItemModel);
    }

    /**
     * Creates a texture asset with {@code generateItemModel = true} read from a filesystem {@link Path}.
     *
     * <p>파일 시스템 {@link Path}에서 읽어오며 {@code generateItemModel = true}가 설정된 텍스처 에셋을 생성합니다.</p>
     *
     * @param key       namespaced texture key. / 네임스페이스 포함 텍스처 키.
     * @param imagePath path to the PNG file. / PNG 파일 경로.
     * @return file-backed texture asset. / 파일 기반 텍스처 에셋.
     */
    public static @NotNull TextureAsset of(@NotNull Key key, @NotNull Path imagePath) {
        return new TextureAsset(key, AssetSource.ofPath(imagePath), true);
    }

    /**
     * Creates a texture asset with {@code generateItemModel = true} from raw PNG bytes.
     *
     * <p>원시 PNG 바이트 배열로부터 {@code generateItemModel = true}가 설정된 텍스처 에셋을 생성합니다.</p>
     *
     * @param key      namespaced texture key. / 네임스페이스 포함 텍스처 키.
     * @param pngBytes raw PNG-encoded byte array. / PNG로 인코딩된 원시 바이트 배열.
     * @return byte-backed texture asset. / 바이트 기반 텍스처 에셋.
     */
    public static @NotNull TextureAsset ofBytes(@NotNull Key key, byte @NotNull [] pngBytes) {
        return new TextureAsset(key, AssetSource.ofBytes(pngBytes), true);
    }

    /**
     * Creates a texture asset with {@code generateItemModel = true} by encoding a {@link BufferedImage} as PNG.
     *
     * <p>{@link BufferedImage}를 PNG로 인코딩하여 {@code generateItemModel = true}가 설정된 텍스처 에셋을 생성합니다.</p>
     *
     * @param key   namespaced texture key. / 네임스페이스 포함 텍스처 키.
     * @param image in-memory image to encode as PNG. / PNG로 인코딩할 메모리 내 이미지.
     * @return image-backed texture asset. / 이미지 기반 텍스처 에셋.
     */
    public static @NotNull TextureAsset ofImage(@NotNull Key key, @NotNull BufferedImage image) {
        return new TextureAsset(key, AssetSource.ofImage(image), true);
    }

    /**
     * Creates a texture asset with {@code generateItemModel = true} loaded from a plugin classpath resource.
     *
     * <p>플러그인 클래스패스 리소스에서 로드하며 {@code generateItemModel = true}가 설정된 텍스처 에셋을 생성합니다.</p>
     *
     * @param key          namespaced texture key. / 네임스페이스 포함 텍스처 키.
     * @param classLoader  class loader containing the resource. / 리소스를 포함한 클래스 로더.
     * @param resourcePath classpath path to the PNG resource. / PNG 리소스의 클래스패스 경로.
     * @return classpath-backed texture asset. / 클래스패스 기반 텍스처 에셋.
     */
    public static @NotNull TextureAsset ofResource(
            @NotNull Key key,
            @NotNull ClassLoader classLoader,
            @NotNull String resourcePath
    ) {
        return new TextureAsset(key, AssetSource.ofResource(classLoader, resourcePath), true);
    }

    /**
     * Creates a raw texture asset with {@code generateItemModel = false}, skipping item and model JSON generation.
     *
     * <p>{@code generateItemModel = false}로 설정되어 아이템 및 모델 JSON 생성을 건너뛰는 원시 텍스처 에셋을 생성합니다.</p>
     *
     * @param key    namespaced texture key. / 네임스페이스 포함 텍스처 키.
     * @param source texture byte source. / 텍스처 바이트 소스.
     * @return raw texture asset without generated item/model JSON. / 아이템/모델 JSON을 생성하지 않는 원시 텍스처 에셋.
     */
    public static @NotNull TextureAsset raw(@NotNull Key key, @NotNull AssetSource source) {
        return new TextureAsset(key, source, false);
    }

    /**
     * Creates a raw texture asset from a filesystem {@link Path} with {@code generateItemModel = false}, skipping item and model JSON generation.
     *
     * <p>파일 시스템 {@link Path}에서 로드하며 {@code generateItemModel = false}로 설정되어 아이템 및 모델 JSON 생성을 건너뛰는 원시 텍스처 에셋을 생성합니다.</p>
     *
     * @param key       namespaced texture key. / 네임스페이스 포함 텍스처 키.
     * @param imagePath path to the PNG file. / PNG 파일 경로.
     * @return raw file-backed texture asset without generated item/model JSON. / 아이템/모델 JSON을 생성하지 않는 파일 기반 원시 텍스처 에셋.
     */
    public static @NotNull TextureAsset raw(@NotNull Key key, @NotNull Path imagePath) {
        return new TextureAsset(key, AssetSource.ofPath(imagePath), false);
    }
}
