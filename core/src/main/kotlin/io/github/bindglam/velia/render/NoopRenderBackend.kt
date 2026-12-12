package io.github.bindglam.velia.render

import io.github.bindglam.velia.engine.AwtTextMetricsProvider
import io.github.bindglam.velia.layout.TextMetricsProvider
import io.github.bindglam.velia.resource.ResourceRegistry
import io.github.bindglam.velia.runtime.UiSession

class NoopRenderBackend(
    resourceRegistry: ResourceRegistry? = null,
) : RenderBackend {
    private val metrics = AwtTextMetricsProvider(resourceRegistry)

    override fun mount(session: UiSession) {
        // Phase 3 will spawn camera/display entities & enable post_effect shader
    }

    override fun commit(session: UiSession, frame: RenderFrame) {
        // Phase 3 will send surgical packet diffs to client
    }

    override fun unmount(session: UiSession) {
        // Phase 3 will despawn entities & restore camera
    }

    override fun textMetrics(): TextMetricsProvider = metrics
}
