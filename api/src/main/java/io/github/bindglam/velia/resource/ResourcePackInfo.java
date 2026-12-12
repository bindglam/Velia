package io.github.bindglam.velia.resource;

import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable metadata snapshot describing a built Velia resource pack archive.
 *
 * <p>빌드된 Velia 리소스 팩 ZIP 아카이브의 메타데이터를 담는 불변 스냅샷입니다.</p>
 *
 * @param zipPath    filesystem path of the generated pack ZIP file. / 생성된 팩 ZIP 파일의 파일 시스템 경로.
 * @param sha1Hex    hexadecimal SHA-1 digest of the generated ZIP archive. / 생성된 ZIP 아카이브의 16진수 SHA-1 해시 문자열.
 * @param entryCount number of ZIP entries written into the archive (must be {@code >= 0}). / 아카이브에 기록된 ZIP 엔트리 수({@code >= 0}이어야 함).
 * @param builtAt    timestamp when the pack build completed. / 팩 빌드가 완료된 시각.
 */
public record ResourcePackInfo(
        @NotNull Path zipPath,
        @NotNull String sha1Hex,
        int entryCount,
        @NotNull Instant builtAt
) {
    /**
     * Validates non-null metadata fields and ensures {@code entryCount >= 0}.
     *
     * <p>null이 아닌 메타데이터 필드와 {@code entryCount >= 0} 조건을 검증합니다.</p>
     *
     * @param zipPath    filesystem path of the generated pack ZIP file. / 생성된 팩 ZIP 파일의 파일 시스템 경로.
     * @param sha1Hex    hexadecimal SHA-1 digest of the generated ZIP archive. / 생성된 ZIP 아카이브의 16진수 SHA-1 해시 문자열.
     * @param entryCount number of ZIP entries written into the archive. / 아카이브에 기록된 ZIP 엔트리 수.
     * @param builtAt    timestamp when the pack build completed. / 팩 빌드가 완료된 시각.
     */
    public ResourcePackInfo {
        Objects.requireNonNull(zipPath, "zipPath");
        Objects.requireNonNull(sha1Hex, "sha1Hex");
        Objects.requireNonNull(builtAt, "builtAt");
        if (entryCount < 0) {
            throw new IllegalArgumentException("entryCount must be >= 0: " + entryCount);
        }
    }
}
