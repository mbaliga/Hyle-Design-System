package com.asystemofcells.hyle.component

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import com.asystemofcells.hyle.theme.LocalHyleColors

/** [text] with the characters at [positions] emphasised: bold, underlined and in [accent]. Three channels, so no hue-only match. */
fun hyleMatchAnnotated(text: String, positions: List<Int>, accent: Color): AnnotatedString =
    buildAnnotatedString {
        for (seg in matchSegments(text, positions)) {
            if (seg.matched) withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)) { append(seg.text) }
            else append(seg.text)
        }
    }

/**
 * A name with its matched characters emphasised (plan D5; files `MatchText`). Not interactive; plain
 * text to TalkBack (the emphasis is visual only, as the design says). Deviation: the design draws a
 * 2 px underline, but `TextDecoration.Underline` has no thickness parameter, so the platform
 * underline is used; the look is NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HyleMatchText(
    text: String,
    positions: List<Int>,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = LocalHyleColors.current.textHigh,
    accent: Color = LocalHyleColors.current.violet,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
) {
    Text(hyleMatchAnnotated(text, positions, accent), modifier, color = color, style = style, maxLines = maxLines, overflow = overflow)
}
