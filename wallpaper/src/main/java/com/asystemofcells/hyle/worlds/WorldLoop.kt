package com.asystemofcells.hyle.worlds

import android.content.res.AssetManager
import android.os.Process
import android.util.Log
import android.view.Surface
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min

/**
 * The render thread behind both the wallpaper and the settings preview. It owns the GL context for one
 * surface, asks [Pacer] what each frame should do, and sleeps on a lock whenever there is nothing to
 * draw.
 */
class WorldLoop(
    private val surface: Surface,
    private val assets: AssetManager,
    config: WorldConfig,
    /** The picker's own preview and the settings screen: always moving while in view. */
    private val preview: Boolean = false,
    /** Holds the first frame back this long, so a screen opening on top gets its own first frame out. */
    private val holdMs: Long = 0,
    /** Told once if this phone can't draw at all. */
    private val onFailure: (Throwable) -> Unit = {},
    /** Average milliseconds a frame takes on the graphics chip, about twice a second. */
    private val onCost: ((Float) -> Unit)? = null,
) : Thread("HyleWorlds") {
    private val lock = Object()
    private val pacer = Pacer()
    private val budget = Budget()
    private val born = System.nanoTime()

    private var running = true
    // Some launchers never say a preview is visible, so a surface with a size is taken to be on show.
    private var visible = true
    private var width = 0
    private var height = 0
    private var cfg = config
    private var restrained = false
    private var yawTo = 0f
    private var yawPoked = 0f

    fun size(w: Int, h: Int) = change { width = w; height = h; pacer.wake() }

    fun show(v: Boolean) = change {
        if (v && !visible) pacer.shown()
        visible = v
    }

    fun config(c: WorldConfig) = change {
        if (c != cfg) { cfg = c; pacer.wake() }
    }

    /** Battery saver is on or the phone is warm: draw a still and stop. */
    fun restrain(r: Boolean) = change { restrained = r }

    /** Where the home screen is between its pages, -0.5..0.5. */
    fun page(x: Float) = change {
        yawTo = x * PAGE_TURN
        // launchers repeat this at rest, so only a real move wakes the world
        if (abs(yawTo - yawPoked) > 0.004f) { yawPoked = yawTo; pacer.wake() }
    }

    fun finish(waitMs: Long = 400) {
        change { running = false }
        try { join(waitMs) } catch (_: InterruptedException) { currentThread().interrupt() }
    }

    private inline fun change(block: () -> Unit) = synchronized(lock) { block(); lock.notifyAll() }

    private fun idle() = width == 0 || height == 0 || !visible || pacer.parked

    override fun run() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_DISPLAY)
        var egl: EglCore? = null
        val renderer = WorldRenderer(assets)
        try {
            hold()
            egl = EglCore(surface)
            renderer.setup()
            loop(egl, renderer)
        } catch (t: Throwable) {
            Log.e(WorldRenderer.TAG, "render thread stopped", t)
            onFailure(t)
        } finally {
            runCatching { renderer.release() }
            runCatching { egl?.release() }
        }
    }

    private fun hold() = synchronized(lock) {
        // being told the size also wakes the lock, so wait out the clock rather than wait once
        while (running) {
            val left = holdMs - (System.nanoTime() - born) / 1_000_000
            if (left <= 0) break
            lock.wait(left)
        }
    }

    private fun loop(egl: EglCore, renderer: WorldRenderer) {
        var clock = lastClock
        var yaw = 0f
        var last = System.nanoTime()
        var first = true
        var frames = 0
        while (true) {
            val c: WorldConfig; val w: Int; val h: Int; val aim: Float; val still: Boolean
            synchronized(lock) {
                if (running && idle()) {
                    lastClock = clock
                    // debug-level so the emulator check can see the world really does stop
                    Log.d(WorldRenderer.TAG, "resting after $frames frames, parked=${pacer.parked} visible=$visible")
                    frames = 0
                    while (running && idle()) lock.wait()
                    last = System.nanoTime() // time does not pass for a world nobody is looking at
                }
                if (!running) { lastClock = clock; return }
                c = cfg; w = width; h = height; still = restrained
                aim = if (c.followSwipes) yawTo else 0f
            }
            val start = System.nanoTime()
            val dt = min((start - last) / 1e9f, 0.1f); last = start

            val detail = if (still) Detail.LIGHT else c.detail
            val stale = renderer.prepare(c.world, w, h, detail.scale)
            val move = (aim - yaw) * (1f - exp(-dt * 7f)); yaw += move
            val alive = preview && start - born < PREVIEW_NS
            val step = synchronized(lock) {
                if (stale) pacer.restart(fade = true)
                pacer.panning(if (dt > 0f) abs(move) / dt else 0f)
                pacer.step(if (first) 0f else dt, if (still) Motion.STILL else if (alive && c.motion != Motion.STILL) Motion.DRIFT else c.motion)
            }
            first = false
            clock += dt * step.rate * CLOCK * (0.25f + c.pace * 1.5f)

            renderer.draw(
                Frame(
                    clock = clock, yaw = yaw, blend = step.blend, light = step.light,
                    scale = detail.scale * budget.scale, steps = detail.steps, shade = detail.shade,
                    dim = if (c.dimForIcons) 1f else 0f,
                ),
                w, h, c.palette,
            )
            if (!egl.swapBuffers()) return // the surface went away under us; its owner starts a new thread

            if (stale) Log.d(WorldRenderer.TAG, "first frame of ${c.world.id}: ${(System.nanoTime() - start) / 1_000_000} ms")
            val frameMs = 1000f / detail.fps
            budget.frame(renderer.gpuMs, frameMs * GPU_SHARE)
            if (++frames % (detail.fps / 2) == 0 && budget.averageMs > 0f) onCost?.invoke(budget.averageMs)
            val rest = Budget.restMs(frameMs, (System.nanoTime() - start) / 1e6f).toLong()
            synchronized(lock) { if (running) lock.wait(rest) }
        }
    }

    companion object {
        private const val START_CLOCK = 30f
        private const val CLOCK = 3f          // world seconds per second at the middle pace
        private const val PAGE_TURN = 0.34f   // radians of head turn from the first page to the last
        private const val GPU_SHARE = 0.5f
        private const val PREVIEW_NS = 300_000_000_000L

        /** Where the last world came to rest, so the wallpaper picks up where the preview left off. */
        @Volatile private var lastClock = START_CLOCK
    }
}
