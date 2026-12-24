package com.asystemofcells.hyle.worlds

import android.app.WallpaperColors
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.PowerManager
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder

/** The live wallpaper. Everything about drawing is in [WorldLoop]; this passes on what the system says. */
class HyleWorldsWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = WorldEngine()

    inner class WorldEngine : Engine(), SharedPreferences.OnSharedPreferenceChangeListener {
        private var loop: WorldLoop? = null
        private var cfg = WorldConfig.load(this@HyleWorldsWallpaperService)
        private val power by lazy { getSystemService(PowerManager::class.java) }
        private var warm = false
        private val thermal = PowerManager.OnThermalStatusChangedListener { s ->
            warm = s >= PowerManager.THERMAL_STATUS_MODERATE; restrain()
        }
        private val saver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) = restrain()
        }

        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)
            setTouchEventsEnabled(false)
            // A live wallpaper can't ask for a smaller surface, so the saving is made inside WorldRenderer.
            holder.setFormat(PixelFormat.OPAQUE)
            WorldConfig.prefs(this@HyleWorldsWallpaperService).registerOnSharedPreferenceChangeListener(this)
            registerReceiver(saver, IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED))
            runCatching { power.addThermalStatusListener(thermal) }
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            loop?.finish() // some phones hand over a new surface without taking the old one back
            loop = WorldLoop(holder.surface, assets, cfg, preview = isPreview).also { it.start() }
            restrain()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            loop?.size(width, height)
        }

        override fun onVisibilityChanged(visible: Boolean) { loop?.show(visible) }

        override fun onOffsetsChanged(x: Float, y: Float, xStep: Float, yStep: Float, xPx: Int, yPx: Int) {
            // one page, or a launcher that doesn't say: stay centred
            if (xStep > 0f && xStep < 1f) loop?.page(x - 0.5f)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) { loop?.finish(); loop = null }

        override fun onDestroy() {
            loop?.finish(); loop = null
            WorldConfig.prefs(this@HyleWorldsWallpaperService).unregisterOnSharedPreferenceChangeListener(this)
            runCatching { unregisterReceiver(saver) }
            runCatching { power.removeThermalStatusListener(thermal) }
            super.onDestroy()
        }

        override fun onSharedPreferenceChanged(p: SharedPreferences?, key: String?) {
            val old = cfg.palette
            cfg = WorldConfig.load(this@HyleWorldsWallpaperService)
            loop?.config(cfg)
            if (cfg.palette != old) notifyColorsChanged()
        }

        /** Lets the system pick its own colours, and light text, from the world on show. */
        override fun onComputeColors(): WallpaperColors {
            val p = cfg.palette
            return WallpaperColors(
                Color.valueOf(p.smog), Color.valueOf(p.light), Color.valueOf(p.stone),
                WallpaperColors.HINT_SUPPORTS_DARK_THEME,
            )
        }

        private fun restrain() { loop?.restrain(warm || power.isPowerSaveMode) }
    }
}
