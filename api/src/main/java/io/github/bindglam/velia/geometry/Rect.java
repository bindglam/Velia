package io.github.bindglam.velia.geometry;

import org.jetbrains.annotations.NotNull;

/**
 * Immutable axis-aligned 2D rectangle defined by its top-left origin and non-negative dimensions.
 *
 * <p>좌상단 원점과 음수가 아닌 너비/높이로 정의되는 불변 축 정렬 2D 사각형 레코드입니다.</p>
 *
 * @param x Left X coordinate, which must be finite. / 좌측 X 좌표(유한해야 함).
 * @param y Top Y coordinate, which must be finite. / 상단 Y 좌표(유한해야 함).
 * @param width Rectangle width, which must be finite and {@code >= 0}. / 사각형 너비(유한하고 {@code >= 0}이어야 함).
 * @param height Rectangle height, which must be finite and {@code >= 0}. / 사각형 높이(유한하고 {@code >= 0}이어야 함).
 */
public record Rect(float x, float y, float width, float height) {
    /**
     * Empty rectangle at the origin with zero width and height.
     *
     * <p>원점에 위치하며 너비와 높이가 0인 빈 사각형 상수입니다.</p>
     */
    public static final Rect ZERO = new Rect(0f, 0f, 0f, 0f);

    /**
     * Validates that all rectangle components are finite and that width and height are non-negative.
     *
     * <p>사각형의 모든 구성 요소가 유한하며 너비와 높이가 음수가 아닌지 검증합니다.</p>
     *
     * @throws IllegalArgumentException if any component is not finite, or if {@code width < 0} or {@code height < 0}. / 구성 요소가 유한하지 않거나 너비 또는 높이가 음수인 경우.
     */
    public Rect {
        if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(width) || !Float.isFinite(height)) {
            throw new IllegalArgumentException("Rect components must be finite");
        }
        if (width < 0f || height < 0f) {
            throw new IllegalArgumentException("Rect width and height must be non-negative: (" + width + ", " + height + ")");
        }
    }

    /**
     * Creates a rectangle from origin coordinates and dimensions.
     *
     * <p>원점 좌표와 크기로 사각형을 생성합니다.</p>
     *
     * @param x Left X coordinate. / 좌측 X 좌표.
     * @param y Top Y coordinate. / 상단 Y 좌표.
     * @param width Rectangle width. / 사각형 너비.
     * @param height Rectangle height. / 사각형 높이.
     * @return New {@link Rect} instance. / 새로운 {@link Rect} 인스턴스.
     * @throws IllegalArgumentException if any component is invalid. / 유효하지 않은 구성 요소가 있는 경우.
     */
    public static @NotNull Rect of(float x, float y, float width, float height) {
        return new Rect(x, y, width, height);
    }

    /**
     * Creates a rectangle from edge bounds, clamping negative dimensions to {@code 0}.
     *
     * <p>경계 좌표로부터 사각형을 생성하며, 음수 크기는 {@code 0}으로 고정합니다.</p>
     *
     * @param left Left edge X coordinate. / 좌측 경계 X 좌표.
     * @param top Top edge Y coordinate. / 상단 경계 Y 좌표.
     * @param right Right edge X coordinate. / 우측 경계 X 좌표.
     * @param bottom Bottom edge Y coordinate. / 하단 경계 Y 좌표.
     * @return New {@link Rect} bounded by the specified coordinates. / 지정된 좌표로 경계가 정해진 새로운 {@link Rect}.
     * @throws IllegalArgumentException if any resulting component is not finite. / 결과 구성 요소 중 유한하지 않은 값이 있는 경우.
     */
    public static @NotNull Rect fromBounds(float left, float top, float right, float bottom) {
        return new Rect(left, top, Math.max(0f, right - left), Math.max(0f, bottom - top));
    }

    /**
     * Returns the right edge X coordinate ({@code x + width}).
     *
     * <p>우측 경계 X 좌표({@code x + width})를 반환합니다.</p>
     *
     * @return Right edge X coordinate. / 우측 경계 X 좌표.
     */
    public float right() {
        return x + width;
    }

    /**
     * Returns the bottom edge Y coordinate ({@code y + height}).
     *
     * <p>하단 경계 Y 좌표({@code y + height})를 반환합니다.</p>
     *
     * @return Bottom edge Y coordinate. / 하단 경계 Y 좌표.
     */
    public float bottom() {
        return y + height;
    }

    /**
     * Returns the center point of this rectangle.
     *
     * <p>이 사각형의 중심점을 반환합니다.</p>
     *
     * @return Center coordinates as a {@link Vec2}. / 중심 좌표를 나타내는 {@link Vec2}.
     */
    public @NotNull Vec2 center() {
        return new Vec2(x + width * 0.5f, y + height * 0.5f);
    }

    /**
     * Returns the dimensions of this rectangle.
     *
     * <p>이 사각형의 크기를 반환합니다.</p>
     *
     * @return Size as a {@link Size2D}. / 크기를 나타내는 {@link Size2D}.
     */
    public @NotNull Size2D size() {
        return new Size2D(width, height);
    }

    /**
     * Returns the top-left origin of this rectangle.
     *
     * <p>이 사각형의 좌상단 원점 좌표를 반환합니다.</p>
     *
     * @return Origin coordinates as a {@link Vec2}. / 원점 좌표를 나타내는 {@link Vec2}.
     */
    public @NotNull Vec2 position() {
        return new Vec2(x, y);
    }

    /**
     * Tests whether the given point lies within or on the inclusive boundary of this rectangle.
     *
     * <p>주어진 점이 이 사각형 내부 또는 경계(포함)에 있는지 확인합니다.</p>
     *
     * @param px Point X coordinate. / 점의 X 좌표.
     * @param py Point Y coordinate. / 점의 Y 좌표.
     * @return {@code true} if the point is inside or on the boundary. / 점이 내부 또는 경계 위에 있으면 {@code true}.
     */
    public boolean contains(float px, float py) {
        return px >= x && px <= right() && py >= y && py <= bottom();
    }

    /**
     * Tests whether the given point lies within or on the inclusive boundary of this rectangle.
     *
     * <p>주어진 점이 이 사각형 내부 또는 경계(포함)에 있는지 확인합니다.</p>
     *
     * @param point 2D point to test. / 검사할 2D 점.
     * @return {@code true} if the point is inside or on the boundary. / 점이 내부 또는 경계 위에 있으면 {@code true}.
     */
    public boolean contains(@NotNull Vec2 point) {
        return contains(point.x(), point.y());
    }

    /**
     * Computes the intersection between this rectangle and {@code other}, returning {@link #ZERO} when non-overlapping.
     *
     * <p>이 사각형과 {@code other}의 교차 영역을 계산하며, 겹치지 않으면 {@link #ZERO}를 반환합니다.</p>
     *
     * @param other Other rectangle to intersect with. / 교차 영역을 계산할 다른 사각형.
     * @return Overlapping {@link Rect}, or {@link #ZERO} if there is no positive-area overlap. / 겹치는 {@link Rect}, 양수 면적의 겹침이 없으면 {@link #ZERO}.
     */
    public @NotNull Rect intersect(@NotNull Rect other) {
        float left = Math.max(x, other.x);
        float top = Math.max(y, other.y);
        float right = Math.min(right(), other.right());
        float bottom = Math.min(bottom(), other.bottom());
        if (right <= left || bottom <= top) {
            return ZERO;
        }
        return new Rect(left, top, right - left, bottom - top);
    }

    /**
     * Returns a rectangle shrunk inward by {@code insets}, clamping resulting dimensions to {@code 0}.
     *
     * <p>{@code insets}만큼 안쪽으로 축소된 사각형을 반환하며, 결과 크기는 {@code 0} 미만으로 내려가지 않습니다.</p>
     *
     * @param insets Edge insets to subtract from this rectangle. / 이 사각형에서 뺄 가장자리 여백.
     * @return Inset {@link Rect}. / 여백이 적용된 {@link Rect}.
     */
    public @NotNull Rect inset(@NotNull Insets insets) {
        float nx = x + insets.left();
        float ny = y + insets.top();
        float nw = Math.max(0f, width - insets.horizontal());
        float nh = Math.max(0f, height - insets.vertical());
        return new Rect(nx, ny, nw, nh);
    }

    /**
     * Returns a copy of this rectangle translated by the given deltas without changing size.
     *
     * <p>크기는 유지한 채 지정된 이동량만큼 평행 이동한 사각형을 반환합니다.</p>
     *
     * @param dx Horizontal offset. / 수평 이동량.
     * @param dy Vertical offset. / 수직 이동량.
     * @return Translated {@link Rect}. / 이동된 {@link Rect}.
     */
    public @NotNull Rect translate(float dx, float dy) {
        return new Rect(x + dx, y + dy, width, height);
    }

    /**
     * Linearly interpolates position and size toward {@code target} by factor {@code t}, clamping dimensions to {@code 0}.
     *
     * <p>위치와 크기를 보간 계수 {@code t}만큼 {@code target} 방향으로 선형 보간하며, 크기는 {@code 0} 이상으로 유지합니다.</p>
     *
     * @param target Target rectangle. / 목표 사각형.
     * @param t Interpolation factor. / 보간 계수.
     * @return Interpolated {@link Rect}. / 보간된 {@link Rect}.
     */
    public @NotNull Rect lerp(@NotNull Rect target, float t) {
        return new Rect(
                x + (target.x - x) * t,
                y + (target.y - y) * t,
                Math.max(0f, width + (target.width - width) * t),
                Math.max(0f, height + (target.height - height) * t)
        );
    }
}
