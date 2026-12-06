package com.asystemofcells.hyle.cells

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.asystemofcells.hyle.component.HyleOnOffToggle

/**
 * The old vertical-slab switch is retired (owner, 2026-12-06: "use only these toggle buttons").
 * This name survives so existing call sites compile; it IS [HyleOnOffToggle], the round disc.
 */
@Composable
fun HyleSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = HyleOnOffToggle(checked, onCheckedChange, modifier, enabled)
