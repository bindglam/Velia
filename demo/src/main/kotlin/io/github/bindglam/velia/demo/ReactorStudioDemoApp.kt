package io.github.bindglam.velia.demo

import io.github.bindglam.velia.animation.AnimationSpec
import io.github.bindglam.velia.animation.Easing
import io.github.bindglam.velia.animation.Transition
import io.github.bindglam.velia.animation.TransitionProperty
import io.github.bindglam.velia.event.CloseReason
import io.github.bindglam.velia.geometry.Insets
import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Size2D
import io.github.bindglam.velia.geometry.Transform2D
import io.github.bindglam.velia.geometry.Transform3D
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.geometry.Vec3
import io.github.bindglam.velia.layout.BoxConstraints
import io.github.bindglam.velia.layout.LayoutNode
import io.github.bindglam.velia.layout.LayoutPolicy
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.reactive.MutableState
import io.github.bindglam.velia.reactive.State
import io.github.bindglam.velia.runtime.BackdropConfig
import io.github.bindglam.velia.runtime.InputConfig
import io.github.bindglam.velia.runtime.UiApp
import io.github.bindglam.velia.style.AlignItems
import io.github.bindglam.velia.style.Border
import io.github.bindglam.velia.style.CornerRadius
import io.github.bindglam.velia.style.InteractionState
import io.github.bindglam.velia.style.JustifyContent
import io.github.bindglam.velia.style.Length
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.style.OutlineStyle
import io.github.bindglam.velia.style.PointerEvents
import io.github.bindglam.velia.style.ScrollbarStyle
import io.github.bindglam.velia.style.Style
import io.github.bindglam.velia.style.TextAlign
import io.github.bindglam.velia.style.Theme
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.BuildContext
import io.github.bindglam.velia.ui.Callout
import io.github.bindglam.velia.ui.ContextProvider
import io.github.bindglam.velia.ui.Element
import io.github.bindglam.velia.ui.EmptyElement
import io.github.bindglam.velia.ui.Flex
import io.github.bindglam.velia.ui.ItemIcon
import io.github.bindglam.velia.ui.Model3D
import io.github.bindglam.velia.ui.ModelPart
import io.github.bindglam.velia.ui.OverlayHandle
import io.github.bindglam.velia.ui.OverlayPortal
import io.github.bindglam.velia.ui.ProjectedAnchor
import io.github.bindglam.velia.ui.ScrollArea
import io.github.bindglam.velia.ui.Stack
import io.github.bindglam.velia.ui.Text
import io.github.bindglam.velia.ui.View
import io.github.bindglam.velia.ui.ViewElement
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Flagship "에테르 코어 공방" UI demo showcasing Velia's declarative layout, custom LayoutPolicy,
 * spring & tween transitions, pointer-captured sliders/windows, ContextProvider themes,
 * State.derived telemetry, 20 TPS live animation, multi-layer OverlayPortals, imperative toasts,
 * and interactive 5-part 3D hologram projection with live Callouts.
 */
object ReactorStudioDemoApp {

    private const val SHELL_WIDTH = 1580f
    private const val SHELL_HEIGHT = 840f
    private const val SIDE_PANEL_WIDTH = 450f
    private const val SIDE_PANEL_INNER = 418f
    private const val CENTER_PANEL_WIDTH = 652f
    private const val BODY_HEIGHT = 764f

    private enum class ThemePreset(
        val id: String,
        val label: String,
        val glowColor: Rgba,
        val secondaryTint: Rgba,
        val theme: Theme,
    ) {
        CYAN(
            id = "cyan",
            label = "사이버 시안",
            glowColor = Rgba.hex(0x0EA5E9, 0.45f),
            secondaryTint = Rgba.hex(0x38BDF8),
            theme = Theme.builder()
                .surfaceColor(Rgba.hex(0x0E1B30, 0.88f))
                .surfaceHoverColor(Rgba.hex(0x183052, 0.94f))
                .accentColor(Rgba.hex(0x38BDF8))
                .textPrimary(Rgba.WHITE)
                .textSecondary(Rgba.hex(0x93C5FD))
                .borderColor(Rgba.hex(0x265480, 0.82f))
                .cornerRadius(CornerRadius.all(14f))
                .scrollbarStyle(
                    ScrollbarStyle.builder()
                        .width(6f)
                        .thumbColor(Rgba.hex(0x38BDF8, 0.55f))
                        .thumbHoverColor(Rgba.hex(0x38BDF8, 0.85f))
                        .thumbDragColor(Rgba.hex(0x7DD3FC))
                        .build(),
                )
                .build(),
        ),
        AMBER(
            id = "amber",
            label = "솔라 앰버",
            glowColor = Rgba.hex(0xF59E0B, 0.45f),
            secondaryTint = Rgba.hex(0xFFB84D),
            theme = Theme.builder()
                .surfaceColor(Rgba.hex(0x1F1812, 0.88f))
                .surfaceHoverColor(Rgba.hex(0x33261B, 0.94f))
                .accentColor(Rgba.hex(0xFFB84D))
                .textPrimary(Rgba.WHITE)
                .textSecondary(Rgba.hex(0xFCD34D))
                .borderColor(Rgba.hex(0x7A5428, 0.82f))
                .cornerRadius(CornerRadius.all(14f))
                .scrollbarStyle(
                    ScrollbarStyle.builder()
                        .width(6f)
                        .thumbColor(Rgba.hex(0xFFB84D, 0.55f))
                        .thumbHoverColor(Rgba.hex(0xFFB84D, 0.85f))
                        .thumbDragColor(Rgba.hex(0xFDE68A))
                        .build(),
                )
                .build(),
        ),
        CRIMSON(
            id = "crimson",
            label = "크림슨 코어",
            glowColor = Rgba.hex(0xE11D48, 0.45f),
            secondaryTint = Rgba.hex(0xFB7185),
            theme = Theme.builder()
                .surfaceColor(Rgba.hex(0x21111C, 0.88f))
                .surfaceHoverColor(Rgba.hex(0x3A1D2F, 0.94f))
                .accentColor(Rgba.hex(0xFB7185))
                .textPrimary(Rgba.WHITE)
                .textSecondary(Rgba.hex(0xFDA4AF))
                .borderColor(Rgba.hex(0x7F2B47, 0.82f))
                .cornerRadius(CornerRadius.all(14f))
                .scrollbarStyle(
                    ScrollbarStyle.builder()
                        .width(6f)
                        .thumbColor(Rgba.hex(0xFB7185, 0.55f))
                        .thumbHoverColor(Rgba.hex(0xFB7185, 0.85f))
                        .thumbDragColor(Rgba.hex(0xFECDD3))
                        .build(),
                )
                .build(),
        ),
    }

    private enum class ModuleSlot(val id: String, val label: String) {
        CORE("core", "코어"),
        STABILIZER("stabilizer", "안정기"),
        COIL("coil", "공명체"),
    }

    private data class ModuleSpec(
        val id: String,
        val name: String,
        val slot: ModuleSlot,
        val powerMw: Int,
        val stabilityBonus: Int,
        val summary: String,
        val material: Material,
        val badgeColor: Rgba,
    )

    private enum class MatrixMode(val id: String, val label: String) {
        ORBIT("orbit", "원형 궤도"),
        GRID("grid", "2×3 격자"),
        WAVE("wave", "사인 파동"),
    }

    private data class ReactorMetrics(
        val totalMw: Int,
        val stabilityPct: Int,
        val efficiencyPct: Int,
    )

    private class ResonanceMatrixLayoutPolicy(private val mode: MatrixMode) : LayoutPolicy {
        override fun layout(container: LayoutNode, constraints: BoxConstraints): Size2D {
            val w = if (constraints.hasBoundedWidth()) constraints.maxWidth() else SIDE_PANEL_INNER
            val h = if (constraints.hasBoundedHeight()) constraints.maxHeight() else 206f
            val children = container.children()
            val childConstraint = BoxConstraints.loose(w, h)

            for (i in children.indices) {
                val child = children[i]
                val size = child.measure(childConstraint)
                val (cx, cy) = when (mode) {
                    MatrixMode.ORBIT -> {
                        val angle = -PI / 2.0 + (i.toDouble() * PI / 3.0)
                        val rx = 140.0
                        val ry = 70.0
                        (w * 0.5f + (cos(angle) * rx).toFloat()) to (h * 0.5f + (sin(angle) * ry).toFloat())
                    }
                    MatrixMode.GRID -> {
                        val col = i % 3
                        val row = i / 3
                        (76f + col * 133f) to (64f + row * 78f)
                    }
                    MatrixMode.WAVE -> {
                        val px = 50f + i * 63.5f
                        val py = h * 0.5f + (sin(i * 1.15) * 60.0).toFloat()
                        px to py
                    }
                }
                val x = (cx - size.width() * 0.5f).coerceIn(8f, max(8f, w - size.width() - 8f))
                val y = (cy - size.height() * 0.5f).coerceIn(8f, max(8f, h - size.height() - 8f))
                child.place(x, y)
            }
            return constraints.constrain(Size2D.of(w, h))
        }
    }

    fun create(headless: Boolean = false): UiApp {
        val modules = buildModules()
        val themePreset = State.mutable(ThemePreset.CYAN)
        val categoryFilter = State.mutable<ModuleSlot?>(null)

        val equippedCore = State.mutable(modules[0])
        val equippedNorth = State.mutable(modules[3])
        val equippedSouth = State.mutable(modules[4])
        val equippedCoil = State.mutable(modules[7])
        val scrollOffset = State.mutable(0f)

        val explodeRatio = State.mutable(0f)
        val orbitSpeed = State.mutable(1.0f)
        val spinSpeed = State.mutable(1.2f)
        val tickCount = State.mutable(0L)
        val orbitAngleRad = State.mutable(0f)

        val hoveredPart = State.mutable<String?>(null)
        val pinnedPart = State.mutable<String?>(null)
        val blueprintMode = State.mutable(false)
        val resetEpoch = State.mutable(0)

        val matrixMode = State.mutable(MatrixMode.ORBIT)
        val activeMatrixNodes = State.mutable(setOf(0, 1, 2, 3, 4, 5))

        val telemetryOpen = State.mutable(false)
        val telemetryPos = State.mutable(Vec2.of(1260f, 118f))
        val overclockModalOpen = State.mutable(false)
        val overdriveTicks = State.mutable(0)

        var overlayContext: BuildContext? = null
        var toastHandle: OverlayHandle? = null
        var toastTicksRemaining = 0

        val derivedMetrics: State<ReactorMetrics> = State.derived(
            {
                val core = equippedCore.get()
                val north = equippedNorth.get()
                val south = equippedSouth.get()
                val coil = equippedCoil.get()
                val nodes = activeMatrixNodes.get()
                val explode = explodeRatio.get()
                val overdrive = overdriveTicks.get() > 0

                val baseMw = core.powerMw + north.powerMw + south.powerMw + coil.powerMw * 2
                val nodeFactor = 0.55f + nodes.size * 0.075f
                val odFactor = if (overdrive) 1.65f else 1.0f
                val totalMw = (baseMw * nodeFactor * odFactor).roundToInt()

                val rawStability = 42 +
                    (core.stabilityBonus + north.stabilityBonus + south.stabilityBonus + coil.stabilityBonus) / 2 +
                    nodes.size * 4 -
                    (explode * 22f).roundToInt() -
                    (if (overdrive) 24 else 0)
                val stabilityPct = rawStability.coerceIn(15, 100)

                val synergyBonus = if (north.id != south.id) 10 else 0
                val rawEfficiency = ((nodes.size / 6f) * 85f).roundToInt() + synergyBonus + (if (overdrive) 5 else 0)
                val efficiencyPct = rawEfficiency.coerceIn(0, 100)

                ReactorMetrics(totalMw, stabilityPct, efficiencyPct)
            },
            equippedCore,
            equippedNorth,
            equippedSouth,
            equippedCoil,
            activeMatrixNodes,
            explodeRatio,
            overdriveTicks,
        )

        fun pushToast(message: String, accentColor: Rgba) {
            toastHandle?.dispose()
            toastHandle = null
            val hostCtx = overlayContext ?: return
            val toastElem = Stack.builder()
                .justify(JustifyContent.CENTER)
                .align(AlignItems.END)
                .modifier(
                    Modifier.fill()
                        .padding(Insets.of(0f, 0f, 24f, 0f))
                        .pointerEvents(PointerEvents.NONE),
                )
                .child(
                    Box.builder()
                        .key("studio-toast")
                        .modifier(
                            Modifier.empty()
                                .padding(Insets.symmetric(10f, 18f))
                                .rounded(10f)
                                .background(Rgba.hex(0x070D19, 0.94f))
                                .border(Border.of(1.5f, accentColor))
                                .pointerEvents(PointerEvents.NONE),
                        )
                        .child(
                            Text.of(Component.text(message, NamedTextColor.WHITE, TextDecoration.BOLD))
                                .key("studio-toast-text")
                                .fontSize(13f)
                                .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                        )
                        .build(),
                )
                .build()
            toastHandle = hostCtx.showOverlay(toastElem)
            toastTicksRemaining = 50
        }

        // Isolated 20 TPS pulsing indicator in top bar
        val pulseDotView = View { ctx ->
            val t = ctx.watch(tickCount)
            val preset = ctx.watch(themePreset)
            val overdrive = ctx.watch(overdriveTicks) > 0
            val theme = ctx.theme()
            val pulse = 0.85f + 0.28f * sin(t * (if (overdrive) 0.55 else 0.25)).toFloat()
            val dotColor = if (overdrive) Rgba.hex(0xFB7185) else theme.accentColor()
            Box.empty()
                .key("pulse-dot-${preset.id}")
                .modifier(
                    Modifier.empty()
                        .size(10f, 10f)
                        .rounded(5f)
                        .background(dotColor)
                        .transform(Transform2D.IDENTITY.withScale(Vec2.of(pulse, pulse))),
                )
        }

        // Isolated 3D hologram viewport to avoid full-tree rebuilds at 20 TPS
        val reactorViewportView = View { ctx ->
            val t = ctx.watch(tickCount)
            val angle = ctx.watch(orbitAngleRad)
            val explode = ctx.watch(explodeRatio)
            val spin = ctx.watch(spinSpeed)
            val core = ctx.watch(equippedCore)
            val north = ctx.watch(equippedNorth)
            val south = ctx.watch(equippedSouth)
            val coil = ctx.watch(equippedCoil)
            val pinned = ctx.watch(pinnedPart)
            val overdrive = ctx.watch(overdriveTicks) > 0
            val epoch = ctx.watch(resetEpoch)
            val preset = ctx.watch(themePreset)
            val theme = ctx.theme()

            val effectiveSpin = spin * (if (overdrive) 2.2f else 1.0f)
            val corePulse = 1f + 0.06f * sin(t * (if (overdrive) 0.45 else 0.22)).toFloat()
            val vertSpread = 0.56f + explode * 0.42f
            val orbitRadius = 0.64f + explode * 0.42f
            val glowColor = if (overdrive) Rgba.hex(0xE11D48, 0.58f) else preset.glowColor
            val pinOutline = OutlineStyle.of(Rgba.hex(0xFFD166), 2.5f)
            val overdriveOutline = OutlineStyle.of(Rgba.hex(0xFB7185), 2.5f)
            val hoverOutlineColor = theme.accentColor()

            fun persistentOutline(partId: String): OutlineStyle {
                return when {
                    overdrive -> overdriveOutline
                    pinned == partId -> pinOutline
                    else -> OutlineStyle.NONE
                }
            }

            fun buildPart(
                partId: String,
                spec: ModuleSpec,
                translation: Vec3,
                rotation: Vec3,
                scale: Vec3,
            ): ModelPart {
                val builder = ModelPart.builder(partId)
                if (headless) {
                    builder.model(Key.key("minecraft", spec.material.key.key))
                } else {
                    builder.item(ItemStack.of(spec.material))
                }
                return builder
                    .localTransform(Transform3D(translation, rotation, scale))
                    .hitbox(Vec3.of(1.0f, 1.0f, 1.0f), Vec3.ZERO)
                    .normalOutline(persistentOutline(partId))
                    .hoverOutline(OutlineStyle.of(hoverOutlineColor, 2.5f))
                    .onHoverEnter { hoveredPart.set(partId) }
                    .onHoverExit { if (hoveredPart.get() == partId) hoveredPart.set(null) }
                    .onClick {
                        val nextPin = if (pinnedPart.get() == partId) null else partId
                        pinnedPart.set(nextPin)
                        if (nextPin != null) {
                            pushToast("${partLabel(partId)} 주석을 고정했습니다.", theme.accentColor())
                        }
                    }
                    .build()
            }

            val model = Model3D.builder()
                .key("reactor-model-$epoch")
                .modifier(Modifier.fill())
                .dragToRotate(true)
                .spinVelocity(Vec3.of(0f, effectiveSpin, 0f))
                .ambientGlow(glowColor, if (overdrive) 44f else 36f)
                .part(
                    buildPart(
                        partId = "core",
                        spec = core,
                        translation = Vec3.of(0f, 0.04f * sin(t * 0.18).toFloat(), 0f),
                        rotation = Vec3.ZERO,
                        scale = Vec3.of(0.86f * corePulse, 0.86f * corePulse, 0.86f * corePulse),
                    ),
                )
                .part(
                    buildPart(
                        partId = "north",
                        spec = north,
                        translation = Vec3.of(0f, vertSpread, 0f),
                        rotation = Vec3.of(0f, (t * 3f) % 360f, 0f),
                        scale = Vec3.of(0.48f, 0.48f, 0.48f),
                    ),
                )
                .part(
                    buildPart(
                        partId = "south",
                        spec = south,
                        translation = Vec3.of(0f, -vertSpread, 0f),
                        rotation = Vec3.of(0f, (-t * 3f) % 360f, 0f),
                        scale = Vec3.of(0.48f, 0.48f, 0.48f),
                    ),
                )
                .part(
                    buildPart(
                        partId = "east",
                        spec = coil,
                        translation = Vec3.of(
                            cos(angle.toDouble()).toFloat() * orbitRadius,
                            sin((angle * 2f).toDouble()).toFloat() * 0.09f,
                            sin(angle.toDouble()).toFloat() * orbitRadius * 0.45f,
                        ),
                        rotation = Vec3.of(0f, 0f, 20f),
                        scale = Vec3.of(0.45f, 0.45f, 0.45f),
                    ),
                )
                .part(
                    buildPart(
                        partId = "west",
                        spec = coil,
                        translation = Vec3.of(
                            cos(angle + PI).toFloat() * orbitRadius,
                            sin(angle * 2f + PI).toFloat() * 0.09f,
                            sin(angle + PI).toFloat() * orbitRadius * 0.45f,
                        ),
                        rotation = Vec3.of(0f, 0f, -20f),
                        scale = Vec3.of(0.45f, 0.45f, 0.45f),
                    ),
                )
                .build()

            Stack.builder()
                .modifier(Modifier.fill())
                .child(model)
                .child(
                    Text.of(Component.text("우클릭 드래그: 3D 회전", NamedTextColor.GRAY))
                        .key("hud-legend-top")
                        .fontSize(11f)
                        .modifier(
                            Modifier.empty()
                                .absolute(Length.px(10f), Length.px(8f))
                                .pointerEvents(PointerEvents.NONE),
                        ),
                )
                .child(
                    Text.of(Component.text("파츠 클릭: 주석 고정 · 호버: 외곽선", NamedTextColor.GRAY))
                        .key("hud-legend-bottom")
                        .fontSize(11f)
                        .modifier(
                            Modifier.empty()
                                .absolute(Length.px(10f), Length.px(566f))
                                .pointerEvents(PointerEvents.NONE),
                        ),
                )
                .build()
        }

        // Isolated 20 TPS live audio/energy spectrum
        val waveformView = View { ctx ->
            val t = ctx.watch(tickCount)
            val speed = ctx.watch(orbitSpeed)
            val activeNodes = ctx.watch(activeMatrixNodes)
            val overdrive = ctx.watch(overdriveTicks) > 0
            ctx.watch(themePreset)
            val theme = ctx.theme()

            val nodeScale = 0.35f + (activeNodes.size / 6f) * 0.65f
            val freq = 0.22 + speed * 0.14 + (if (overdrive) 0.25 else 0.0)
            val barColor = if (overdrive) Rgba.hex(0xFB7185, 0.92f) else theme.accentColor()

            val bars = (0 until 10).map { idx ->
                val wave = 0.5f + 0.5f * sin(t * freq + idx * 0.65).toFloat()
                val h = (14f + wave * 78f * nodeScale).coerceIn(12f, 94f)
                Box.empty()
                    .key("wave-bar-$idx")
                    .modifier(
                        Modifier.empty()
                            .size(28f, h)
                            .rounded(5f)
                            .background(barColor.withAlpha(0.55f + wave * 0.45f)),
                    )
            }

            Box.builder()
                .key("waveform-box")
                .modifier(
                    Modifier.empty()
                        .size(SIDE_PANEL_INNER, 118f)
                        .padding(Insets.symmetric(12f, 14f))
                        .rounded(12f)
                        .background(Rgba.hex(0x091224, 0.72f))
                        .border(Border.of(1f, theme.borderColor())),
                )
                .child(
                    Flex.rowBuilder()
                        .justify(JustifyContent.SPACE_BETWEEN)
                        .align(AlignItems.END)
                        .modifier(Modifier.fill())
                        .children(bars)
                        .build(),
                )
                .build()
        }

        // Isolated Callout layer (Layer 10)
        val calloutsView = View { ctx ->
            val hovered = ctx.watch(hoveredPart)
            val pinned = ctx.watch(pinnedPart)
            val blueprint = ctx.watch(blueprintMode)
            val epoch = ctx.watch(resetEpoch)
            val core = ctx.watch(equippedCore)
            val north = ctx.watch(equippedNorth)
            val south = ctx.watch(equippedSouth)
            val coil = ctx.watch(equippedCoil)
            val mode = ctx.watch(matrixMode)
            ctx.watch(themePreset)
            val theme = ctx.theme()

            val modelKey = "reactor-model-$epoch"
            val calloutElements = mutableListOf<Element>()

            fun partSpecFor(partId: String): ModuleSpec = when (partId) {
                "core" -> core
                "north" -> north
                "south" -> south
                else -> coil
            }

            fun makeCalloutCard(title: String, detail: String, accentColor: Rgba, width: Float): Element {
                return Box.builder()
                    .modifier(
                        Modifier.empty()
                            .width(Length.px(width))
                            .padding(10f)
                            .rounded(9f)
                            .background(Rgba.hex(0x091020, 0.94f))
                            .border(Border.of(1.5f, accentColor))
                            .pointerEvents(PointerEvents.NONE),
                    )
                    .child(
                        Flex.columnBuilder()
                            .gap(3f)
                            .modifier(Modifier.empty().fillWidth().pointerEvents(PointerEvents.NONE))
                            .child(
                                Text.of(Component.text(title, NamedTextColor.WHITE, TextDecoration.BOLD))
                                    .fontSize(13f)
                                    .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                            )
                            .child(
                                Text.of(Component.text(detail, NamedTextColor.GRAY))
                                    .fontSize(11f)
                                    .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                            )
                            .build(),
                    )
                    .build()
            }

            if (blueprint) {
                calloutElements.add(
                    Callout.builder(
                        ProjectedAnchor.modelPart(modelKey, "core"),
                        makeCalloutCard("중심 코어 · ${core.name}", "${core.powerMw} MW · ${core.summary}", theme.accentColor(), 196f),
                    )
                        .key("bp-core")
                        .offset(Vec2.of(128f, -14f))
                        .dot(theme.accentColor(), 4f)
                        .line(theme.accentColor(), 1.5f)
                        .build(),
                )
                calloutElements.add(
                    Callout.builder(
                        ProjectedAnchor.modelPart(modelKey, "north"),
                        makeCalloutCard("상단 안정기 · ${north.name}", "안정도 +${north.stabilityBonus}", Rgba.hex(0x4ADE80), 190f),
                    )
                        .key("bp-north")
                        .offset(Vec2.of(124f, -64f))
                        .dot(Rgba.hex(0x4ADE80), 4f)
                        .line(Rgba.hex(0x4ADE80), 1.5f)
                        .build(),
                )
                calloutElements.add(
                    Callout.builder(
                        ProjectedAnchor.modelPart(modelKey, "east"),
                        makeCalloutCard("위성 공명체 · ${coil.name}", "쌍둥이 궤도 ×2 (${coil.powerMw * 2} MW)", Rgba.hex(0xFFD166), 196f),
                    )
                        .key("bp-east")
                        .offset(Vec2.of(-268f, 38f))
                        .dot(Rgba.hex(0xFFD166), 4f)
                        .line(Rgba.hex(0xFFD166), 1.5f)
                        .build(),
                )
                calloutElements.add(
                    Callout.builder(
                        ProjectedAnchor.element("matrix-container", Vec2.of(0f, 0.5f)),
                        makeCalloutCard("LayoutPolicy 공명 배선", "현재 패턴: ${mode.label}", theme.textSecondary(), 184f),
                    )
                        .key("bp-matrix")
                        .offset(Vec2.of(-215f, -26f))
                        .dot(theme.textSecondary(), 4f)
                        .line(theme.textSecondary(), 1.5f)
                        .build(),
                )
            } else {
                val activeId = hovered ?: pinned
                if (activeId != null) {
                    val spec = partSpecFor(activeId)
                    val pinTag = if (pinned == activeId) " [고정]" else ""
                    val accent = if (pinned == activeId) Rgba.hex(0xFFD166) else theme.accentColor()
                    calloutElements.add(
                        Callout.builder(
                            ProjectedAnchor.modelPart(modelKey, activeId),
                            makeCalloutCard(
                                "${partLabel(activeId)}$pinTag · ${spec.name}",
                                "${spec.powerMw} MW · 안정도 +${spec.stabilityBonus} · ${spec.summary}",
                                accent,
                                216f,
                            ),
                        )
                            .key("active-part-callout")
                            .offset(Vec2.of(98f, -18f))
                            .dot(accent, 4f)
                            .line(accent, 1.5f)
                            .build(),
                    )
                }
            }

            OverlayPortal.of(
                10,
                Stack.builder()
                    .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                    .children(calloutElements)
                    .build(),
            ).key("callouts-portal")
        }

        // Isolated telemetry body inside floating draggable window
        val telemetryBodyView = View { ctx ->
            val t = ctx.watch(tickCount)
            val hovered = ctx.watch(hoveredPart)
            val pinned = ctx.watch(pinnedPart)
            val mode = ctx.watch(matrixMode)
            val metrics = ctx.watch(derivedMetrics)
            ctx.watch(themePreset)
            val cursor = ctx.session().cursorPosition()

            Flex.columnBuilder()
                .gap(6f)
                .modifier(Modifier.fill())
                .child(telemetryRow("세션 틱", "${t}t"))
                .child(telemetryRow("커서 좌표", "(${cursor.x().roundToInt()}, ${cursor.y().roundToInt()})"))
                .child(telemetryRow("매트릭스 배치", mode.label))
                .child(telemetryRow("파츠 포커스", (hovered ?: pinned)?.let { partLabel(it) } ?: "없음"))
                .child(telemetryRow("실시간 출력", "${metrics.totalMw} MW (${metrics.efficiencyPct}%)"))
                .build()
        }

        var dragGrabOffset: Vec2? = null

        val rootView = object : View {
            override fun onMount(context: BuildContext) {
                overlayContext = context
            }

            override fun onUnmount(context: BuildContext) {
                toastHandle?.dispose()
                toastHandle = null
                overlayContext = null
            }

            override fun build(ctx: BuildContext): Element {
                val preset = ctx.watch(themePreset)
                val filter = ctx.watch(categoryFilter)
                val core = ctx.watch(equippedCore)
                val north = ctx.watch(equippedNorth)
                val south = ctx.watch(equippedSouth)
                val coil = ctx.watch(equippedCoil)
                val explode = ctx.watch(explodeRatio)
                val orbit = ctx.watch(orbitSpeed)
                val spin = ctx.watch(spinSpeed)
                val mode = ctx.watch(matrixMode)
                val activeNodes = ctx.watch(activeMatrixNodes)
                val metrics = ctx.watch(derivedMetrics)
                val hovered = ctx.watch(hoveredPart)
                val pinned = ctx.watch(pinnedPart)
                val blueprint = ctx.watch(blueprintMode)
                val floatOpen = ctx.watch(telemetryOpen)
                val floatPos = ctx.watch(telemetryPos)
                val modalOpen = ctx.watch(overclockModalOpen)
                val odTicks = ctx.watch(overdriveTicks)

                val theme = preset.theme
                val accent = theme.accentColor()
                val panelBg = theme.surfaceColor()
                val panelBorder = Border.of(1.5f, theme.borderColor())
                val tween3 = Transition.of(
                    AnimationSpec.tween(3, Easing.EASE_OUT_QUAD),
                    TransitionProperty.BACKGROUND,
                    TransitionProperty.BORDER,
                    TransitionProperty.OPACITY,
                    TransitionProperty.TRANSFORM,
                )
                val springLayout = Transition.of(
                    AnimationSpec.spring(240f, 18f),
                    TransitionProperty.LAYOUT,
                    TransitionProperty.BACKGROUND,
                    TransitionProperty.BORDER,
                    TransitionProperty.TRANSFORM,
                )

                val filteredModules = if (filter == null) modules else modules.filter { it.slot == filter }

                fun isModuleEquipped(m: ModuleSpec): Boolean = when (m.slot) {
                    ModuleSlot.CORE -> core.id == m.id
                    ModuleSlot.STABILIZER -> north.id == m.id || south.id == m.id
                    ModuleSlot.COIL -> coil.id == m.id
                }

                fun equipModule(m: ModuleSpec) {
                    when (m.slot) {
                        ModuleSlot.CORE -> equippedCore.set(m)
                        ModuleSlot.STABILIZER -> {
                            if (north.id != m.id) {
                                equippedSouth.set(north)
                                equippedNorth.set(m)
                            } else {
                                equippedSouth.set(m)
                            }
                        }
                        ModuleSlot.COIL -> equippedCoil.set(m)
                    }
                    pushToast("${m.name} 장착 완료 (+${m.powerMw} MW)", accent)
                }

                fun actionPill(
                    key: String,
                    label: String,
                    selected: Boolean,
                    onClick: () -> Unit,
                ): Element {
                    return Box.builder()
                        .key(key)
                        .modifier(
                            Modifier.empty()
                                .padding(Insets.symmetric(6f, 12f))
                                .rounded(8f)
                                .background(Rgba.hex(0x16243D, 0.78f))
                                .border(Border.of(1f, theme.borderColor()))
                                .`when`(InteractionState.HOVERED, Style.background(theme.surfaceHoverColor()))
                                .`when`(InteractionState.PRESSED, Style.transform(Transform2D.IDENTITY.withScale(Vec2.of(0.96f, 0.96f))))
                                .`when`(
                                    InteractionState.SELECTED,
                                    Style.builder()
                                        .background(accent.withAlpha(0.24f))
                                        .border(Border.of(1.5f, accent))
                                        .build(),
                                )
                                .selected(selected)
                                .transition(tween3)
                                .onClick { onClick() },
                        )
                        .child(
                            Text.of(Component.text(label, if (selected) NamedTextColor.AQUA else NamedTextColor.WHITE, TextDecoration.BOLD))
                                .fontSize(12f)
                                .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                        )
                        .build()
                }

                fun buildSlider(
                    key: String,
                    label: String,
                    displayValue: String,
                    ratio: Float,
                    onRatioChange: (Float) -> Unit,
                    onWheelStep: (Float) -> Unit,
                ): Element {
                    val clampedRatio = ratio.coerceIn(0f, 1f)
                    val trackW = SIDE_PANEL_INNER
                    val fillW = max(6f, clampedRatio * trackW)
                    val thumbX = (clampedRatio * (trackW - 14f)).coerceIn(0f, trackW - 14f)
                    val sliderSpring = Transition.of(
                        AnimationSpec.spring(300f, 22f),
                        TransitionProperty.LAYOUT,
                        TransitionProperty.BACKGROUND,
                    )
                    return Flex.columnBuilder()
                        .gap(4f)
                        .modifier(Modifier.empty().fillWidth())
                        .child(
                            Flex.rowBuilder()
                                .justify(JustifyContent.SPACE_BETWEEN)
                                .modifier(Modifier.empty().fillWidth())
                                .child(
                                    Text.of(Component.text(label, NamedTextColor.GRAY))
                                        .fontSize(12f),
                                )
                                .child(
                                    Text.of(Component.text(displayValue, NamedTextColor.WHITE, TextDecoration.BOLD))
                                        .fontSize(12f),
                                )
                                .build(),
                        )
                        .child(
                            Box.builder()
                                .key(key)
                                .modifier(
                                    Modifier.empty()
                                        .size(trackW, 24f)
                                        .onPointerDown { e ->
                                            val w = max(1f, e.currentTarget().layoutBounds().width())
                                            onRatioChange((e.localPosition().x() / w).coerceIn(0f, 1f))
                                            e.session().setPointerCapture(e.currentTarget())
                                        }
                                        .onPointerMove { e ->
                                            if (e.currentTarget().hasPointerCapture()) {
                                                val w = max(1f, e.currentTarget().layoutBounds().width())
                                                onRatioChange((e.localPosition().x() / w).coerceIn(0f, 1f))
                                            }
                                        }
                                        .onPointerUp { e ->
                                            if (e.currentTarget().hasPointerCapture()) {
                                                e.session().releasePointerCapture()
                                            }
                                        }
                                        .onWheel { e ->
                                            val step = if (e.deltaY() > 0f) 0.05f else -0.05f
                                            onWheelStep(step)
                                            e.preventDefault()
                                        },
                                )
                                .child(
                                    Stack.builder()
                                        .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                                        .child(
                                            Box.empty()
                                                .key("$key-rail")
                                                .modifier(
                                                    Modifier.empty()
                                                        .size(trackW, 6f)
                                                        .rounded(3f)
                                                        .background(Rgba.hex(0x0B1324, 0.9f))
                                                        .absolute(Length.px(0f), Length.px(9f))
                                                        .pointerEvents(PointerEvents.NONE),
                                                ),
                                        )
                                        .child(
                                            Box.empty()
                                                .key("$key-fill")
                                                .modifier(
                                                    Modifier.empty()
                                                        .size(fillW, 6f)
                                                        .rounded(3f)
                                                        .background(accent)
                                                        .absolute(Length.px(0f), Length.px(9f))
                                                        .transition(sliderSpring)
                                                        .pointerEvents(PointerEvents.NONE),
                                                ),
                                        )
                                        .child(
                                            Box.empty()
                                                .key("$key-thumb")
                                                .modifier(
                                                    Modifier.empty()
                                                        .size(14f, 14f)
                                                        .rounded(7f)
                                                        .background(Rgba.WHITE)
                                                        .border(Border.of(2f, accent))
                                                        .absolute(Length.px(thumbX), Length.px(5f))
                                                        .transition(sliderSpring)
                                                        .pointerEvents(PointerEvents.NONE),
                                                ),
                                        )
                                        .build(),
                                )
                                .build(),
                        )
                        .build()
                }

                fun buildStatBar(key: String, label: String, valueText: String, pct: Int, barColor: Rgba): Element {
                    val fillW = max(8f, (pct.coerceIn(0, 100) / 100f) * SIDE_PANEL_INNER)
                    val barSpring = Transition.of(
                        AnimationSpec.spring(220f, 20f),
                        TransitionProperty.LAYOUT,
                        TransitionProperty.BACKGROUND,
                    )
                    return Flex.columnBuilder()
                        .gap(4f)
                        .modifier(Modifier.empty().fillWidth())
                        .child(
                            Flex.rowBuilder()
                                .justify(JustifyContent.SPACE_BETWEEN)
                                .modifier(Modifier.empty().fillWidth())
                                .child(Text.of(Component.text(label, NamedTextColor.GRAY)).fontSize(12f))
                                .child(Text.of(Component.text(valueText, NamedTextColor.WHITE, TextDecoration.BOLD)).fontSize(12f))
                                .build(),
                        )
                        .child(
                            Stack.builder()
                                .modifier(Modifier.empty().size(SIDE_PANEL_INNER, 10f))
                                .child(
                                    Box.empty()
                                        .key("$key-track")
                                        .modifier(
                                            Modifier.empty()
                                                .size(SIDE_PANEL_INNER, 10f)
                                                .rounded(5f)
                                                .background(Rgba.hex(0x091224, 0.85f)),
                                        ),
                                )
                                .child(
                                    Box.empty()
                                        .key("$key-fill")
                                        .modifier(
                                            Modifier.empty()
                                                .size(fillW, 10f)
                                                .rounded(5f)
                                                .background(barColor)
                                                .transition(barSpring),
                                        ),
                                )
                                .build(),
                        )
                        .build()
                }

                val topBar = Box.builder()
                    .key("top-bar")
                    .modifier(
                        Modifier.empty()
                            .size(SHELL_WIDTH, 62f)
                            .padding(Insets.symmetric(10f, 18f))
                            .rounded(14f)
                            .background(panelBg)
                            .border(panelBorder)
                            .transition(tween3),
                    )
                    .child(
                        Flex.rowBuilder()
                            .justify(JustifyContent.SPACE_BETWEEN)
                            .align(AlignItems.CENTER)
                            .modifier(Modifier.fill())
                            .child(
                                Flex.rowBuilder()
                                    .align(AlignItems.CENTER)
                                    .gap(10f)
                                    .child(ViewElement("pulse-dot-view", Modifier.empty().size(12f, 12f), pulseDotView))
                                    .child(
                                        Text.of(Component.text("에테르 코어 공방", NamedTextColor.WHITE, TextDecoration.BOLD))
                                            .key("studio-title")
                                            .fontSize(20f),
                                    )
                                    .child(
                                        Box.of(
                                            Text.of(Component.text("SHOWCASE", NamedTextColor.AQUA, TextDecoration.BOLD))
                                                .fontSize(10f),
                                        ).modifier(
                                            Modifier.empty()
                                                .padding(Insets.symmetric(3f, 7f))
                                                .rounded(6f)
                                                .background(accent.withAlpha(0.18f))
                                                .border(Border.of(1f, accent.withAlpha(0.6f))),
                                        ),
                                    )
                                    .build(),
                            )
                            .child(
                                Flex.rowBuilder()
                                    .align(AlignItems.CENTER)
                                    .gap(8f)
                                    .children(ThemePreset.entries.map { p ->
                                        actionPill("theme-${p.id}", p.label, preset == p) {
                                            themePreset.set(p)
                                            pushToast("테마 변경: ${p.label}", p.theme.accentColor())
                                        }
                                    })
                                    .build(),
                            )
                            .child(
                                Flex.rowBuilder()
                                    .align(AlignItems.CENTER)
                                    .gap(8f)
                                    .child(
                                        actionPill("btn-telemetry", "부유 텔레메트리", floatOpen) {
                                            telemetryOpen.set(!floatOpen)
                                        },
                                    )
                                    .child(
                                        actionPill("btn-overclock", if (odTicks > 0) "과부하 중" else "오버클럭", odTicks > 0) {
                                            overclockModalOpen.set(true)
                                        },
                                    )
                                    .child(
                                        Box.builder()
                                            .key("btn-close")
                                            .modifier(
                                                Modifier.empty()
                                                    .padding(Insets.symmetric(6f, 12f))
                                                    .rounded(8f)
                                                    .background(Rgba.hex(0x3B1826, 0.85f))
                                                    .border(Border.of(1f, Rgba.hex(0xFB7185, 0.7f)))
                                                    .`when`(InteractionState.HOVERED, Style.background(Rgba.hex(0x5B2138, 0.95f)))
                                                    .transition(tween3)
                                                    .onClick { e -> e.session().close(CloseReason.PLUGIN) },
                                            )
                                            .child(
                                                Text.of(Component.text("닫기", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                    .fontSize(12f)
                                                    .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                            )
                                            .build(),
                                    )
                                    .build(),
                            )
                            .build(),
                    )
                    .build()

                val filterTabs = Flex.rowBuilder()
                    .gap(6f)
                    .modifier(Modifier.empty().fillWidth())
                    .child(actionPill("filter-all", "전체", filter == null) { categoryFilter.set(null); scrollOffset.set(0f) })
                    .children(ModuleSlot.entries.map { s ->
                        actionPill("filter-${s.id}", s.label, filter == s) {
                            categoryFilter.set(s)
                            scrollOffset.set(0f)
                        }
                    })
                    .build()

                val leftPanel = Box.builder()
                    .key("left-panel")
                    .modifier(
                        Modifier.empty()
                            .size(SIDE_PANEL_WIDTH, BODY_HEIGHT)
                            .padding(16f)
                            .rounded(14f)
                            .background(panelBg)
                            .border(panelBorder)
                            .transition(tween3),
                    )
                    .child(
                        Flex.columnBuilder()
                            .gap(10f)
                            .modifier(Modifier.fill())
                            .child(
                                Text.of(Component.text("모듈 카탈로그", NamedTextColor.WHITE, TextDecoration.BOLD))
                                    .fontSize(16f),
                            )
                            .child(filterTabs)
                            .child(
                                ScrollArea.builder(
                                    Flex.columnBuilder()
                                        .gap(6f)
                                        .modifier(Modifier.empty().fillWidth())
                                        .children(filteredModules.map { m ->
                                            val equipped = isModuleEquipped(m)
                                            val iconElement: Element = if (headless) {
                                                Box.empty().modifier(
                                                    Modifier.empty()
                                                        .size(32f, 32f)
                                                        .rounded(7f)
                                                        .background(m.badgeColor.withAlpha(0.88f))
                                                        .border(Border.of(1f, Rgba.WHITE.withAlpha(0.35f)))
                                                        .pointerEvents(PointerEvents.NONE),
                                                )
                                            } else {
                                                ItemIcon.of(ItemStack.of(m.material))
                                                    .modifier(Modifier.empty().size(32f, 32f).pointerEvents(PointerEvents.NONE))
                                            }
                                            Box.builder()
                                                .key("mod-${m.id}")
                                                .modifier(
                                                    Modifier.empty()
                                                        .fillWidth()
                                                        .height(Length.px(56f))
                                                        .padding(Insets.symmetric(6f, 10f))
                                                        .rounded(9f)
                                                        .background(Rgba.hex(0x13223D, 0.74f))
                                                        .`when`(InteractionState.HOVERED, Style.background(theme.surfaceHoverColor()))
                                                        .`when`(
                                                            InteractionState.SELECTED,
                                                            Style.builder()
                                                                .border(Border.of(2f, accent))
                                                                .background(accent.withAlpha(0.18f))
                                                                .build(),
                                                        )
                                                        .`when`(InteractionState.PRESSED, Style.transform(Transform2D.IDENTITY.withScale(Vec2.of(0.98f, 0.98f))))
                                                        .selected(equipped)
                                                        .transition(tween3)
                                                        .onClick { equipModule(m) },
                                                )
                                                .child(
                                                    Flex.rowBuilder()
                                                        .align(AlignItems.CENTER)
                                                        .gap(10f)
                                                        .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                                                        .child(iconElement)
                                                        .child(
                                                            Flex.columnBuilder()
                                                                .gap(2f)
                                                                .modifier(Modifier.empty().flexGrow(1f).pointerEvents(PointerEvents.NONE))
                                                                .child(
                                                                    Text.of(Component.text(m.name, NamedTextColor.WHITE, TextDecoration.BOLD))
                                                                        .fontSize(13f)
                                                                        .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                                                )
                                                                .child(
                                                                    Text.of(Component.text("${m.slot.label} · ${m.powerMw} MW · 안정도 +${m.stabilityBonus}", NamedTextColor.GRAY))
                                                                        .fontSize(11f)
                                                                        .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                                                )
                                                                .build(),
                                                        )
                                                        .child(
                                                            if (equipped) {
                                                                Box.of(
                                                                    Text.of(Component.text("장착됨", NamedTextColor.GOLD, TextDecoration.BOLD))
                                                                        .fontSize(10f)
                                                                        .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                                                ).modifier(
                                                                    Modifier.empty()
                                                                        .padding(Insets.symmetric(3f, 6f))
                                                                        .rounded(5f)
                                                                        .background(Rgba.hex(0x091224, 0.88f))
                                                                        .pointerEvents(PointerEvents.NONE),
                                                                )
                                                            } else {
                                                                Element.empty()
                                                            },
                                                        )
                                                        .build(),
                                                )
                                                .build()
                                        })
                                        .build(),
                                )
                                    .key("module-scroll")
                                    .scrollOffset(scrollOffset)
                                    .scrollbar(theme.scrollbarStyle())
                                    .modifier(Modifier.empty().fillWidth().height(Length.px(350f)))
                                    .build(),
                            )
                            .child(
                                Text.of(Component.text("실시간 제어 (클릭 · 우클릭 드래그 · 휠)", NamedTextColor.GRAY))
                                    .fontSize(12f),
                            )
                            .child(
                                buildSlider(
                                    key = "slider-explode",
                                    label = "분해 거리",
                                    displayValue = "${(explode * 100f).roundToInt()}%",
                                    ratio = explode,
                                    onRatioChange = { explodeRatio.set(it.coerceIn(0f, 1f)) },
                                    onWheelStep = { step -> explodeRatio.set((explodeRatio.get() + step).coerceIn(0f, 1f)) },
                                ),
                            )
                            .child(
                                buildSlider(
                                    key = "slider-orbit",
                                    label = "위성 공전 속도",
                                    displayValue = String.format("%.2fx", orbit),
                                    ratio = (orbit / 3f).coerceIn(0f, 1f),
                                    onRatioChange = { orbitSpeed.set((it * 3f).coerceIn(0f, 3f)) },
                                    onWheelStep = { step -> orbitSpeed.set((orbitSpeed.get() + step * 3f).coerceIn(0f, 3f)) },
                                ),
                            )
                            .child(
                                buildSlider(
                                    key = "slider-spin",
                                    label = "모델 자전 속도",
                                    displayValue = String.format("%+.2f", spin),
                                    ratio = ((spin + 3f) / 6f).coerceIn(0f, 1f),
                                    onRatioChange = { spinSpeed.set((it * 6f - 3f).coerceIn(-3f, 3f)) },
                                    onWheelStep = { step -> spinSpeed.set((spinSpeed.get() + step * 6f).coerceIn(-3f, 3f)) },
                                ),
                            )
                            .build(),
                    )
                    .build()

                val focusPartId = hovered ?: pinned
                val centerPanel = Box.builder()
                    .key("center-panel")
                    .modifier(
                        Modifier.empty()
                            .size(CENTER_PANEL_WIDTH, BODY_HEIGHT)
                            .padding(16f)
                            .rounded(14f)
                            .background(panelBg)
                            .border(panelBorder)
                            .transition(tween3),
                    )
                    .child(
                        Flex.columnBuilder()
                            .gap(10f)
                            .modifier(Modifier.fill())
                            .child(
                                Flex.rowBuilder()
                                    .justify(JustifyContent.SPACE_BETWEEN)
                                    .align(AlignItems.CENTER)
                                    .modifier(Modifier.empty().fillWidth().height(Length.px(36f)))
                                    .child(
                                        Flex.rowBuilder()
                                            .align(AlignItems.CENTER)
                                            .gap(8f)
                                            .child(
                                                Box.of(
                                                    Text.of(Component.text("출력 ${metrics.totalMw} MW", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                        .key("center-mw-badge")
                                                        .fontSize(13f),
                                                ).modifier(
                                                    Modifier.empty()
                                                        .padding(Insets.symmetric(5f, 10f))
                                                        .rounded(7f)
                                                        .background(Rgba.hex(0x0A1426, 0.9f))
                                                        .border(Border.of(1f, accent)),
                                                ),
                                            )
                                            .child(
                                                if (odTicks > 0) {
                                                    Box.of(
                                                        Text.of(Component.text("오버드라이브 ${odTicks}t", NamedTextColor.RED, TextDecoration.BOLD))
                                                            .fontSize(11f),
                                                    ).modifier(
                                                        Modifier.empty()
                                                            .padding(Insets.symmetric(4f, 8f))
                                                            .rounded(6f)
                                                            .background(Rgba.hex(0x451223, 0.92f)),
                                                    )
                                                } else {
                                                    Element.empty()
                                                },
                                            )
                                            .build(),
                                    )
                                    .child(
                                        Text.of(
                                            Component.text(
                                                if (focusPartId != null) "선택 파츠: ${partLabel(focusPartId)}" else "3D 홀로그램 스테이지",
                                                NamedTextColor.GRAY,
                                            ),
                                        ).fontSize(12f),
                                    )
                                    .build(),
                            )
                            .child(
                                Box.builder()
                                    .key("stage-frame")
                                    .modifier(
                                        Modifier.empty()
                                            .fillWidth()
                                            .height(Length.fraction(1f))
                                            .rounded(12f)
                                            .background(Rgba.hex(0x081020, 0.65f))
                                            .border(Border.of(1f, theme.borderColor())),
                                    )
                                    .child(ViewElement("reactor-viewport-view", Modifier.fill(), reactorViewportView))
                                    .build(),
                            )
                            .child(
                                Flex.rowBuilder()
                                    .justify(JustifyContent.SPACE_BETWEEN)
                                    .align(AlignItems.CENTER)
                                    .gap(8f)
                                    .modifier(Modifier.empty().fillWidth().height(Length.px(40f)))
                                    .child(
                                        actionPill("btn-blueprint", "설계도 주석", blueprint) {
                                            blueprintMode.set(!blueprint)
                                        },
                                    )
                                    .child(
                                        actionPill("btn-explode-toggle", if (explode > 0.4f) "조립 복귀" else "분해 전개", explode > 0.4f) {
                                            explodeRatio.set(if (explode > 0.4f) 0f else 0.85f)
                                        },
                                    )
                                    .child(
                                        actionPill("btn-reset-rot", "각도 초기화", false) {
                                            resetEpoch.set(resetEpoch.get() + 1)
                                            pushToast("3D 홀로그램 회전 각도를 초기화했습니다.", accent)
                                        },
                                    )
                                    .child(
                                        actionPill("btn-clear-pin", "고정 해제", pinned != null) {
                                            pinnedPart.set(null)
                                        },
                                    )
                                    .build(),
                            )
                            .build(),
                    )
                    .build()

                val matrixNodes = (0 until 6).map { idx ->
                    val active = activeNodes.contains(idx)
                    Box.builder()
                        .key("matrix-node-$idx")
                        .modifier(
                            Modifier.empty()
                                .size(86f, 36f)
                                .rounded(10f)
                                .background(if (active) accent.withAlpha(0.24f) else Rgba.hex(0x13223D, 0.78f))
                                .border(Border.of(if (active) 2f else 1f, if (active) accent else theme.borderColor()))
                                .`when`(InteractionState.HOVERED, Style.background(theme.surfaceHoverColor()))
                                .transform(
                                    if (active) Transform2D.IDENTITY.withScale(Vec2.of(1.05f, 1.05f))
                                    else Transform2D.IDENTITY,
                                )
                                .transition(springLayout)
                                .onClick {
                                    val next = activeNodes.toMutableSet()
                                    if (next.contains(idx)) next.remove(idx) else next.add(idx)
                                    activeMatrixNodes.set(next.toSet())
                                },
                        )
                        .child(
                            Flex.rowBuilder()
                                .justify(JustifyContent.CENTER)
                                .align(AlignItems.CENTER)
                                .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                                .child(
                                    Text.of(Component.text("N${idx + 1} · ${if (active) "ON" else "OFF"}", if (active) NamedTextColor.WHITE else NamedTextColor.GRAY, TextDecoration.BOLD))
                                        .key("matrix-node-label-$idx")
                                        .fontSize(11f)
                                        .align(TextAlign.CENTER)
                                        .modifier(
                                            Modifier.empty()
                                                .transition(springLayout)
                                                .pointerEvents(PointerEvents.NONE),
                                        ),
                                )
                                .build(),
                        )
                        .build()
                }

                val rightPanel = Box.builder()
                    .key("right-panel")
                    .modifier(
                        Modifier.empty()
                            .size(SIDE_PANEL_WIDTH, BODY_HEIGHT)
                            .padding(16f)
                            .rounded(14f)
                            .background(panelBg)
                            .border(panelBorder)
                            .transition(tween3),
                    )
                    .child(
                        Flex.columnBuilder()
                            .gap(12f)
                            .modifier(Modifier.fill())
                            .child(
                                Text.of(Component.text("공명 매트릭스 (LayoutPolicy)", NamedTextColor.WHITE, TextDecoration.BOLD))
                                    .fontSize(16f),
                            )
                            .child(
                                Flex.rowBuilder()
                                    .gap(6f)
                                    .modifier(Modifier.empty().fillWidth())
                                    .children(MatrixMode.entries.map { m ->
                                        actionPill("mode-${m.id}", m.label, mode == m) {
                                            matrixMode.set(m)
                                        }
                                    })
                                    .build(),
                            )
                            .child(
                                Box.builder()
                                    .key("matrix-container")
                                    .layoutPolicy(ResonanceMatrixLayoutPolicy(mode))
                                    .modifier(
                                        Modifier.empty()
                                            .size(SIDE_PANEL_INNER, 206f)
                                            .rounded(12f)
                                            .background(Rgba.hex(0x091224, 0.72f))
                                            .border(Border.of(1f, theme.borderColor())),
                                    )
                                    .children(matrixNodes)
                                    .build(),
                            )
                            .child(
                                Text.of(Component.text("실시간 20 TPS 공명 스펙트럼", NamedTextColor.WHITE, TextDecoration.BOLD))
                                    .fontSize(14f),
                            )
                            .child(ViewElement("waveform-view", Modifier.empty().size(SIDE_PANEL_INNER, 118f), waveformView))
                            .child(
                                Flex.columnBuilder()
                                    .gap(10f)
                                    .modifier(Modifier.empty().fillWidth())
                                    .child(buildStatBar("stat-power", "총 출력 (State.derived)", "${metrics.totalMw} MW", ((metrics.totalMw / 2400f) * 100f).roundToInt(), accent))
                                    .child(buildStatBar("stat-stability", "코어 안정도", "${metrics.stabilityPct}%", metrics.stabilityPct, Rgba.hex(0x4ADE80)))
                                    .child(buildStatBar("stat-efficiency", "공명 효율", "${metrics.efficiencyPct}%", metrics.efficiencyPct, Rgba.hex(0xFFD166)))
                                    .build(),
                            )
                            .child(
                                Text.of(Component.text("Shift: 닫기 · 휠: 스크롤/미세조절 · 우클릭 드래그: 회전/창이동", NamedTextColor.GRAY))
                                    .fontSize(11f),
                            )
                            .build(),
                    )
                    .build()

                val floatingTelemetryOverlay: Element = if (floatOpen) {
                    OverlayPortal.of(
                        20,
                        Stack.builder()
                            .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                            .child(
                                Box.builder()
                                    .key("telemetry-window")
                                    .modifier(
                                        Modifier.empty()
                                            .size(296f, 204f)
                                            .absolute(Length.px(floatPos.x()), Length.px(floatPos.y()))
                                            .rounded(12f)
                                            .background(Rgba.hex(0x091122, 0.95f))
                                            .border(Border.of(1.5f, accent)),
                                    )
                                    .child(
                                        Flex.columnBuilder()
                                            .modifier(Modifier.fill())
                                            .child(
                                                Box.builder()
                                                    .key("telemetry-titlebar")
                                                    .modifier(
                                                        Modifier.empty()
                                                            .fillWidth()
                                                            .height(Length.px(36f))
                                                            .padding(Insets.symmetric(6f, 12f))
                                                            .rounded(CornerRadius.of(10f, 10f, 0f, 0f))
                                                            .background(accent.withAlpha(0.22f))
                                                            .onPointerDown { e ->
                                                                dragGrabOffset = e.screenPosition().sub(telemetryPos.get())
                                                                e.session().setPointerCapture(e.currentTarget())
                                                            }
                                                            .onPointerMove { e ->
                                                                val grab = dragGrabOffset
                                                                if (e.currentTarget().hasPointerCapture() && grab != null) {
                                                                    val raw = e.screenPosition().sub(grab)
                                                                    telemetryPos.set(
                                                                        Vec2.of(
                                                                            raw.x().coerceIn(24f, 1600f),
                                                                            raw.y().coerceIn(84f, 852f),
                                                                        ),
                                                                    )
                                                                }
                                                            }
                                                            .onPointerUp { e ->
                                                                dragGrabOffset = null
                                                                if (e.currentTarget().hasPointerCapture()) {
                                                                    e.session().releasePointerCapture()
                                                                }
                                                            },
                                                    )
                                                    .child(
                                                        Flex.rowBuilder()
                                                            .justify(JustifyContent.SPACE_BETWEEN)
                                                            .align(AlignItems.CENTER)
                                                            .modifier(Modifier.fill())
                                                            .child(
                                                                Text.of(Component.text("부유 텔레메트리 (드래그)", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                                    .fontSize(12f)
                                                                    .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                                            )
                                                            .child(
                                                                Box.builder()
                                                                    .key("telemetry-close")
                                                                    .modifier(
                                                                        Modifier.empty()
                                                                            .size(22f, 22f)
                                                                            .rounded(6f)
                                                                            .background(Rgba.hex(0x3B1826, 0.85f))
                                                                            .onClick { e ->
                                                                                e.stopPropagation()
                                                                                telemetryOpen.set(false)
                                                                            },
                                                                    )
                                                                    .child(
                                                                        Flex.rowBuilder()
                                                                            .justify(JustifyContent.CENTER)
                                                                            .align(AlignItems.CENTER)
                                                                            .modifier(Modifier.fill().pointerEvents(PointerEvents.NONE))
                                                                            .child(
                                                                                Text.of(Component.text("×", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                                                    .fontSize(13f)
                                                                                    .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                                                            )
                                                                            .build(),
                                                                    )
                                                                    .build(),
                                                            )
                                                            .build(),
                                                    )
                                                    .build(),
                                            )
                                            .child(
                                                Box.builder()
                                                    .modifier(Modifier.empty().fillWidth().flexGrow(1f).padding(12f))
                                                    .child(ViewElement("telemetry-body-view", Modifier.fill(), telemetryBodyView))
                                                    .build(),
                                            )
                                            .build(),
                                    )
                                    .build(),
                            )
                            .build(),
                    ).key("telemetry-portal")
                } else {
                    EmptyElement.INSTANCE
                }

                val overclockModalOverlay: Element = if (modalOpen) {
                    OverlayPortal.of(
                        30,
                        Box.builder()
                            .key("overclock-backdrop")
                            .justify(JustifyContent.CENTER)
                            .align(AlignItems.CENTER)
                            .modifier(
                                Modifier.fill()
                                    .background(Rgba.hex(0x040712, 0.72f))
                                    .onClick { overclockModalOpen.set(false) },
                            )
                            .child(
                                Box.builder()
                                    .key("overclock-dialog")
                                    .modifier(
                                        Modifier.empty()
                                            .size(460f, 224f)
                                            .padding(22f)
                                            .rounded(16f)
                                            .background(Rgba.hex(0x11192E, 0.97f))
                                            .border(Border.of(2f, Rgba.hex(0xFB7185)))
                                            .onClick { e -> e.stopPropagation() },
                                    )
                                    .child(
                                        Flex.columnBuilder()
                                            .justify(JustifyContent.SPACE_BETWEEN)
                                            .modifier(Modifier.fill())
                                            .child(
                                                Flex.columnBuilder()
                                                    .gap(8f)
                                                    .modifier(Modifier.empty().fillWidth())
                                                    .child(
                                                        Text.of(Component.text("에테르 코어 오버클럭 경고", NamedTextColor.RED, TextDecoration.BOLD))
                                                            .fontSize(18f),
                                                    )
                                                    .child(
                                                        Text.of(
                                                            Component.text(
                                                                "5초(100틱) 동안 공전/자전 속도가 2.2배, 출력이 ${(metrics.totalMw * 1.65f).roundToInt()} MW로 급증합니다.",
                                                                NamedTextColor.GRAY,
                                                            ),
                                                        ).fontSize(13f),
                                                    )
                                                    .build(),
                                            )
                                            .child(
                                                Flex.rowBuilder()
                                                    .justify(JustifyContent.END)
                                                    .gap(10f)
                                                    .modifier(Modifier.empty().fillWidth())
                                                    .child(
                                                        actionPill("overclock-cancel", "취소", false) {
                                                            overclockModalOpen.set(false)
                                                        },
                                                    )
                                                    .child(
                                                        Box.builder()
                                                            .key("overclock-confirm")
                                                            .modifier(
                                                                Modifier.empty()
                                                                    .padding(Insets.symmetric(7f, 14f))
                                                                    .rounded(8f)
                                                                    .background(Rgba.hex(0xBE123C, 0.92f))
                                                                    .border(Border.of(1f, Rgba.hex(0xFDA4AF)))
                                                                    .`when`(InteractionState.HOVERED, Style.background(Rgba.hex(0xE11D48)))
                                                                    .transition(tween3)
                                                                    .onClick { e ->
                                                                        e.stopPropagation()
                                                                        overdriveTicks.set(100)
                                                                        overclockModalOpen.set(false)
                                                                        pushToast("오버클럭 가동! 5초간 출력 ×1.65", Rgba.hex(0xFB7185))
                                                                    },
                                                            )
                                                            .child(
                                                                Text.of(Component.text("오버클럭 실행", NamedTextColor.WHITE, TextDecoration.BOLD))
                                                                    .fontSize(12f)
                                                                    .modifier(Modifier.empty().pointerEvents(PointerEvents.NONE)),
                                                            )
                                                            .build(),
                                                    )
                                                    .build(),
                                            )
                                            .build(),
                                    )
                                    .build(),
                            )
                            .build(),
                    ).key("overclock-portal")
                } else {
                    EmptyElement.INSTANCE
                }

                val shell = Box.builder()
                    .justify(JustifyContent.CENTER)
                    .align(AlignItems.CENTER)
                    .modifier(Modifier.fill())
                    .child(
                        Flex.columnBuilder()
                            .key("studio-shell")
                            .gap(14f)
                            .modifier(Modifier.empty().size(SHELL_WIDTH, SHELL_HEIGHT))
                            .child(topBar)
                            .child(
                                Flex.rowBuilder()
                                    .gap(14f)
                                    .modifier(Modifier.empty().size(SHELL_WIDTH, BODY_HEIGHT))
                                    .child(leftPanel)
                                    .child(centerPanel)
                                    .child(rightPanel)
                                    .build(),
                            )
                            .build(),
                    )
                    .build()

                return ContextProvider.of(
                    Theme.CONTEXT_KEY,
                    theme,
                    Stack.builder()
                        .modifier(Modifier.fill())
                        .child(shell)
                        .child(ViewElement("callouts-view", Modifier.fill().pointerEvents(PointerEvents.NONE), calloutsView))
                        .child(floatingTelemetryOverlay)
                        .child(overclockModalOverlay)
                        .build(),
                )
            }
        }

        return UiApp.builder("velia-reactor-studio", rootView)
            .viewport(Viewport(1920f, 1080f, 0f))
            .backdrop(BackdropConfig.builder().blurRadius(6f).vignetteStrength(0.68f).fadeTicks(4).build())
            .input(
                InputConfig.builder()
                    .closeOnSneak(true)
                    .lockMovement(true)
                    .hideFirstPersonHand(true)
                    .dragUsesItemUsePacket(true)
                    .build(),
            )
            .onTick {
                val nextTick = tickCount.get() + 1L
                tickCount.set(nextTick)

                val od = overdriveTicks.get()
                val speedMul = if (od > 0) 2.2f else 1.0f
                val stepAngle = orbitSpeed.get() * 0.08f * speedMul
                orbitAngleRad.set((orbitAngleRad.get() + stepAngle) % (2.0 * PI).toFloat())

                if (od > 0) {
                    overdriveTicks.set(od - 1)
                }

                if (toastTicksRemaining > 0) {
                    toastTicksRemaining--
                    if (toastTicksRemaining == 0) {
                        toastHandle?.dispose()
                        toastHandle = null
                    }
                }
            }
            .onClose { _, _ ->
                toastHandle?.dispose()
                toastHandle = null
                overlayContext = null
                (derivedMetrics as? io.github.bindglam.velia.reactive.Derived<*>)?.dispose()
            }
            .build()
    }

    private fun partLabel(partId: String): String = when (partId) {
        "core" -> "중심 코어"
        "north" -> "상단 안정기"
        "south" -> "하단 안정기"
        "east" -> "동측 공명 코일"
        "west" -> "서측 공명 코일"
        else -> partId
    }

    private fun telemetryRow(label: String, value: String): Element {
        return Flex.rowBuilder()
            .justify(JustifyContent.SPACE_BETWEEN)
            .modifier(Modifier.empty().fillWidth())
            .child(Text.of(Component.text(label, NamedTextColor.GRAY)).fontSize(12f))
            .child(Text.of(Component.text(value, NamedTextColor.WHITE, TextDecoration.BOLD)).fontSize(12f))
            .build()
    }

    private fun buildModules(): List<ModuleSpec> = listOf(
        ModuleSpec("nether_star", "네더 별 코어", ModuleSlot.CORE, 620, 12, "고밀도 플라즈마 중심핵", Material.NETHER_STAR, Rgba.hex(0xF5F3FF)),
        ModuleSpec("heart_of_the_sea", "바다의 심장 코어", ModuleSlot.CORE, 480, 24, "고안정 냉각 수조 코어", Material.HEART_OF_THE_SEA, Rgba.hex(0x38BDF8)),
        ModuleSpec("heavy_core", "중력 코어", ModuleSlot.CORE, 740, 4, "초고출력 중력 압축핵", Material.HEAVY_CORE, Rgba.hex(0x94A3B8)),
        ModuleSpec("end_crystal", "엔드 수정 공명기", ModuleSlot.STABILIZER, 310, 15, "차원 파동 위상 정렬", Material.END_CRYSTAL, Rgba.hex(0xE879F9)),
        ModuleSpec("conduit", "전달체 안정기", ModuleSlot.STABILIZER, 260, 28, "최고 등급 열폭주 억제기", Material.CONDUIT, Rgba.hex(0x22D3EE)),
        ModuleSpec("beacon", "신호기 집속기", ModuleSlot.STABILIZER, 390, 10, "광학 빔 에너지 증폭", Material.BEACON, Rgba.hex(0x67E8F9)),
        ModuleSpec("amethyst_cluster", "자수정 위상 클러스터", ModuleSlot.STABILIZER, 290, 20, "저손실 결정 공진 필터", Material.AMETHYST_CLUSTER, Rgba.hex(0xC084FC)),
        ModuleSpec("blaze_rod", "블레이즈 열 코일", ModuleSlot.COIL, 240, 6, "고열 플럭스 순환 코일", Material.BLAZE_ROD, Rgba.hex(0xFB923C)),
        ModuleSpec("breeze_rod", "브리즈 와류 코일", ModuleSlot.COIL, 210, 18, "고속 공기역학 냉각 링", Material.BREEZE_ROD, Rgba.hex(0x93C5FD)),
        ModuleSpec("echo_shard", "메아리 공명 코일", ModuleSlot.COIL, 330, 8, "스컬크 진동 증폭 회전자", Material.ECHO_SHARD, Rgba.hex(0x2DD4BF)),
    )
}
