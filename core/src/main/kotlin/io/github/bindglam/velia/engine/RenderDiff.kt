package io.github.bindglam.velia.engine

import io.github.bindglam.velia.render.RenderFrame
import io.github.bindglam.velia.render.RenderPrimitive

object RenderDiff {

    data class FrameDiff(
        val backdropChanged: Boolean,
        val cursorChanged: Boolean,
        val added: List<RenderPrimitive>,
        val updated: List<RenderPrimitive>,
        val removedIds: List<String>,
    ) {
        fun isEmpty(): Boolean =
            !backdropChanged && !cursorChanged && added.isEmpty() && updated.isEmpty() && removedIds.isEmpty()
    }

    fun diff(previous: RenderFrame?, current: RenderFrame): FrameDiff {
        val prevBackdrop = previous?.primitives()?.firstOrNull { it is RenderPrimitive.Backdrop }
        val currBackdrop = current.primitives().firstOrNull { it is RenderPrimitive.Backdrop }
        val backdropChanged = prevBackdrop != currBackdrop

        val prevCursor = previous?.primitives()?.firstOrNull { it is RenderPrimitive.Cursor }
        val currCursor = current.primitives().firstOrNull { it is RenderPrimitive.Cursor }
        val cursorChanged = prevCursor != currCursor

        val prevMap = LinkedHashMap<String, RenderPrimitive>()
        if (previous != null) {
            for (p in previous.primitives()) {
                val id = primitiveId(p) ?: continue
                prevMap[id] = p
            }
        }

        val currMap = LinkedHashMap<String, RenderPrimitive>()
        for (p in current.primitives()) {
            val id = primitiveId(p) ?: continue
            currMap[id] = p
        }

        val added = ArrayList<RenderPrimitive>()
        val updated = ArrayList<RenderPrimitive>()
        val removedIds = ArrayList<String>()

        for ((id, currPrim) in currMap) {
            val prevPrim = prevMap[id]
            if (prevPrim == null) {
                added.add(currPrim)
            } else if (prevPrim != currPrim) {
                updated.add(currPrim)
            }
        }

        for (id in prevMap.keys) {
            if (!currMap.containsKey(id)) {
                removedIds.add(id)
            }
        }

        return FrameDiff(backdropChanged, cursorChanged, added, updated, removedIds)
    }

    fun primitiveId(primitive: RenderPrimitive): String? = when (primitive) {
        is RenderPrimitive.RoundedRect -> primitive.nodeId()
        is RenderPrimitive.Text -> primitive.nodeId()
        is RenderPrimitive.Item -> primitive.nodeId()
        is RenderPrimitive.Texture -> primitive.nodeId()
        is RenderPrimitive.Model3DPart -> "${primitive.nodeId()}#${primitive.partId()}"
        is RenderPrimitive.Line -> primitive.nodeId()
        is RenderPrimitive.Dot -> primitive.nodeId()
        is RenderPrimitive.Backdrop,
        is RenderPrimitive.ClipPush,
        is RenderPrimitive.ClipPop,
        is RenderPrimitive.Cursor -> null
    }
}
