package com.asystemofcells.hyle.cells

import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.component.HyleContextMenuItem
import com.asystemofcells.hyle.component.HyleDensity
import com.asystemofcells.hyle.component.HyleTreeBodyAction
import com.asystemofcells.hyle.component.HyleTreeItem
import com.asystemofcells.hyle.component.hyleMenuKeycapFor
import com.asystemofcells.hyle.component.hyleMenuRowHeight
import com.asystemofcells.hyle.component.hyleMenuSpokenLabel
import com.asystemofcells.hyle.component.hyleTreeBodyAction
import com.asystemofcells.hyle.component.hyleTreeChevronIsTarget
import com.asystemofcells.hyle.component.hyleTreeRowHeight
import com.asystemofcells.hyle.component.hyleTreeSpokenLabel
import com.asystemofcells.hyle.component.flattenHyleTree
import com.asystemofcells.hyle.component.planHyleContextMenu
import com.asystemofcells.hyle.component.shouldShowKeycaps
import com.asystemofcells.hyle.theme.HyleSlope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** W2b: pure logic for tree, context menu, slash tab bar, segmented toggle. */
class HyleLayoutBTest {

    // --- tree ---
    @Test fun `tree height default keeps shipped 44, density uses A5 table`() {
        assertEquals(44.dp, hyleTreeRowHeight(null))
        assertEquals(48.dp, hyleTreeRowHeight(HyleDensity.TOUCH))
        assertEquals(30.dp, hyleTreeRowHeight(HyleDensity.POINTER))
    }

    @Test fun `dimmed and annotated label propagate through flatten`() {
        val ann = buildAnnotatedString { withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) { append("Stat") }; append("ion") }
        val roots = listOf(
            HyleTreeItem("d", "src", hasChildren = true, dimmed = true, children = listOf(
                HyleTreeItem("f", "Station", labelAnnotated = ann, spokenState = "added, staged"))),
        )
        val rows = flattenHyleTree(roots, setOf("d"))
        assertTrue(rows[0].dimmed)
        assertFalse(rows[1].dimmed)
        assertEquals(ann, rows[1].labelAnnotated)
        assertEquals(1, rows[1].labelAnnotated!!.spanStyles.size)
        assertEquals("Station", rows[1].label)
    }

    @Test fun `defaults add nothing to flattened rows`() {
        val r = flattenHyleTree(listOf(HyleTreeItem("a", "a")), emptySet()).single()
        assertNull(r.labelAnnotated); assertFalse(r.dimmed); assertNull(r.spokenState)
    }

    @Test fun `body action and chevron target rules`() {
        assertEquals(HyleTreeBodyAction.SELECT, hyleTreeBodyAction(hasChildren = true, rowTogglesFolders = false))
        assertEquals(HyleTreeBodyAction.TOGGLE, hyleTreeBodyAction(true, true))
        assertEquals(HyleTreeBodyAction.SELECT, hyleTreeBodyAction(false, true))
        assertTrue(hyleTreeChevronIsTarget(true, false))
        assertFalse(hyleTreeChevronIsTarget(true, true))
        assertFalse(hyleTreeChevronIsTarget(false, false))
    }

    @Test fun `spoken label carries state and dimmed, never colour only`() {
        val row = flattenHyleTree(listOf(HyleTreeItem("f", "Station.kt", dimmed = true, spokenState = "added, staged")), emptySet()).single()
        assertEquals("Station.kt, added, staged, dimmed", hyleTreeSpokenLabel(row))
        val plain = flattenHyleTree(listOf(HyleTreeItem("f", "a.kt")), emptySet()).single()
        assertEquals("a.kt", hyleTreeSpokenLabel(plain))
    }

    // --- context menu ---
    @Test fun `keycaps only with hardware keyboard`() {
        val item = HyleContextMenuItem("c", "Copy", trailingKeycap = "Ctrl+C")
        assertTrue(shouldShowKeycaps(true)); assertFalse(shouldShowKeycaps(false))
        assertEquals("Ctrl+C", hyleMenuKeycapFor(item, true))
        assertNull(hyleMenuKeycapFor(item, false))
        assertNull(hyleMenuKeycapFor(item.copy(trailingKeycap = " "), true))
        assertNull(hyleMenuKeycapFor(HyleContextMenuItem("x", "X"), true))
    }

    @Test fun `keycap speech`() {
        val item = HyleContextMenuItem("c", "Copy", trailingKeycap = "Ctrl+C")
        assertEquals("Copy, shortcut Ctrl+C", hyleMenuSpokenLabel(item, true))
        assertEquals("Copy", hyleMenuSpokenLabel(item, false))
    }

    @Test fun `keycaps do not alter grouping`() {
        val a = listOf(
            HyleContextMenuItem("d", "Delete", destructive = true),
            HyleContextMenuItem("c", "Copy"),
        )
        val b = a.map { it.copy(trailingKeycap = "K") }
        assertEquals(planHyleContextMenu(a).map { it.item.id to it.separatorBefore }, planHyleContextMenu(b).map { it.item.id to it.separatorBefore })
    }

    @Test fun `menu height default keeps shipped 46, density uses A5`() {
        assertEquals(46.dp, hyleMenuRowHeight(null))
        assertEquals(48.dp, hyleMenuRowHeight(HyleDensity.TOUCH))
        assertEquals(34.dp, hyleMenuRowHeight(HyleDensity.POINTER))
    }

    // --- slash bar ---
    @Test fun `slash height null by default, raised to 48 minimum`() {
        assertNull(slashBarHeight(null))
        assertEquals(48.dp, slashBarHeight(36.dp))
        assertEquals(49.dp, slashBarHeight(49.dp))
        assertEquals(56.dp, slashBarHeight(56.dp))
    }

    @Test fun `seam run equals height times slope`() {
        assertEquals(22f * HyleSlope.SHARED, slashSeamRun(22f, HyleSlope.SHARED), 1e-6f)
        assertEquals(56f * HyleSeam.SLOPE, slashSeamRun(56f, HyleSeam.SLOPE), 1e-6f)
        assertEquals(0.2f, HyleSlope.SHARED, 0f)
    }

    // --- segmented toggle ---
    @Test fun `segment slants first middle last singleton`() {
        assertEquals(false to true, segmentSlants(0, 3))
        assertEquals(true to true, segmentSlants(1, 3))
        assertEquals(true to false, segmentSlants(2, 3))
        assertEquals(false to false, segmentSlants(0, 1))
        assertEquals(false to true, segmentSlants(0, 2))
        assertEquals(true to false, segmentSlants(1, 2))
    }
    @Test fun `segmented toggle height keeps shipped default and floors explicit values at 48`() {
        assertEquals(36.dp, segmentedToggleHeight(36.dp))
        assertEquals(48.dp, segmentedToggleHeight(40.dp))
        assertEquals(48.dp, segmentedToggleHeight(0.dp))
        assertEquals(48.dp, segmentedToggleHeight(48.dp))
        assertEquals(56.dp, segmentedToggleHeight(56.dp))
    }
}
