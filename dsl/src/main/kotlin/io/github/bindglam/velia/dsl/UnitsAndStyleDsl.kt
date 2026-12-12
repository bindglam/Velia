package io.github.bindglam.velia.dsl

import io.github.bindglam.velia.animation.AnimationSpec
import io.github.bindglam.velia.animation.Transition
import io.github.bindglam.velia.animation.TransitionProperty
import io.github.bindglam.velia.event.EventPhase
import io.github.bindglam.velia.event.UiEvent
import io.github.bindglam.velia.event.UiEventHandler
import io.github.bindglam.velia.geometry.Insets
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Transform2D
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.style.Border
import io.github.bindglam.velia.style.CornerRadius
import io.github.bindglam.velia.style.InteractionState
import io.github.bindglam.velia.style.Length
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.style.Overflow
import io.github.bindglam.velia.style.PointerEvents
import io.github.bindglam.velia.style.PositionType
import io.github.bindglam.velia.style.ScrollbarStyle
import io.github.bindglam.velia.style.Shadow
import io.github.bindglam.velia.style.Style
import io.github.bindglam.velia.style.Theme

/** Converts this number to pixel [Length]. */
val Int.px: Length.Px get() = Length.px(this.toFloat())
val Float.px: Length.Px get() = Length.px(this)
val Double.px: Length.Px get() = Length.px(this.toFloat())

/** Converts this number to percentage [Length]. */
val Int.percent: Length.Percent get() = Length.percent(this.toFloat())
val Float.percent: Length.Percent get() = Length.percent(this)
val Double.percent: Length.Percent get() = Length.percent(this.toFloat())

/** Converts this number to fraction flex [Length]. */
val Int.fr: Length.Fraction get() = Length.fraction(this.toFloat())
val Float.fr: Length.Fraction get() = Length.fraction(this)
val Double.fr: Length.Fraction get() = Length.fraction(this.toFloat())

/** Builder DSL for [Style]. */
@VeliaDsl
class StyleDsl {
    private val builder = Style.builder()

    fun width(width: Length) { builder.width(width) }
    fun width(widthPx: Float) { builder.width(Length.px(widthPx)) }
    fun height(height: Length) { builder.height(height) }
    fun height(heightPx: Float) { builder.height(Length.px(heightPx)) }
    fun minWidth(minWidth: Length) { builder.minWidth(minWidth) }
    fun maxWidth(maxWidth: Length) { builder.maxWidth(maxWidth) }
    fun minHeight(minHeight: Length) { builder.minHeight(minHeight) }
    fun maxHeight(maxHeight: Length) { builder.maxHeight(maxHeight) }

    fun size(width: Length, height: Length) {
        builder.width(width)
        builder.height(height)
    }

    fun size(widthPx: Float, heightPx: Float) {
        size(Length.px(widthPx), Length.px(heightPx))
    }

    fun fillWidth() { builder.width(Length.fill()) }
    fun fillHeight() { builder.height(Length.fill()) }
    fun fillSize() {
        builder.width(Length.fill())
        builder.height(Length.fill())
    }

    fun margin(margin: Insets) { builder.margin(margin) }
    fun margin(all: Float) { builder.margin(Insets.all(all)) }
    fun margin(vertical: Float, horizontal: Float) { builder.margin(Insets.symmetric(vertical, horizontal)) }
    fun margin(top: Float, right: Float, bottom: Float, left: Float) {
        builder.margin(Insets.of(top, right, bottom, left))
    }

    fun padding(padding: Insets) { builder.padding(padding) }
    fun padding(all: Float) { builder.padding(Insets.all(all)) }
    fun padding(vertical: Float, horizontal: Float) { builder.padding(Insets.symmetric(vertical, horizontal)) }
    fun padding(top: Float, right: Float, bottom: Float, left: Float) {
        builder.padding(Insets.of(top, right, bottom, left))
    }

    fun position(type: PositionType) { builder.positionType(type) }

    fun absolute(left: Length? = null, top: Length? = null) {
        builder.positionType(PositionType.ABSOLUTE)
        builder.left(left)
        builder.top(top)
    }

    fun absolute(leftPx: Float, topPx: Float) {
        absolute(Length.px(leftPx), Length.px(topPx))
    }

    fun top(top: Length) { builder.top(top) }
    fun right(right: Length) { builder.right(right) }
    fun bottom(bottom: Length) { builder.bottom(bottom) }
    fun left(left: Length) { builder.left(left) }

    fun flexGrow(flexGrow: Float) { builder.flexGrow(flexGrow) }
    fun flexShrink(flexShrink: Float) { builder.flexShrink(flexShrink) }
    fun overflow(overflow: Overflow) { builder.overflow(overflow) }
    fun zIndex(zIndex: Int) { builder.zIndex(zIndex) }
    fun pointerEvents(pointerEvents: PointerEvents) { builder.pointerEvents(pointerEvents) }

    fun background(color: Rgba) { builder.background(color) }
    fun background(rgbHex: Int, alpha: Float = 1f) { builder.background(Rgba.hex(rgbHex, alpha)) }

    fun border(border: Border) { builder.border(border) }
    fun border(width: Float, color: Rgba) { builder.border(Border.of(width, color)) }

    fun rounded(radius: CornerRadius) { builder.cornerRadius(radius) }
    fun rounded(radius: Float) { builder.cornerRadius(CornerRadius.all(radius)) }

    fun shadow(shadow: Shadow) { builder.shadow(shadow) }
    fun shadow(color: Rgba, blurRadius: Float, offsetX: Float = 0f, offsetY: Float = 0f, spread: Float = 0f) {
        builder.shadow(Shadow.of(color, Vec2.of(offsetX, offsetY), blurRadius, spread))
    }

    fun opacity(opacity: Float) { builder.opacity(opacity) }
    fun transform(transform: Transform2D) { builder.transform(transform) }

    internal fun build(): Style = builder.build()
}

/** Creates a [Style] via [StyleDsl]. */
fun style(block: StyleDsl.() -> Unit): Style = StyleDsl().apply(block).build()

/** Builder DSL wrapping immutable [Modifier]. */
@VeliaDsl
class ModifierDsl(base: Modifier = Modifier.empty()) {
    @PublishedApi
    internal var current: Modifier = base

    fun style(style: Style) { current = current.style(style) }
    fun style(block: StyleDsl.() -> Unit) { current = current.style(StyleDsl().apply(block).build()) }

    fun size(width: Length, height: Length) { current = current.size(width, height) }
    fun size(widthPx: Float, heightPx: Float) { current = current.size(widthPx, heightPx) }
    fun width(width: Length) { current = current.width(width) }
    fun width(widthPx: Float) { current = current.width(Length.px(widthPx)) }
    fun height(height: Length) { current = current.height(height) }
    fun height(heightPx: Float) { current = current.height(Length.px(heightPx)) }
    fun minWidth(minWidth: Length) { style { minWidth(minWidth) } }
    fun maxWidth(maxWidth: Length) { style { maxWidth(maxWidth) } }
    fun minHeight(minHeight: Length) { style { minHeight(minHeight) } }
    fun maxHeight(maxHeight: Length) { style { maxHeight(maxHeight) } }
    fun fillWidth() { current = current.fillWidth() }
    fun fillHeight() { current = current.fillHeight() }
    fun fillSize() { current = current.fillSize() }

    fun margin(margin: Insets) { current = current.margin(margin) }
    fun margin(all: Float) { current = current.margin(Insets.all(all)) }
    fun margin(vertical: Float, horizontal: Float) { current = current.margin(Insets.symmetric(vertical, horizontal)) }
    fun margin(top: Float, right: Float, bottom: Float, left: Float) {
        current = current.margin(Insets.of(top, right, bottom, left))
    }

    fun padding(padding: Insets) { current = current.padding(padding) }
    fun padding(all: Float) { current = current.padding(all) }
    fun padding(vertical: Float, horizontal: Float) { current = current.padding(Insets.symmetric(vertical, horizontal)) }
    fun padding(top: Float, right: Float, bottom: Float, left: Float) {
        current = current.padding(Insets.of(top, right, bottom, left))
    }

    fun position(type: PositionType) { current = current.position(type) }
    fun absolute(left: Length? = null, top: Length? = null) { current = current.absolute(left, top) }
    fun absolute(leftPx: Float, topPx: Float) { current = current.absolute(Length.px(leftPx), Length.px(topPx)) }
    fun top(top: Length) { style { top(top) } }
    fun right(right: Length) { style { right(right) } }
    fun bottom(bottom: Length) { style { bottom(bottom) } }
    fun left(left: Length) { style { left(left) } }

    fun flexGrow(flexGrow: Float) { current = current.flexGrow(flexGrow) }
    fun flexShrink(flexShrink: Float) { current = current.flexShrink(flexShrink) }
    fun overflow(overflow: Overflow) { current = current.overflow(overflow) }
    fun zIndex(zIndex: Int) { current = current.zIndex(zIndex) }
    fun pointerEvents(pointerEvents: PointerEvents) { current = current.pointerEvents(pointerEvents) }

    fun background(color: Rgba) { current = current.background(color) }
    fun background(rgbHex: Int, alpha: Float = 1f) { current = current.background(Rgba.hex(rgbHex, alpha)) }
    fun border(border: Border) { current = current.border(border) }
    fun border(width: Float, color: Rgba) { current = current.border(Border.of(width, color)) }
    fun rounded(radius: CornerRadius) { current = current.rounded(radius) }
    fun rounded(radius: Float) { current = current.rounded(radius) }
    fun shadow(shadow: Shadow) { current = current.shadow(shadow) }
    fun shadow(color: Rgba, blurRadius: Float, offsetX: Float = 0f, offsetY: Float = 0f, spread: Float = 0f) {
        current = current.shadow(Shadow.of(color, Vec2.of(offsetX, offsetY), blurRadius, spread))
    }
    fun opacity(opacity: Float) { current = current.opacity(opacity) }
    fun transform(transform: Transform2D) { current = current.transform(transform) }

    fun onState(state: InteractionState, override: Style) { current = current.`when`(state, override) }
    fun onState(state: InteractionState, block: StyleDsl.() -> Unit) {
        current = current.`when`(state, StyleDsl().apply(block).build())
    }
    fun hovered(block: StyleDsl.() -> Unit) { onState(InteractionState.HOVERED, block) }
    fun pressed(block: StyleDsl.() -> Unit) { onState(InteractionState.PRESSED, block) }
    fun selectedStyle(block: StyleDsl.() -> Unit) { onState(InteractionState.SELECTED, block) }
    fun focused(block: StyleDsl.() -> Unit) { onState(InteractionState.FOCUSED, block) }
    fun disabledStyle(block: StyleDsl.() -> Unit) { onState(InteractionState.DISABLED, block) }

    fun transition(transition: Transition) { current = current.transition(transition) }
    fun transition(spec: AnimationSpec, vararg properties: TransitionProperty) {
        current = current.transition(Transition.of(spec, *properties))
    }
    fun transitionAll(spec: AnimationSpec) { current = current.transition(Transition.all(spec)) }

    fun selected(selected: Boolean = true) { current = current.selected(selected) }
    fun disabled(disabled: Boolean = true) { current = current.disabled(disabled) }
    fun focusable(focusable: Boolean = true) { current = current.focusable(focusable) }

    inline fun <reified E : UiEvent> on(
        phase: EventPhase = EventPhase.BUBBLE,
        crossinline handler: (E) -> Unit,
    ) {
        current = current.on(E::class.java, phase, UiEventHandler { event -> handler(event) })
    }

    fun onClick(handler: (UiEvent.Click) -> Unit) { current = current.onClick(handler) }
    fun onPointerDown(handler: (UiEvent.PointerDown) -> Unit) { current = current.onPointerDown(handler) }
    fun onPointerUp(handler: (UiEvent.PointerUp) -> Unit) { current = current.onPointerUp(handler) }
    fun onPointerMove(handler: (UiEvent.PointerMove) -> Unit) { current = current.onPointerMove(handler) }
    fun onPointerEnter(handler: (UiEvent.PointerEnter) -> Unit) { current = current.onPointerEnter(handler) }
    fun onPointerLeave(handler: (UiEvent.PointerLeave) -> Unit) { current = current.onPointerLeave(handler) }
    fun onDragStart(handler: (UiEvent.DragStart) -> Unit) { current = current.onDragStart(handler) }
    fun onDragMove(handler: (UiEvent.DragMove) -> Unit) { current = current.onDragMove(handler) }
    fun onDragEnd(handler: (UiEvent.DragEnd) -> Unit) { current = current.onDragEnd(handler) }
    fun onWheel(handler: (UiEvent.Wheel) -> Unit) { current = current.onWheel(handler) }

    fun then(other: Modifier) { current = current.then(other) }

    internal fun build(): Modifier = current
}

/** Creates a [Modifier] via [ModifierDsl]. */
fun modifier(base: Modifier = Modifier.empty(), block: ModifierDsl.() -> Unit): Modifier =
    ModifierDsl(base).apply(block).build()

/** Creates a full-size [Modifier] via [ModifierDsl]. */
fun fillModifier(block: ModifierDsl.() -> Unit = {}): Modifier =
    ModifierDsl(Modifier.fill()).apply(block).build()

fun Modifier.onState(state: InteractionState, block: StyleDsl.() -> Unit): Modifier =
    `when`(state, style(block))

fun Modifier.hovered(block: StyleDsl.() -> Unit): Modifier = onState(InteractionState.HOVERED, block)
fun Modifier.pressed(block: StyleDsl.() -> Unit): Modifier = onState(InteractionState.PRESSED, block)
fun Modifier.selectedStyle(block: StyleDsl.() -> Unit): Modifier = onState(InteractionState.SELECTED, block)
fun Modifier.focused(block: StyleDsl.() -> Unit): Modifier = onState(InteractionState.FOCUSED, block)
fun Modifier.disabledStyle(block: StyleDsl.() -> Unit): Modifier = onState(InteractionState.DISABLED, block)

operator fun Modifier.plus(other: Modifier): Modifier = then(other)

/** Builder DSL for [ScrollbarStyle]. */
@VeliaDsl
class ScrollbarStyleDsl {
    private val builder = ScrollbarStyle.builder()

    var visible: Boolean = true
        set(value) { field = value; builder.visible(value) }
    var width: Float = 6f
        set(value) { field = value; builder.width(value) }
    var minThumbLength: Float = 24f
        set(value) { field = value; builder.minThumbLength(value) }
    var thumbRadius: CornerRadius = CornerRadius.all(3f)
        set(value) { field = value; builder.thumbRadius(value) }
    var trackColor: Rgba = ScrollbarStyle.DEFAULT.trackColor()
        set(value) { field = value; builder.trackColor(value) }
    var thumbColor: Rgba = ScrollbarStyle.DEFAULT.thumbColor()
        set(value) { field = value; builder.thumbColor(value) }
    var thumbHoverColor: Rgba = ScrollbarStyle.DEFAULT.thumbHoverColor()
        set(value) { field = value; builder.thumbHoverColor(value) }
    var thumbDragColor: Rgba = ScrollbarStyle.DEFAULT.thumbDragColor()
        set(value) { field = value; builder.thumbDragColor(value) }

    internal fun build(): ScrollbarStyle = builder.build()
}

/** Creates a [ScrollbarStyle] via [ScrollbarStyleDsl]. */
fun scrollbarStyle(block: ScrollbarStyleDsl.() -> Unit): ScrollbarStyle =
    ScrollbarStyleDsl().apply(block).build()

/** Builder DSL for [Theme]. */
@VeliaDsl
class ThemeDsl {
    private val builder = Theme.builder()

    var defaultFontSize: Float = Theme.DEFAULT.defaultFontSize()
        set(value) { field = value; builder.defaultFontSize(value) }
    var surfaceColor: Rgba = Theme.DEFAULT.surfaceColor()
        set(value) { field = value; builder.surfaceColor(value) }
    var surfaceHoverColor: Rgba = Theme.DEFAULT.surfaceHoverColor()
        set(value) { field = value; builder.surfaceHoverColor(value) }
    var accentColor: Rgba = Theme.DEFAULT.accentColor()
        set(value) { field = value; builder.accentColor(value) }
    var textPrimary: Rgba = Theme.DEFAULT.textPrimary()
        set(value) { field = value; builder.textPrimary(value) }
    var textSecondary: Rgba = Theme.DEFAULT.textSecondary()
        set(value) { field = value; builder.textSecondary(value) }
    var borderColor: Rgba = Theme.DEFAULT.borderColor()
        set(value) { field = value; builder.borderColor(value) }
    var cornerRadius: CornerRadius = Theme.DEFAULT.cornerRadius()
        set(value) { field = value; builder.cornerRadius(value) }
    var scrollbarStyle: ScrollbarStyle = Theme.DEFAULT.scrollbarStyle()
        set(value) { field = value; builder.scrollbarStyle(value) }

    fun scrollbarStyle(block: ScrollbarStyleDsl.() -> Unit) {
        val style = ScrollbarStyleDsl().apply(block).build()
        scrollbarStyle = style
    }

    internal fun build(): Theme = builder.build()
}

/** Creates a [Theme] via [ThemeDsl]. */
fun theme(block: ThemeDsl.() -> Unit): Theme = ThemeDsl().apply(block).build()
