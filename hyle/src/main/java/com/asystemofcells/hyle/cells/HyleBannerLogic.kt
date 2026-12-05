package com.asystemofcells.hyle.cells

import com.asystemofcells.hyle.component.HyleDensity
import com.asystemofcells.hyle.component.HyleRowKind
import com.asystemofcells.hyle.component.hyleRowHeight

/**
 * Pure logic of [HyleBanner] (plan D6): a persistent, non-modal notice. "Failure is never a
 * snackbar": a failure stays on screen as a banner until resolved. Tests: `HyleBannerLogicTest`.
 */
enum class HyleBannerTone { NEUTRAL, WARNING, ERROR }

/** How a change of the banner is announced. ASSERTIVE = the "alert" role (failure / conflict). */
enum class HyleLive { POLITE, ASSERTIVE }

/** ERROR announces assertively; everything else politely. */
fun bannerLive(tone: HyleBannerTone): HyleLive =
    if (tone == HyleBannerTone.ERROR) HyleLive.ASSERTIVE else HyleLive.POLITE

const val HYLE_BANNER_MAX_ACTIONS = 3

/** One action. [spoken] is the TalkBack text (defaults to the label). */
data class HyleBannerAction(val label: String, val onClick: () -> Unit, val spoken: String = label)

/** Fails fast above [HYLE_BANNER_MAX_ACTIONS] (the design allows at most three) or on a blank label. */
fun checkBannerActions(actions: List<HyleBannerAction>): List<HyleBannerAction> {
    require(actions.size <= HYLE_BANNER_MAX_ACTIONS) { "a banner takes at most $HYLE_BANNER_MAX_ACTIONS actions, got ${actions.size}" }
    require(actions.none { it.label.isBlank() }) { "a banner action needs a label" }
    return actions
}

/** 48 dp on touch, 32 dp docked (the shared row table). */
fun bannerActionHeightDp(density: HyleDensity): Int = hyleRowHeight(HyleRowKind.ACTION_BUTTON, density).value.toInt()

/** Touch stacks the actions full width; docked lays them in one row. */
fun bannerActionsStacked(density: HyleDensity): Boolean = density == HyleDensity.TOUCH

/** Colour roles of a banner's edge and ground. The status glyph + word inside carry the meaning, never these. */
enum class HyleBannerEdge { HAIRLINE, WARNING, DANGER }

fun bannerEdge(tone: HyleBannerTone): HyleBannerEdge = when (tone) {
    HyleBannerTone.NEUTRAL -> HyleBannerEdge.HAIRLINE
    HyleBannerTone.WARNING -> HyleBannerEdge.WARNING
    HyleBannerTone.ERROR -> HyleBannerEdge.DANGER
}

/** TalkBack text: status word first, then the sentence ("failed, Could not save Units.kt"). */
fun bannerSpoken(status: HyleStatusSpec, detail: String?, body: String): String =
    statusSpoken(status, detail) + ", " + body
