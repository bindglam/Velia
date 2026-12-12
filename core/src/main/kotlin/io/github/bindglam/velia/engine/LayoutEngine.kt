package io.github.bindglam.velia.engine

import io.github.bindglam.velia.geometry.Insets
import io.github.bindglam.velia.geometry.Rect
import io.github.bindglam.velia.geometry.Size2D
import io.github.bindglam.velia.layout.BoxConstraints
import io.github.bindglam.velia.layout.TextMetricsProvider
import io.github.bindglam.velia.layout.Viewport
import io.github.bindglam.velia.render.DirtyFlags
import io.github.bindglam.velia.style.AlignItems
import io.github.bindglam.velia.style.FlexDirection
import io.github.bindglam.velia.style.JustifyContent
import io.github.bindglam.velia.style.Length
import io.github.bindglam.velia.style.Overflow
import io.github.bindglam.velia.style.PositionType
import io.github.bindglam.velia.style.Style
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.Callout
import io.github.bindglam.velia.ui.ContextProvider
import io.github.bindglam.velia.ui.EmptyElement
import io.github.bindglam.velia.ui.Flex
import io.github.bindglam.velia.ui.Image
import io.github.bindglam.velia.ui.ItemIcon
import io.github.bindglam.velia.ui.Model3D
import io.github.bindglam.velia.ui.OverlayPortal
import io.github.bindglam.velia.ui.ScrollArea
import io.github.bindglam.velia.ui.Stack
import io.github.bindglam.velia.ui.Text
import io.github.bindglam.velia.ui.ViewElement
import kotlin.math.max
import kotlin.math.min

class LayoutEngine {

    fun layout(
        root: UiNode,
        overlays: List<UiNode>,
        viewport: Viewport,
        textMetrics: TextMetricsProvider,
    ): Map<String, Rect> {
        val rootConstraints = BoxConstraints.tight(viewport.logicalWidth(), viewport.logicalHeight())
        val margin = root.resolvedStyle.margin() ?: Insets.ZERO
        val innerRootConstraints = rootConstraints.deflate(margin)

        measureNode(root, innerRootConstraints, viewport, textMetrics)
        root.place(margin.left(), margin.top())

        val viewportRect = Rect.of(0f, 0f, viewport.logicalWidth(), viewport.logicalHeight())
        val keyBounds = LinkedHashMap<String, Rect>()
        val portals = mutableListOf<UiNode>()

        computeAbsoluteBounds(
            node = root,
            parentX = 0f,
            parentY = 0f,
            activeClip = viewportRect,
            keyBounds = keyBounds,
            collectedPortals = portals,
            clearDirty = true,
        )

        // Layout declarative OverlayPortals in full viewport coordinates
        for (portal in portals) {
            val child = portal.children.firstOrNull() ?: continue
            val portalConstraints = BoxConstraints.loose(viewport.logicalWidth(), viewport.logicalHeight())
            measureNode(child, portalConstraints, viewport, textMetrics)
            child.place(0f, 0f)
            computeAbsoluteBounds(
                node = child,
                parentX = 0f,
                parentY = 0f,
                activeClip = viewportRect,
                keyBounds = keyBounds,
                collectedPortals = portals,
                clearDirty = true,
            )
        }

        // Layout imperative session overlays in full viewport coordinates
        for (overlayRoot in overlays) {
            val overlayMargin = overlayRoot.resolvedStyle.margin() ?: Insets.ZERO
            val overlayConstraints = BoxConstraints.loose(viewport.logicalWidth(), viewport.logicalHeight())
                .deflate(overlayMargin)
            measureNode(overlayRoot, overlayConstraints, viewport, textMetrics)
            overlayRoot.place(overlayMargin.left(), overlayMargin.top())
            computeAbsoluteBounds(
                node = overlayRoot,
                parentX = 0f,
                parentY = 0f,
                activeClip = viewportRect,
                keyBounds = keyBounds,
                collectedPortals = mutableListOf(),
                clearDirty = true,
            )
        }

        return keyBounds
    }

    private fun measureNode(
        node: UiNode,
        availableConstraints: BoxConstraints,
        viewport: Viewport,
        textMetrics: TextMetricsProvider,
    ): Size2D {
        node.layoutMeasurer = { child, constraints ->
            measureNode(child, constraints, viewport, textMetrics)
        }

        val style = node.resolvedStyle
        val boxConstraints = resolveSelfConstraints(style, availableConstraints)
        val contentInset = contentInset(style)
        val contentConstraints = boxConstraints.deflate(contentInset)

        val element = node.element
        val measuredBorderBox: Size2D = when (element) {
            is EmptyElement -> Size2D.ZERO

            is OverlayPortal -> Size2D.ZERO

            is ViewElement, is ContextProvider<*> -> {
                val child = node.children.firstOrNull()
                if (child == null) {
                    Size2D.ZERO
                } else {
                    val childMargin = child.resolvedStyle.margin() ?: Insets.ZERO
                    val childSize = measureNode(child, contentConstraints.deflate(childMargin), viewport, textMetrics)
                    child.place(contentInset.left() + childMargin.left(), contentInset.top() + childMargin.top())
                    val totalW = childSize.width() + childMargin.horizontal() + contentInset.horizontal()
                    val totalH = childSize.height() + childMargin.vertical() + contentInset.vertical()
                    node.contentSize = childSize
                    boxConstraints.constrain(Size2D.of(totalW, totalH))
                }
            }

            is Text -> {
                val theme = node.theme()
                val font = style.font() ?: theme.defaultFont()
                val fontSize = style.fontSize() ?: theme.defaultFontSize()
                val lineHeight = style.lineHeight() ?: (fontSize * 1.25f)
                val maxTextWidth = if (element.wrap()) contentConstraints.maxWidth() else Float.POSITIVE_INFINITY
                val measurement = textMetrics.measure(element.content(), font, fontSize, lineHeight, maxTextWidth)
                node.contentSize = measurement.size()
                val totalW = measurement.size().width() + contentInset.horizontal()
                val totalH = measurement.size().height() + contentInset.vertical()
                boxConstraints.constrain(Size2D.of(totalW, totalH))
            }

            is ItemIcon -> {
                val defaultSize = Size2D.of(32f, 32f)
                node.contentSize = defaultSize
                boxConstraints.constrain(
                    Size2D.of(defaultSize.width() + contentInset.horizontal(), defaultSize.height() + contentInset.vertical()),
                )
            }

            is Image -> {
                val defaultSize = Size2D.of(64f, 64f)
                node.contentSize = defaultSize
                boxConstraints.constrain(
                    Size2D.of(defaultSize.width() + contentInset.horizontal(), defaultSize.height() + contentInset.vertical()),
                )
            }

            is Model3D -> {
                val defaultSize = Size2D.of(200f, 200f)
                node.contentSize = defaultSize
                boxConstraints.constrain(
                    Size2D.of(defaultSize.width() + contentInset.horizontal(), defaultSize.height() + contentInset.vertical()),
                )
            }

            is Callout -> {
                val contentNode = node.children.firstOrNull()
                if (contentNode != null) {
                    val loose = BoxConstraints.loose(viewport.logicalWidth(), viewport.logicalHeight())
                    measureNode(contentNode, loose, viewport, textMetrics)
                    contentNode.place(0f, 0f)
                }
                Size2D.ZERO
            }

            is Box -> {
                layoutBox(node, element, boxConstraints, contentConstraints, contentInset, viewport, textMetrics)
            }

            is Flex -> {
                layoutFlex(node, element, boxConstraints, contentConstraints, contentInset, viewport, textMetrics)
            }

            is Stack -> {
                layoutStack(node, boxConstraints, contentConstraints, contentInset, viewport, textMetrics)
            }

            is ScrollArea -> {
                layoutScrollArea(node, element, boxConstraints, contentConstraints, contentInset, viewport, textMetrics)
            }
        }

        node.measured = measuredBorderBox
        return measuredBorderBox
    }

    private fun layoutBox(
        node: UiNode,
        element: Box,
        boxConstraints: BoxConstraints,
        contentConstraints: BoxConstraints,
        contentInset: Insets,
        viewport: Viewport,
        textMetrics: TextMetricsProvider,
    ): Size2D {
        val customPolicy = element.layoutPolicy()
        if (customPolicy != null) {
            for (child in node.children) {
                child.layoutMeasurer = { c, constraints ->
                    measureNode(c, constraints, viewport, textMetrics)
                }
            }
            val contentSize = customPolicy.layout(node, contentConstraints)
            node.contentSize = contentSize
            return boxConstraints.constrain(
                Size2D.of(contentSize.width() + contentInset.horizontal(), contentSize.height() + contentInset.vertical()),
            )
        }

        var maxChildW = 0f
        var maxChildH = 0f
        val flowChildren = node.children.filter {
            !isInertLayoutNode(it) && it.resolvedStyle.positionType() != PositionType.ABSOLUTE
        }
        val absChildren = node.children.filter {
            !isInertLayoutNode(it) && it.resolvedStyle.positionType() == PositionType.ABSOLUTE
        }

        for (child in flowChildren) {
            val m = child.resolvedStyle.margin() ?: Insets.ZERO
            val size = measureNode(child, contentConstraints.deflate(m), viewport, textMetrics)
            maxChildW = max(maxChildW, size.width() + m.horizontal())
            maxChildH = max(maxChildH, size.height() + m.vertical())
        }

        val resolvedInnerW = if (boxConstraints.hasBoundedWidth() && boxConstraints.isTight) {
            contentConstraints.maxWidth()
        } else {
            max(contentConstraints.minWidth(), min(contentConstraints.maxWidth(), maxChildW))
        }
        val resolvedInnerH = if (boxConstraints.hasBoundedHeight() && boxConstraints.isTight) {
            contentConstraints.maxHeight()
        } else {
            max(contentConstraints.minHeight(), min(contentConstraints.maxHeight(), maxChildH))
        }

        val innerW = if (boxConstraints.minWidth() == boxConstraints.maxWidth()) contentConstraints.maxWidth() else resolvedInnerW
        val innerH = if (boxConstraints.minHeight() == boxConstraints.maxHeight()) contentConstraints.maxHeight() else resolvedInnerH

        val justify = node.resolvedStyle.justifyContent() ?: JustifyContent.START
        val align = node.resolvedStyle.alignItems() ?: AlignItems.START

        for (child in flowChildren) {
            val m = child.resolvedStyle.margin() ?: Insets.ZERO
            val childOuterW = child.measured.width() + m.horizontal()
            val childOuterH = child.measured.height() + m.vertical()
            val offsetX = when (justify) {
                JustifyContent.CENTER -> max(0f, (innerW - childOuterW) * 0.5f)
                JustifyContent.END -> max(0f, innerW - childOuterW)
                else -> 0f
            }
            val offsetY = when (align) {
                AlignItems.CENTER -> max(0f, (innerH - childOuterH) * 0.5f)
                AlignItems.END -> max(0f, innerH - childOuterH)
                else -> 0f
            }
            child.place(contentInset.left() + offsetX + m.left(), contentInset.top() + offsetY + m.top())
        }

        layoutAbsoluteChildren(absChildren, innerW, innerH, contentInset, viewport, textMetrics)

        node.contentSize = Size2D.of(innerW, innerH)
        return boxConstraints.constrain(Size2D.of(innerW + contentInset.horizontal(), innerH + contentInset.vertical()))
    }

    private fun layoutFlex(
        node: UiNode,
        element: Flex,
        boxConstraints: BoxConstraints,
        contentConstraints: BoxConstraints,
        contentInset: Insets,
        viewport: Viewport,
        textMetrics: TextMetricsProvider,
    ): Size2D {
        val isRow = element.direction() == FlexDirection.ROW
        val gap = node.resolvedStyle.gap() ?: 0f
        val justify = node.resolvedStyle.justifyContent() ?: JustifyContent.START
        val align = node.resolvedStyle.alignItems() ?: AlignItems.START

        val flowChildren = node.children.filter {
            !isInertLayoutNode(it) && it.resolvedStyle.positionType() != PositionType.ABSOLUTE
        }
        val absChildren = node.children.filter {
            !isInertLayoutNode(it) && it.resolvedStyle.positionType() == PositionType.ABSOLUTE
        }

        val contentMaxMain = if (isRow) contentConstraints.maxWidth() else contentConstraints.maxHeight()
        val contentMinMain = if (isRow) contentConstraints.minWidth() else contentConstraints.minHeight()
        val contentMaxCross = if (isRow) contentConstraints.maxHeight() else contentConstraints.maxWidth()
        val contentMinCross = if (isRow) contentConstraints.minHeight() else contentConstraints.minWidth()

        val growWeights = FloatArray(flowChildren.size)
        val shrinkWeights = FloatArray(flowChildren.size)
        var totalGrow = 0f
        var totalShrink = 0f

        for (i in flowChildren.indices) {
            val s = flowChildren[i].resolvedStyle
            val mainLen = if (isRow) s.width() else s.height()
            val grow = s.flexGrow() ?: if (mainLen is Length.Fraction) mainLen.value() else 0f
            val shrink = s.flexShrink() ?: 1f
            growWeights[i] = max(0f, grow)
            shrinkWeights[i] = max(0f, shrink)
            totalGrow += growWeights[i]
            totalShrink += shrinkWeights[i]
        }

        val totalGap = if (flowChildren.size > 1) gap * (flowChildren.size - 1) else 0f
        var fixedMainSum = 0f
        var maxChildCross = 0f

        // Pass 1: Measure non-growing children
        for (i in flowChildren.indices) {
            if (growWeights[i] > 0f) continue
            val child = flowChildren[i]
            val m = child.resolvedStyle.margin() ?: Insets.ZERO
            val mMain = if (isRow) m.horizontal() else m.vertical()
            val mCross = if (isRow) m.vertical() else m.horizontal()

            val childMaxMain = if (contentMaxMain.isFinite()) max(0f, contentMaxMain - mMain) else Float.POSITIVE_INFINITY
            val childMaxCross = if (contentMaxCross.isFinite()) max(0f, contentMaxCross - mCross) else Float.POSITIVE_INFINITY
            val childMinCross = if (align == AlignItems.STRETCH && contentMaxCross.isFinite() && contentMinCross == contentMaxCross) {
                childMaxCross
            } else {
                0f
            }

            val c = if (isRow) {
                BoxConstraints(0f, childMaxMain, childMinCross, childMaxCross)
            } else {
                BoxConstraints(childMinCross, childMaxCross, 0f, childMaxMain)
            }
            val size = measureNode(child, c, viewport, textMetrics)
            val outerMain = (if (isRow) size.width() else size.height()) + mMain
            val outerCross = (if (isRow) size.height() else size.width()) + mCross
            fixedMainSum += outerMain
            maxChildCross = max(maxChildCross, outerCross)
        }

        // Pass 2: Handle flex-shrink if non-growing children overflow bounded main axis
        if (totalGrow == 0f && contentMaxMain.isFinite() && (fixedMainSum + totalGap) > contentMaxMain && totalShrink > 0f) {
            val overflow = (fixedMainSum + totalGap) - contentMaxMain
            fixedMainSum = 0f
            maxChildCross = 0f
            for (i in flowChildren.indices) {
                val child = flowChildren[i]
                val m = child.resolvedStyle.margin() ?: Insets.ZERO
                val mMain = if (isRow) m.horizontal() else m.vertical()
                val mCross = if (isRow) m.vertical() else m.horizontal()
                val currentMain = if (isRow) child.measured.width() else child.measured.height()
                val reduction = overflow * (shrinkWeights[i] / totalShrink)
                val targetMain = max(0f, currentMain - reduction)
                val childMaxCross = if (contentMaxCross.isFinite()) max(0f, contentMaxCross - mCross) else Float.POSITIVE_INFINITY
                val c = if (isRow) {
                    BoxConstraints(targetMain, targetMain, 0f, childMaxCross)
                } else {
                    BoxConstraints(0f, childMaxCross, targetMain, targetMain)
                }
                val size = measureNode(child, c, viewport, textMetrics)
                fixedMainSum += (if (isRow) size.width() else size.height()) + mMain
                maxChildCross = max(maxChildCross, (if (isRow) size.height() else size.width()) + mCross)
            }
        }

        // Pass 2b: Distribute remaining main space among growing children
        if (totalGrow > 0f) {
            val remainingMain = if (contentMaxMain.isFinite()) {
                max(0f, contentMaxMain - fixedMainSum - totalGap)
            } else {
                0f
            }
            for (i in flowChildren.indices) {
                if (growWeights[i] <= 0f) continue
                val child = flowChildren[i]
                val m = child.resolvedStyle.margin() ?: Insets.ZERO
                val mMain = if (isRow) m.horizontal() else m.vertical()
                val mCross = if (isRow) m.vertical() else m.horizontal()

                val allocOuterMain = if (contentMaxMain.isFinite()) {
                    remainingMain * (growWeights[i] / totalGrow)
                } else {
                    Float.POSITIVE_INFINITY
                }
                val allocInnerMain = if (allocOuterMain.isFinite()) max(0f, allocOuterMain - mMain) else Float.POSITIVE_INFINITY
                val childMaxCross = if (contentMaxCross.isFinite()) max(0f, contentMaxCross - mCross) else Float.POSITIVE_INFINITY
                val c = if (isRow) {
                    if (allocInnerMain.isFinite()) {
                        BoxConstraints(allocInnerMain, allocInnerMain, 0f, childMaxCross)
                    } else {
                        BoxConstraints(0f, Float.POSITIVE_INFINITY, 0f, childMaxCross)
                    }
                } else {
                    if (allocInnerMain.isFinite()) {
                        BoxConstraints(0f, childMaxCross, allocInnerMain, allocInnerMain)
                    } else {
                        BoxConstraints(0f, childMaxCross, 0f, Float.POSITIVE_INFINITY)
                    }
                }
                val size = measureNode(child, c, viewport, textMetrics)
                fixedMainSum += (if (isRow) size.width() else size.height()) + mMain
                maxChildCross = max(maxChildCross, (if (isRow) size.height() else size.width()) + mCross)
            }
        }

        val containerInnerMain = if (contentMinMain == contentMaxMain) {
            contentMaxMain
        } else {
            val natural = fixedMainSum + totalGap
            max(contentMinMain, min(contentMaxMain, natural))
        }
        val containerInnerCross = if (contentMinCross == contentMaxCross) {
            contentMaxCross
        } else {
            max(contentMinCross, min(contentMaxCross, maxChildCross))
        }

        // Cross-axis stretch re-measure pass for auto-cross children
        if (align == AlignItems.STRETCH) {
            for (child in flowChildren) {
                val crossLen = if (isRow) child.resolvedStyle.height() else child.resolvedStyle.width()
                if (crossLen == null || crossLen is Length.Auto) {
                    val m = child.resolvedStyle.margin() ?: Insets.ZERO
                    val mCross = if (isRow) m.vertical() else m.horizontal()
                    val targetCross = max(0f, containerInnerCross - mCross)
                    val currentMain = if (isRow) child.measured.width() else child.measured.height()
                    val c = if (isRow) {
                        BoxConstraints(currentMain, currentMain, targetCross, targetCross)
                    } else {
                        BoxConstraints(targetCross, targetCross, currentMain, currentMain)
                    }
                    measureNode(child, c, viewport, textMetrics)
                }
            }
        }

        // Arrange along main & cross axis
        val freeMain = max(0f, containerInnerMain - fixedMainSum - totalGap)
        val count = flowChildren.size
        var cursorMain: Float
        val stepGap: Float
        when (justify) {
            JustifyContent.START -> {
                cursorMain = 0f
                stepGap = gap
            }
            JustifyContent.CENTER -> {
                cursorMain = freeMain * 0.5f
                stepGap = gap
            }
            JustifyContent.END -> {
                cursorMain = freeMain
                stepGap = gap
            }
            JustifyContent.SPACE_BETWEEN -> {
                cursorMain = 0f
                stepGap = if (count > 1) gap + freeMain / (count - 1) else gap
            }
            JustifyContent.SPACE_AROUND -> {
                val extra = if (count > 0) freeMain / count else 0f
                cursorMain = extra * 0.5f
                stepGap = gap + extra
            }
            JustifyContent.SPACE_EVENLY -> {
                val extra = if (count > 0) freeMain / (count + 1) else 0f
                cursorMain = extra
                stepGap = gap + extra
            }
        }

        for (child in flowChildren) {
            val m = child.resolvedStyle.margin() ?: Insets.ZERO
            val outerMain = (if (isRow) child.measured.width() + m.horizontal() else child.measured.height() + m.vertical())
            val outerCross = (if (isRow) child.measured.height() + m.vertical() else child.measured.width() + m.horizontal())
            val offsetCross = when (align) {
                AlignItems.CENTER -> max(0f, (containerInnerCross - outerCross) * 0.5f)
                AlignItems.END -> max(0f, containerInnerCross - outerCross)
                AlignItems.START, AlignItems.STRETCH -> 0f
            }

            if (isRow) {
                child.place(
                    contentInset.left() + cursorMain + m.left(),
                    contentInset.top() + offsetCross + m.top(),
                )
            } else {
                child.place(
                    contentInset.left() + offsetCross + m.left(),
                    contentInset.top() + cursorMain + m.top(),
                )
            }
            cursorMain += outerMain + stepGap
        }

        val innerW = if (isRow) containerInnerMain else containerInnerCross
        val innerH = if (isRow) containerInnerCross else containerInnerMain
        layoutAbsoluteChildren(absChildren, innerW, innerH, contentInset, viewport, textMetrics)

        node.contentSize = Size2D.of(innerW, innerH)
        return boxConstraints.constrain(Size2D.of(innerW + contentInset.horizontal(), innerH + contentInset.vertical()))
    }

    private fun layoutStack(
        node: UiNode,
        boxConstraints: BoxConstraints,
        contentConstraints: BoxConstraints,
        contentInset: Insets,
        viewport: Viewport,
        textMetrics: TextMetricsProvider,
    ): Size2D {
        val flowChildren = node.children.filter {
            !isInertLayoutNode(it) && it.resolvedStyle.positionType() != PositionType.ABSOLUTE
        }
        val absChildren = node.children.filter {
            !isInertLayoutNode(it) && it.resolvedStyle.positionType() == PositionType.ABSOLUTE
        }

        var maxW = 0f
        var maxH = 0f
        for (child in flowChildren) {
            val m = child.resolvedStyle.margin() ?: Insets.ZERO
            val size = measureNode(child, contentConstraints.deflate(m), viewport, textMetrics)
            maxW = max(maxW, size.width() + m.horizontal())
            maxH = max(maxH, size.height() + m.vertical())
        }

        val innerW = if (contentConstraints.minWidth() == contentConstraints.maxWidth()) {
            contentConstraints.maxWidth()
        } else {
            max(contentConstraints.minWidth(), min(contentConstraints.maxWidth(), maxW))
        }
        val innerH = if (contentConstraints.minHeight() == contentConstraints.maxHeight()) {
            contentConstraints.maxHeight()
        } else {
            max(contentConstraints.minHeight(), min(contentConstraints.maxHeight(), maxH))
        }

        val justify = node.resolvedStyle.justifyContent() ?: JustifyContent.START
        val align = node.resolvedStyle.alignItems() ?: AlignItems.START
        for (child in flowChildren) {
            val m = child.resolvedStyle.margin() ?: Insets.ZERO
            val outerW = child.measured.width() + m.horizontal()
            val outerH = child.measured.height() + m.vertical()
            val ox = when (justify) {
                JustifyContent.CENTER -> max(0f, (innerW - outerW) * 0.5f)
                JustifyContent.END -> max(0f, innerW - outerW)
                else -> 0f
            }
            val oy = when (align) {
                AlignItems.CENTER -> max(0f, (innerH - outerH) * 0.5f)
                AlignItems.END -> max(0f, innerH - outerH)
                else -> 0f
            }
            child.place(contentInset.left() + ox + m.left(), contentInset.top() + oy + m.top())
        }

        layoutAbsoluteChildren(absChildren, innerW, innerH, contentInset, viewport, textMetrics)

        node.contentSize = Size2D.of(innerW, innerH)
        return boxConstraints.constrain(Size2D.of(innerW + contentInset.horizontal(), innerH + contentInset.vertical()))
    }

    private fun layoutScrollArea(
        node: UiNode,
        element: ScrollArea,
        boxConstraints: BoxConstraints,
        contentConstraints: BoxConstraints,
        contentInset: Insets,
        viewport: Viewport,
        textMetrics: TextMetricsProvider,
    ): Size2D {
        val sb = element.scrollbar()
        val scrollbarReserve = if (element.vertical() && sb.visible()) sb.width() + 6f else 0f

        val childNode = node.children.firstOrNull()
        val childAvailW = if (element.horizontal()) {
            Float.POSITIVE_INFINITY
        } else if (contentConstraints.hasBoundedWidth()) {
            max(0f, contentConstraints.maxWidth() - scrollbarReserve)
        } else {
            Float.POSITIVE_INFINITY
        }
        val childAvailH = if (element.vertical()) {
            Float.POSITIVE_INFINITY
        } else if (contentConstraints.hasBoundedHeight()) {
            contentConstraints.maxHeight()
        } else {
            Float.POSITIVE_INFINITY
        }

        val childMargin = childNode?.resolvedStyle?.margin() ?: Insets.ZERO
        val childSize = if (childNode != null) {
            val childConstraint = BoxConstraints(
                0f,
                if (childAvailW.isFinite()) max(0f, childAvailW - childMargin.horizontal()) else Float.POSITIVE_INFINITY,
                0f,
                if (childAvailH.isFinite()) max(0f, childAvailH - childMargin.vertical()) else Float.POSITIVE_INFINITY,
            )
            measureNode(childNode, childConstraint, viewport, textMetrics)
        } else {
            Size2D.ZERO
        }

        val innerW = if (contentConstraints.minWidth() == contentConstraints.maxWidth()) {
            contentConstraints.maxWidth()
        } else if (contentConstraints.hasBoundedWidth()) {
            contentConstraints.maxWidth()
        } else {
            max(contentConstraints.minWidth(), childSize.width() + childMargin.horizontal() + scrollbarReserve)
        }

        val innerH = if (contentConstraints.minHeight() == contentConstraints.maxHeight()) {
            contentConstraints.maxHeight()
        } else if (contentConstraints.hasBoundedHeight()) {
            contentConstraints.maxHeight()
        } else {
            max(contentConstraints.minHeight(), childSize.height() + childMargin.vertical())
        }

        val totalContentW = childSize.width() + childMargin.horizontal()
        val totalContentH = childSize.height() + childMargin.vertical()
        node.contentSize = Size2D.of(totalContentW, totalContentH)

        node.maxScrollX = max(0f, totalContentW - max(0f, innerW - scrollbarReserve))
        node.maxScrollY = max(0f, totalContentH - innerH)
        node.internalScrollOffsetX = node.internalScrollOffsetX.coerceIn(0f, node.maxScrollX)
        node.internalScrollOffsetY = node.internalScrollOffsetY.coerceIn(0f, node.maxScrollY)

        if (childNode != null) {
            childNode.place(
                contentInset.left() + childMargin.left() - node.internalScrollOffsetX,
                contentInset.top() + childMargin.top() - node.internalScrollOffsetY,
            )
        }

        return boxConstraints.constrain(Size2D.of(innerW + contentInset.horizontal(), innerH + contentInset.vertical()))
    }

    private fun layoutAbsoluteChildren(
        absChildren: List<UiNode>,
        innerW: Float,
        innerH: Float,
        contentInset: Insets,
        viewport: Viewport,
        textMetrics: TextMetricsProvider,
    ) {
        for (child in absChildren) {
            val s = child.resolvedStyle
            val m = s.margin() ?: Insets.ZERO
            val c = BoxConstraints.loose(innerW, innerH).deflate(m)
            val size = measureNode(child, c, viewport, textMetrics)

            val leftVal = resolveLength(s.left(), innerW)
            val rightVal = resolveLength(s.right(), innerW)
            val topVal = resolveLength(s.top(), innerH)
            val bottomVal = resolveLength(s.bottom(), innerH)

            val x = when {
                leftVal != null -> contentInset.left() + leftVal + m.left()
                rightVal != null -> contentInset.left() + innerW - rightVal - size.width() - m.right()
                else -> contentInset.left() + m.left()
            }
            val y = when {
                topVal != null -> contentInset.top() + topVal + m.top()
                bottomVal != null -> contentInset.top() + innerH - bottomVal - size.height() - m.bottom()
                else -> contentInset.top() + m.top()
            }
            child.place(x, y)
        }
    }

    private fun resolveSelfConstraints(style: Style, available: BoxConstraints): BoxConstraints {
        val wLen = style.width()
        val hLen = style.height()

        var minW = available.minWidth()
        var maxW = available.maxWidth()
        when (wLen) {
            is Length.Px -> {
                minW = wLen.value()
                maxW = wLen.value()
            }
            is Length.Percent -> if (available.hasBoundedWidth()) {
                val px = available.maxWidth() * (wLen.value() / 100f)
                minW = px
                maxW = px
            }
            is Length.Fraction -> if (available.hasBoundedWidth()) {
                minW = available.maxWidth()
                maxW = available.maxWidth()
            }
            is Length.Auto, null -> {
                // Keep available min/max
            }
        }

        var minH = available.minHeight()
        var maxH = available.maxHeight()
        when (hLen) {
            is Length.Px -> {
                minH = hLen.value()
                maxH = hLen.value()
            }
            is Length.Percent -> if (available.hasBoundedHeight()) {
                val px = available.maxHeight() * (hLen.value() / 100f)
                minH = px
                maxH = px
            }
            is Length.Fraction -> if (available.hasBoundedHeight()) {
                minH = available.maxHeight()
                maxH = available.maxHeight()
            }
            is Length.Auto, null -> {
                // Keep available min/max
            }
        }

        val styleMinW = resolveLength(style.minWidth(), available.maxWidth()) ?: 0f
        val styleMaxW = resolveLength(style.maxWidth(), available.maxWidth()) ?: Float.POSITIVE_INFINITY
        val styleMinH = resolveLength(style.minHeight(), available.maxHeight()) ?: 0f
        val styleMaxH = resolveLength(style.maxHeight(), available.maxHeight()) ?: Float.POSITIVE_INFINITY

        val finalMinW = max(0f, min(available.maxWidth(), max(styleMinW, minW)))
        val finalMaxW = max(finalMinW, min(available.maxWidth(), min(styleMaxW, maxW)))
        val finalMinH = max(0f, min(available.maxHeight(), max(styleMinH, minH)))
        val finalMaxH = max(finalMinH, min(available.maxHeight(), min(styleMaxH, maxH)))

        return BoxConstraints(finalMinW, finalMaxW, finalMinH, finalMaxH)
    }

    private fun resolveLength(len: Length?, reference: Float): Float? {
        return when (len) {
            is Length.Px -> len.value()
            is Length.Percent -> if (reference.isFinite()) reference * (len.value() / 100f) else null
            is Length.Fraction -> if (reference.isFinite()) reference * len.value() else null
            is Length.Auto, null -> null
        }
    }

    private fun isInertLayoutNode(node: UiNode): Boolean {
        return when (node.element) {
            is EmptyElement, is OverlayPortal -> true
            is ViewElement, is ContextProvider<*> -> {
                val child = node.children.firstOrNull()
                child == null || isInertLayoutNode(child)
            }
            else -> false
        }
    }

    private fun contentInset(style: Style): Insets {
        val p = style.padding() ?: Insets.ZERO
        val bw = style.border()?.width() ?: 0f
        return Insets.of(p.top() + bw, p.right() + bw, p.bottom() + bw, p.left() + bw)
    }

    private fun computeAbsoluteBounds(
        node: UiNode,
        parentX: Float,
        parentY: Float,
        activeClip: Rect,
        keyBounds: MutableMap<String, Rect>,
        collectedPortals: MutableList<UiNode>,
        clearDirty: Boolean,
    ) {
        if (node.element is OverlayPortal) {
            node.bounds = Rect.ZERO
            node.clippedBounds = Rect.ZERO
            collectedPortals.add(node)
            if (clearDirty) {
                node.dirtyFlags.remove(DirtyFlags.LAYOUT)
            }
            return
        }

        val absX = parentX + node.localOffset.x()
        val absY = parentY + node.localOffset.y()
        val rect = Rect.of(absX, absY, node.measured.width(), node.measured.height())
        node.bounds = rect
        node.clippedBounds = rect.intersect(activeClip)

        val key = node.element.key()
        if (key != null) {
            keyBounds[key] = rect
        }

        val elem = node.element
        if (elem is ScrollArea) {
            val inset = contentInset(node.resolvedStyle)
            val innerRect = rect.inset(inset)
            val sb = elem.scrollbar()
            if (elem.vertical() && sb.visible() && innerRect.height() > 0f) {
                val trackX = innerRect.right() - sb.width()
                val trackRect = Rect.of(trackX, innerRect.y(), sb.width(), innerRect.height())
                node.trackRect = trackRect

                val contentH = node.contentSize.height()
                val thumbH = if (contentH <= innerRect.height() || contentH <= 0f) {
                    trackRect.height()
                } else {
                    max(sb.minThumbLength(), trackRect.height() * (innerRect.height() / contentH))
                        .coerceAtMost(trackRect.height())
                }
                val thumbTravel = max(0f, trackRect.height() - thumbH)
                val ratio = if (node.maxScrollY > 0f) (node.internalScrollOffsetY / node.maxScrollY).coerceIn(0f, 1f) else 0f
                val thumbY = trackRect.y() + thumbTravel * ratio
                node.thumbRect = Rect.of(trackRect.x(), thumbY, trackRect.width(), thumbH)
            } else {
                node.trackRect = Rect.ZERO
                node.thumbRect = Rect.ZERO
            }
        }

        val childClip = if (elem is ScrollArea || node.resolvedStyle.overflow() == Overflow.HIDDEN) {
            val inset = contentInset(node.resolvedStyle)
            activeClip.intersect(rect.inset(inset))
        } else {
            activeClip
        }

        for (child in node.children) {
            computeAbsoluteBounds(
                node = child,
                parentX = absX,
                parentY = absY,
                activeClip = childClip,
                keyBounds = keyBounds,
                collectedPortals = collectedPortals,
                clearDirty = clearDirty,
            )
        }

        if (clearDirty) {
            node.dirtyFlags.remove(DirtyFlags.LAYOUT)
        }
    }
}
