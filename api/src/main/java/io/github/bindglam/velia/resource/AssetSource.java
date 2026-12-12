package io.github.bindglam.velia.resource;

import org.jetbrains.annotations.NotNull;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Lazy byte-reading supplier for raw texture asset data packaged into the generated Velia resource pack.
 *
 * <p>생성되는 Velia 리소스 팩에 패키징할 원시 텍스처 에셋 바이트 데이터를 지연 방식으로 읽어오는 공급자입니다.</p>
 */
@FunctionalInterface
public interface AssetSource {

    /**
     * Reads and returns the raw bytes of this asset.
     *
     * <p>이 에셋의 원시 바이트 배열을 읽어 반환합니다.</p>
     *
     * @return non-null asset byte array. / null이 아닌 에셋 바이트 배열.
     * @throws IOException if reading the asset bytes fails. / 에셋 바이트를 읽는 데 실패한 경우.
     */
    byte @NotNull [] readBytes() throws IOException;

    /**
     * Creates an {@link AssetSource} backed by defensive clones of the provided byte array.
     *
     * <p>전달된 바이트 배열의 방어적 복사본을 기반으로 하는 {@link AssetSource}를 생성합니다.</p>
     *
     * @param bytes source asset bytes. / 원본 에셋 바이트 배열.
     * @return byte-backed asset source. / 바이트 기반 에셋 소스.
     */
    static @NotNull AssetSource ofBytes(byte @NotNull [] bytes) {
        Objects.requireNonNull(bytes, "bytes");
        byte[] copy = bytes.clone();
        return copy::clone;
    }

    /**
     * Creates an {@link AssetSource} that reads bytes from a filesystem {@link Path} on each {@link #readBytes()} call.
     *
     * <p>{@link #readBytes()} 호출 시마다 파일 시스템 {@link Path}에서 바이트를 읽는 {@link AssetSource}를 생성합니다.</p>
     *
     * @param path path to the asset file. / 에셋 파일 경로.
     * @return file-backed asset source. / 파일 기반 에셋 소스.
     */
    static @NotNull AssetSource ofPath(@NotNull Path path) {
        Objects.requireNonNull(path, "path");
        return () -> Files.readAllBytes(path);
    }

    /**
     * Creates an {@link AssetSource} that loads a classpath resource through the given {@link ClassLoader}.
     *
     * <p>지정된 {@link ClassLoader}를 통해 클래스패스 리소스를 읽어오는 {@link AssetSource}를 생성합니다.</p>
     *
     * @param classLoader  class loader used to locate the resource. / 리소스를 조회할 클래스 로더.
     * @param resourcePath classpath resource path (leading {@code /} is stripped). / 클래스패스 리소스 경로(선행 {@code /}는 제거됨).
     * @return classpath-backed asset source. / 클래스패스 기반 에셋 소스.
     * @throws IllegalArgumentException if {@code resourcePath} is blank after normalization. / 정규화 후 {@code resourcePath}가 비어 있는 경우.
     */
    static @NotNull AssetSource ofResource(@NotNull ClassLoader classLoader, @NotNull String resourcePath) {
        Objects.requireNonNull(classLoader, "classLoader");
        Objects.requireNonNull(resourcePath, "resourcePath");
        String normalized = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("resourcePath must not be blank");
        }
        return () -> {
            try (InputStream stream = classLoader.getResourceAsStream(normalized)) {
                if (stream == null) {
                    throw new IOException("Classpath resource not found: " + normalized);
                }
                return stream.readAllBytes();
            }
        };
    }

    /**
     * Encodes an in-memory {@link BufferedImage} as PNG bytes and returns an immutable {@link AssetSource}.
     *
     * <p>메모리 내 {@link BufferedImage}를 PNG 바이트로 인코딩하여 불변 {@link AssetSource}를 반환합니다.</p>
     *
     * @param image source image to encode as PNG. / PNG로 인코딩할 원본 이미지.
     * @return PNG-encoded asset source. / PNG로 인코딩된 에셋 소스.
     * @throws IllegalStateException if no PNG writer is available or encoding fails. / PNG 라이터가 없거나 인코딩에 실패한 경우.
     */
    static @NotNull AssetSource ofImage(@NotNull BufferedImage image) {
        Objects.requireNonNull(image, "image");
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            if (!ImageIO.write(image, "png", baos)) {
                throw new IllegalStateException("No PNG ImageIO writer available");
            }
            return ofBytes(baos.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to encode image as PNG", e);
        }
    }
}
