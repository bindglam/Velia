package io.github.bindglam.velia.engine

import io.github.bindglam.velia.event.EventTarget
import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Size2D
import io.github.bindglam.velia.geometry.Transform2D
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.geometry.Vec3
import io.github.bindglam.velia.layout.BoxConstraints
import io.github.bindglam.velia.layout.LayoutNode
import io.github.bindglam.velia.reactive.ContextKey
import io.github.bindglam.velia.reactive.Disposable
import io.github.bindglam.velia.reactive.MutableState
import io.github.bindglam.velia.render.DirtyFlags
import io.github.bindglam.velia.runtime.UiSession
import io.github.bindglam.velia.style.InteractionState
import io.github.bindglam.velia.style.Style
import io.github.bindglam.velia.style.Theme
import io.github.bindglam.velia.ui.Element
import java.util.EnumSet
import java.util.concurrent.ConcurrentHashMap

class UiNode(
    val nodeId: String,
    var element: Element,
    var parent: UiNode? = null,
    val session: UiSession? = null,
) : LayoutNode, EventTarget {

    val children: MutableList<UiNode> = mutableListOf()
    var contextValues: Map<ContextKey<*>, Any?> = emptyMap()

    val interactionStates: EnumSet<InteractionState> = EnumSet.noneOf(InteractionState::class.java)
    var resolvedStyle: Style = Style.EMPTY

    val dirtyFlags: MutableSet<DirtyFlags> =
        ConcurrentHashMap.newKeySet<DirtyFlags>().apply { addAll(DirtyFlags.entries) }

    // Layout state
    var measured: Size2D = Size2D.ZERO
    var localOffset: Vec2 = Vec2.ZERO
    var bounds: Rect = Rect.ZERO
    var clippedBounds: Rect = Rect.ZERO
    var contentSize: Size2D = Size2D.ZERO
    internal var layoutMeasurer: ((UiNode, BoxConstraints) -> Size2D)? = null

    // View state
    val rememberedStates: MutableMap<String, MutableState<Any?>> = mutableMapOf()
    val watchSubscriptions: MutableList<Disposable> = mutableListOf()
    val disposables: MutableList<Disposable> = mutableListOf()
    val viewOverlays: MutableList<OverlayHandleImpl> = mutableListOf()
    var mounted: Boolean = false

    // ScrollArea state
    var internalScrollOffsetY: Float = 0f
    var internalScrollOffsetX: Float = 0f
    var maxScrollY: Float = 0f
    var maxScrollX: Float = 0f
    var trackRect: Rect = Rect.ZERO
    var thumbRect: Rect = Rect.ZERO
    var draggingScrollbar: Boolean = false
    var scrollbarGrabOffsetY: Float = 0f
    var scrollSubscription: Disposable? = null

    // Model3D state
    var currentRotation: Vec3 = Vec3.ZERO
    var hoveredPartId: String? = null
    val projectedPartCenters: MutableMap<String, Vec2> = mutableMapOf()

    // Implicit animation state
    var animatedBounds: AnimatedValue<Rect>? = null
    var animatedBackground: AnimatedValue<Rgba>? = null
    var animatedBorderColor: AnimatedValue<Rgba>? = null
    var animatedOpacity: AnimatedValue<Float>? = null
    var animatedTransform: AnimatedValue<Transform2D>? = null

    // Pointer capture mirror (kept in sync by EventDispatcher / Session)
    var pointerCaptured: Boolean = false

    init {
        refreshResolvedStyle()
    }

    fun theme(): Theme {
        val raw = contextValues[Theme.CONTEXT_KEY]
        return (raw as? Theme) ?: session?.app()?.theme() ?: Theme.DEFAULT
    }

    fun effectiveInteractionStates(): EnumSet<InteractionState> {
        val effective = EnumSet.copyOf(interactionStates)
        val mod = element.modifier()
        if (mod.isSelected == true) {
            effective.add(InteractionState.SELECTED)
        } else if (mod.isSelected == false) {
            effective.remove(InteractionState.SELECTED)
        }
        if (mod.isDisabled == true) {
            effective.add(InteractionState.DISABLED)
        } else if (mod.isDisabled == false) {
            effective.remove(InteractionState.DISABLED)
        }
        return effective
    }

    fun refreshResolvedStyle() {
        val mod = element.modifier()
        var current = mod.style()
        val effective = effectiveInteractionStates()
        val stateStyles = mod.stateStyles()
        for (state in STATE_PRIORITY) {
            if (effective.contains(state)) {
                val override = stateStyles[state]
                if (override != null) {
                    current = current.merge(override)
                }
            }
        }
        resolvedStyle = current
    }

    fun markDirty(vararg flags: DirtyFlags) {
        for (flag in flags) {
            dirtyFlags.add(flag)
        }
    }

    fun markSubtreeLayoutDirty() {
        dirtyFlags.add(DirtyFlags.LAYOUT)
        dirtyFlags.add(DirtyFlags.PAINT)
        var p = parent
        while (p != null) {
            p.dirtyFlags.add(DirtyFlags.LAYOUT)
            p.dirtyFlags.add(DirtyFlags.PAINT)
            p = p.parent
        }
    }

    override fun style(): Style = resolvedStyle

    override fun children(): List<LayoutNode> = children

    override fun measure(constraints: BoxConstraints): Size2D {
        val measurer = layoutMeasurer
            ?: throw IllegalStateException("LayoutNode.measure() called outside LayoutEngine pass")
        return measurer(this, constraints)
    }

    override fun place(x: Float, y: Float) {
        localOffset = Vec2.of(x, y)
    }

    override fun measuredSize(): Size2D = measured

    override fun bounds(): Rect = bounds

    override fun key(): String? = element.key()

    override fun layoutBounds(): Rect = bounds

    override fun hasPointerCapture(): Boolean = pointerCaptured

    companion object {
        private val STATE_PRIORITY = listOf(
            InteractionState.HOVERED,
            InteractionState.FOCUSED,
            InteractionState.SELECTED,
            InteractionState.DRAGGING,
            InteractionState.PRESSED,
            InteractionState.DISABLED,
        )
    }
}
