package io.github.bindglam.velia.resource

import io.github.bindglam.velia.reactive.Disposable
import java.nio.file.Path
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import java.util.function.Consumer

class VeliaResourcePackManager(
    private val registry: VeliaResourceRegistry,
    private val outputZip: Path,
) : ResourcePackManager {

    private val buildLock = Any()
    private val current = AtomicReference<ResourcePackInfo?>()
    private val dirty = AtomicBoolean(true)
    private val listeners = CopyOnWriteArrayList<Consumer<ResourcePackInfo>>()

    init {
        registry.addChangeListener {
            dirty.set(true)
        }
    }

    override fun outputPath(): Path = outputZip

    override fun currentPack(): ResourcePackInfo? = current.get()

    override fun isDirty(): Boolean = dirty.get()

    override fun rebuild(): ResourcePackInfo {
        val info = synchronized(buildLock) {
            dirty.set(false)
            try {
                val generated = ResourcePackGenerator.generateZip(registry, outputZip)
                current.set(generated)
                generated
            } catch (t: Throwable) {
                dirty.set(true)
                throw t
            }
        }
        for (listener in listeners) {
            listener.accept(info)
        }
        return info
    }

    override fun onPackBuilt(listener: Consumer<ResourcePackInfo>): Disposable {
        listeners.add(listener)
        return Disposable { listeners.remove(listener) }
    }
}
