package com.asystemofcells.hyleprobe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.theme.LocalHyleColors
import kotlinx.coroutines.launch

/** The original 10-tab pager, kept so nothing already owner-verified is lost. */
@Composable
fun LegacyProbePager() {
    val c = LocalHyleColors.current
    val tabs = listOf(
        "Radiant glow", "Glass + sand", "Ferrofluid bead", "Lens", "Atoms",
        "Field", "Toggle", "Keycap", "Tree", "Context menu",
    )
    val pagerState = rememberPagerState { tabs.size }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(c.ink)) {
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxWidth()) { page ->
            when (page) {
                0 -> RadiantGlowProbe()
                1 -> GlassSandProbe()
                2 -> FerrofluidProbe()
                3 -> LensProbe()
                4 -> HyleAtomsProbe()
                5 -> HyleFieldProbe()
                6 -> HyleToggleProbe()
                7 -> HyleKeycapProbe()
                8 -> HyleTreeProbe()
                9 -> HyleContextMenuProbe()
            }
        }
        Box {
            TabRow(selectedTabIndex = pagerState.currentPage, containerColor = c.raised, contentColor = c.textHigh) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        text = {
                            Text(
                                if (pagerState.currentPage == index) "> $title" else title,
                                fontSize = 12.sp,
                                color = if (pagerState.currentPage == index) c.textHigh else c.textMid,
                            )
                        },
                    )
                }
            }
        }
    }
}
