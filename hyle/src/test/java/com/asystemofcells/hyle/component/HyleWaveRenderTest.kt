package com.asystemofcells.hyle.component

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.cells.HyleBanner
import com.asystemofcells.hyle.cells.HyleBannerAction
import com.asystemofcells.hyle.cells.HyleBannerTone
import com.asystemofcells.hyle.cells.HyleButton
import com.asystemofcells.hyle.cells.HyleButtonStyle
import com.asystemofcells.hyle.cells.HyleCard
import com.asystemofcells.hyle.cells.HyleChoiceCard
import com.asystemofcells.hyle.cells.HyleChoiceGroup
import com.asystemofcells.hyle.cells.HyleFileChangeMark
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.HyleProvenanceMark
import com.asystemofcells.hyle.cells.HyleProvenanceSource
import com.asystemofcells.hyle.cells.HyleSegmentedMeter
import com.asystemofcells.hyle.cells.HyleMeterLogic
import com.asystemofcells.hyle.cells.HyleMeterMode
import com.asystemofcells.hyle.cells.HyleStatusLabel
import com.asystemofcells.hyle.cells.HyleStatuses
import com.asystemofcells.hyle.theme.HyleColors
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.theme.darkHyleColors
import com.asystemofcells.hyle.theme.darkHyleRoles
import com.asystemofcells.hyle.theme.lightHyleColors
import com.asystemofcells.hyle.theme.lightHyleRoles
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
 * Wave W4 render smoke for the desktop-parity components (W1 to W3). Same opt-in as
 * [HyleKitRenderTest]: runs only with `-Dhyle.renders=true`, otherwise skipped, so the normal gate
 * does not pay for Robolectric. For every scene and for BOTH the dark and the (PROPOSED) light roles
 * it asserts: the scene composes without throwing, the board has nonzero size, and the unmerged
 * semantics tree carries at least one text, content description or role. PNGs go to
 * `hyle/build/renders/wave-<scene>-<dark|light>.png`.
 *
 * It proves "composes and has semantics". It does NOT prove glow, blur, gestures, IME, the real
 * Archivo typeface, or TalkBack phrasing: those are owner-verified on a device.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h2000dp-420dpi")
class HyleWaveRenderTest {

    @get:Rule val compose = createComposeRule()

    private val outDir = File("build/renders").apply { mkdirs() }

    @Before fun gate() = assumeTrue(System.getProperty("hyle.renders") == "true")

    private class Scene(val name: String, val content: @Composable () -> Unit)

    private val scenes: List<Scene> = listOf(
        Scene("status-labels") {
            Column {
                HyleStatuses.all.forEach { HyleStatusLabel(it) }
            }
        },
        Scene("file-change-marks") {
            Row {
                listOf(HyleMark.MODIFIED_TILDE, HyleMark.ADDED_PLUS, HyleMark.DELETED_MINUS, HyleMark.CONFLICT_BOLT)
                    .forEach { HyleFileChangeMark(it, staged = false); HyleFileChangeMark(it, staged = true) }
            }
        },
        Scene("provenance") {
            Column {
                HyleProvenanceMark(HyleProvenanceSource.ON_DEVICE, watched = false)
                HyleProvenanceMark(HyleProvenanceSource.CLOUD, watched = true)
                HyleProvenanceMark(HyleProvenanceSource.NETWORK, detail = "SSH", watched = true)
            }
        },
        Scene("checkbox") {
            Column {
                HyleCheckbox(HyleCheckState.UNCHECKED, {}, label = "Unchecked")
                HyleCheckbox(HyleCheckState.CHECKED, {}, label = "Checked")
                HyleCheckbox(HyleCheckState.MIXED, {}, label = "Mixed", checkedCount = 2, total = 3)
            }
        },
        Scene("option-toggle") {
            Row {
                HyleOptionToggle("Aa", "CASE", true, {}, description = "Match case")
                HyleOptionToggle("ab", "WORD", false, {}, description = "Whole word")
            }
        },
        Scene("segmented-meter") {
            Column {
                HyleSegmentedMeter(3, 7, HyleMeterLogic.meterTwin(3, 7, "regions resolved"))
                HyleSegmentedMeter(0, 0, "", mode = HyleMeterMode.UNKNOWN)
            }
        },
        Scene("buttons") {
            Column {
                HyleButton("Classic", {})
                HyleButton("Field", {}, style = HyleButtonStyle.FIELD)
            }
        },
        Scene("banner-card") {
            Column {
                HyleBanner(
                    HyleBannerTone.ERROR, HyleStatuses.FAILED, "Could not save Station.kt.",
                    actions = listOf(HyleBannerAction("Retry", {}), HyleBannerAction("Dismiss", {})),
                )
                HyleCard { Text("Card body") }
            }
        },
        Scene("choice-card") {
            HyleChoiceGroup {
                HyleChoiceCard("On-device model", "Runs on this phone.", true, {})
                HyleChoiceCard("Local shell", null, false, {}, enabled = false, disabledReason = "Not installed.")
            }
        },
        Scene("tab-strip") {
            HyleTabStrip(
                listOf("main.kt", "Tide.kt", "notes.md"), 1, { it }, onSelect = {},
                overflow = HyleTabOverflow(noun = "files", onOpen = {}),
            ) { t, sel -> HyleTabCell(sel, 2) { Text(t, maxLines = 1); Text(if (sel) "ACTIVE" else "OPEN") } }
        },
        Scene("swipe-row") {
            HyleSwipeActionRow(
                endActions = listOf(HyleSwipeAction("Trash", HyleMark.DELETED_MINUS, destructive = true)),
                onAction = { _, _ -> }, rowLabel = "Station.kt",
            ) { Text("Station.kt", modifier = Modifier.padding(16.dp)) }
        },
        Scene("match-text-gutter") {
            Column {
                HyleMatchText("TideTable.kt", listOf(0, 4, 5))
                Row { HyleWrapGutter(listOf(1, 3, 1)); Text("line 1\nline 2 row 1") }
            }
        },
        Scene("stepper") {
            Column {
                HyleStepper(12, {}, min = 1, max = 30, label = "steps limit", unit = "steps")
                HyleLadderStepper(HyleCodeTextSize.DEFAULT, HyleCodeTextSize.LADDER, {}, label = "text size", unit = "sp")
            }
        },
        Scene("split-pane") {
            Box(Modifier.height(160.dp)) {
                HyleSplitPane(
                    ratios = listOf(0.5f, 0.5f), onRatiosChange = {},
                    orientation = HyleSplitOrientation.SIDE_BY_SIDE, minSize = 72.dp,
                    focused = 0, onFocusedChange = {},
                ) { i -> HylePaneFrame(title = "Pane ${i + 1}", focused = i == 0) { Text("content") } }
            }
        },
    )

    private fun hasSemantics(n: SemanticsNode): Boolean {
        val c = n.config
        if (c.contains(SemanticsProperties.Text) || c.contains(SemanticsProperties.ContentDescription) ||
            c.contains(SemanticsProperties.Role)
        ) return true
        return n.children.any { hasSemantics(it) }
    }

    private fun run(c: HyleColors, light: Boolean, suffix: String) {
        var idx by mutableStateOf(0)
        compose.setContent {
            CompositionLocalProvider(
                LocalHyleColors provides c,
                LocalHyleRoles provides if (light) lightHyleRoles() else darkHyleRoles(),
            ) {
                MaterialTheme {
                    Box(Modifier.background(c.ink).padding(20.dp).width(380.dp).testTag("board")) {
                        scenes[idx].content()
                    }
                }
            }
        }
        scenes.indices.forEach { i ->
            compose.runOnIdle { idx = i }
            compose.waitForIdle()
            val node = compose.onNodeWithTag("board", useUnmergedTree = true).fetchSemanticsNode()
            val name = scenes[i].name
            assertTrue("$name ($suffix): board has zero size", node.size.width > 0 && node.size.height > 0)
            assertTrue("$name ($suffix): no text, content description or role in semantics", hasSemantics(node))
            savePng(node, "wave-$name-$suffix.png")
        }
    }

    private fun savePng(node: SemanticsNode, file: String) {
        val view = (node.root as androidx.compose.ui.platform.ViewRootForTest).view
        lateinit var full: Bitmap
        compose.runOnIdle {
            full = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(android.graphics.Canvas(full))
        }
        val b = node.boundsInRoot
        val l = b.left.toInt().coerceAtLeast(0)
        val t = b.top.toInt().coerceAtLeast(0)
        val w = b.width.toInt().coerceAtMost(full.width - l)
        val h = b.height.toInt().coerceAtMost(full.height - t)
        if (w <= 0 || h <= 0) return
        FileOutputStream(File(outDir, file)).use { Bitmap.createBitmap(full, l, t, w, h).compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun wavesDark() = run(darkHyleColors(), light = false, suffix = "dark")
    @Test fun wavesLight() = run(lightHyleColors(), light = true, suffix = "light")
}
