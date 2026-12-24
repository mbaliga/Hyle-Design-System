package com.asystemofcells.hyle.worlds

import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.view.Surface

/**
 * A minimal OpenGL ES 3.0 context on a [Surface]. A live wallpaper can't use GLSurfaceView, so the
 * context is owned here; the settings preview uses the same one.
 */
class EglCore(surface: Surface) {
    private val display: EGLDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
    private val context: EGLContext
    private val eglSurface: EGLSurface

    init {
        check(display != EGL14.EGL_NO_DISPLAY) { "no EGL display" }
        val version = IntArray(2)
        check(EGL14.eglInitialize(display, version, 0, version, 1)) { "eglInitialize failed" }

        val attribs = intArrayOf(
            EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 0,
            EGL14.EGL_RENDERABLE_TYPE, EGLExt.EGL_OPENGL_ES3_BIT_KHR,
            EGL14.EGL_NONE,
        )
        // Sizes are "at least", so ask for a batch and take one with no depth, stencil or MSAA: this
        // draws flat triangles, and buffers it never uses would still cost bandwidth on every swap.
        val configs = arrayOfNulls<EGLConfig>(32)
        val count = IntArray(1)
        check(EGL14.eglChooseConfig(display, attribs, 0, configs, 0, configs.size, count, 0) && count[0] > 0) { "no EGL config" }
        val v = IntArray(1)
        fun attr(c: EGLConfig, name: Int): Int { EGL14.eglGetConfigAttrib(display, c, name, v, 0); return v[0] }
        val found = (0 until count[0]).mapNotNull { configs[it] }
        val config = found.firstOrNull {
            attr(it, EGL14.EGL_DEPTH_SIZE) == 0 && attr(it, EGL14.EGL_STENCIL_SIZE) == 0 &&
                attr(it, EGL14.EGL_SAMPLES) == 0 && attr(it, EGL14.EGL_RED_SIZE) == 8
        } ?: found.first()

        context = EGL14.eglCreateContext(
            display, config, EGL14.EGL_NO_CONTEXT, intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 3, EGL14.EGL_NONE), 0,
        )
        check(context != EGL14.EGL_NO_CONTEXT) { "eglCreateContext failed" }
        eglSurface = EGL14.eglCreateWindowSurface(display, config, surface, intArrayOf(EGL14.EGL_NONE), 0)
        check(eglSurface != EGL14.EGL_NO_SURFACE) { "eglCreateWindowSurface failed" }
        check(EGL14.eglMakeCurrent(display, eglSurface, eglSurface, context)) { "eglMakeCurrent failed" }
        EGL14.eglSwapInterval(display, 1)
    }

    fun swapBuffers(): Boolean = EGL14.eglSwapBuffers(display, eglSurface)

    fun release() {
        EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
        EGL14.eglDestroySurface(display, eglSurface)
        EGL14.eglDestroyContext(display, context)
        // the display is counted per process, so this leaves another engine's context alone
        EGL14.eglTerminate(display)
    }
}
