package io.github.bindglam.velia.render;

import io.github.bindglam.velia.geometry.Rect;
import io.github.bindglam.velia.geometry.Rgba;
import io.github.bindglam.velia.geometry.Transform2D;
import io.github.bindglam.velia.geometry.Transform3D;
import io.github.bindglam.velia.geometry.Vec2;
import io.github.bindglam.velia.style.Border;
import io.github.bindglam.velia.style.CornerRadius;
import io.github.bindglam.velia.style.OutlineStyle;
import io.github.bindglam.velia.style.Shadow;
import io.github.bindglam.velia.style.TextAlign;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Sealed hierarchy of screen-space orthographic UI primitives emitted inside a {@link RenderFrame}.
 *
 * <p>Permitted primitive types are {@link Backdrop}, {@link ClipPush}, {@link ClipPop},
 * {@link RoundedRect}, {@link Text}, {@link Item}, {@link Texture}, {@link Model3DPart},
 * {@link Line}, {@link Dot}, and {@link Cursor}.</p>
 *
 * <p>{@link RenderFrame} 내부에서 출력되는 화면 공간 직교(ortho) UI 프리미티브의 봉인 계층입니다.</p>
 *
 * <p>허용된 프리미티브 타입은 {@link Backdrop}, {@link ClipPush}, {@link ClipPop},
 * {@link RoundedRect}, {@link Text}, {@link Item}, {@link Texture}, {@link Model3DPart},
 * {@link Line}, {@link Dot}, {@link Cursor}입니다.</p>
 */
public sealed interface RenderPrimitive permits
        RenderPrimitive.Backdrop,
        RenderPrimitive.ClipPush,
        RenderPrimitive.ClipPop,
        RenderPrimitive.RoundedRect,
        RenderPrimitive.Text,
        RenderPrimitive.Item,
        RenderPrimitive.Texture,
        RenderPrimitive.Model3DPart,
        RenderPrimitive.Line,
        RenderPrimitive.Dot,
        RenderPrimitive.Cursor {

    /**
     * Full-screen backdrop blur, vignette, and tint effect behind the UI frame.
     *
     * <p>UI 프레임 뒤쪽 배경에 적용되는 전체 화면 블러, 비네트 및 틴트 효과입니다.</p>
     *
     * @param blurRadius blur intensity radius. / 블러 강도 반경.
     * @param vignetteStrength vignette darkening strength. / 비네트 어둡기 강도.
     * @param tint tint color overlaid on the backdrop. / 배경 위에 덮어씌우는 틴트 색상.
     * @param progress normalized backdrop transition progress in {@code [0, 1]}. / {@code [0, 1]} 범위의 정규화된 배경 전환 진행률.
     */
    record Backdrop(
            float blurRadius,
            float vignetteStrength,
            @NotNull Rgba tint,
            float progress
    ) implements RenderPrimitive {
        /**
         * Validates that {@code tint} is non-null.
         *
         * <p>{@code tint}가 {@code null}이 아닌지 검증합니다.</p>
         *
         * @throws NullPointerException if {@code tint} is {@code null}. / {@code tint}가 {@code null}인 경우.
         */
        public Backdrop {
            Objects.requireNonNull(tint, "tint");
        }
    }

    /**
     * Pushes a rectangular scissor/clip region onto the backend clip stack.
     *
     * <p>백엔드 클립 스택에 사각형 클리핑 영역을 푸시합니다.</p>
     *
     * @param bounds screen-space clip rectangle. / 화면 공간 클리핑 사각형.
     * @param radius corner radii associated with the clipped container. / 클리핑 컨테이너에 연결된 모서리 반경.
     */
    record ClipPush(@NotNull Rect bounds, @NotNull CornerRadius radius) implements RenderPrimitive {
        /**
         * Validates that {@code bounds} and {@code radius} are non-null.
         *
         * <p>{@code bounds}와 {@code radius}가 {@code null}이 아닌지 검증합니다.</p>
         *
         * @throws NullPointerException if {@code bounds} or {@code radius} is {@code null}. / {@code bounds} 또는 {@code radius}가 {@code null}인 경우.
         */
        public ClipPush {
            Objects.requireNonNull(bounds, "bounds");
            Objects.requireNonNull(radius, "radius");
        }
    }

    /**
     * Pops the most recently pushed clip region from the backend clip stack.
     *
     * <p>백엔드 클립 스택에서 가장 최근에 푸시된 클리핑 영역을 팝합니다.</p>
     */
    record ClipPop() implements RenderPrimitive {
        /**
         * Shared singleton {@link ClipPop} primitive instance.
         *
         * <p>공유 싱글톤 {@link ClipPop} 프리미티브 인스턴스입니다.</p>
         */
        public static final ClipPop INSTANCE = new ClipPop();
    }

    /**
     * Screen-space SDF rounded rectangle with fill, border, shadow, and 2D transform.
     *
     * <p>채우기, 테두리, 그림자 및 2D 변환을 가지는 화면 공간 SDF 둥근 사각형입니다.</p>
     *
     * @param nodeId stable UI node identifier. / 안정적인 UI 노드 식별자.
     * @param bounds screen-space layout bounds. / 화면 공간 레이아웃 경계.
     * @param radius per-corner rounding radii. / 각 모서리의 둥글기 반경.
     * @param fillColor interior fill color. / 내부 채우기 색상.
     * @param border stroke border specification. / 테두리 외곽선 명세.
     * @param shadow drop/glow shadow specification. / 그림자 및 글로우 명세.
     * @param opacity effective opacity multiplier. / 유효 불투명도 배율.
     * @param transform 2D visual transform applied around the node. / 노드에 적용된 2D 시각 변환.
     * @param zOrder screen-space draw depth order. / 화면 공간 그리기 깊이 순서.
     */
    record RoundedRect(
            @NotNull String nodeId,
            @NotNull Rect bounds,
            @NotNull CornerRadius radius,
            @NotNull Rgba fillColor,
            @NotNull Border border,
            @NotNull Shadow shadow,
            float opacity,
            @NotNull Transform2D transform,
            int zOrder
    ) implements RenderPrimitive {
        /**
         * Validates that all object components are non-null.
         *
         * <p>모든 객체 구성 요소가 {@code null}이 아닌지 검증합니다.</p>
         *
         * @throws NullPointerException if any required component is {@code null}. / 필수 구성 요소 중 하나라도 {@code null}인 경우.
         */
        public RoundedRect {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(bounds, "bounds");
            Objects.requireNonNull(radius, "radius");
            Objects.requireNonNull(fillColor, "fillColor");
            Objects.requireNonNull(border, "border");
            Objects.requireNonNull(shadow, "shadow");
            Objects.requireNonNull(transform, "transform");
        }
    }

    /**
     * Screen-space Adventure {@code Component} text primitive.
     *
     * <p>화면 공간 Adventure {@code Component} 텍스트 프리미티브입니다.</p>
     *
     * @param nodeId stable UI node identifier. / 안정적인 UI 노드 식별자.
     * @param bounds screen-space text box bounds. / 화면 공간 텍스트 영역 경계.
     * @param content Adventure text component to render. / 렌더링할 Adventure 텍스트 컴포넌트.
     * @param fontSize logical font scale size. / 논리 글꼴 크기 배율.
     * @param lineHeight line spacing multiplier. / 줄 간격 배율.
     * @param color base text color. / 기본 텍스트 색상.
     * @param align horizontal text alignment within {@code bounds}. / {@code bounds} 내부의 수평 텍스트 정렬.
     * @param opacity effective opacity multiplier. / 유효 불투명도 배율.
     * @param zOrder screen-space draw depth order. / 화면 공간 그리기 깊이 순서.
     */
    record Text(
            @NotNull String nodeId,
            @NotNull Rect bounds,
            @NotNull net.kyori.adventure.text.Component content,
            float fontSize,
            float lineHeight,
            @NotNull Rgba color,
            @NotNull TextAlign align,
            float opacity,
            int zOrder
    ) implements RenderPrimitive {
        /**
         * Validates that all object components are non-null.
         *
         * <p>모든 객체 구성 요소가 {@code null}이 아닌지 검증합니다.</p>
         *
         * @throws NullPointerException if any required component is {@code null}. / 필수 구성 요소 중 하나라도 {@code null}인 경우.
         */
        public Text {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(bounds, "bounds");
            Objects.requireNonNull(content, "content");
            Objects.requireNonNull(color, "color");
            Objects.requireNonNull(align, "align");
        }
    }

    /**
     * Screen-space Minecraft {@link ItemStack} icon primitive.
     *
     * <p>화면 공간 마인크래프트 {@link ItemStack} 아이콘 프리미티브입니다.</p>
     *
     * @param nodeId stable UI node identifier. / 안정적인 UI 노드 식별자.
     * @param bounds screen-space item slot bounds. / 화면 공간 아이템 슬롯 경계.
     * @param item item stack to display (defensively cloned). / 표시할 아이템 스택(방어적으로 복제됨).
     * @param tint optional multiplicative tint color. / 선택적 승산 틴트 색상.
     * @param opacity effective opacity multiplier. / 유효 불투명도 배율.
     * @param zOrder screen-space draw depth order. / 화면 공간 그리기 깊이 순서.
     */
    record Item(
            @NotNull String nodeId,
            @NotNull Rect bounds,
            @NotNull ItemStack item,
            @Nullable Rgba tint,
            float opacity,
            int zOrder
    ) implements RenderPrimitive {
        /**
         * Validates required components and defensively clones {@code item}.
         *
         * <p>필수 구성 요소를 검증하고 {@code item}을 방어적으로 복제합니다.</p>
         *
         * @throws NullPointerException if {@code nodeId}, {@code bounds}, or {@code item} is {@code null}. / {@code nodeId}, {@code bounds}, {@code item} 중 하나라도 {@code null}인 경우.
         */
        public Item {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(bounds, "bounds");
            Objects.requireNonNull(item, "item");
            item = item.clone();
        }

        /**
         * Returns a defensive copy of the item stack.
         *
         * <p>아이템 스택의 방어적 복사본을 반환합니다.</p>
         *
         * @return a cloned {@link ItemStack}. / 복제된 {@link ItemStack}.
         */
        @Override
        public @NotNull ItemStack item() {
            return item.clone();
        }
    }

    /**
     * Screen-space textured quad primitive backed by a registered {@link Key} texture/item model.
     *
     * <p>등록된 {@link Key} 텍스처/아이템 모델을 기반으로 하는 화면 공간 텍스처 사각형 프리미티브입니다.</p>
     *
     * @param nodeId stable UI node identifier. / 안정적인 UI 노드 식별자.
     * @param bounds screen-space destination bounds. / 화면 공간 대상 경계.
     * @param texture namespaced texture or model key. / 네임스페이스가 지정된 텍스처 또는 모델 키.
     * @param uv normalized UV sub-rectangle. / 정규화된 UV 하위 사각형.
     * @param tint optional multiplicative tint color. / 선택적 승산 틴트 색상.
     * @param opacity effective opacity multiplier. / 유효 불투명도 배율.
     * @param zOrder screen-space draw depth order. / 화면 공간 그리기 깊이 순서.
     */
    record Texture(
            @NotNull String nodeId,
            @NotNull Rect bounds,
            @NotNull Key texture,
            @NotNull Rect uv,
            @Nullable Rgba tint,
            float opacity,
            int zOrder
    ) implements RenderPrimitive {
        /**
         * Validates that all required object components are non-null.
         *
         * <p>모든 필수 객체 구성 요소가 {@code null}이 아닌지 검증합니다.</p>
         *
         * @throws NullPointerException if {@code nodeId}, {@code bounds}, {@code texture}, or {@code uv} is {@code null}. / {@code nodeId}, {@code bounds}, {@code texture}, {@code uv} 중 하나라도 {@code null}인 경우.
         */
        public Texture {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(bounds, "bounds");
            Objects.requireNonNull(texture, "texture");
            Objects.requireNonNull(uv, "uv");
        }
    }

    /**
     * Screen-space viewport-projected 3D model part with transform and optional outline.
     *
     * <p>변환 및 선택적 외곽선과 함께 화면 공간 뷰포트에 투영되는 3D 모델 파트 프리미티브입니다.</p>
     *
     * @param nodeId stable UI node identifier. / 안정적인 UI 노드 식별자.
     * @param partId part identifier within the 3D model element. / 3D 모델 요소 내의 파트 식별자.
     * @param viewportBounds screen-space bounds of the hosting 3D viewport. / 호스팅 3D 뷰포트의 화면 공간 경계.
     * @param item optional item stack rendered as the part (defensively cloned). / 파트로 렌더링할 선택적 아이템 스택(방어적으로 복제됨).
     * @param modelKey optional custom model key when rendering without an item stack. / 아이템 스택 없이 렌더링할 때 사용하는 선택적 커스텀 모델 키.
     * @param transform 3D local-to-viewport transform. / 3D 로컬-뷰포트 변환.
     * @param outline outline highlight style for the part. / 파트에 적용할 외곽선 강조 스타일.
     * @param zOrder screen-space draw depth order. / 화면 공간 그리기 깊이 순서.
     */
    record Model3DPart(
            @NotNull String nodeId,
            @NotNull String partId,
            @NotNull Rect viewportBounds,
            @Nullable ItemStack item,
            @Nullable Key modelKey,
            @NotNull Transform3D transform,
            @NotNull OutlineStyle outline,
            int zOrder
    ) implements RenderPrimitive {
        /**
         * Validates required components and defensively clones {@code item} when non-null.
         *
         * <p>필수 구성 요소를 검증하고 {@code item}이 {@code null}이 아니면 방어적으로 복제합니다.</p>
         *
         * @throws NullPointerException if any required component is {@code null}. / 필수 구성 요소 중 하나라도 {@code null}인 경우.
         */
        public Model3DPart {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(partId, "partId");
            Objects.requireNonNull(viewportBounds, "viewportBounds");
            item = item != null ? item.clone() : null;
            Objects.requireNonNull(transform, "transform");
            Objects.requireNonNull(outline, "outline");
        }

        /**
         * Returns a defensive copy of the part's item stack, or {@code null} if unset.
         *
         * <p>파트의 아이템 스택에 대한 방어적 복사본을 반환하며, 설정되지 않았으면 {@code null}을 반환합니다.</p>
         *
         * @return a cloned {@link ItemStack}, or {@code null}. / 복제된 {@link ItemStack} 또는 {@code null}.
         */
        @Override
        public @Nullable ItemStack item() {
            return item != null ? item.clone() : null;
        }
    }

    /**
     * Screen-space line segment primitive, typically emitted by canvas/graph widgets.
     *
     * <p>주로 캔버스나 그래프 위젯에서 출력되는 화면 공간 선분 프리미티브입니다.</p>
     *
     * @param nodeId stable UI node identifier. / 안정적인 UI 노드 식별자.
     * @param from start endpoint in screen-space coordinates. / 화면 공간 좌표계의 시작 끝점.
     * @param to end endpoint in screen-space coordinates. / 화면 공간 좌표계의 끝점.
     * @param color line stroke color. / 선분 색상.
     * @param thickness line thickness in logical pixels. / 논리 픽셀 단위의 선 두께.
     * @param zOrder screen-space draw depth order. / 화면 공간 그리기 깊이 순서.
     */
    record Line(
            @NotNull String nodeId,
            @NotNull Vec2 from,
            @NotNull Vec2 to,
            @NotNull Rgba color,
            float thickness,
            int zOrder
    ) implements RenderPrimitive {
        /**
         * Validates that all object components are non-null.
         *
         * <p>모든 객체 구성 요소가 {@code null}이 아닌지 검증합니다.</p>
         *
         * @throws NullPointerException if any required component is {@code null}. / 필수 구성 요소 중 하나라도 {@code null}인 경우.
         */
        public Line {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(from, "from");
            Objects.requireNonNull(to, "to");
            Objects.requireNonNull(color, "color");
        }
    }

    /**
     * Screen-space circular dot primitive.
     *
     * <p>화면 공간 원형 점 프리미티브입니다.</p>
     *
     * @param nodeId stable UI node identifier. / 안정적인 UI 노드 식별자.
     * @param center center point in screen-space coordinates. / 화면 공간 좌표계의 중심점.
     * @param radius dot radius in logical pixels. / 논리 픽셀 단위의 점 반경.
     * @param color dot fill color. / 점 채우기 색상.
     * @param zOrder screen-space draw depth order. / 화면 공간 그리기 깊이 순서.
     */
    record Dot(
            @NotNull String nodeId,
            @NotNull Vec2 center,
            float radius,
            @NotNull Rgba color,
            int zOrder
    ) implements RenderPrimitive {
        /**
         * Validates that all object components are non-null.
         *
         * <p>모든 객체 구성 요소가 {@code null}이 아닌지 검증합니다.</p>
         *
         * @throws NullPointerException if any required component is {@code null}. / 필수 구성 요소 중 하나라도 {@code null}인 경우.
         */
        public Dot {
            Objects.requireNonNull(nodeId, "nodeId");
            Objects.requireNonNull(center, "center");
            Objects.requireNonNull(color, "color");
        }
    }

    /**
     * Screen-space software cursor primitive rendered on top of the UI frame.
     *
     * <p>UI 프레임 최상단에 렌더링되는 화면 공간 소프트웨어 커서 프리미티브입니다.</p>
     *
     * @param position cursor position in screen-space coordinates. / 화면 공간 좌표계의 커서 위치.
     * @param modelKey optional custom item model key for the cursor sprite. / 커서 스프라이트에 사용할 선택적 커스텀 아이템 모델 키.
     * @param size cursor render size in logical pixels. / 논리 픽셀 단위의 커서 렌더링 크기.
     * @param hotspot normalized or offset hotspot anchor within the cursor graphic. / 커서 그래픽 내부의 핫스팟 기준점.
     */
    record Cursor(
            @NotNull Vec2 position,
            @Nullable Key modelKey,
            float size,
            @NotNull Vec2 hotspot
    ) implements RenderPrimitive {
        /**
         * Validates that {@code position} and {@code hotspot} are non-null.
         *
         * <p>{@code position}과 {@code hotspot}이 {@code null}이 아닌지 검증합니다.</p>
         *
         * @throws NullPointerException if {@code position} or {@code hotspot} is {@code null}. / {@code position} 또는 {@code hotspot}이 {@code null}인 경우.
         */
        public Cursor {
            Objects.requireNonNull(position, "position");
            Objects.requireNonNull(hotspot, "hotspot");
        }
    }
}
