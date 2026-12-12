package io.github.bindglam.velia.resource

import io.github.bindglam.velia.reactive.Disposable
import net.kyori.adventure.key.Key
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

class VeliaResourceRegistry : ResourceRegistry {

    private val texturesMap = ConcurrentHashMap<Key, TextureAsset>()
    private val listeners = CopyOnWriteArrayList<() -> Unit>()

    override fun registerTexture(texture: TextureAsset) {
        texturesMap[texture.key()] = texture
        notifyChanged()
    }

    override fun unregisterTexture(key: Key): Boolean {
        val removed = texturesMap.remove(key) != null
        if (removed) {
            notifyChanged()
        }
        return removed
    }

    override fun texture(key: Key): TextureAsset? = texturesMap[key]

    override fun textures(): Collection<TextureAsset> = texturesMap.values.toList()

    internal fun addChangeListener(listener: () -> Unit): Disposable {
        listeners.add(listener)
        return Disposable { listeners.remove(listener) }
    }

    private fun notifyChanged() {
        for (listener in listeners) {
            listener()
        }
    }
}
