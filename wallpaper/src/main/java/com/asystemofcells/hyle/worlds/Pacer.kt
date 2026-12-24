package com.asystemofcells.hyle.worlds

import kotlin.math.max
import kotlin.math.min

/**
 * Decides when the world moves, when it settles and when it stops being drawn at all. No Android in
 * here, so the battery behaviour is a unit test rather than a hope.
 *
 * A wake (the screen is shown, a page is swiped, a setting changes) starts a drift. The drift eases to
 * a stop, a last run of still frames sharpens the picture, and then [parked] turns true: the render
 * thread sleeps with the finished picture left on the screen, and nothing runs until the next wake.
 */
class Pacer {
    /** What one frame should do. */
    data class Step(
        /** Share of full pace the world clock runs at, 0..1. */
        val rate: Float,
        /** How much of this frame replaces the picture so far, 0..1. */
        val blend: Float,
        /** Lights coming up, 0..1. */
        val light: Float,
    )

    var parked = false
        private set

    private var moveLeft = 0f
    private var rate = 0f
    private var light = 0f
    private var settled = 0
    private var fresh = 0
    private var swing = 0f

    /** The home screen has come into view: the lights rise a little as the world starts to move. */
    fun shown() {
        light = min(light, SHOWN_LIGHT)
        wake()
    }

    /** Something moved: a swipe or a changed setting. */
    fun wake() {
        moveLeft = MOVE_S
        settled = 0
        parked = false
    }

    /** The picture so far is no use (another world, another size): start clean, from dark if [fade]. */
    fun restart(fade: Boolean) {
        fresh = 0
        if (fade) light = 0f
        wake()
    }

    /** The view is panning by this much per second, as a share of the screen. */
    fun panning(speed: Float) {
        swing = speed
        if (speed > PAN_EPS) { settled = 0; parked = false }
    }

    fun step(dt: Float, motion: Motion): Step {
        val go = when (motion) {
            Motion.STILL -> 0f
            Motion.DRIFT -> 1f
            Motion.CALM -> if (moveLeft > 0f) 1f else 0f
        }
        moveLeft = max(0f, moveLeft - dt)
        // about a second to get going, about three to come to rest
        rate += (go - rate) * min(1f, dt * if (go > rate) 2.2f else 1.1f)
        if (go == 0f && rate < 0.02f) rate = 0f
        light = min(1f, light + dt / LIGHT_S)

        val moving = rate > 0f
        val panningNow = swing > PAN_EPS
        val lit = light >= 1f
        if (!moving && !panningNow && lit) settled++ else settled = 0

        val target = when {
            panningNow -> 0.42f
            moving -> 0.12f
            else -> max(1f / (settled + 7f), 0.03f)
        }
        val blend = max(1f / (fresh + 1f), target)
        fresh = min(fresh + 1, 1000)
        if (settled >= SETTLE_FRAMES) parked = true
        return Step(rate, blend, light * light * (3f - 2f * light))
    }

    companion object {
        /** Seconds of full drift after a wake, before the ease to rest. */
        const val MOVE_S = 8f
        const val LIGHT_S = 1.1f
        const val SHOWN_LIGHT = 0.45f
        const val SETTLE_FRAMES = 24
        const val PAN_EPS = 0.002f
    }
}

/**
 * Keeps a frame inside its share of time by drawing fewer pixels, never by dropping frames. [scale] is
 * a multiplier on [Detail.scale].
 */
class Budget {
    var scale = 1f
        private set
    var averageMs = 0f
        private set
    private var hold = 0

    fun reset() { averageMs = 0f; hold = 0 }

    fun frame(ms: Float, budgetMs: Float) {
        averageMs = if (averageMs == 0f) ms else averageMs * 0.85f + ms * 0.15f
        if (++hold < 12) return
        when {
            averageMs > budgetMs && scale > MIN -> { scale = max(MIN, scale * 0.82f); reset() }
            averageMs < budgetMs * 0.45f && scale < 1f -> { scale = min(1f, scale * 1.12f); reset() }
        }
    }

    companion object { const val MIN = 0.45f }
}
