package io.github.bindglam.velia.ui;

import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.style.Modifier;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Visual element that renders a Bukkit {@link ItemStack} icon with an optional color tint.
 * Defensive clones of {@code item} are stored on construction and returned by {@link #item()}.
 *
 * <p>선택적 색상 틴트와 함께 Bukkit {@link ItemStack} 아이콘을 렌더링하는 시각적 요소입니다.
 * 생성 시 {@code item}의 방어적 복사본을 저장하며 {@link #item()} 호출 시 복사본을 반환합니다.</p>
 *
 * @param key the optional reconciliation key. / 선택적 재조정 키.
 * @param modifier the styling and layout modifier applied to this icon. / 이 아이콘에 적용되는 스타일 및 레이아웃 수정자.
 * @param item the item stack rendered as an icon. / 아이콘으로 렌더링할 아이템 스택.
 * @param tint optional color tint, or {@code null} for no tint. / 선택적 색상 틴트. 틴트를 적용하지 않을 경우 {@code null}.
 */
public record ItemIcon(
        @Nullable String key,
        @NotNull Modifier modifier,
        @NotNull ItemStack item,
        @Nullable Rgba tint
) implements Element {
    /**
     * Validates required fields and stores a defensive clone of {@code item}.
     *
     * <p>필수 필드를 검증하고 {@code item}의 방어적 복사본을 저장합니다.</p>
     *
     * @param key the optional reconciliation key. / 선택적 재조정 키.
     * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
     * @param item the item stack to clone and render. / 복제하여 렌더링할 아이템 스택.
     * @param tint optional tint color. / 선택적 틴트 색상.
     */
    public ItemIcon {
        Objects.requireNonNull(modifier, "modifier");
        Objects.requireNonNull(item, "item");
        item = item.clone();
    }

    /**
     * Returns a defensive clone of the underlying {@link ItemStack}.
     *
     * <p>내부 {@link ItemStack}의 방어적 복사본을 반환합니다.</p>
     *
     * @return a cloned {@link ItemStack}. / 복제된 {@link ItemStack}.
     */
    @Override
    public @NotNull ItemStack item() {
        return item.clone();
    }

    /**
     * Creates an {@link ItemIcon} displaying {@code item} with no tint and an empty modifier.
     *
     * <p>틴트와 수정자 없이 {@code item}을 표시하는 {@link ItemIcon}을 생성합니다.</p>
     *
     * @param item the item stack to display. / 표시할 아이템 스택.
     * @return a new {@link ItemIcon}. / 새 {@link ItemIcon}.
     */
    public static @NotNull ItemIcon of(@NotNull ItemStack item) {
        return new ItemIcon(null, Modifier.empty(), item, null);
    }

    /**
     * Creates a new {@link Builder} initialized with the given {@code item}.
     *
     * <p>지정된 {@code item}으로 초기화된 새 {@link Builder}를 생성합니다.</p>
     *
     * @param item the item stack to display. / 표시할 아이템 스택.
     * @return a new {@link Builder}. / 새 {@link Builder}.
     */
    public static @NotNull Builder builder(@NotNull ItemStack item) {
        return new Builder(item);
    }

    /**
     * Returns a copy of this item icon with the specified reconciliation key.
     *
     * <p>지정된 재조정 키가 적용된 이 아이템 아이콘의 복사본을 반환합니다.</p>
     *
     * @param key the new reconciliation key, or {@code null}. / 새 재조정 키 또는 {@code null}.
     * @return a new {@link ItemIcon} with the updated key. / 키가 업데이트된 새 {@link ItemIcon}.
     */
    public @NotNull ItemIcon key(@Nullable String key) {
        return new ItemIcon(key, modifier, item, tint);
    }

    /**
     * Returns a copy of this item icon with the specified modifier.
     *
     * <p>지정된 수정자가 적용된 이 아이템 아이콘의 복사본을 반환합니다.</p>
     *
     * @param modifier the new modifier. / 새 수정자.
     * @return a new {@link ItemIcon} with the updated modifier. / 수정자가 업데이트된 새 {@link ItemIcon}.
     */
    public @NotNull ItemIcon modifier(@NotNull Modifier modifier) {
        return new ItemIcon(key, modifier, item, tint);
    }

    /**
     * Fluent builder for constructing {@link ItemIcon} instances.
     * Defaults: {@code modifier = Modifier.empty()}, {@code tint = null}.
     *
     * <p>{@link ItemIcon} 인스턴스를 생성하기 위한 빌더입니다.
     * 기본값: {@code modifier = Modifier.empty()}, {@code tint = null}.</p>
     */
    public static final class Builder {
        private @Nullable String key;
        private Modifier modifier = Modifier.empty();
        private ItemStack item;
        private @Nullable Rgba tint;

        private Builder(@NotNull ItemStack item) {
            this.item = Objects.requireNonNull(item, "item").clone();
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
         * Sets the modifier applied to the item icon.
         *
         * <p>아이템 아이콘에 적용할 수정자를 설정합니다.</p>
         *
         * @param modifier the styling and layout modifier. / 스타일 및 레이아웃 수정자.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder modifier(@NotNull Modifier modifier) { this.modifier = modifier; return this; }

        /**
         * Replaces the displayed item stack with a defensive clone of {@code item}.
         *
         * <p>표시할 아이템 스택을 {@code item}의 방어적 복사본으로 교체합니다.</p>
         *
         * @param item the item stack to display. / 표시할 아이템 스택.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder item(@NotNull ItemStack item) { this.item = Objects.requireNonNull(item, "item").clone(); return this; }

        /**
         * Sets an optional color tint applied to the item icon.
         *
         * <p>아이템 아이콘에 적용할 선택적 색상 틴트를 설정합니다.</p>
         *
         * @param tint the tint color, or {@code null} for no tint. / 틴트 색상. 틴트 없음은 {@code null}.
         * @return this builder. / 이 빌더.
         */
        public @NotNull Builder tint(@Nullable Rgba tint) { this.tint = tint; return this; }

        /**
         * Builds an immutable {@link ItemIcon} instance from the configured values.
         *
         * <p>설정된 값으로 불변 {@link ItemIcon} 인스턴스를 생성합니다.</p>
         *
         * @return the constructed {@link ItemIcon}. / 생성된 {@link ItemIcon}.
         */
        public @NotNull ItemIcon build() {
            return new ItemIcon(key, modifier, item, tint);
        }
    }
}
