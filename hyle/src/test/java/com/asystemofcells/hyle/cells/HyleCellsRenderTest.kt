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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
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
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.theme.darkHyleColors
import com.asystemofcells.hyle.theme.darkHyleRoles
import com.asystemofcells.hyle.theme.lightHyleColors
import com.asystemofcells.hyle.theme.lightHyleRoles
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
        compose.waitForIdle()
        val node = compose.onNodeWithTag("board").fetchSemanticsNode()
        val view = (node.root as androidx.compose.ui.platform.ViewRootForTest).view
        lateinit var full: Bitmap
        compose.runOnIdle {
            full = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(android.graphics.Canvas(full))
        }
        assertTrue(node.boundsInRoot.height > 100f)
        val h = (node.boundsInRoot.bottom + 60).toInt().coerceAtMost(full.height)
        FileOutputStream(File(outDir, "cells-$name.png")).use { Bitmap.createBitmap(full, 0, 0, full.width, h).compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun `picture in dark`() = shoot("dark", darkHyleColors(), light = false)
    @Test fun `picture in light`() = shoot("light", lightHyleColors(), light = true)
    @Test fun `picture right to left`() = shoot("rtl", darkHyleColors(), light = false, rtl = true)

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
}
