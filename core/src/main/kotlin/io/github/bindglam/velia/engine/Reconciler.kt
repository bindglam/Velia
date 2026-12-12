package io.github.bindglam.velia.engine

import io.github.bindglam.velia.reactive.ContextKey
import io.github.bindglam.velia.reactive.Disposable
import io.github.bindglam.velia.reactive.MutableState
import io.github.bindglam.velia.reactive.State
import io.github.bindglam.velia.render.DirtyFlags
import io.github.bindglam.velia.runtime.UiSession
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.BuildContext
import io.github.bindglam.velia.ui.Callout
import io.github.bindglam.velia.ui.ContextProvider
import io.github.bindglam.velia.ui.Element
import io.github.bindglam.velia.ui.EmptyElement
import io.github.bindglam.velia.ui.Flex
import io.github.bindglam.velia.ui.Image
import io.github.bindglam.velia.ui.ItemIcon
import io.github.bindglam.velia.ui.Model3D
import io.github.bindglam.velia.ui.OverlayHandle
import io.github.bindglam.velia.ui.OverlayPortal
import io.github.bindglam.velia.ui.ScrollArea
import io.github.bindglam.velia.ui.Stack
import io.github.bindglam.velia.ui.Text
import io.github.bindglam.velia.ui.ViewElement
import java.util.concurrent.atomic.AtomicLong
import java.util.function.Supplier

interface OverlayHost {
    fun addOverlay(handle: OverlayHandleImpl)

    fun removeOverlay(handle: OverlayHandleImpl)

    fun onOverlayUpdated(handle: OverlayHandleImpl)
}

class OverlayHandleImpl(
    private val host: OverlayHost,
    initialElement: Element,
) : OverlayHandle {
    var element: Element = initialElement
        private set
    var rootNode: UiNode? = null
    private var active: Boolean = true

    override fun update(element: Element) {
        if (!active) return
        this.element = element
        this.rootNode?.markDirty(DirtyFlags.RECONCILE, DirtyFlags.LAYOUT, DirtyFlags.PAINT)
        host.onOverlayUpdated(this)
    }

    override fun isActive(): Boolean = active

    override fun dispose() {
        if (!active) return
        active = false
        host.removeOverlay(this)
    }
}

class Reconciler(
    private val session: UiSession,
    private val overlayHost: OverlayHost,
) {
    private val idCounter = AtomicLong(0L)

    fun reconcile(
        existing: UiNode?,
        element: Element,
        parent: UiNode?,
        inheritedContext: Map<ContextKey<*>, Any?>,
    ): UiNode {
        val reused = existing != null &&
            existing.element::class == element::class &&
            existing.element.key() == element.key()

        val node: UiNode
        val elementChanged: Boolean
        if (existing != null &&
            existing.element::class == element::class &&
            existing.element.key() == element.key()
        ) {
            node = existing
            elementChanged = node.element != element
            node.element = element
            node.parent = parent
        } else {
            if (existing != null) {
                unmount(existing)
            }
            val keySuffix = element.key()?.let { ":$it" } ?: ""
            val generatedId = "n${idCounter.incrementAndGet()}$keySuffix"
            node = UiNode(generatedId, element, parent, session)
            elementChanged = true
        }

        node.contextValues = inheritedContext
        node.refreshResolvedStyle()
        if (elementChanged) {
            node.markDirty(DirtyFlags.LAYOUT, DirtyFlags.PAINT)
        }

        when (element) {
            is EmptyElement, is Text, is ItemIcon, is Image -> {
                clearChildren(node)
            }

            is Model3D -> {
                clearChildren(node)
                if (!reused) {
                    node.currentRotation = element.baseTransform().rotationDegrees()
                }
            }

            is ViewElement -> {
                reconcileView(node, element, reused, elementChanged, inheritedContext)
            }

            is ContextProvider<*> -> {
                val nextContext = HashMap(inheritedContext)
                nextContext[element.contextKey()] = element.value()
                node.contextValues = nextContext
                val child = reconcile(node.children.firstOrNull(), element.child(), node, nextContext)
                replaceWithSingleChild(node, child)
            }

            is Box -> {
                reconcileChildren(node, element.children(), inheritedContext)
            }

            is Flex -> {
                reconcileChildren(node, element.children(), inheritedContext)
            }

            is Stack -> {
                reconcileChildren(node, element.children(), inheritedContext)
            }

            is ScrollArea -> {
                reconcileScrollArea(node, element, inheritedContext)
            }

            is Callout -> {
                val child = reconcile(node.children.firstOrNull(), element.content(), node, inheritedContext)
                replaceWithSingleChild(node, child)
            }

            is OverlayPortal -> {
                val child = reconcile(node.children.firstOrNull(), element.child(), node, inheritedContext)
                replaceWithSingleChild(node, child)
            }
        }

        node.dirtyFlags.remove(DirtyFlags.RECONCILE)
        return node
    }

    fun unmount(node: UiNode) {
        for (child in node.children.toList()) {
            unmount(child)
        }
        node.children.clear()

        if (node.element is ViewElement && node.mounted) {
            val view = (node.element as ViewElement).view()
            val ctx = ViewBuildContext(node, mutableSetOf())
            try {
                view.onUnmount(ctx)
            } catch (_: Throwable) {
            }
            node.mounted = false
        }

        for (sub in node.watchSubscriptions) {
            sub.dispose()
        }
        node.watchSubscriptions.clear()

        for (disposable in node.disposables) {
            disposable.dispose()
        }
        node.disposables.clear()

        node.scrollSubscription?.dispose()
        node.scrollSubscription = null

        for (overlay in node.viewOverlays.toList()) {
            overlay.dispose()
        }
        node.viewOverlays.clear()

        if (node.pointerCaptured) {
            session.releasePointerCapture()
        }
    }

    private fun reconcileView(
        node: UiNode,
        element: ViewElement,
        reused: Boolean,
        elementChanged: Boolean,
        inheritedContext: Map<ContextKey<*>, Any?>,
    ) {
        val needsBuild = !reused || elementChanged || node.dirtyFlags.contains(DirtyFlags.RECONCILE) || node.children.isEmpty()
        if (needsBuild) {
            for (sub in node.watchSubscriptions) {
                sub.dispose()
            }
            node.watchSubscriptions.clear()

            val watchedStates = LinkedHashSet<State<*>>()
            val ctx = ViewBuildContext(node, watchedStates)
            val builtElement = element.view().build(ctx)

            val child = reconcile(node.children.firstOrNull(), builtElement, node, inheritedContext)
            replaceWithSingleChild(node, child)

            if (!node.mounted) {
                node.mounted = true
                element.view().onMount(ctx)
            }
        } else {
            // Propagate inherited context & continue reconciling dirty descendants
            val existingChild = node.children.firstOrNull()
            if (existingChild != null) {
                reconcile(existingChild, existingChild.element, node, inheritedContext)
            }
        }
    }

    private fun reconcileScrollArea(
        node: UiNode,
        element: ScrollArea,
        inheritedContext: Map<ContextKey<*>, Any?>,
    ) {
        node.scrollSubscription?.dispose()
        node.scrollSubscription = null

        val controlled = element.scrollOffset()
        if (controlled != null) {
            node.internalScrollOffsetY = controlled.get() ?: 0f
            node.scrollSubscription = controlled.subscribe { value ->
                val clamped = (value ?: 0f).coerceIn(0f, node.maxScrollY)
                if (node.internalScrollOffsetY != clamped) {
                    node.internalScrollOffsetY = clamped
                    node.markSubtreeLayoutDirty()
                    session.requestRebuild()
                }
            }
        }

        val child = reconcile(node.children.firstOrNull(), element.child(), node, inheritedContext)
        replaceWithSingleChild(node, child)
    }

    private fun reconcileChildren(
        parent: UiNode,
        newElements: List<Element>,
        inheritedContext: Map<ContextKey<*>, Any?>,
    ) {
        val oldChildren = parent.children.toList()
        val keyedOld = HashMap<String, UiNode>()
        val unkeyedOld = ArrayList<UiNode>()
        for (old in oldChildren) {
            val k = old.element.key()
            if (k != null && !keyedOld.containsKey(k)) {
                keyedOld[k] = old
            } else {
                unkeyedOld.add(old)
            }
        }

        val usedNodes = HashSet<UiNode>()
        var unkeyedCursor = 0
        val nextChildren = ArrayList<UiNode>(newElements.size)

        for (newElem in newElements) {
            val k = newElem.key()
            val candidate: UiNode? = if (k != null) {
                val found = keyedOld[k]
                if (found != null && found.element::class == newElem::class) {
                    usedNodes.add(found)
                    found
                } else {
                    null
                }
            } else {
                var matched: UiNode? = null
                while (unkeyedCursor < unkeyedOld.size) {
                    val u = unkeyedOld[unkeyedCursor++]
                    if (u.element::class == newElem::class) {
                        matched = u
                        usedNodes.add(u)
                        break
                    } else {
                        // Consume mismatched slot and let unused cleanup unmount it
                    }
                }
                matched
            }

            val reconciled = reconcile(candidate, newElem, parent, inheritedContext)
            nextChildren.add(reconciled)
        }

        for (old in oldChildren) {
            if (!usedNodes.contains(old)) {
                unmount(old)
            }
        }

        parent.children.clear()
        parent.children.addAll(nextChildren)
    }

    private fun replaceWithSingleChild(parent: UiNode, child: UiNode) {
        for (old in parent.children.toList()) {
            if (old !== child) {
                unmount(old)
            }
        }
        parent.children.clear()
        parent.children.add(child)
    }

    private fun clearChildren(parent: UiNode) {
        if (parent.children.isEmpty()) return
        for (old in parent.children.toList()) {
            unmount(old)
        }
        parent.children.clear()
    }

    private inner class ViewBuildContext(
        private val node: UiNode,
        private val watchedStates: MutableSet<State<*>>,
    ) : BuildContext {
        override fun session(): UiSession = this@Reconciler.session

        @Suppress("UNCHECKED_CAST")
        override fun <T> get(key: ContextKey<T>): T? {
            return if (node.contextValues.containsKey(key)) {
                node.contextValues[key] as T?
            } else {
                key.defaultValue()
            }
        }

        override fun <T> require(key: ContextKey<T>): T & Any {
            return get(key)
                ?: throw IllegalStateException("Required ContextKey '${key.name()}' is not provided in context")
        }

        override fun <T> watch(state: State<T>): T {
            if (watchedStates.add(state)) {
                val sub = state.subscribe {
                    node.markDirty(DirtyFlags.RECONCILE, DirtyFlags.LAYOUT, DirtyFlags.PAINT)
                    this@Reconciler.session.requestRebuild()
                }
                node.watchSubscriptions.add(sub)
            }
            return state.get()
        }

        @Suppress("UNCHECKED_CAST")
        override fun <T> rememberState(id: String, initialValue: Supplier<T>): MutableState<T> {
            val existing = node.rememberedStates[id]
            if (existing != null) {
                return existing as MutableState<T>
            }
            val created = State.mutable(initialValue.get()) as MutableState<Any?>
            node.rememberedStates[id] = created
            return created as MutableState<T>
        }

        override fun onDispose(disposable: Disposable) {
            node.disposables.add(disposable)
        }

        override fun showOverlay(element: Element): OverlayHandle {
            val handle = OverlayHandleImpl(overlayHost, element)
            node.viewOverlays.add(handle)
            overlayHost.addOverlay(handle)
            return handle
        }
    }
}
