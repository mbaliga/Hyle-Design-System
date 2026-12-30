package com.asystemofcells.hyle.cells

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.component.HyleToggleRow
import com.asystemofcells.hyle.theme.HyleSpecies
import com.asystemofcells.hyle.theme.HyleTheme
import com.asystemofcells.hyle.theme.HyleVerdict
import com.asystemofcells.hyle.theme.HyleWear
import com.asystemofcells.hyle.theme.LocalHyleColors
import com.asystemofcells.hyle.theme.LocalHyleRoles
import com.asystemofcells.hyle.theme.darkHyleColors
import com.asystemofcells.hyle.theme.darkHyleRoles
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

/** What a field, a list and a switch row tell a screen reader, and what they do when the phone's text is large. CI runs it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h2000dp-420dpi")
class HyleFieldsRenderTest {

    @get:Rule val compose = createComposeRule()

    @Before fun gate() = assumeTrue(System.getProperty("hyle.renders") == "true")

    private var scale by mutableFloatStateOf(1f)

    private fun show(content: @Composable () -> Unit) = compose.setContent {
        val d = LocalDensity.current
        CompositionLocalProvider(
            LocalHyleColors provides darkHyleColors(), LocalHyleRoles provides darkHyleRoles(), LocalHyleReducedMotion provides true, LocalDensity provides Density(d.density, scale),
        ) { MaterialTheme { Box(Modifier.width(320.dp).testTag("all")) { content() } } }
    }
    private fun tall(tag: String = "all") = compose.onNodeWithTag(tag).fetchSemanticsNode().size.height

    @Test fun aFieldIsNamedNeededAndSaysItsError() {
        var error by mutableStateOf<String?>(null)
        show { HyleField("", {}, label = "Name", mandatory = true, error = error, fieldModifier = Modifier.testTag("name")) }
        val field = compose.onNodeWithTag("name")
        field.assert(hasText("Name")).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.SetText)).assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Needed"))
        compose.runOnIdle { error = "Letters only" }
        field.assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Letters only"))
    }

    @Test fun wordsAndControlsGrowWithThePhonesTextSize() {
        show { HyleField("Mira", {}, fieldModifier = Modifier.testTag("text")) }
        val box = tall(); val words = tall("text")
        compose.runOnIdle { scale = 2f }
        compose.waitForIdle()
        assertTrue("field $box to ${tall()}", tall() > box * 1.5f)
        assertTrue("words $words to ${tall("text")}", tall("text") > words * 1.5f)
    }

    @Test fun aLongErrorGoesUnderTheFieldWhole() {
        var error by mutableStateOf("Too short")
        show { HyleField("ab", {}, error = error) }
        val short = tall()
        compose.runOnIdle { error = "Use at least twelve letters, with one number and no spaces at either end" }
        compose.waitForIdle()
        assertTrue("$short to ${tall()}", tall() > short)
    }

    @Test fun aSwitchRowWrapsItsWords() {
        var words by mutableStateOf("Glow")
        show { HyleToggleRow(words, true, {}) }
        val one = tall()
        compose.runOnIdle { words = "Keep everything you collect on this device and never send any of it elsewhere" }
        compose.waitForIdle()
        assertTrue("$one to ${tall()}", tall() > one)
    }

    @Test fun aListSaysThatItIsNeededWrongOrOff() {
        var error by mutableStateOf<String?>(null)
        var on by mutableStateOf(true)
        show { HyleDropdownField("", listOf("Beetles"), {}, label = "Order", mandatory = true, enabled = on, error = error) }
        val list = compose.onNodeWithContentDescription("Order")
        list.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Select, Needed"))
        compose.runOnIdle { error = "Pick one" }
        list.assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Pick one"))
        compose.runOnIdle { on = false }
        list.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Disabled))
    }

    @Test fun aWornThemesSizeReachesFields() {
        var size by mutableIntStateOf(40)
        compose.setContent { HyleWear(HyleTheme("T", HyleSpecies.GLASS, "#8e7bff", size = size).grow() as HyleVerdict.Grown) { Box(Modifier.width(320.dp).testTag("all")) { HyleField("Mira", {}) } } }
        val small = tall()
        compose.runOnIdle { size = 64 }
        compose.waitForIdle()
        assertTrue("$small to ${tall()}", tall() > small * 1.4f)
    }

    @Test fun aListSaysItsRowsAndWhichIsChosen() {
        var at = 0
        show { HyleDropdownField("Flies", listOf("Beetles", "Flies", "Wasps"), { at = it }, label = "Order") }
        compose.onNodeWithContentDescription("Order").performClick()
        compose.waitForIdle()
        val row = { t: String -> compose.onNode(hasText(t) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)) }
        row("Flies").assertIsSelected()
        val list = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.CollectionInfo)).fetchSemanticsNode().config
        assertEquals(4, list[SemanticsProperties.CollectionInfo].rowCount)
        assertEquals("Order", list[SemanticsProperties.PaneTitle])
        row("Wasps").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        assertEquals(2, at)
    }

    @Test fun aTapOnTheQuestionItselfIsNotAnAnswer() {
        val said = ArrayList<String>()
        val spec = HyleConfirmSpec(
            title = "Delete the field notes?", body = "Two hundred notes go with them.",
            safe = HyleConfirmAction("Keep them"), risky = HyleConfirmAction("Delete them"), riskyTone = HyleButtonTone.DANGER_OUTLINE,
        )
        show { HyleConfirmDialog(spec, onSafe = { said += "safe" }, onRisky = { said += "risky" }) }
        compose.onNode(hasText("Two hundred notes go with them.")).performClick()
        compose.waitForIdle()
        assertEquals(emptyList<String>(), said)
        compose.onNode(hasText("Delete them")).performClick()
        compose.waitForIdle()
        assertEquals(listOf("risky"), said)
    }

    @Test @Config(qualifiers = "w320dp-h480dp-420dpi")
    fun aLongQuestionInLargeTextCanStillBeAnswered() {
        scale = 2f
        var risky = 0
        val spec = HyleConfirmSpec(
            title = "Delete the field notes?", body = "Two hundred notes go with them. ".repeat(12),
            safe = HyleConfirmAction("Keep every one of the field notes where they are"), risky = HyleConfirmAction("Delete them"), riskyTone = HyleButtonTone.DANGER_OUTLINE,
        )
        show { HyleConfirmDialog(spec, onSafe = {}, onRisky = { risky++ }) }
        compose.onNode(hasText("Delete them")).performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(1, risky)
    }

    @Test fun aButtonWithALongNameGrowsInsteadOfCuttingIt() {
        var name by mutableStateOf("Save")
        show { HyleButton(name, {}) }
        val one = tall()
        compose.runOnIdle { name = "Save every note in this field guide to the folder on this phone" }
        compose.waitForIdle()
        assertTrue("$one to ${tall()}", tall() > one)
    }
}
