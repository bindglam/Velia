package io.github.bindglam.velia.engine

import io.github.bindglam.velia.geometry.Insets
import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.geometry.Rgba
import io.github.bindglam.velia.geometry.Transform2D
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.render.DirtyFlags
import io.github.bindglam.velia.render.RenderFrame
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.runtime.UiSession
import io.github.bindglam.velia.style.Border
import io.github.bindglam.velia.style.CornerRadius
import io.github.bindglam.velia.style.Overflow
import io.github.bindglam.velia.style.Shadow
import io.github.bindglam.velia.style.TextAlign
import io.github.bindglam.velia.ui.Callout
import io.github.bindglam.velia.ui.EmptyElement
import io.github.bindglam.velia.ui.Image
import io.github.bindglam.velia.ui.ItemIcon
import io.github.bindglam.velia.ui.Model3D
import io.github.bindglam.velia.ui.OverlayPortal
import io.github.bindglam.velia.ui.ProjectedAnchor
import io.github.bindglam.velia.ui.ScrollArea
import io.github.bindglam.velia.ui.Text
import java.util.concurrent.atomic.AtomicInteger

class Painter {

    fun paint(
        frameNumber: Long,
        session: UiSession,
        root: UiNode,
        overlays: List<UiNode>,
        keyBounds: Map<String, Rect>,
        backdropProgress: Float,
    ): RenderFrame {
        val primitives = ArrayList<RenderPrimitive>(64)
        val app = session.app()

        // 1. Backdrop
        val backdrop = app.backdrop()
        if (backdrop.enabled()) {
            primitives.add(
                RenderPrimitive.Backdrop(
                    backdrop.blurRadius(),
                    backdrop.vignetteStrength(),
                    backdrop.tint(),
                    backdropProgress,
                ),
            )
        }

        // Pre-index Model3D nodes by key so Callout anchors resolve regardless of tree order
        val modelNodesByKey = HashMap<String, UiNode>()
        indexModels(root, modelNodesByKey)
        for (overlay in overlays) {
            indexModels(overlay, modelNodesByKey)
        }

        val portals = mutableListOf<UiNode>()
        val zCounter = AtomicInteger(0)

        // 2. Main tree
        paintNode(
            node = root,
            offset = Vec2.ZERO,
            parentOpacity = 1f,
            primitives = primitives,
            collectedPortals = portals,
            keyBounds = keyBounds,
            modelNodesByKey = modelNodesByKey,
            cursorPos = session.cursorPosition(),
            zCounter = zCounter,
            collectPortals = true,
        )

        // 3. Declarative OverlayPortals sorted by layer
        if (zCounter.get() < OVERLAY_Z_BASE) {
            zCounter.set(OVERLAY_Z_BASE)
        }
        portals.sortBy { (it.element as OverlayPortal).layer() }
        for (portal in portals) {
            val child = portal.children.firstOrNull() ?: continue
            paintNode(
                node = child,
                offset = Vec2.ZERO,
                parentOpacity = 1f,
                primitives = primitives,
                collectedPortals = portals,
                keyBounds = keyBounds,
                modelNodesByKey = modelNodesByKey,
                cursorPos = session.cursorPosition(),
                zCounter = zCounter,
                collectPortals = false,
            )
            portal.dirtyFlags.remove(DirtyFlags.PAINT)
        }

        // 4. Imperative session overlays
        for (overlayRoot in overlays) {
            paintNode(
                node = overlayRoot,
                offset = Vec2.ZERO,
                parentOpacity = 1f,
                primitives = primitives,
                collectedPortals = mutableListOf(),
                keyBounds = keyBounds,
                modelNodesByKey = modelNodesByKey,
                cursorPos = session.cursorPosition(),
                zCounter = zCounter,
                collectPortals = false,
            )
        }

        // 5. Cursor (topmost)
        val cursorCfg = app.cursor()
        primitives.add(
            RenderPrimitive.Cursor(
                session.cursorPosition(),
                cursorCfg.modelKey(),
                cursorCfg.size(),
                cursorCfg.hotspot(),
            ),
        )

        return RenderFrame(frameNumber, app.viewport(), primitives, keyBounds)
    }

    private fun indexModels(node: UiNode, out: MutableMap<String, UiNode>) {
        if (node.element is Model3D) {
            val key = node.element.key()
            if (key != null) {
                out[key] = node
            }
        }
        for (child in node.children) {
            indexModels(child, out)
        }
    }

    private fun paintNode(
        node: UiNode,
        offset: Vec2,
        ancestorAnimOffset: Vec2 = Vec2.ZERO,
        parentOpacity: Float,
        primitives: MutableList<RenderPrimitive>,
        collectedPortals: MutableList<UiNode>,
        keyBounds: Map<String, Rect>,
        modelNodesByKey: Map<String, UiNode>,
        cursorPos: Vec2,
        zCounter: AtomicInteger,
        collectPortals: Boolean,
    ) {
        val elem = node.element
        if (elem is EmptyElement) {
            node.dirtyFlags.remove(DirtyFlags.PAINT)
            return
        }
        if (elem is OverlayPortal) {
            if (collectPortals) {
                collectedPortals.add(node)
            }
            return
        }

        val style = node.resolvedStyle
        val localOpacity = node.animatedOpacity?.current ?: (style.opacity() ?: 1f)
        val effectiveOpacity = (parentOpacity * localOpacity).coerceIn(0f, 1f)
        if (effectiveOpacity <= 0f) {
            node.dirtyFlags.remove(DirtyFlags.PAINT)
            return
        }

        val animBounds = node.animatedBounds?.current
        val ownAnimOffset = if (animBounds != null) {
            Vec2.of(animBounds.x() - node.bounds.x(), animBounds.y() - node.bounds.y())
        } else {
            ancestorAnimOffset
        }
        val effectiveOffset = offset.add(ownAnimOffset)
        val bounds = if (animBounds != null) {
            if (offset == Vec2.ZERO) animBounds else animBounds.translate(offset.x(), offset.y())
        } else {
            if (effectiveOffset == Vec2.ZERO) node.bounds else node.bounds.translate(effectiveOffset.x(), effectiveOffset.y())
        }
        val radius = style.cornerRadius() ?: CornerRadius.ZERO
        val bg = node.animatedBackground?.current ?: (style.background() ?: Rgba.TRANSPARENT)
        val rawBorder = style.border() ?: Border.NONE
        val border = if (node.animatedBorderColor != null) {
            Border.of(rawBorder.width(), node.animatedBorderColor!!.current)
        } else {
            rawBorder
        }
        val shadow = style.shadow() ?: Shadow.NONE
        val transform = node.animatedTransform?.current ?: (style.transform() ?: Transform2D.IDENTITY)

        // Emit box surface if visible
        if (bounds.width() > 0f && bounds.height() > 0f &&
            (bg.a() > 0f || (border.width() > 0f && border.color().a() > 0f) || shadow.color().a() > 0f)
        ) {
            primitives.add(
                RenderPrimitive.RoundedRect(
                    node.nodeId,
                    bounds,
                    radius,
                    bg,
                    border,
                    shadow,
                    effectiveOpacity,
                    transform,
                    zCounter.incrementAndGet(),
                ),
            )
        }

        when (elem) {
            is Text -> {
                val theme = node.theme()
                val fontSize = elem.fontSize() ?: theme.defaultFontSize()
                val lineHeight = elem.lineHeight() ?: (fontSize * 1.25f)
                val color = elem.color() ?: theme.textPrimary()
                val align = elem.align()
                primitives.add(
                    RenderPrimitive.Text(
                        node.nodeId,
                        bounds,
                        elem.content(),
                        fontSize,
                        lineHeight,
                        color,
                        align,
                        effectiveOpacity,
                        zCounter.incrementAndGet(),
                    ),
                )
            }

            is ItemIcon -> {
                primitives.add(
                    RenderPrimitive.Item(
                        node.nodeId,
                        bounds,
                        elem.item(),
                        elem.tint(),
                        effectiveOpacity,
                        zCounter.incrementAndGet(),
                    ),
                )
            }

            is Image -> {
                primitives.add(
                    RenderPrimitive.Texture(
                        node.nodeId,
                        bounds,
                        elem.texture(),
                        elem.uv(),
                        elem.tint(),
                        effectiveOpacity,
                        zCounter.incrementAndGet(),
                    ),
                )
            }

            is Model3D -> {
                val glow = elem.ambientGlow()
                if (glow != null && glow.a() > 0f && elem.ambientGlowRadius() > 0f) {
                    primitives.add(
                        RenderPrimitive.RoundedRect(
                            "${node.nodeId}:ambient-glow",
                            bounds,
                            CornerRadius.all(minOf(bounds.width(), bounds.height()) * 0.5f),
                            Rgba.TRANSPARENT,
                            Border.NONE,
                            Shadow.of(glow, elem.ambientGlowRadius()),
                            effectiveOpacity,
                            Transform2D.IDENTITY,
                            zCounter.incrementAndGet(),
                        ),
                    )
                }

                val modelTransform = elem.baseTransform().withRotationDegrees(node.currentRotation)
                node.projectedPartCenters.clear()
                for (part in elem.parts()) {
                    val combined = Model3DMath.combineTransform(modelTransform, node.currentRotation, part.localTransform())
                    val center2D = Model3DMath.project(
                        part.hitboxOffset(),
                        part.localTransform(),
                        modelTransform,
                        bounds,
                    )
                    node.projectedPartCenters[part.id()] = center2D

                    val outline = if (part.id() == node.hoveredPartId) {
                        part.hoverOutline()
                    } else {
                        part.normalOutline()
                    }
                    primitives.add(
                        RenderPrimitive.Model3DPart(
                            node.nodeId,
                            part.id(),
                            bounds,
                            part.item(),
                            part.modelKey(),
                            combined,
                            outline,
                            zCounter.incrementAndGet(),
                        ),
                    )
                }
            }

            is ScrollArea -> {
                val inset = contentInset(style)
                val clipRect = bounds.inset(inset)
                primitives.add(RenderPrimitive.ClipPush(clipRect, radius))

                for (child in node.children) {
                    paintNode(
                        node = child,
                        offset = offset,
                        ancestorAnimOffset = ownAnimOffset,
                        parentOpacity = effectiveOpacity,
                        primitives = primitives,
                        collectedPortals = collectedPortals,
                        keyBounds = keyBounds,
                        modelNodesByKey = modelNodesByKey,
                        cursorPos = cursorPos,
                        zCounter = zCounter,
                        collectPortals = collectPortals,
                    )
                }

                primitives.add(RenderPrimitive.ClipPop.INSTANCE)

                val sb = elem.scrollbar()
                if (elem.vertical() && sb.visible() && node.trackRect.width() > 0f && node.trackRect.height() > 0f) {
                    val track = node.trackRect.translate(effectiveOffset.x(), effectiveOffset.y())
                    val thumb = node.thumbRect.translate(effectiveOffset.x(), effectiveOffset.y())
                    primitives.add(
                        RenderPrimitive.RoundedRect(
                            "${node.nodeId}:sb-track",
                            track,
                            sb.thumbRadius(),
                            sb.trackColor(),
                            Border.NONE,
                            Shadow.NONE,
                            effectiveOpacity,
                            Transform2D.IDENTITY,
                            zCounter.incrementAndGet(),
                        ),
                    )
                    val thumbColor = when {
                        node.draggingScrollbar -> sb.thumbDragColor()
                        thumb.contains(cursorPos) -> sb.thumbHoverColor()
                        else -> sb.thumbColor()
                    }
                    primitives.add(
                        RenderPrimitive.RoundedRect(
                            "${node.nodeId}:sb-thumb",
                            thumb,
                            sb.thumbRadius(),
                            thumbColor,
                            Border.NONE,
                            Shadow.NONE,
                            effectiveOpacity,
                            Transform2D.IDENTITY,
                            zCounter.incrementAndGet(),
                        ),
                    )
                }
            }

            is Callout -> {
                val anchorPos = resolveAnchor(elem.anchor(), keyBounds, modelNodesByKey)
                val targetPos = anchorPos.add(elem.offset())
                primitives.add(
                    RenderPrimitive.Dot(
                        "${node.nodeId}:dot",
                        anchorPos,
                        elem.dotRadius(),
                        elem.dotColor(),
                        zCounter.incrementAndGet(),
                    ),
                )
                primitives.add(
                    RenderPrimitive.Line(
                        "${node.nodeId}:line",
                        anchorPos,
                        targetPos,
                        elem.lineColor(),
                        elem.lineWidth(),
                        zCounter.incrementAndGet(),
                    ),
                )
                val contentNode = node.children.firstOrNull()
                if (contentNode != null) {
                    paintNode(
                        node = contentNode,
                        offset = targetPos.sub(contentNode.bounds.position()),
                        ancestorAnimOffset = Vec2.ZERO,
                        parentOpacity = effectiveOpacity,
                        primitives = primitives,
                        collectedPortals = collectedPortals,
                        keyBounds = keyBounds,
                        modelNodesByKey = modelNodesByKey,
                        cursorPos = cursorPos,
                        zCounter = zCounter,
                        collectPortals = collectPortals,
                    )
                }
            }

            else -> {
                val shouldClip = style.overflow() == Overflow.HIDDEN
                if (shouldClip) {
                    val inset = contentInset(style)
                    primitives.add(RenderPrimitive.ClipPush(bounds.inset(inset), radius))
                }

                val sortedChildren = node.children
                    .withIndex()
                    .sortedWith(
                        compareBy<IndexedValue<UiNode>> { it.value.resolvedStyle.zIndex() ?: 0 }
                            .thenBy { it.index },
                    )
                for (indexed in sortedChildren) {
                    paintNode(
                        node = indexed.value,
                        offset = offset,
                        ancestorAnimOffset = ownAnimOffset,
                        parentOpacity = effectiveOpacity,
                        primitives = primitives,
                        collectedPortals = collectedPortals,
                        keyBounds = keyBounds,
                        modelNodesByKey = modelNodesByKey,
                        cursorPos = cursorPos,
                        zCounter = zCounter,
                        collectPortals = collectPortals,
                    )
                }

                if (shouldClip) {
                    primitives.add(RenderPrimitive.ClipPop.INSTANCE)
                }
            }
        }

        node.dirtyFlags.remove(DirtyFlags.PAINT)
    }

    private fun resolveAnchor(
        anchor: ProjectedAnchor,
        keyBounds: Map<String, Rect>,
        modelNodesByKey: Map<String, UiNode>,
    ): Vec2 {
        return when (anchor) {
            is ProjectedAnchor.ScreenPoint -> anchor.point()
            is ProjectedAnchor.ElementAnchor -> {
                val b = keyBounds[anchor.elementKey()] ?: return Vec2.ZERO
                Vec2.of(
                    b.x() + b.width() * anchor.normalizedPoint().x(),
                    b.y() + b.height() * anchor.normalizedPoint().y(),
                )
            }
            is ProjectedAnchor.ModelPartAnchor -> {
                val modelNode = modelNodesByKey[anchor.modelElementKey()] ?: return Vec2.ZERO
                val elem = modelNode.element as? Model3D ?: return Vec2.ZERO
                val part = elem.parts().firstOrNull { it.id() == anchor.partId() } ?: return modelNode.bounds.center()
                val modelTransform = elem.baseTransform().withRotationDegrees(modelNode.currentRotation)
                Model3DMath.project(
                    anchor.localOffset(),
                    part.localTransform(),
                    modelTransform,
                    modelNode.bounds,
                )
            }
        }
    }

    private fun contentInset(style: io.github.bindglam.velia.style.Style): Insets {
        val p = style.padding() ?: Insets.ZERO
        val bw = style.border()?.width() ?: 0f
        return Insets.of(p.top() + bw, p.right() + bw, p.bottom() + bw, p.left() + bw)
    }

    companion object {
        const val OVERLAY_Z_BASE: Int = 500
    }
}
