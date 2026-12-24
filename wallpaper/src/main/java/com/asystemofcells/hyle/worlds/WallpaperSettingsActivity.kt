package com.asystemofcells.hyle.worlds

import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Bundle
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.asystemofcells.hyle.cells.HyleChoicePill
import com.asystemofcells.hyle.cells.HyleColorPicker3D
import com.asystemofcells.hyle.cells.HyleGlyph
import com.asystemofcells.hyle.cells.HylePill
import com.asystemofcells.hyle.cells.HyleSlider
import com.asystemofcells.hyle.cells.HyleWordTabs
import com.asystemofcells.hyle.component.HyleToggleRow
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.darkHyleColors
import kotlin.math.roundToInt

private val Deco = FontFamily(Font(R.font.hyle_deco))
private val Print = FontFamily(Font(R.font.hyle_print), Font(R.font.hyle_print_medium, FontWeight.Medium), Font(R.font.hyle_print_medium, FontWeight.SemiBold))

/**
 * The settings screen is the wallpaper: the world fills it, live, and the controls sit on top. Swipe
 * for the next world; Adjust opens the few things worth changing without hiding the picture.
 */
class WallpaperSettingsActivity : ComponentActivity() {
    private var view: WorldView? = null
    private var inUse by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.dark(0), SystemBarStyle.dark(0))
        setContent {
            val hyle = remember { darkHyleColors() }
            MaterialTheme(
                colorScheme = darkColorScheme(primary = hyle.violet, background = hyle.ink, surface = hyle.raised, onSurface = hyle.textHigh),
                typography = printed(),
            ) {
                Screen(
                    initial = remember { WorldConfig.load(this) },
                    inUse = inUse,
                    onChange = { WorldConfig.save(this, it) },
                    onView = { view = it },
                    onApply = ::apply,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        view?.show(true)
        inUse = runCatching { WallpaperManager.getInstance(this).wallpaperInfo?.packageName == packageName }.getOrDefault(false)
    }

    override fun onPause() { view?.show(false); super.onPause() }

    private fun apply() {
        val direct = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(
            WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, ComponentName(this, HyleWorldsWallpaperService::class.java),
        )
        try {
            startActivity(direct)
        } catch (_: ActivityNotFoundException) {
            // a few phones only offer the full list of live wallpapers
            runCatching { startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)) }
        }
    }
}

/** The live preview: the wallpaper's own [WorldLoop] on a view's surface. */
class WorldView(ctx: Context) : SurfaceView(ctx), SurfaceHolder.Callback {
    private var loop: WorldLoop? = null
    private var cfg: WorldConfig = WorldConfig.load(ctx)
    var onCost: (Float) -> Unit = {}
    var onFailure: () -> Unit = {}

    init { holder.setFormat(PixelFormat.OPAQUE); holder.addCallback(this) }

    fun config(c: WorldConfig) { cfg = c; loop?.config(c) }
    fun page(x: Float) { loop?.page(x) }
    fun show(v: Boolean) { loop?.show(v) }

    override fun surfaceCreated(h: SurfaceHolder) {
        loop?.finish()
        loop = WorldLoop(
            h.surface, context.assets, cfg, preview = true, holdMs = 350,
            onFailure = { post { onFailure() } }, onCost = { ms -> post { onCost(ms) } },
        ).also { it.start() }
    }

    override fun surfaceChanged(h: SurfaceHolder, f: Int, w: Int, hh: Int) { loop?.size(w, hh) }
    override fun surfaceDestroyed(h: SurfaceHolder) { loop?.finish(); loop = null }
}

private fun printed(): Typography {
    val t = Typography()
    fun TextStyle.p() = copy(fontFamily = Print)
    return t.copy(
        bodyLarge = t.bodyLarge.p(), bodyMedium = t.bodyMedium.p(), bodySmall = t.bodySmall.p(),
        labelLarge = t.labelLarge.p(), labelMedium = t.labelMedium.p(), labelSmall = t.labelSmall.p(),
        titleSmall = t.titleSmall.p().copy(fontSize = 16.sp),
    )
}

@Composable
private fun Screen(
    initial: WorldConfig,
    inUse: Boolean,
    onChange: (WorldConfig) -> Unit,
    onView: (WorldView) -> Unit,
    onApply: () -> Unit,
) {
    val c = LocalHyleColors.current
    val ground = Color(Palette.GROUND)
    var cfg by remember { mutableStateOf(initial) }
    var adjusting by rememberSaveable { mutableStateOf(false) }
    var cost by remember { mutableFloatStateOf(0f) }
    var failed by remember { mutableStateOf(false) }
    var view by remember { mutableStateOf<WorldView?>(null) }
    fun update(n: WorldConfig) { cfg = n; view?.config(n); onChange(n) }

    val pager = rememberPagerState(initialPage = cfg.world.ordinal) { World.entries.size }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect { i ->
            val w = World.entries[i]
            if (w != cfg.world) update(cfg.copy(world = w))
        }
    }
    LaunchedEffect(pager, view) {
        // the world turns its head with your finger, as it does between home pages
        snapshotFlow { pager.currentPageOffsetFraction }.collect { view?.page(it) }
    }
    BackHandler(adjusting) { adjusting = false }

    Box(Modifier.fillMaxSize().background(ground)) {
        AndroidView(
            factory = { ctx ->
                WorldView(ctx).also { v ->
                    v.config(cfg); v.onCost = { cost = it }; v.onFailure = { failed = true }
                    view = v; onView(v)
                }
            },
            modifier = Modifier.fillMaxSize(),
        )
        // the words need something dark to sit on, whichever world is behind them
        Box(
            Modifier.fillMaxSize().drawBehind {
                drawRect(Brush.verticalGradient(0.52f to Color.Transparent, 0.86f to ground.copy(alpha = 0.86f), 1f to ground.copy(alpha = 0.94f)))
            },
        )
        HorizontalPager(pager, Modifier.fillMaxSize(), userScrollEnabled = !adjusting) { i ->
            val w = World.entries[i]
            Box(
                Modifier.fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 28.dp, end = 28.dp, bottom = 118.dp),
                contentAlignment = Alignment.BottomStart,
            ) {
                Column {
                    Text(
                        w.title, fontFamily = Deco, fontSize = 56.sp, lineHeight = 60.sp, color = c.textHigh,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (failed) "This phone's graphics driver could not draw it" else w.line,
                        style = MaterialTheme.typography.bodyLarge, color = c.textHigh.copy(alpha = 0.78f),
                    )
                }
            }
        }
        AnimatedVisibility(!adjusting, Modifier.align(Alignment.BottomStart), enter = fadeIn(), exit = fadeOut()) {
            Row(
                Modifier.fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HylePill(
                    if (inUse) "On your home screen" else "Set as wallpaper", onApply,
                    Modifier.weight(1f).widthIn(max = 360.dp), secondary = inUse, height = 52.dp,
                )
                HylePill("Adjust", { adjusting = true }, secondary = true, glyph = HyleGlyph.EDIT, height = 52.dp)
            }
        }
        AnimatedVisibility(
            adjusting, Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut(),
        ) { Adjust(cfg, cost, ::update) { adjusting = false } }
    }
}

@Composable
private fun Adjust(cfg: WorldConfig, cost: Float, update: (WorldConfig) -> Unit, close: () -> Unit) {
    val c = LocalHyleColors.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(
        Modifier.widthIn(max = 560.dp).fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(Color(Palette.GROUND).copy(alpha = 0.94f))
            .clickable(remember { MutableInteractionSource() }, null) {} // a tap here never reaches the pager
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(top = 12.dp, bottom = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HyleWordTabs(listOf("Colour", "Motion", "Picture"), tab, { tab = it }, Modifier.weight(1f))
            HylePill("Done", close, Modifier.padding(end = 16.dp), secondary = true, height = 44.dp)
        }
        Column(
            Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()).padding(top = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (tab) {
                0 -> ColourTab(cfg, update)
                1 -> {
                    Choices(Motion.entries.map { it.title }, cfg.motion.ordinal) { update(cfg.copy(motion = Motion.entries[it])) }
                    Hint(
                        when (cfg.motion) {
                            Motion.STILL -> "One sharp picture. Uses the least battery"
                            Motion.CALM -> "Drifts when you arrive, then rests"
                            Motion.DRIFT -> "Drifts while you look. Uses the most battery"
                        },
                    )
                    Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Pace", style = MaterialTheme.typography.labelLarge, color = if (cfg.motion == Motion.STILL) c.textDisabled else c.textMid)
                        HyleSlider(cfg.pace, { update(cfg.copy(pace = it)) }, enabled = cfg.motion != Motion.STILL)
                        HyleToggleRow("Turn with page swipes", cfg.followSwipes, { update(cfg.copy(followSwipes = it)) })
                    }
                }
                else -> {
                    Choices(Detail.entries.map { it.title }, cfg.detail.ordinal) { update(cfg.copy(detail = Detail.entries[it])) }
                    Hint(if (cost > 0f) "${maxOf(1, cost.roundToInt())} ms a frame on this phone, ${cfg.detail.fps} frames a second" else "Every level rests on the same sharp still")
                    Column(Modifier.padding(horizontal = 24.dp)) {
                        HyleToggleRow("Dim behind icons", cfg.dimForIcons, { update(cfg.copy(dimForIcons = it)) })
                    }
                }
            }
        }
    }
}

@Composable
private fun Choices(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        labels.forEachIndexed { i, l -> HyleChoicePill(i == selected, { onSelect(i) }, l) }
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, Modifier.padding(horizontal = 32.dp), style = MaterialTheme.typography.bodyMedium, color = LocalHyleColors.current.textMid)
}

@Composable
private fun ColourTab(cfg: WorldConfig, update: (WorldConfig) -> Unit) {
    var channel by rememberSaveable { mutableIntStateOf(0) }
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Swatch(Palette.homeOf(cfg.world), "Its own", cfg.paletteId == Palette.OWN) { update(cfg.copy(paletteId = Palette.OWN)) }
        Palette.ALL.forEach { p -> Swatch(p, p.title, cfg.paletteId == p.id) { update(cfg.copy(paletteId = p.id)) } }
        Swatch(cfg.custom, "Custom", cfg.paletteId == Palette.CUSTOM) {
            // start from what is on screen, so the first change is a small one
            val from = if (cfg.paletteId == Palette.CUSTOM) cfg.custom else cfg.palette
            update(cfg.copy(paletteId = Palette.CUSTOM, custom = cfg.custom.copy(stone = from.stone, smog = from.smog, light = from.light)))
        }
    }
    if (cfg.paletteId == Palette.CUSTOM) {
        Choices(listOf("Stone", "Smog", "Light"), channel) { channel = it }
        val now = when (channel) { 0 -> cfg.custom.stone; 1 -> cfg.custom.smog; else -> cfg.custom.light }
        HyleColorPicker3D(
            Color(now),
            { picked ->
                val v = picked.toArgb() or (0xFF shl 24)
                update(cfg.copy(custom = when (channel) { 0 -> cfg.custom.copy(stone = v); 1 -> cfg.custom.copy(smog = v); else -> cfg.custom.copy(light = v) }))
            },
            Modifier.padding(horizontal = 24.dp),
        )
    }
}

/** A palette as one cell: stone for the body, smog for the ground it sits in, light for its nucleus. */
@Composable
private fun Swatch(p: Palette, name: String, on: Boolean, onClick: () -> Unit) {
    val c = LocalHyleColors.current
    Column(
        Modifier
            .semantics { selected = on }
            .clickable(remember { MutableInteractionSource() }, null, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.size(48.dp)) {
            val r = size.minDimension / 2f
            drawCircle(Color(p.smog), r)
            drawCircle(Color(p.stone), r * 0.66f, center + Offset(-r * 0.10f, r * 0.12f))
            drawCircle(Color(p.light), r * 0.26f, center + Offset(r * 0.10f, -r * 0.10f))
        }
        Spacer(Modifier.height(8.dp))
        // chosen reads by weight, strength and the line under it, never by hue
        Text(
            name, style = MaterialTheme.typography.labelMedium, maxLines = 1,
            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
            color = if (on) c.textHigh else c.textMid,
            modifier = Modifier.drawBehind {
                if (on) {
                    val y = size.height + 5.dp.toPx()
                    drawLine(c.textHigh, Offset(0f, y), Offset(size.width, y), 2.dp.toPx(), StrokeCap.Round)
                }
            },
        )
        Spacer(Modifier.height(8.dp))
    }
}
