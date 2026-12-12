package io.github.bindglam.velia.engine

import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.style.Overflow
import io.github.bindglam.velia.style.PointerEvents
import io.github.bindglam.velia.ui.Callout
import io.github.bindglam.velia.ui.EmptyElement
import io.github.bindglam.velia.ui.OverlayPortal
import io.github.bindglam.velia.ui.ScrollArea

class HitTester {

    fun hitTest(point: Vec2, root: UiNode, overlays: List<UiNode>): UiNode? {
        // 1. Imperative overlays (topmost first)
        for (i in overlays.indices.reversed()) {
            val hit = hitTestNode(point, overlays[i], includePortals = true)
            if (hit != null) return hit
        }

        // 2. Declarative OverlayPortals (highest layer first, later in tree first)
        val portals = mutableListOf<UiNode>()
        collectPortals(root, portals)
        portals.sortWith(compareBy<UiNode> { (it.element as OverlayPortal).layer() })
        for (i in portals.indices.reversed()) {
            val child = portals[i].children.firstOrNull() ?: continue
            val hit = hitTestNode(point, child, includePortals = true)
            if (hit != null) return hit
        }

        // 3. Main tree
        return hitTestNode(point, root, includePortals = false)
    }

    private fun hitTestNode(point: Vec2, node: UiNode, includePortals: Boolean): UiNode? {
        val elem = node.element
        if (elem is EmptyElement) return null
        if (elem is OverlayPortal && !includePortals) return null

        val opacity = node.animatedOpacity?.current ?: (node.resolvedStyle.opacity() ?: 1f)
        if (opacity <= 0f) return null

        val pointerEvents = node.resolvedStyle.pointerEvents() ?: PointerEvents.AUTO

        // Clipped containers must strictly bound descendant hit tests to clippedBounds
        val isClipped = elem is ScrollArea || node.resolvedStyle.overflow() == Overflow.HIDDEN
        if (isClipped && !node.clippedBounds.contains(point)) {
            return null
        }

        // Scrollbar hits belong directly to ScrollArea (above scrolled children)
        if (elem is ScrollArea && pointerEvents != PointerEvents.NONE) {
            if (node.thumbRect.contains(point) || node.trackRect.contains(point)) {
                return node
            }
        }

        // Callout content is positioned relative to its projected anchor; skip direct Callout hit unless explicitly bound
        if (elem !is Callout) {
            val sortedChildren = node.children
                .withIndex()
                .sortedWith(
                    compareByDescending<IndexedValue<UiNode>> { it.value.resolvedStyle.zIndex() ?: 0 }
                        .thenByDescending { it.index },
                )
            for (indexed in sortedChildren) {
                val hit = hitTestNode(point, indexed.value, includePortals)
                if (hit != null) return hit
            }
        }

        if (pointerEvents == PointerEvents.NONE) return null

        val effectiveBounds = node.animatedBounds?.current ?: node.bounds
        val clipped = effectiveBounds.intersect(node.clippedBounds)
        if (effectiveBounds.width() > 0f && effectiveBounds.height() > 0f && clipped.contains(point)) {
            return node
        }
        return null
    }

    private fun collectPortals(node: UiNode, out: MutableList<UiNode>) {
        if (node.element is OverlayPortal) {
            out.add(node)
            return
        }
        for (child in node.children) {
            collectPortals(child, out)
        }
    }
}
