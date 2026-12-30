package com.example.quickstart

import androidx.compose.runtime.Composable
import com.asystemofcells.hyle.cells.HyleAct
import com.asystemofcells.hyle.cells.HyleCellButton
import com.asystemofcells.hyle.theme.HyleTheme
import com.asystemofcells.hyle.theme.HyleVerdict
import com.asystemofcells.hyle.theme.HyleWear

private val hyle = HyleTheme.HYLE.grow() as HyleVerdict.Grown

@Composable
fun Publish(onPublish: () -> Unit) = HyleWear(hyle) {
    HyleCellButton("Publish", onPublish, act = HyleAct.SEND, primary = true)
}
