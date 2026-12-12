package io.github.bindglam.velia.dsl

import io.github.bindglam.velia.event.CloseReason
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.runtime.BackdropConfig
import io.github.bindglam.velia.runtime.CursorConfig
import io.github.bindglam.velia.runtime.InputConfig
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.runtime.UiSession
import io.github.bindglam.velia.style.Theme
import io.github.bindglam.velia.ui.BuildContext
import io.github.bindglam.velia.ui.Element
import io.github.bindglam.velia.ui.View
import net.kyori.adventure.key.Key

/** Builder DSL for [BackdropConfig]. */
@VeliaDsl
class BackdropDsl {
    private val builder = BackdropConfig.builder()

    var enabled: Boolean = BackdropConfig.DEFAULT.enabled()
        set(value) { field = value; builder.enabled(value) }
    var blurRadius: Float = BackdropConfig.DEFAULT.blurRadius()
        set(value) { field = value; builder.blurRadius(value) }
    var vignetteStrength: Float = BackdropConfig.DEFAULT.vignetteStrength()
        set(value) { field = value; builder.vignetteStrength(value) }
    var tint: Rgba = BackdropConfig.DEFAULT.tint()
        set(value) { field = value; builder.tint(value) }
    var fadeTicks: Int = BackdropConfig.DEFAULT.fadeTicks()
        set(value) { field = value; builder.fadeTicks(value) }

    internal fun build(): BackdropConfig = builder.build()
}

/** Builder DSL for [CursorConfig]. */
@VeliaDsl
class CursorDsl {
    private val builder = CursorConfig.builder()

    var modelKey: Key? = CursorConfig.DEFAULT.modelKey()
        set(value) { field = value; builder.modelKey(value) }
    var size: Float = CursorConfig.DEFAULT.size()
        set(value) { field = value; builder.size(value) }
    var sensitivity: Float = CursorConfig.DEFAULT.sensitivity()
        set(value) { field = value; builder.sensitivity(value) }
    var hotspot: Vec2 = CursorConfig.DEFAULT.hotspot()
        set(value) { field = value; builder.hotspot(value) }
    var initialPosition: Vec2 = CursorConfig.DEFAULT.initialPosition()
        set(value) { field = value; builder.initialPosition(value) }

    internal fun build(): CursorConfig = builder.build()
}

/** Builder DSL for [InputConfig]. */
@VeliaDsl
class InputDsl {
    private val builder = InputConfig.builder()

    var closeOnSneak: Boolean = InputConfig.DEFAULT.closeOnSneak()
        set(value) { field = value; builder.closeOnSneak(value) }
    var lockMovement: Boolean = InputConfig.DEFAULT.lockMovement()
        set(value) { field = value; builder.lockMovement(value) }
    var hideFirstPersonHand: Boolean = InputConfig.DEFAULT.hideFirstPersonHand()
        set(value) { field = value; builder.hideFirstPersonHand(value) }
    var dragUsesItemUsePacket: Boolean = InputConfig.DEFAULT.dragUsesItemUsePacket()
        set(value) { field = value; builder.dragUsesItemUsePacket(value) }
    var dragThresholdPx: Float = InputConfig.DEFAULT.dragThresholdPx()
        set(value) { field = value; builder.dragThresholdPx(value) }

    internal fun build(): InputConfig = builder.build()
}

/** Builder DSL for [UiApp]. */
@VeliaDsl
class UiAppDsl(private val id: String) {
    var viewport: Viewport = Viewport.FULL_HD
    var theme: Theme = Theme.DEFAULT
    var backdrop: BackdropConfig = BackdropConfig.DEFAULT
    var cursor: CursorConfig = CursorConfig.DEFAULT
    var input: InputConfig = InputConfig.DEFAULT

    private var rootView: View? = null
    private var openHandler: (UiSession) -> Unit = {}
    private var tickHandler: (UiSession) -> Unit = {}
    private var closeHandler: (UiSession, CloseReason) -> Unit = { _, _ -> }

    fun theme(block: ThemeDsl.() -> Unit) {
        theme = ThemeDsl().apply(block).build()
    }

    fun backdrop(block: BackdropDsl.() -> Unit) {
        backdrop = BackdropDsl().apply(block).build()
    }

    fun cursor(block: CursorDsl.() -> Unit) {
        cursor = CursorDsl().apply(block).build()
    }

    fun input(block: InputDsl.() -> Unit) {
        input = InputDsl().apply(block).build()
    }

    fun onOpen(handler: (UiSession) -> Unit) { openHandler = handler }
    fun onTick(handler: (UiSession) -> Unit) { tickHandler = handler }
    fun onClose(handler: (UiSession, CloseReason) -> Unit) { closeHandler = handler }

    fun root(view: View) {
        rootView = view
    }

    fun root(
        onMount: ((BuildContext) -> Unit)? = null,
        onUnmount: ((BuildContext) -> Unit)? = null,
        build: BuildContext.() -> Element,
    ) {
        rootView = uiView(onMount, onUnmount, build)
    }

    internal fun build(): UiApp {
        val view = rootView ?: throw IllegalStateException("UiApp '$id' requires a root view")
        return UiApp.builder(id, view)
            .viewport(viewport)
            .theme(theme)
            .backdrop(backdrop)
            .cursor(cursor)
            .input(input)
            .onOpen(openHandler)
            .onTick(tickHandler)
            .onClose(closeHandler)
            .build()
    }
}

/** Creates a [UiApp] via [UiAppDsl]. */
fun uiApp(id: String, block: UiAppDsl.() -> Unit): UiApp =
    UiAppDsl(id).apply(block).build()

/** Creates a [View] from Kotlin lambdas. */
fun uiView(
    onMount: ((BuildContext) -> Unit)? = null,
    onUnmount: ((BuildContext) -> Unit)? = null,
    build: BuildContext.() -> Element,
): View = object : View {
    override fun build(context: BuildContext): Element = context.build()

    override fun onMount(context: BuildContext) {
        onMount?.invoke(context)
    }

    override fun onUnmount(context: BuildContext) {
        onUnmount?.invoke(context)
    }
}
