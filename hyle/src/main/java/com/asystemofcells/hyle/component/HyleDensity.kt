package com.asystemofcells.hyle.component

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Touch (phone, 48 dp targets) vs pointer (docked display). POINTER is opt-in only, never
 * the default, per the owner's 48 dp rule (plan A5).
 */
enum class HyleDensity { TOUCH, POINTER }

val LocalHyleDensity = compositionLocalOf { HyleDensity.TOUCH }

/** Row kinds whose height depends on density. */
enum class HyleRowKind { TREE, MENU, SESSION_ROW, SNACKBAR_BAR, ACTION_BUTTON, CHECKBOX }

/**
 * Pure row-height table, the designs' numbers. NOTE: the shipped `HyleTree` still uses its own
 * private 44 dp; adopting this table there is wave W2-4, deliberately not part of W0.
 */
fun hyleRowHeight(kind: HyleRowKind, density: HyleDensity): Dp = when (kind) {
    HyleRowKind.TREE -> if (density == HyleDensity.TOUCH) 48.dp else 30.dp
    HyleRowKind.MENU -> if (density == HyleDensity.TOUCH) 48.dp else 34.dp
    HyleRowKind.SESSION_ROW -> if (density == HyleDensity.TOUCH) 72.dp else 76.dp
    HyleRowKind.SNACKBAR_BAR -> 56.dp
    HyleRowKind.ACTION_BUTTON -> if (density == HyleDensity.TOUCH) 48.dp else 32.dp
    HyleRowKind.CHECKBOX -> if (density == HyleDensity.TOUCH) 48.dp else 32.dp
}
