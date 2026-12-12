package io.github.bindglam.velia.dsl

import io.github.bindglam.velia.event.UiEvent
import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Transform3D
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.geometry.Vec3
import io.github.bindglam.velia.layout.LayoutPolicy
import io.github.bindglam.velia.reactive.ContextKey
import io.github.bindglam.velia.reactive.MutableState
import io.github.bindglam.velia.style.AlignItems
import io.github.bindglam.velia.style.FlexDirection
import io.github.bindglam.velia.style.JustifyContent
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.style.OutlineStyle
import io.github.bindglam.velia.style.ScrollbarStyle
import io.github.bindglam.velia.style.TextAlign
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.BuildContext
import io.github.bindglam.velia.ui.Callout
import io.github.bindglam.velia.ui.ContextProvider
import io.github.bindglam.velia.ui.Element
import io.github.bindglam.velia.ui.Flex
import io.github.bindglam.velia.ui.Image
import io.github.bindglam.velia.ui.ItemIcon
import io.github.bindglam.velia.ui.Model3D
import io.github.bindglam.velia.ui.ModelPart
import io.github.bindglam.velia.ui.OverlayPortal
import io.github.bindglam.velia.ui.ProjectedAnchor
import io.github.bindglam.velia.ui.ScrollArea
import io.github.bindglam.velia.ui.Stack
import io.github.bindglam.velia.ui.Text
import io.github.bindglam.velia.ui.View
import io.github.bindglam.velia.ui.ViewElement
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

/** Parent scope for appending child [Element]s inside container blocks. */
@VeliaDsl
open class ElementScope {
    @PublishedApi
    internal val children: MutableList<Element> = mutableListOf()

    /** Appends an already-built [Element] to this container. */
    operator fun Element.unaryPlus() {
        children.add(this)
    }

    /** Appends an already-built [Element] to this container. */
    fun add(element: Element) {
        children.add(element)
    }

    /** Appends [Element.empty]. */
    fun empty(): Element = Element.empty().also { children.add(it) }

    fun box(
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        justify: JustifyContent = JustifyContent.START,
        align: AlignItems = AlignItems.START,
        layoutPolicy: LayoutPolicy? = null,
        content: ElementScope.() -> Unit = {},
    ): Box = buildBox(key, modifier, justify, align, layoutPolicy, content).also { children.add(it) }

    fun row(
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        justify: JustifyContent = JustifyContent.START,
        align: AlignItems = AlignItems.START,
        gap: Float = 0f,
        content: ElementScope.() -> Unit = {},
    ): Flex = buildFlex(FlexDirection.ROW, key, modifier, justify, align, gap, content).also { children.add(it) }

    fun column(
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        justify: JustifyContent = JustifyContent.START,
        align: AlignItems = AlignItems.START,
        gap: Float = 0f,
        content: ElementScope.() -> Unit = {},
    ): Flex = buildFlex(FlexDirection.COLUMN, key, modifier, justify, align, gap, content).also { children.add(it) }

    fun stack(
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        justify: JustifyContent = JustifyContent.START,
        align: AlignItems = AlignItems.START,
        content: ElementScope.() -> Unit = {},
    ): Stack = buildStack(key, modifier, justify, align, content).also { children.add(it) }

    fun scrollArea(
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        vertical: Boolean = true,
        horizontal: Boolean = false,
        wheelStep: Float = 28f,
        scrollbar: ScrollbarStyle = ScrollbarStyle.DEFAULT,
        scrollOffset: MutableState<Float>? = null,
        content: SingleChildScope.() -> Unit,
    ): ScrollArea = buildScrollArea(
        key,
        modifier,
        vertical,
        horizontal,
        wheelStep,
        scrollbar,
        scrollOffset,
        content,
    ).also { children.add(it) }

    fun text(
        content: Component,
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        fontSize: Float? = null,
        lineHeight: Float? = null,
        color: Rgba? = null,
        align: TextAlign = TextAlign.LEFT,
        wrap: Boolean = true,
        maxLines: Int = 0,
    ): Text = buildText(content, key, modifier, fontSize, lineHeight, color, align, wrap, maxLines)
        .also { children.add(it) }

    fun text(
        text: String,
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        fontSize: Float? = null,
        lineHeight: Float? = null,
        color: Rgba? = null,
        align: TextAlign = TextAlign.LEFT,
        wrap: Boolean = true,
        maxLines: Int = 0,
    ): Text = buildText(Component.text(text), key, modifier, fontSize, lineHeight, color, align, wrap, maxLines)
        .also { children.add(it) }

    fun itemIcon(
        item: ItemStack,
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        tint: Rgba? = null,
    ): ItemIcon = buildItemIcon(item, key, modifier, tint).also { children.add(it) }

    fun itemIcon(
        material: Material,
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        tint: Rgba? = null,
    ): ItemIcon = buildItemIcon(ItemStack.of(material), key, modifier, tint).also { children.add(it) }

    fun image(
        texture: Key,
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        uv: Rect = Image.FULL_UV,
        tint: Rgba? = null,
    ): Image = buildImage(texture, key, modifier, uv, tint).also { children.add(it) }

    fun model3D(
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        baseTransform: Transform3D = Transform3D.IDENTITY,
        spinVelocity: Vec3 = Vec3.ZERO,
        dragToRotate: Boolean = false,
        ambientGlow: Rgba? = null,
        ambientGlowRadius: Float = 0f,
        parts: Model3DScope.() -> Unit,
    ): Model3D = buildModel3D(
        key,
        modifier,
        baseTransform,
        spinVelocity,
        dragToRotate,
        ambientGlow,
        ambientGlowRadius,
        parts,
    ).also { children.add(it) }

    fun callout(
        anchor: ProjectedAnchor,
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        offset: Vec2 = Vec2.of(72f, -12f),
        dotColor: Rgba = Rgba.hex(0xFFB84D),
        dotRadius: Float = 3.5f,
        lineColor: Rgba = Rgba.hex(0xFFB84D, 0.9f),
        lineWidth: Float = 1.5f,
        content: SingleChildScope.() -> Unit,
    ): Callout = buildCallout(anchor, key, modifier, offset, dotColor, dotRadius, lineColor, lineWidth, content)
        .also { children.add(it) }

    fun overlayPortal(
        layer: Int = 0,
        key: String? = null,
        content: SingleChildScope.() -> Unit,
    ): OverlayPortal = buildOverlayPortal(layer, key, content).also { children.add(it) }

    fun <T> contextProvider(
        contextKey: ContextKey<T>,
        value: T,
        key: String? = null,
        content: SingleChildScope.() -> Unit,
    ): ContextProvider<T> = buildContextProvider(contextKey, value, key, content).also { children.add(it) }

    fun view(
        view: View,
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
    ): ViewElement = ViewElement(key, modifier, view).also { children.add(it) }

    fun view(
        key: String? = null,
        modifier: Modifier = Modifier.empty(),
        build: BuildContext.() -> Element,
    ): ViewElement = ViewElement(key, modifier, View { ctx -> ctx.build() }).also { children.add(it) }
}

/** Scope allowing zero or one child [Element] (such as [ScrollArea], [Callout], [OverlayPortal]). */
@VeliaDsl
class SingleChildScope : ElementScope() {
    internal fun buildSingleChild(): Element = when (children.size) {
        0 -> Element.empty()
        1 -> children[0]
        else -> throw IllegalStateException("Expected at most 1 child, but found ${children.size}")
    }
}

/** DSL scope for collecting [ModelPart]s inside [Model3D]. */
@VeliaDsl
class Model3DScope {
    internal val parts: MutableList<ModelPart> = mutableListOf()

    fun part(
        id: String,
        item: ItemStack? = null,
        model: Key? = null,
        localTransform: Transform3D = Transform3D.IDENTITY,
        hitboxSize: Vec3 = Vec3.ONE,
        hitboxOffset: Vec3 = Vec3.ZERO,
        normalOutline: OutlineStyle = OutlineStyle.NONE,
        hoverOutline: OutlineStyle = OutlineStyle.NONE,
        block: ModelPartDsl.() -> Unit = {},
    ): ModelPart {
        val dsl = ModelPartDsl(
            id = id,
            item = item,
            model = model,
            localTransform = localTransform,
            hitboxSize = hitboxSize,
            hitboxOffset = hitboxOffset,
            normalOutline = normalOutline,
            hoverOutline = hoverOutline,
        )
        dsl.block()
        return dsl.build().also { parts.add(it) }
    }
}

/** Builder DSL for an individual [ModelPart]. */
@VeliaDsl
class ModelPartDsl(
    private val id: String,
    private var item: ItemStack? = null,
    private var model: Key? = null,
    private var localTransform: Transform3D = Transform3D.IDENTITY,
    private var hitboxSize: Vec3 = Vec3.ONE,
    private var hitboxOffset: Vec3 = Vec3.ZERO,
    private var normalOutline: OutlineStyle = OutlineStyle.NONE,
    private var hoverOutline: OutlineStyle = OutlineStyle.NONE,
) {
    private val builder = ModelPart.builder(id)

    fun item(item: ItemStack) { this.item = item }
    fun item(material: Material) { this.item = ItemStack.of(material) }
    fun model(key: Key) { this.model = key }

    fun localTransform(transform: Transform3D) { this.localTransform = transform }
    fun translate(x: Float, y: Float, z: Float) {
        this.localTransform = this.localTransform.withTranslation(Vec3.of(x, y, z))
    }

    fun scale(x: Float, y: Float, z: Float) {
        this.localTransform = this.localTransform.withScale(Vec3.of(x, y, z))
    }

    fun scale(uniform: Float) {
        scale(uniform, uniform, uniform)
    }

    fun rotate(xDeg: Float, yDeg: Float, zDeg: Float) {
        this.localTransform = this.localTransform.withRotationDegrees(Vec3.of(xDeg, yDeg, zDeg))
    }

    fun hitbox(size: Vec3, offset: Vec3 = Vec3.ZERO) {
        this.hitboxSize = size
        this.hitboxOffset = offset
    }

    fun normalOutline(outline: OutlineStyle) { this.normalOutline = outline }
    fun normalOutline(color: Rgba, thickness: Float = 2f) {
        this.normalOutline = OutlineStyle.of(color, thickness)
    }

    fun normalOutlineShader(color: Rgba, thickness: Float = 2f) {
        this.normalOutline = OutlineStyle.shader(color, thickness)
    }

    fun hoverOutline(outline: OutlineStyle) { this.hoverOutline = outline }
    fun hoverOutline(color: Rgba, thickness: Float = 2f) {
        this.hoverOutline = OutlineStyle.of(color, thickness)
    }

    fun hoverOutlineShader(color: Rgba, thickness: Float = 2f) {
        this.hoverOutline = OutlineStyle.shader(color, thickness)
    }

    fun onHoverEnter(handler: (UiEvent.PartHoverEnter) -> Unit) { builder.onHoverEnter(handler) }
    fun onHoverExit(handler: (UiEvent.PartHoverExit) -> Unit) { builder.onHoverExit(handler) }
    fun onClick(handler: (UiEvent.PartClick) -> Unit) { builder.onClick(handler) }

    internal fun build(): ModelPart {
        item?.let { builder.item(it) }
        model?.let { builder.model(it) }
        return builder
            .localTransform(localTransform)
            .hitbox(hitboxSize, hitboxOffset)
            .normalOutline(normalOutline)
            .hoverOutline(hoverOutline)
            .build()
    }
}

/** Builds a single root [Element] inside a [SingleChildScope]. */
fun uiRoot(content: SingleChildScope.() -> Unit): Element =
    SingleChildScope().apply(content).buildSingleChild()

fun box(
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    justify: JustifyContent = JustifyContent.START,
    align: AlignItems = AlignItems.START,
    layoutPolicy: LayoutPolicy? = null,
    content: ElementScope.() -> Unit = {},
): Box = buildBox(key, modifier, justify, align, layoutPolicy, content)

fun row(
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    justify: JustifyContent = JustifyContent.START,
    align: AlignItems = AlignItems.START,
    gap: Float = 0f,
    content: ElementScope.() -> Unit = {},
): Flex = buildFlex(FlexDirection.ROW, key, modifier, justify, align, gap, content)

fun column(
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    justify: JustifyContent = JustifyContent.START,
    align: AlignItems = AlignItems.START,
    gap: Float = 0f,
    content: ElementScope.() -> Unit = {},
): Flex = buildFlex(FlexDirection.COLUMN, key, modifier, justify, align, gap, content)

fun stack(
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    justify: JustifyContent = JustifyContent.START,
    align: AlignItems = AlignItems.START,
    content: ElementScope.() -> Unit = {},
): Stack = buildStack(key, modifier, justify, align, content)

fun scrollArea(
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    vertical: Boolean = true,
    horizontal: Boolean = false,
    wheelStep: Float = 28f,
    scrollbar: ScrollbarStyle = ScrollbarStyle.DEFAULT,
    scrollOffset: MutableState<Float>? = null,
    content: SingleChildScope.() -> Unit,
): ScrollArea = buildScrollArea(key, modifier, vertical, horizontal, wheelStep, scrollbar, scrollOffset, content)

fun text(
    content: Component,
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    fontSize: Float? = null,
    lineHeight: Float? = null,
    color: Rgba? = null,
    align: TextAlign = TextAlign.LEFT,
    wrap: Boolean = true,
    maxLines: Int = 0,
): Text = buildText(content, key, modifier, fontSize, lineHeight, color, align, wrap, maxLines)

fun text(
    text: String,
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    fontSize: Float? = null,
    lineHeight: Float? = null,
    color: Rgba? = null,
    align: TextAlign = TextAlign.LEFT,
    wrap: Boolean = true,
    maxLines: Int = 0,
): Text = buildText(Component.text(text), key, modifier, fontSize, lineHeight, color, align, wrap, maxLines)

fun itemIcon(
    item: ItemStack,
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    tint: Rgba? = null,
): ItemIcon = buildItemIcon(item, key, modifier, tint)

fun itemIcon(
    material: Material,
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    tint: Rgba? = null,
): ItemIcon = buildItemIcon(ItemStack.of(material), key, modifier, tint)

fun image(
    texture: Key,
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    uv: Rect = Image.FULL_UV,
    tint: Rgba? = null,
): Image = buildImage(texture, key, modifier, uv, tint)

fun model3D(
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    baseTransform: Transform3D = Transform3D.IDENTITY,
    spinVelocity: Vec3 = Vec3.ZERO,
    dragToRotate: Boolean = false,
    ambientGlow: Rgba? = null,
    ambientGlowRadius: Float = 0f,
    parts: Model3DScope.() -> Unit,
): Model3D = buildModel3D(key, modifier, baseTransform, spinVelocity, dragToRotate, ambientGlow, ambientGlowRadius, parts)

fun callout(
    anchor: ProjectedAnchor,
    key: String? = null,
    modifier: Modifier = Modifier.empty(),
    offset: Vec2 = Vec2.of(72f, -12f),
    dotColor: Rgba = Rgba.hex(0xFFB84D),
    dotRadius: Float = 3.5f,
    lineColor: Rgba = Rgba.hex(0xFFB84D, 0.9f),
    lineWidth: Float = 1.5f,
    content: SingleChildScope.() -> Unit,
): Callout = buildCallout(anchor, key, modifier, offset, dotColor, dotRadius, lineColor, lineWidth, content)

fun overlayPortal(
    layer: Int = 0,
    key: String? = null,
    content: SingleChildScope.() -> Unit,
): OverlayPortal = buildOverlayPortal(layer, key, content)

fun <T> contextProvider(
    contextKey: ContextKey<T>,
    value: T,
    key: String? = null,
    content: SingleChildScope.() -> Unit,
): ContextProvider<T> = buildContextProvider(contextKey, value, key, content)

private fun buildBox(
    key: String?,
    modifier: Modifier,
    justify: JustifyContent,
    align: AlignItems,
    layoutPolicy: LayoutPolicy?,
    content: ElementScope.() -> Unit,
): Box {
    val scope = ElementScope().apply(content)
    return Box.builder()
        .key(key)
        .modifier(modifier)
        .justify(justify)
        .align(align)
        .layoutPolicy(layoutPolicy)
        .children(scope.children)
        .build()
}

private fun buildFlex(
    direction: FlexDirection,
    key: String?,
    modifier: Modifier,
    justify: JustifyContent,
    align: AlignItems,
    gap: Float,
    content: ElementScope.() -> Unit,
): Flex {
    val scope = ElementScope().apply(content)
    val builder = if (direction == FlexDirection.ROW) Flex.rowBuilder() else Flex.columnBuilder()
    return builder
        .key(key)
        .modifier(modifier)
        .justify(justify)
        .align(align)
        .gap(gap)
        .children(scope.children)
        .build()
}

private fun buildStack(
    key: String?,
    modifier: Modifier,
    justify: JustifyContent,
    align: AlignItems,
    content: ElementScope.() -> Unit,
): Stack {
    val scope = ElementScope().apply(content)
    return Stack.builder()
        .key(key)
        .modifier(modifier)
        .justify(justify)
        .align(align)
        .children(scope.children)
        .build()
}

private fun buildScrollArea(
    key: String?,
    modifier: Modifier,
    vertical: Boolean,
    horizontal: Boolean,
    wheelStep: Float,
    scrollbar: ScrollbarStyle,
    scrollOffset: MutableState<Float>?,
    content: SingleChildScope.() -> Unit,
): ScrollArea {
    val child = SingleChildScope().apply(content).buildSingleChild()
    return ScrollArea.builder(child)
        .key(key)
        .modifier(modifier)
        .vertical(vertical)
        .horizontal(horizontal)
        .wheelStep(wheelStep)
        .scrollbar(scrollbar)
        .scrollOffset(scrollOffset)
        .build()
}

private fun buildText(
    content: Component,
    key: String?,
    modifier: Modifier,
    fontSize: Float?,
    lineHeight: Float?,
    color: Rgba?,
    align: TextAlign,
    wrap: Boolean,
    maxLines: Int,
): Text = Text.builder(content)
    .key(key)
    .modifier(modifier)
    .fontSize(fontSize)
    .lineHeight(lineHeight)
    .color(color)
    .align(align)
    .wrap(wrap)
    .maxLines(maxLines)
    .build()

private fun buildItemIcon(
    item: ItemStack,
    key: String?,
    modifier: Modifier,
    tint: Rgba?,
): ItemIcon = ItemIcon.builder(item)
    .key(key)
    .modifier(modifier)
    .tint(tint)
    .build()

private fun buildImage(
    texture: Key,
    key: String?,
    modifier: Modifier,
    uv: Rect,
    tint: Rgba?,
): Image = Image.builder(texture)
    .key(key)
    .modifier(modifier)
    .uv(uv)
    .tint(tint)
    .build()

private fun buildModel3D(
    key: String?,
    modifier: Modifier,
    baseTransform: Transform3D,
    spinVelocity: Vec3,
    dragToRotate: Boolean,
    ambientGlow: Rgba?,
    ambientGlowRadius: Float,
    parts: Model3DScope.() -> Unit,
): Model3D {
    val scope = Model3DScope().apply(parts)
    return Model3D.builder()
        .key(key)
        .modifier(modifier)
        .baseTransform(baseTransform)
        .spinVelocity(spinVelocity)
        .dragToRotate(dragToRotate)
        .ambientGlow(ambientGlow, ambientGlowRadius)
        .parts(scope.parts)
        .build()
}

private fun buildCallout(
    anchor: ProjectedAnchor,
    key: String?,
    modifier: Modifier,
    offset: Vec2,
    dotColor: Rgba,
    dotRadius: Float,
    lineColor: Rgba,
    lineWidth: Float,
    content: SingleChildScope.() -> Unit,
): Callout {
    val child = SingleChildScope().apply(content).buildSingleChild()
    return Callout.builder(anchor, child)
        .key(key)
        .modifier(modifier)
        .offset(offset)
        .dot(dotColor, dotRadius)
        .line(lineColor, lineWidth)
        .build()
}

private fun buildOverlayPortal(
    layer: Int,
    key: String?,
    content: SingleChildScope.() -> Unit,
): OverlayPortal {
    val child = SingleChildScope().apply(content).buildSingleChild()
    return OverlayPortal(key, layer, child)
}

private fun <T> buildContextProvider(
    contextKey: ContextKey<T>,
    value: T,
    key: String?,
    content: SingleChildScope.() -> Unit,
): ContextProvider<T> {
    val child = SingleChildScope().apply(content).buildSingleChild()
    return ContextProvider(key, contextKey, value, child)
}
