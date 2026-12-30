package com.asystemofcells.hyle.cells

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.theme.HyleColors
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.HyleTheme
import com.asystemofcells.hyle.theme.HyleVerdict
import com.asystemofcells.hyle.theme.HyleWear
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.theme.darkHyleColors
import com.asystemofcells.hyle.theme.darkHyleRoles
import com.asystemofcells.hyle.theme.lightHyleColors
import com.asystemofcells.hyle.theme.lightHyleRoles
import com.asystemofcells.hyle.theme.wear
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * The buttons, groups, menu and theme switch as real pixels, and pressed. Same opt-in as the other render tests
 * (`-Dhyle.renders=true`); CI runs this one and keeps the pictures. It proves the controls compose, answer to a press
 * and say what they are. It does not prove motion, touch feedback or TalkBack's phrasing: those need a phone.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h2000dp-420dpi")
class HyleCellsRenderTest {

    @get:Rule val compose = createComposeRule()

    private val outDir = File("build/renders").apply { mkdirs() }

    @Before fun gate() = assumeTrue(System.getProperty("hyle.renders") == "true")

    @Composable private fun Worn(c: HyleColors, light: Boolean, content: @Composable () -> Unit) {
        CompositionLocalProvider(
            LocalHyleColors provides c, LocalHyleRoles provides if (light) lightHyleRoles() else darkHyleRoles(), LocalHyleReducedMotion provides true,
        ) { MaterialTheme { content() } }
    }

    private val states = listOf(
        HyleCell("At rest"), HyleCell("Working here", source = HyleProvenanceSource.ON_DEVICE), HyleCell("Working elsewhere", source = HyleProvenanceSource.CLOUD),
        HyleCell("Needs you", needsYou = true), HyleCell("Whole"),
    )
    private fun cells(vararg s: String) = s.map { HyleCell(it) }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable private fun Board(mode: HyleThemeMode, systemDark: Boolean) {
        Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                HyleCellButton("Send", {}, act = HyleAct.SEND, primary = true)
                HyleCellButton("Back", {}, act = HyleAct.BACK)
                HyleCellButton("Duplicate", {}, act = HyleAct.COPY)
                HyleCellButton("Merge", {}, act = HyleAct.JOIN)
                HyleCellButton("Summarise", {}, act = HyleAct.REDUCE)
                HyleCellButton("Find", {}, act = HyleAct.FIND)
                HyleCellButton("Save", {}, act = HyleAct.KEEP)
                HyleCellButton("Remove", {}, act = HyleAct.REMOVE)
                HyleCellButton("Publish", {}, primary = true)
                HyleCellButton("Finish setup", {}, needsYou = true)
                HyleCellButton("Not yet", {}, enabled = false)
                HyleCellButton("Working", {}, source = HyleProvenanceSource.ON_DEVICE, working = true)
                HyleCellButton("Failed", {}, failed = true)
            }
            HyleCellGroup(cells("Cut", "Copy", "Paste"), {})
            HyleCellChoice(cells("Day", "Week", "Month", "Year"), 1, {}, label = "Range")
            HyleCellSwitches(cells("Bold", "Italic", "Underline"), setOf(0, 2), { _, _ -> })
            HyleCellChoice(states.take(3), 1, {}, Modifier.fillMaxWidth(), shape = HyleCellsShape.SQUARE)
            HyleCellChoice(states, 3, {}, shape = HyleCellsShape.SQUARE, label = "State")
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                HyleThemeSwitch(HyleThemeMode.AUTO, {}, systemDark = systemDark)
                HyleThemeSwitch(mode, {}, systemDark = systemDark)
            }
            Column {
                HyleCellMenuButton("Share", cells("Link", "Picture", "File"), {})
                Box(Modifier.offset((-12).dp, (-2).dp)) { HyleCellMenu(cells("Link", "Picture", "File"), joinAt = 105, above = false, settled = true) {} }
            }
        }
    }

    private fun shoot(name: String, c: HyleColors, light: Boolean, rtl: Boolean = false) {
        compose.setContent {
            Worn(c, light) {
                CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    Box(Modifier.background(c.ink).padding(20.dp).width(360.dp).testTag("board")) {
                        Board(if (light) HyleThemeMode.LIGHT else HyleThemeMode.DARK, systemDark = !light)
                    }
                }
            }
        }
        val (full, b) = drawn("board")
        val h = (b.bottom + 60).toInt().coerceAtMost(full.height)
        FileOutputStream(File(outDir, "cells-$name.png")).use { Bitmap.createBitmap(full, 0, 0, full.width, h).compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun drawn(tag: String): Pair<Bitmap, Rect> {
        compose.waitForIdle()
        val node = compose.onNodeWithTag(tag).fetchSemanticsNode()
        val view = (node.root as androidx.compose.ui.platform.ViewRootForTest).view
        lateinit var full: Bitmap
        compose.runOnIdle {
            full = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(android.graphics.Canvas(full))
        }
        return full to node.boundsInRoot
    }

    @Test fun `picture in dark`() = shoot("dark", darkHyleColors(), light = false)
    @Test fun `picture in light`() = shoot("light", lightHyleColors(), light = true)
    @Test fun `a theme is worn by everything inside it`() {
        val theme = HyleTheme.read(File("../themes/brine.json").readText()) as HyleVerdict.Grown
        val worn = theme.wear(dark = false)
        val l = look { HyleWear(theme, dark = false) { Box(Modifier.background(LocalHyleColors.current.ink)) { HyleCellChoice(cells("Day", "Week"), 0, {}, Modifier.width(200.dp), fill = true) } } }
        assertTrue("chosen cell", far(l.at(14f, 0.45f * 48f), worn.body.accentInk!!.toArgb()) <= 6)
        assertTrue("capsule corner shows the theme's ground", far(l.at(2f, 2f), worn.colors.ink.toArgb()) <= 3)
    }

    @Test fun `picture right to left`() = shoot("rtl", darkHyleColors(), light = false, rtl = true)

    @Test fun `work is said when it starts and how it ends, and takes no press`() {
        var sent = 0
        var working by mutableStateOf(false)
        var failed by mutableStateOf(false)
        compose.setContent { Worn(darkHyleColors(), light = false) { HyleCellButton("Send", { sent++ }, working = working, failed = failed) } }
        fun says(word: String) = compose.onNodeWithText("Send").assertIsEnabled()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, word))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        compose.onNodeWithText("Send").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.LiveRegion))
        working = true; compose.waitForIdle(); says("Working").performClick(); compose.runOnIdle { assertEquals(0, sent) }
        working = false; compose.waitForIdle(); says("Done")
        failed = true; compose.waitForIdle(); says("Did not work").performClick(); compose.runOnIdle { assertEquals(1, sent) }
    }

    @Test fun `a press answers at once, and says what it is`() {
        var sent = 0
        var range by mutableStateOf(0)
        var bold by mutableStateOf(setOf<Int>())
        var mode by mutableStateOf(HyleThemeMode.AUTO)
        var picked = -1
        compose.setContent {
            Worn(darkHyleColors(), light = false) {
                Column {
                    HyleCellButton("Send", { sent++ }, act = HyleAct.SEND)
                    HyleCellButton("Later", { sent += 100 }, enabled = false)
                    HyleCellChoice(cells("Day", "Week"), range, { range = it })
                    HyleCellSwitches(cells("Bold", "Italic"), bold, { i, on -> bold = if (on) bold + i else bold - i })
                    HyleThemeSwitch(mode, { mode = it }, systemDark = true)
                    HyleCellMenuButton("Share", cells("Link", "Picture"), { picked = it })
                    Text(mode.name)
                }
            }
        }
        compose.onNodeWithText("Send").performClick()
        compose.onNodeWithText("Later").assertIsNotEnabled()
        compose.onNodeWithText("Week").performClick()
        compose.onNodeWithText("Week").assertIsSelected()
        compose.onNodeWithText("Bold").performClick()
        compose.onNodeWithText("Bold").assertIsOn()
        compose.onNodeWithContentDescription("Follow the phone").assertIsOn()
        compose.onNodeWithContentDescription("Dark theme").performClick()
        compose.onNodeWithContentDescription("Light theme").assertExists()
        compose.onNodeWithText("Share").performClick()
        compose.onNodeWithText("Picture").performClick()
        compose.runOnIdle {
            assertEquals(1, sent)
            assertEquals(HyleThemeMode.LIGHT, mode)
            assertEquals(1, picked)
        }
        compose.onNodeWithText("Picture").assertDoesNotExist()
    }

    // ── what was drawn, read back pixel by pixel ────────────────────────────────

    /** Draws one thing on the page's ground with room round it; [Look] then reads it in dp from its own corner. */
    private inner class Look(val bmp: Bitmap, val box: Rect, val dp: Float) {
        fun at(x: Float, y: Float): Int = bmp.getPixel((box.left + x * dp).toInt().coerceIn(0, bmp.width - 1), (box.top + y * dp).toInt().coerceIn(0, bmp.height - 1))
        val w get() = box.width / dp
        val h get() = box.height / dp
    }

    private var scene by mutableStateOf<@Composable () -> Unit>({})
    private var set = false
    private fun look(light: Boolean = false, content: @Composable () -> Unit): Look {
        scene = {
            val c = if (light) lightHyleColors() else darkHyleColors()
            Worn(c, light) { Box(Modifier.background(c.ink).padding(30.dp).width(350.dp)) { Box(Modifier.testTag("it")) { content() } } }
        }
        if (!set) { set = true; compose.setContent { scene() } }
        val (bmp, box) = drawn("it")
        return Look(bmp, box, compose.density.density)
    }

    private fun far(a: Int, b: Int): Int = maxOf(
        kotlin.math.abs(android.graphics.Color.red(a) - android.graphics.Color.red(b)),
        kotlin.math.abs(android.graphics.Color.green(a) - android.graphics.Color.green(b)),
        kotlin.math.abs(android.graphics.Color.blue(a) - android.graphics.Color.blue(b)),
    )

    /** The ink of a name in the dark theme: brighter than any body, edge or held disc. */
    private fun Look.nameSpan(): ClosedFloatingPointRange<Float> {
        val xs = (0 until (w * 2).toInt()).map { it / 2f }.filter { x -> (0 until (h * 2).toInt()).any { y -> at(x, y / 2f).let { android.graphics.Color.green(it) > 158 && android.graphics.Color.blue(it) > 150 } } }
        return xs.min()..xs.max()
    }

    @Test fun `each act is drawn as its shape, and the name stays clear of it`() {
        val ground = darkHyleColors().ink.toArgb()
        val faults = ArrayList<String>()
        for (a in HyleAct.entries) {
            val l = look { HyleCellButton("Name", {}, act = a) }
            // The points come back as text and are read by the platform's own parser, not by the code that drew them.
            val paths = HyleTissue.act(a, l.w.toDouble(), l.h.toDouble()).map { PathParser().parsePathString(it.line.d()).toPath().asAndroidPath() }
            fun mask(paint: android.graphics.Paint) = Bitmap.createBitmap(l.bmp.width, l.bmp.height, Bitmap.Config.ARGB_8888).also { m ->
                android.graphics.Canvas(m).apply { translate(l.box.left, l.box.top); scale(l.dp, l.dp); paths.forEach { drawPath(it, paint) } }
            }
            val fill = mask(android.graphics.Paint().apply { color = -1 })
            // The outline is 1dp and is smoothed, so a band this wide along every edge says nothing either way.
            val edge = mask(android.graphics.Paint().apply { color = -1; style = android.graphics.Paint.Style.STROKE; strokeWidth = 2.4f })
            val wrong = ArrayList<String>()
            var inside = 0
            val step = 0.5f
            var y = -6f
            while (y < l.h + 8f) {
                var x = -6f
                while (x < l.w + 8f) {
                    fun on(m: Bitmap) = m.getPixel((l.box.left + x * l.dp).toInt(), (l.box.top + y * l.dp).toInt()) != 0
                    val here = on(fill)
                    val hollow = a == HyleAct.FIND || a == HyleAct.REMOVE // a glass and a loose ring show the ground through them
                    if (!on(edge)) {
                        val shown = far(l.at(x, y), ground) > 6
                        if (here) inside++
                        if (here != shown && !(hollow && here)) wrong += "$x,$y ${if (here) "missing" else "extra"} ${Integer.toHexString(l.at(x, y))}"
                    }
                    x += step
                }
                y += step
            }
            assertTrue("$a covered only $inside points", inside > 2000)
            if (wrong.isNotEmpty()) faults += "$a (${l.w} x ${l.h}) is wrong at ${wrong.size} points: ${wrong.take(8)}"

            val name = l.nameSpan()
            val (start, end) = actPadding(a, false)
            if (name.start < start * 48 - 2) faults += "$a name starts at ${name.start}"
            if (name.endInclusive > l.w - end * 48 + 2) faults += "$a name ends at ${name.endInclusive} of ${l.w}"
        }
        assertTrue(faults.joinToString("\n"), faults.isEmpty())
    }

    @Test fun `the bite and the held disc have their own colours`() {
        val l = look { HyleCellButton("Name", {}, act = HyleAct.REMOVE) }
        val r = 0.29f * 48
        val x = l.w - r - 0.05f * 48 + 0.05f * 48
        assertTrue("no signal ring", (-3..3).any { far(l.at(x + r + it / 4f, l.h / 2), 0xFFFF5C20.toInt()) < 30 })
        val k = look { HyleCellButton("Name", {}, act = HyleAct.KEEP) }
        assertTrue("no held disc", far(k.at(k.w - 0.42f * 48, k.h / 2), k.at(20f, 4f)) > 60)
    }

    @Test fun `only the chosen cell is filled, and its name is the ground showing through`() {
        for (light in listOf(false, true)) for (shape in HyleCellsShape.entries) for (chosen in 0..2) {
            val c = if (light) lightHyleColors() else darkHyleColors()
            val p = cellPaint(c, if (light) lightHyleRoles() else darkHyleRoles())
            val l = look(light) { HyleCellChoice(cells("Day", "Week", "Month"), chosen, {}, Modifier.width(240.dp), shape = shape, fill = true) }
            assertEquals(240f, l.w, 1f)
            for (i in 0..2) {
                val x = 80f * i + 40f
                val who = "light=$light $shape chosen=$chosen cell=$i"
                // Clear of the name, at the height where the light on a chosen cell is the accent itself.
                val fill = far(l.at(80f * i + 14f, 0.45f * 48f), p.accentInk.toArgb())
                if (i == chosen) assertTrue("$who is not filled: $fill", fill <= 8) else assertTrue("$who is filled", fill > 40)
                if (i == chosen) assertTrue("$who has no name", (-40..40).any { dx -> (0..95).any { y -> far(l.at(x + dx / 2f, y / 2f), p.ground.toArgb()) <= 3 } })
            }
            // Capsule corners are cut away, square ones are not.
            val corner = far(l.at(4f, 4f), p.ground.toArgb())
            if (shape == HyleCellsShape.CAPSULE) assertTrue("$shape corner $corner", corner <= 3) else assertTrue("$shape corner $corner", corner > 6)
            // A seam is the ground, and it is somewhere near where two cells meet.
            for (e in listOf(80f, 160f)) assertTrue("no seam at $e", (-24..24).any { far(l.at(e + it / 2f, 24f), p.ground.toArgb()) <= 6 })
        }
    }

    @Test fun `one cell on its own is filled when it is chosen, so its name can be read`() {
        for (light in listOf(false, true)) {
            val p = cellPaint(if (light) lightHyleColors() else darkHyleColors(), if (light) lightHyleRoles() else darkHyleRoles())
            val on = look(light) { HyleCellSwitches(cells("Mute"), setOf(0), { _, _ -> }) }
            val off = look(light) { HyleCellSwitches(cells("Mute"), setOf(), { _, _ -> }) }
            val x = on.w - 9f
            assertTrue("light=$light: chosen and not filled", far(on.at(x, 0.45f * 48f), p.accentInk.toArgb()) <= 12)
            assertTrue("light=$light: filled and not chosen", far(off.at(x, 0.45f * 48f), p.accentInk.toArgb()) > 40)
        }
    }

    @Test fun `violet is lit from above, and edged in radium only where the work runs here, only in dark`() {
        for (light in listOf(false, true)) {
            val p = cellPaint(if (light) lightHyleColors() else darkHyleColors(), if (light) lightHyleRoles() else darkHyleRoles())
            for (source in listOf(HyleProvenanceSource.ON_DEVICE, null)) {
                val l = look(light) { HyleCellButton("Name", {}, primary = true, source = source) }
                val radium = (0..12).any { far(l.at(l.w / 2, -1.5f + it / 4f), 0xFFCCEC75.toInt()) < 40 }
                assertEquals("light=$light source=$source", !light && source != null, radium)
                assertTrue("light=$light: no deep foot", far(l.at(l.w / 2, l.h - 3f), p.foot.toArgb()) < 60)
                if (!light) assertTrue("no bright top", android.graphics.Color.green(l.at(l.w / 2, 3f)) > android.graphics.Color.green(l.at(8f, l.h * 0.62f)) + 30)
            }
        }
    }

    @Test fun `five states that do not fit stand up, and every name still shows`() {
        val l = look { HyleCellChoice(states, 1, {}, shape = HyleCellsShape.SQUARE) }
        assertEquals(5 * 48f, l.h, 1f)
        assertTrue("wider than its place: ${l.w}", l.w <= 350.5f)
        val p = cellPaint(darkHyleColors(), darkHyleRoles())
        for (i in 0..4) {
            val seen = l.at(l.w - 6f, 48f * i + 24f)
            val filled = minOf(far(seen, p.accentInk.toArgb()), far(seen, p.accent.toArgb()), far(seen, p.shade.toArgb())) <= 24
            assertEquals("row $i", i == 1, filled)
        }
    }

    @Test fun `the neck is full while the phone decides, and thin once a hand has`() {
        fun neck(mode: HyleThemeMode, light: Boolean): Int {
            val l = look(light) { HyleThemeSwitch(mode, {}, systemDark = !light) }
            val ground = (if (light) lightHyleColors() else darkHyleColors()).ink.toArgb()
            val x = l.w - 48f - 2f * 48f / 44f
            return (0..95).count { far(l.at(x, it / 2f), ground) > 4 }
        }
        for (light in listOf(false, true)) {
            val full = neck(HyleThemeMode.AUTO, light)
            val thin = neck(if (light) HyleThemeMode.LIGHT else HyleThemeMode.DARK, light)
            assertTrue("light=$light full=$full thin=$thin", thin in 6..30 && full > thin * 2)
        }
    }

    @Test fun `the sun is up in light and the moon in dark`() {
        val sky = 22f * 48f / 44f
        assertTrue(far(look(false) { HyleThemeSwitch(HyleThemeMode.DARK, {}, systemDark = true) }.at(sky, sky), Color.White.toArgb()) <= 3)
        assertTrue(far(look(true) { HyleThemeSwitch(HyleThemeMode.LIGHT, {}, systemDark = false) }.at(sky, sky), 0xFFCCEC75.toInt()) <= 3)
    }

    @Test fun `an open menu is joined to the side it came from`() {
        val d = compose.density
        for (above in listOf(false, true)) {
            val l = look { HyleCellMenu(cells("Link", "Picture", "File"), joinAt = with(d) { 60.dp.roundToPx() }, above = above, settled = true) {} }
            val y = if (above) l.h - 6f else 6f
            assertTrue("above=$above", far(l.at(12f + 60f, y), darkHyleColors().inset.toArgb()) <= 3)
            assertTrue("above=$above, the far side is joined too", far(l.at(12f + 60f, l.h - y), darkHyleColors().ink.toArgb()) <= 6)
        }
    }
}
