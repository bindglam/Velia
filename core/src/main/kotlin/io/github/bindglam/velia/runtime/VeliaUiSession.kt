package io.github.bindglam.velia.runtime

import io.github.bindglam.velia.engine.AnimationEngine
import io.github.bindglam.velia.engine.EventDispatcher
import io.github.bindglam.velia.engine.HitTester
import io.github.bindglam.velia.engine.LayoutEngine
import io.github.bindglam.velia.engine.OverlayHandleImpl
import io.github.bindglam.velia.engine.OverlayHost
import io.github.bindglam.velia.engine.Painter
import io.github.bindglam.velia.engine.Reconciler
import io.github.bindglam.velia.engine.UiNode
import io.github.bindglam.velia.event.CloseReason
import io.github.bindglam.velia.event.EventTarget
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.reactive.ContextKey
import io.github.bindglam.velia.reactive.Disposable
import io.github.bindglam.velia.render.DirtyFlags
import io.github.bindglam.velia.render.RenderBackend
import io.github.bindglam.velia.render.RenderFrame
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.style.Theme
import io.github.bindglam.velia.ui.ViewElement
import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicBoolean

class VeliaUiSession(
    private val player: Player,
    private val app: UiApp,
    private val backend: RenderBackend,
    private val onClosed: (VeliaUiSession) -> Unit,
    private val syncExecutor: SessionSyncExecutor = SessionSyncExecutor.INLINE,
    private val actorExecutor: Executor = Executor { it.run() },
) : UiSession, OverlayHost {

    private enum class ActionKind {
        INPUT,
        TICK,
    }

    private class QueuedAction(
        val kind: ActionKind,
        val task: () -> Unit,
    )

    private val id: UUID = UUID.randomUUID()
    private val open = AtomicBoolean(true)
    private val stateLock = Any()
    private val actionQueue = ConcurrentLinkedQueue<QueuedAction>()
    private val drainScheduled = AtomicBoolean(false)
    private val tickQueued = AtomicBoolean(false)

    private var mounted: Boolean = false
    private var taskDisposable: Disposable = Disposable.NOOP

    private val reconciler = Reconciler(this, this)
    private val layoutEngine = LayoutEngine()
    private val animationEngine = AnimationEngine()
    private val hitTester = HitTester()
    private val eventDispatcher = EventDispatcher(this, hitTester)
    private val painter = Painter()

    private val baseContext: Map<ContextKey<*>, Any?> = mapOf(Theme.CONTEXT_KEY to app.theme())
    private val overlays = mutableListOf<OverlayHandleImpl>()

    lateinit var rootNode: UiNode
        private set

    private var keyBounds: Map<String, Rect> = emptyMap()
    private var backdropProgress: Float = 0f
    private var frameCounter: Long = 0L
    private var lastCommittedCursor: Vec2 = app.cursor().initialPosition()
    private val rebuildRequested = AtomicBoolean(false)
    private val overlaysDirty = AtomicBoolean(false)

    var lastFrame: RenderFrame? = null
        private set

    internal fun attachTask(disposable: Disposable) {
        this.taskDisposable = disposable
    }

    fun mount() {
        synchronized(stateLock) {
            check(!mounted) { "Session already mounted" }
            mounted = true

            val rootElement = ViewElement("__root__", Modifier.empty(), app.root())
            rootNode = reconciler.reconcile(null, rootElement, null, baseContext)
            reconcileOverlays()

            keyBounds = layoutEngine.layout(rootNode, overlayNodes(), app.viewport(), backend.textMetrics())
            backdropProgress = if (app.backdrop().enabled() && app.backdrop().fadeTicks() == 0) 1f else 0f

            val initialFrame = painter.paint(frameCounter, this, rootNode, overlayNodes(), keyBounds, backdropProgress)
            lastFrame = initialFrame
            lastCommittedCursor = eventDispatcher.cursorPosition

            backend.mount(this)
            backend.commit(this, initialFrame)
            app.onOpen().accept(this)

            // Flush any state mutations triggered inside onOpen immediately
            if (open.get() && (rebuildRequested.get() || overlaysDirty.get() || hasDirtyTree(rootNode))) {
                flushFrame(advanceAnimations = true)
            }
        }
    }

    fun enqueueInput(action: () -> Unit) {
        if (!open.get()) return
        actionQueue.add(QueuedAction(ActionKind.INPUT, action))
        scheduleDrain()
    }

    fun enqueueTick() {
        if (!open.get()) return
        if (!tickQueued.compareAndSet(false, true)) return
        actionQueue.add(
            QueuedAction(ActionKind.TICK) {
                tickQueued.set(false)
                tick()
            },
        )
        scheduleDrain()
    }

    private fun scheduleDrain() {
        if (!open.get()) return
        if (drainScheduled.compareAndSet(false, true)) {
            actorExecutor.execute { drainQueue() }
        }
    }

    private fun drainQueue() {
        try {
            var processed = 0
            var ranInput = false
            while (processed < MAX_DRAIN_BATCH && open.get()) {
                val action = actionQueue.poll() ?: break
                processed++
                when (action.kind) {
                    ActionKind.INPUT -> {
                        synchronized(stateLock) {
                            if (open.get() && mounted) {
                                action.task()
                                ranInput = true
                            }
                        }
                    }

                    ActionKind.TICK -> {
                        ranInput = false
                        action.task()
                    }
                }
            }
            if (ranInput && open.get()) {
                synchronized(stateLock) {
                    if (open.get() && mounted) {
                        flushFrame(advanceAnimations = false)
                    }
                }
            }
        } finally {
            drainScheduled.set(false)
            if (open.get() && actionQueue.isNotEmpty() && drainScheduled.compareAndSet(false, true)) {
                actorExecutor.execute { drainQueue() }
            }
        }
    }

    fun tick() {
        synchronized(stateLock) {
            if (!open.get() || !mounted) return

            app.onTick().accept(this)
            if (!open.get()) return

            eventDispatcher.refreshModelPartHover(rootNode, overlayNodes())
            flushFrame(advanceAnimations = true)
        }
    }

    fun flushFrame(advanceAnimations: Boolean = true) {
        synchronized(stateLock) {
            if (!open.get() || !mounted) return

            var needsLayout = false
            var needsPaint = false

            if (rebuildRequested.compareAndSet(true, false) || hasDirtyFlag(rootNode, DirtyFlags.RECONCILE)) {
                rootNode = reconciler.reconcile(rootNode, rootNode.element, null, baseContext)
                needsLayout = true
                needsPaint = true
            }

            if (overlaysDirty.compareAndSet(true, false)) {
                reconcileOverlays()
                needsLayout = true
                needsPaint = true
            }

            if (needsLayout || hasDirtyFlag(rootNode, DirtyFlags.LAYOUT) || overlayNodes().any { hasDirtyFlag(it, DirtyFlags.LAYOUT) }) {
                keyBounds = layoutEngine.layout(rootNode, overlayNodes(), app.viewport(), backend.textMetrics())
                needsPaint = true
            }

            if (advanceAnimations) {
                val animResult = animationEngine.tick(rootNode, overlayNodes(), app.backdrop(), backdropProgress)
                if (animResult.anyAnimated) {
                    backdropProgress = animResult.backdropProgress
                    needsPaint = true
                }
            }

            val currentCursor = eventDispatcher.cursorPosition
            if (currentCursor != lastCommittedCursor) {
                lastCommittedCursor = currentCursor
                needsPaint = true
            }

            if (needsPaint || hasDirtyFlag(rootNode, DirtyFlags.PAINT) || overlayNodes().any { hasDirtyFlag(it, DirtyFlags.PAINT) }) {
                frameCounter++
                val frame = painter.paint(frameCounter, this, rootNode, overlayNodes(), keyBounds, backdropProgress)
                lastFrame = frame
                backend.commit(this, frame)
            }
        }
    }

    fun handlePointerMove(screenPos: Vec2) {
        synchronized(stateLock) {
            if (!open.get() || !mounted) return
            val vp = app.viewport()
            val clamped = Vec2.of(
                screenPos.x().coerceIn(0f, vp.logicalWidth()),
                screenPos.y().coerceIn(0f, vp.logicalHeight()),
            )
            eventDispatcher.handlePointerMove(clamped, rootNode, overlayNodes())
        }
    }

    fun handlePointerDelta(delta: Vec2) {
        synchronized(stateLock) {
            if (!open.get() || !mounted) return
            val sens = app.cursor().sensitivity()
            val next = eventDispatcher.cursorPosition.add(delta.scale(sens))
            handlePointerMove(next)
        }
    }

    fun handlePointerDown(button: MouseButton) {
        synchronized(stateLock) {
            if (!open.get() || !mounted) return
            eventDispatcher.handlePointerDown(button, rootNode, overlayNodes())
        }
    }

    fun handlePointerUp(button: MouseButton) {
        synchronized(stateLock) {
            if (!open.get() || !mounted) return
            eventDispatcher.handlePointerUp(button, rootNode, overlayNodes())
        }
    }

    fun handleWheel(deltaX: Float, deltaY: Float) {
        synchronized(stateLock) {
            if (!open.get() || !mounted) return
            eventDispatcher.handleWheel(deltaX, deltaY, rootNode, overlayNodes())
        }
    }

    fun handleSneak() {
        synchronized(stateLock) {
            if (!open.get()) return
            if (app.input().closeOnSneak()) {
                close(CloseReason.SNEAK)
            }
        }
    }

    override fun sessionId(): UUID = id

    override fun player(): Player = player

    override fun app(): UiApp = app

    override fun isOpen(): Boolean = open.get()

    override fun cursorPosition(): Vec2 = synchronized(stateLock) { eventDispatcher.cursorPosition }

    override fun isDragging(): Boolean = synchronized(stateLock) { eventDispatcher.isDragging() }

    override fun hoveredTarget(): EventTarget? = synchronized(stateLock) { eventDispatcher.hoveredNode }

    override fun capturedTarget(): EventTarget? = synchronized(stateLock) { eventDispatcher.capturedNode }

    override fun boundsOf(elementKey: String): Rect? = synchronized(stateLock) { keyBounds[elementKey] }

    override fun setPointerCapture(target: EventTarget) {
        synchronized(stateLock) {
            eventDispatcher.setPointerCapture(target)
        }
    }

    override fun releasePointerCapture() {
        synchronized(stateLock) {
            eventDispatcher.releasePointerCapture()
        }
    }

    override fun requestRebuild() {
        rebuildRequested.set(true)
    }

    override fun runSync(action: Runnable) {
        syncExecutor.runSync(player, action)
    }

    override fun close() {
        close(CloseReason.PLUGIN)
    }

    override fun close(reason: CloseReason) {
        if (!open.compareAndSet(true, false)) return

        taskDisposable.dispose()
        taskDisposable = Disposable.NOOP

        synchronized(stateLock) {
            actionQueue.clear()
            tickQueued.set(false)
            if (mounted) {
                mounted = false
                reconciler.unmount(rootNode)
                for (handle in overlays.toList()) {
                    handle.rootNode?.let { reconciler.unmount(it) }
                    handle.rootNode = null
                }
                overlays.clear()
                backend.unmount(this)
            }
        }

        onClosed(this)
        try {
            app.onClose().accept(this, reason)
        } catch (_: Throwable) {
        }
    }

    override fun addOverlay(handle: OverlayHandleImpl) {
        synchronized(stateLock) {
            overlays.add(handle)
            overlaysDirty.set(true)
        }
    }

    override fun removeOverlay(handle: OverlayHandleImpl) {
        synchronized(stateLock) {
            if (overlays.remove(handle)) {
                handle.rootNode?.let { reconciler.unmount(it) }
                handle.rootNode = null
                overlaysDirty.set(true)
            }
        }
    }

    override fun onOverlayUpdated(handle: OverlayHandleImpl) {
        synchronized(stateLock) {
            overlaysDirty.set(true)
        }
    }

    private fun reconcileOverlays() {
        for (handle in overlays.toList()) {
            handle.rootNode = reconciler.reconcile(handle.rootNode, handle.element, null, baseContext)
        }
    }

    private fun overlayNodes(): List<UiNode> = overlays.mapNotNull { it.rootNode }

    private fun hasDirtyTree(node: UiNode): Boolean = node.dirtyFlags.isNotEmpty() || node.children.any { hasDirtyTree(it) }

    private fun hasDirtyFlag(node: UiNode, flag: DirtyFlags): Boolean {
        if (node.dirtyFlags.contains(flag)) return true
        for (child in node.children) {
            if (hasDirtyFlag(child, flag)) return true
        }
        return false
    }

    companion object {
        private const val MAX_DRAIN_BATCH = 64
    }
}
