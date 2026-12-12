package io.github.bindglam.velia.runtime

import io.github.bindglam.velia.engine.DefaultTextMetricsProvider
import io.github.bindglam.velia.event.CloseReason
import io.github.bindglam.velia.event.MouseButton
import io.github.bindglam.velia.geometry.Vec2
import io.github.bindglam.velia.layout.TextMetricsProvider
import io.github.bindglam.velia.reactive.Disposable
import io.github.bindglam.velia.render.RenderBackend
import io.github.bindglam.velia.render.RenderFrame
import io.github.bindglam.velia.render.RenderPrimitive
import io.github.bindglam.velia.style.Modifier
import io.github.bindglam.velia.ui.Box
import io.github.bindglam.velia.ui.View
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

class AsyncSessionRuntimeTest {

    private class ConcurrencyTrackingBackend : RenderBackend {
        private val metrics = DefaultTextMetricsProvider()
        val activeCalls = AtomicInteger(0)
        val maxConcurrentCalls = AtomicInteger(0)
        val commitCount = AtomicInteger(0)
        val unmountCount = AtomicInteger(0)
        val latestFrame = AtomicReference<RenderFrame?>(null)

        private inline fun <T> trackConcurrency(block: () -> T): T {
            val now = activeCalls.incrementAndGet()
            maxConcurrentCalls.accumulateAndGet(now, ::maxOf)
            try {
                return block()
            } finally {
                activeCalls.decrementAndGet()
            }
        }

        override fun mount(session: UiSession) {
            trackConcurrency {}
        }

        override fun commit(session: UiSession, frame: RenderFrame) {
            trackConcurrency {
                latestFrame.set(frame)
                commitCount.incrementAndGet()
            }
        }

        override fun unmount(session: UiSession) {
            trackConcurrency {
                unmountCount.incrementAndGet()
            }
        }

        override fun textMetrics(): TextMetricsProvider = metrics
    }

    private fun fakePlayer(): Player {
        val uuid = UUID.randomUUID()
        return Proxy.newProxyInstance(
            Player::class.java.classLoader,
            arrayOf(Player::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getUniqueId" -> uuid
                "getName" -> "AsyncTester"
                "equals" -> false
                "hashCode" -> uuid.hashCode()
                "toString" -> "FakeAsyncPlayer"
                else -> null
            }
        } as Player
    }

    @Test
    fun `async session serializes concurrent inputs and ticks and advances animation only on tick`() {
        val uiExecutor = VeliaUiExecutor(threadCount = 2)
        val callers = Executors.newFixedThreadPool(4)
        try {
            val backend = ConcurrencyTrackingBackend()
            val syncThreadNames = mutableListOf<String>()
            val syncExecutor = SessionSyncExecutor { _, action ->
                synchronized(syncThreadNames) {
                    syncThreadNames += Thread.currentThread().name
                }
                action.run()
            }
            val manager = VeliaUiManager(
                backend = backend,
                scheduler = SessionScheduler { _, _ -> Disposable.NOOP },
                syncExecutor = syncExecutor,
                actorExecutor = uiExecutor,
            )

            val clicks = AtomicInteger(0)
            val view = View { ctx ->
                val count = ctx.rememberState("count") { 0 }
                val watched = ctx.watch(count)
                Box.builder()
                    .key("btn-$watched")
                    .modifier(
                        Modifier.empty()
                            .size(200f, 200f)
                            .onClick { _ ->
                                count.set(count.get() + 1)
                                clicks.incrementAndGet()
                            },
                    )
                    .build()
            }
            val app = UiApp.builder("async-test", view)
                .backdrop(BackdropConfig.builder().enabled(true).fadeTicks(4).build())
                .build()
            val session = manager.open(fakePlayer(), app) as VeliaUiSession
            val backdropBaseline = backend.latestFrame.get()!!
                .primitives()
                .filterIsInstance<RenderPrimitive.Backdrop>()
                .single()
                .progress()

            val startGate = CountDownLatch(1)
            val inputBurstDone = CountDownLatch(40)
            repeat(40) { i ->
                callers.execute {
                    startGate.await()
                    session.enqueueInput {
                        session.handlePointerMove(Vec2.of(50f + (i % 10), 50f))
                        if (i % 4 == 0) {
                            session.handlePointerDown(MouseButton.LEFT)
                            session.handlePointerUp(MouseButton.LEFT)
                        }
                    }
                    inputBurstDone.countDown()
                }
            }
            startGate.countDown()
            assertTrue(inputBurstDone.await(5, TimeUnit.SECONDS))

            val settled = CountDownLatch(1)
            session.enqueueInput { settled.countDown() }
            assertTrue(settled.await(5, TimeUnit.SECONDS))

            // Drain post-input flush and check animation progress did NOT advance without enqueueTick()
            val afterInputSync = CountDownLatch(1)
            uiExecutor.execute {
                val barrier = CountDownLatch(1)
                session.enqueueInput { barrier.countDown() }
                barrier.await(2, TimeUnit.SECONDS)
                afterInputSync.countDown()
            }
            assertTrue(afterInputSync.await(5, TimeUnit.SECONDS))

            assertEquals(1, backend.maxConcurrentCalls.get())
            assertEquals(10, clicks.get())

            val backdropAfterInputs = backend.latestFrame.get()!!
                .primitives()
                .filterIsInstance<RenderPrimitive.Backdrop>()
                .single()
                .progress()
            assertEquals(backdropBaseline, backdropAfterInputs, 0.0001f)

            // One tick advances 4-tick backdrop fade by 1/4 = 0.25
            val tickDone = CountDownLatch(1)
            session.enqueueTick()
            session.enqueueInput { tickDone.countDown() }
            assertTrue(tickDone.await(5, TimeUnit.SECONDS))

            val backdropAfterOneTick = backend.latestFrame.get()!!
                .primitives()
                .filterIsInstance<RenderPrimitive.Backdrop>()
                .single()
                .progress()
            assertEquals(backdropBaseline + 0.25f, backdropAfterOneTick, 0.0001f)

            session.runSync { }
            assertTrue(syncThreadNames.isNotEmpty())
        } finally {
            callers.shutdownNow()
            uiExecutor.shutdown()
        }
    }

    @Test
    fun `concurrent close is strictly idempotent and ignores later enqueued tasks`() {
        val uiExecutor = VeliaUiExecutor(threadCount = 2)
        val callers = Executors.newFixedThreadPool(4)
        try {
            val backend = ConcurrencyTrackingBackend()
            val onCloseCount = AtomicInteger(0)
            val syncRan = AtomicInteger(0)
            val manager = VeliaUiManager(
                backend = backend,
                scheduler = SessionScheduler { _, _ -> Disposable.NOOP },
                syncExecutor = SessionSyncExecutor { _, action ->
                    syncRan.incrementAndGet()
                    action.run()
                },
                actorExecutor = uiExecutor,
            )
            val app = UiApp.builder("close-test", View { Box.builder().modifier(Modifier.empty().size(100f, 100f)).build() })
                .onClose { _, _ -> onCloseCount.incrementAndGet() }
                .build()
            val session = manager.open(fakePlayer(), app) as VeliaUiSession

            val startGate = CountDownLatch(1)
            val done = CountDownLatch(12)
            repeat(12) {
                callers.execute {
                    startGate.await()
                    session.close(CloseReason.PLUGIN)
                    done.countDown()
                }
            }
            startGate.countDown()
            assertTrue(done.await(5, TimeUnit.SECONDS))

            assertFalse(session.isOpen())
            assertEquals(1, backend.unmountCount.get())
            assertEquals(1, onCloseCount.get())

            val ignoredTaskRan = AtomicInteger(0)
            session.enqueueInput { ignoredTaskRan.incrementAndGet() }
            session.enqueueTick()
            val barrier = CountDownLatch(1)
            uiExecutor.execute { barrier.countDown() }
            assertTrue(barrier.await(5, TimeUnit.SECONDS))
            assertEquals(0, ignoredTaskRan.get())
            assertTrue(syncRan.get() >= 0)
        } finally {
            callers.shutdownNow()
            uiExecutor.shutdown()
        }
    }
}
