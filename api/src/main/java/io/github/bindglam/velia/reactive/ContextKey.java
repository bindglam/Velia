package io.github.bindglam.velia.reactive;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Typed key used to look up and provide contextual values down a UI component tree.
 *
 * <p>UI 컴포넌트 트리 하위로 컨텍스트 값을 제공하고 조회하기 위한 타입 지정 키입니다.</p>
 *
 * @param <T> type of the value associated with this key. / 이 키와 연결된 값의 타입.
 */
public final class ContextKey<T> {
    private final String name;
    private final @Nullable T defaultValue;

    private ContextKey(@NotNull String name, @Nullable T defaultValue) {
        this.name = Objects.requireNonNull(name, "name");
        this.defaultValue = defaultValue;
    }

    /**
     * Creates a context key with the given name and a {@code null} default value.
     *
     * <p>지정된 이름과 {@code null} 기본값을 가진 컨텍스트 키를 생성합니다.</p>
     *
     * @param <T>  value type associated with the key. / 키와 연결된 값 타입.
     * @param name non-null descriptive key name. / null이 아닌 설명용 키 이름.
     * @return a new context key instance. / 새 컨텍스트 키 인스턴스.
     */
    public static <T> @NotNull ContextKey<T> of(@NotNull String name) {
        return new ContextKey<>(name, null);
    }

    /**
     * Creates a context key with the given name and fallback default value.
     *
     * <p>지정된 이름과 대체 기본값을 가진 컨텍스트 키를 생성합니다.</p>
     *
     * @param <T>          value type associated with the key. / 키와 연결된 값 타입.
     * @param name         non-null descriptive key name. / null이 아닌 설명용 키 이름.
     * @param defaultValue fallback value when no provider is present in scope. / 스코프에 제공자가 없을 때 사용할 기본값.
     * @return a new context key instance. / 새 컨텍스트 키 인스턴스.
     */
    public static <T> @NotNull ContextKey<T> of(@NotNull String name, @Nullable T defaultValue) {
        return new ContextKey<>(name, defaultValue);
    }

    /**
     * Returns the descriptive name of this context key.
     *
     * <p>이 컨텍스트 키의 설명용 이름을 반환합니다.</p>
     *
     * @return key name. / 키 이름.
     */
    public @NotNull String name() {
        return name;
    }

    /**
     * Returns the default value used when no enclosing context provider supplies one.
     *
     * <p>상위 컨텍스트 제공자가 값을 공급하지 않을 때 사용할 기본값을 반환합니다.</p>
     *
     * @return default value, or {@code null} if none was configured. / 기본값(설정되지 않은 경우 {@code null}).
     */
    public @Nullable T defaultValue() {
        return defaultValue;
    }

    /**
     * Returns a string representation containing the key name.
     *
     * <p>키 이름을 포함한 문자열 표현을 반환합니다.</p>
     *
     * @return formatted key representation. / 형식화된 키 문자열.
     */
    @Override
    public String toString() {
        return "ContextKey(" + name + ")";
    }
}
