package com.asystemofcells.hyle.worlds

import android.content.res.AssetManager
import android.opengl.GLES30
import android.util.Log
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val VERT = "#version 300 es\nlayout(location=0) in vec2 aPos; void main(){ gl_Position=vec4(aPos,0.,1.); }"

/** One frame's worth of instructions for [WorldRenderer.draw]. */
data class Frame(
    val clock: Float,
    val yaw: Float,
    val blend: Float,
    val light: Float,
    val scale: Float,
    val steps: Int,
    val shade: Boolean,
    val dim: Float,
)

/**
 * Three passes: the world is ray-marched small, with the pixel grid nudged a different way each frame;
 * those frames are joined into a picture kept at (nearly) panel size; and that picture is toned and
 * put on the screen. While the world drifts the join is anti-aliasing. When it rests the same frames
 * add up to a sharp still, whatever size they were drawn at.
 */
class WorldRenderer(private val assets: AssetManager) {
    private class Program(val id: Int) {
        private val loc = HashMap<String, Int>()
        fun at(n: String): Int = loc.getOrPut(n) { GLES30.glGetUniformLocation(id, n) }
    }

    private class Target(val tex: Int, val fbo: Int, val w: Int, val h: Int)

    private val tri: FloatBuffer = ByteBuffer.allocateDirect(24).order(ByteOrder.nativeOrder()).asFloatBuffer()
        .apply { put(floatArrayOf(-1f, -1f, 3f, -1f, -1f, 3f)); position(0) }

    private var worldProgram: Program? = null
    private var loaded: World? = null
    private lateinit var resolve: Program
    private lateinit var present: Program
    private var noise = 0
    private var low: Target? = null
    private val hist = arrayOfNulls<Target>(2)
    private var n = 0

    /** Longest wait for the graphics chip in the last frame, in milliseconds. */
    var gpuMs = 0f
        private set

    fun setup() {
        resolve = link("resolve", source("resolve"))
        present = link("present", source("present"))
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        GLES30.glDisable(GLES30.GL_BLEND)
        GLES30.glDisable(GLES30.GL_DITHER)
        bakeNoise()
    }

    /** True when the picture so far belongs to another world or size and must start clean. */
    fun prepare(world: World, w: Int, h: Int, maxScale: Float): Boolean {
        var stale = false
        if (loaded != world) {
            worldProgram?.let { GLES30.glDeleteProgram(it.id) }
            // only the world on show is compiled: a phone's driver sees one small program, not fourteen
            val t0 = System.nanoTime()
            worldProgram = try {
                link(world.id, source("_head") + source(world.id) + source("_tail")).also { Log.d(TAG, "drawing ${world.id}, built in ${(System.nanoTime() - t0) / 1_000_000} ms") }
            } catch (e: IllegalStateException) {
                Log.e(TAG, "world ${world.id} did not compile", e); null
            }
            loaded = world
            stale = true
        }
        // the kept picture is capped at 1080 across: finer than that is past what the haze can show
        val k = min(1f, HIST_CAP / min(w, h).toFloat())
        val hw = (w * k).roundToInt().coerceAtLeast(1); val hh = (h * k).roundToInt().coerceAtLeast(1)
        if (hist[0]?.w != hw || hist[0]?.h != hh) {
            hist.forEach(::free)
            hist[0] = target(hw, hh); hist[1] = target(hw, hh)
            stale = true
        }
        val lw = (hw * maxScale).roundToInt().coerceAtLeast(8); val lh = (hh * maxScale).roundToInt().coerceAtLeast(8)
        if (low?.w != lw || low?.h != lh) { free(low); low = target(lw, lh) }
        return stale
    }

    fun draw(f: Frame, w: Int, h: Int, p: Palette) {
        val world = worldProgram; val lo = low ?: return
        val i = n++ and 63
        // a smaller frame uses a corner of the same texture, so changing size costs nothing
        val rw = (hist[0]!!.w * f.scale).roundToInt().coerceIn(8, lo.w)
        val rh = (hist[0]!!.h * f.scale).roundToInt().coerceIn(8, lo.h)
        val jx = halton(i % 16 + 1, 2) - 0.5f; val jy = halton(i % 16 + 1, 3) - 0.5f

        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, lo.fbo)
        GLES30.glViewport(0, 0, rw, rh)
        if (world == null) {
            val g = linear(Palette.GROUND)
            GLES30.glClearColor(g[0], g[1], g[2], 1f); GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT)
        } else {
            GLES30.glInvalidateFramebuffer(GLES30.GL_FRAMEBUFFER, 1, intArrayOf(GLES30.GL_COLOR_ATTACHMENT0), 0)
            GLES30.glUseProgram(world.id)
            GLES30.glUniform2f(world.at("uRes"), rw.toFloat(), rh.toFloat())
            GLES30.glUniform2f(world.at("uJit"), jx, jy)
            GLES30.glUniform1f(world.at("uT"), f.clock)
            GLES30.glUniform1f(world.at("uYaw"), f.yaw)
            GLES30.glUniform1f(world.at("uPitch"), 0f)
            GLES30.glUniform1f(world.at("uHaze"), p.haze)
            GLES30.glUniform1f(world.at("uGlow"), p.glow)
            rgb(world.at("uStone"), p.stone); rgb(world.at("uSmog"), p.smog)
            rgb(world.at("uLight"), p.light); rgb(world.at("uGround"), Palette.GROUND)
            GLES30.glUniform1i(world.at("uSteps"), f.steps)
            GLES30.glUniform1i(world.at("uShade"), if (f.shade) 1 else 0)
            GLES30.glUniform1f(world.at("uSeed"), i.toFloat())
            bind(0, noise); GLES30.glUniform1i(world.at("uNoise"), 0)
            triangle()
        }
        val fence = GLES30.glFenceSync(GLES30.GL_SYNC_GPU_COMMANDS_COMPLETE, 0)
        val t0 = System.nanoTime()
        GLES30.glClientWaitSync(fence, GLES30.GL_SYNC_FLUSH_COMMANDS_BIT, 250_000_000L)
        gpuMs = (System.nanoTime() - t0) / 1_000_000f
        GLES30.glDeleteSync(fence)

        val to = hist[i and 1]!!; val from = hist[1 - (i and 1)]!!
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, to.fbo)
        GLES30.glViewport(0, 0, to.w, to.h)
        GLES30.glInvalidateFramebuffer(GLES30.GL_FRAMEBUFFER, 1, intArrayOf(GLES30.GL_COLOR_ATTACHMENT0), 0)
        GLES30.glUseProgram(resolve.id)
        bind(0, lo.tex); bind(1, from.tex)
        GLES30.glUniform1i(resolve.at("uCur"), 0); GLES30.glUniform1i(resolve.at("uHist"), 1)
        GLES30.glUniform2f(resolve.at("uCurRes"), rw.toFloat(), rh.toFloat())
        GLES30.glUniform2f(resolve.at("uJit"), jx, jy)
        GLES30.glUniform2f(resolve.at("uRes"), to.w.toFloat(), to.h.toFloat())
        GLES30.glUniform1f(resolve.at("uBlend"), f.blend)
        GLES30.glUniform1f(resolve.at("uSeed"), i.toFloat())
        triangle()

        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
        GLES30.glViewport(0, 0, w, h)
        GLES30.glUseProgram(present.id)
        bind(0, to.tex); GLES30.glUniform1i(present.at("uTex"), 0)
        GLES30.glUniform2f(present.at("uRes"), w.toFloat(), h.toFloat())
        // the grain is a fixed sheet, like paper: moving grain is never calm
        GLES30.glUniform1f(present.at("uSeed"), 0.37f)
        GLES30.glUniform1f(present.at("uGrain"), 0.022f)
        GLES30.glUniform1f(present.at("uDim"), f.dim)
        GLES30.glUniform1f(present.at("uExp"), 1f)
        GLES30.glUniform1f(present.at("uFade"), f.light)
        triangle()
    }

    fun release() {
        worldProgram?.let { GLES30.glDeleteProgram(it.id) }
        if (::resolve.isInitialized) GLES30.glDeleteProgram(resolve.id)
        if (::present.isInitialized) GLES30.glDeleteProgram(present.id)
        if (noise != 0) GLES30.glDeleteTextures(1, intArrayOf(noise), 0)
        free(low); hist.forEach(::free)
        worldProgram = null; loaded = null; low = null; hist.fill(null); noise = 0
    }

    private fun bakeNoise() {
        val size = 256
        noise = texture(size, size, GLES30.GL_RGBA8)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_REPEAT)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_REPEAT)
        val fb = IntArray(1); GLES30.glGenFramebuffers(1, fb, 0)
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fb[0])
        GLES30.glFramebufferTexture2D(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_TEXTURE_2D, noise, 0)
        val p = link("noise", source("noise"))
        GLES30.glViewport(0, 0, size, size)
        GLES30.glUseProgram(p.id)
        GLES30.glUniform2f(p.at("uRes"), size.toFloat(), size.toFloat())
        triangle()
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, noise)
        GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR_MIPMAP_LINEAR)
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
        GLES30.glDeleteFramebuffers(1, fb, 0)
        GLES30.glDeleteProgram(p.id)
    }

    private fun texture(w: Int, h: Int, format: Int): Int {
        val t = IntArray(1); GLES30.glGenTextures(1, t, 0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, t[0])
        val levels = if (format == GLES30.GL_RGBA8) 9 else 1
        GLES30.glTexStorage2D(GLES30.GL_TEXTURE_2D, levels, format, w, h)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)
        return t[0]
    }

    // Ten bits a channel is a format every ES 3.0 phone can draw into, at half the memory of floats.
    private fun target(w: Int, h: Int): Target {
        val tex = texture(w, h, GLES30.GL_RGB10_A2)
        val fb = IntArray(1); GLES30.glGenFramebuffers(1, fb, 0)
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fb[0])
        GLES30.glFramebufferTexture2D(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_TEXTURE_2D, tex, 0)
        val s = GLES30.glCheckFramebufferStatus(GLES30.GL_FRAMEBUFFER)
        check(s == GLES30.GL_FRAMEBUFFER_COMPLETE) { "framebuffer 0x${s.toString(16)}" }
        return Target(tex, fb[0], w, h)
    }

    private fun free(t: Target?) {
        t ?: return
        GLES30.glDeleteFramebuffers(1, intArrayOf(t.fbo), 0)
        GLES30.glDeleteTextures(1, intArrayOf(t.tex), 0)
    }

    private fun bind(unit: Int, tex: Int) {
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0 + unit)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, tex)
    }

    private fun rgb(at: Int, c: Int) { val v = linear(c); GLES30.glUniform3f(at, v[0], v[1], v[2]) }

    private fun triangle() {
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 0, tri)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)
    }

    private fun source(name: String): String = assets.open("worlds/$name.glsl").bufferedReader().use { it.readText() }

    private fun link(name: String, frag: String): Program {
        val vs = compile(name, GLES30.GL_VERTEX_SHADER, VERT)
        val fs = compile(name, GLES30.GL_FRAGMENT_SHADER, frag)
        val p = GLES30.glCreateProgram()
        GLES30.glAttachShader(p, vs); GLES30.glAttachShader(p, fs)
        GLES30.glLinkProgram(p)
        GLES30.glDeleteShader(vs); GLES30.glDeleteShader(fs)
        val ok = IntArray(1); GLES30.glGetProgramiv(p, GLES30.GL_LINK_STATUS, ok, 0)
        check(ok[0] != 0) { "$name: " + GLES30.glGetProgramInfoLog(p) }
        return Program(p)
    }

    private fun compile(name: String, type: Int, src: String): Int {
        val s = GLES30.glCreateShader(type)
        GLES30.glShaderSource(s, src); GLES30.glCompileShader(s)
        val ok = IntArray(1); GLES30.glGetShaderiv(s, GLES30.GL_COMPILE_STATUS, ok, 0)
        check(ok[0] != 0) { "$name: " + GLES30.glGetShaderInfoLog(s) }
        return s
    }

    companion object {
        const val TAG = "HyleWorlds"
        const val HIST_CAP = 1080f

        internal fun halton(index: Int, base: Int): Float {
            var i = index; var f = 1f; var r = 0f
            while (i > 0) { f /= base; r += f * (i % base); i /= base }
            return r
        }
    }
}
