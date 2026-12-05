package com.asystemofcells.hyle.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.HyleMarkCanvas
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * Line-number gutter for soft-wrapped code (plan D5): the number on the first visual row of each
 * logical line and the drawn wrap mark ([HyleMark.WRAP_CONTINUATION]) on every continuation row, so
 * a wrapped line is never mistaken for a new one and no number is shown twice. The caller measures
 * the text and passes [layoutLineCounts] (visual rows per logical line, from
 * `TextLayoutResult.lineCount`); this composable never touches a layout. Every visual row is
 * [lineHeight] tall, which must equal the code text's line height. For a long file pass only the
 * visible slice with its [firstLineNumber].
 *
 * TalkBack gets one summary ("Line numbers, 12 lines, 3 wrapped rows"), not a row-by-row reading.
 * Row alignment with the text at font scales is NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HyleWrapGutter(
    layoutLineCounts: List<Int>,
    modifier: Modifier = Modifier,
    logicalLines: Int = layoutLineCounts.size,
    firstLineNumber: Int = 1,
    lineHeight: TextUnit = 18.sp,
    fontSize: TextUnit = 12.sp,
) {
    val c = LocalHyleColors.current
    val rows = remember(logicalLines, layoutLineCounts, firstLineNumber) { wrapGutterRows(logicalLines, layoutLineCounts, firstLineNumber) }
    val density = LocalDensity.current
    val rowHeight = with(density) { lineHeight.toDp() }
    val digits = gutterDigits(firstLineNumber + logicalLines - 1)
    val width = gutterWidthDp(digits, fontSize.value, markDp = 0f, paddingDp = 0f)
    Column(
        modifier.clearAndSetSemantics { contentDescription = wrapGutterSpoken(rows) },
    ) {
        for (row in rows) {
            Row(Modifier.height(rowHeight).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (row.continuation) {
                    Box(Modifier.width(width.dp), contentAlignment = Alignment.CenterEnd) {
                        HyleMarkCanvas(HyleMark.WRAP_CONTINUATION, c.textMid, null, size = 12.dp)
                    }
                } else {
                    Text(
                        row.number.toString(), Modifier.width(width.dp), color = c.textMid,
                        fontFamily = FontFamily.Monospace, fontSize = fontSize, textAlign = TextAlign.End, maxLines = 1,
                    )
                }
            }
        }
    }
}
