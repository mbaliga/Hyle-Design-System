package com.asystemofcells.hyle.cells

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * The line icons an app's chrome needs (add, close, search, speak…), so consumers stop typing
 * glyphs such as "✕", "＋" and "‹" into Text. One weight, round ends, a 24-unit box.
 * [HyleMark] stays the vocabulary for STATE; these are ACTIONS.
 */
enum class HyleGlyph(internal val path: String) {
    ADD("M12 5v14M5 12h14"),
    CLOSE("M6 6l12 12M18 6L6 18"),
    BACK("M14.5 5.5L8 12l6.5 6.5"),
    DOWN("M7 10l5 5 5-5"),
    UP("M7 14l5-5 5 5"),
    FORWARD("M9.5 5.5L16 12l-6.5 6.5"),
    SEND("M12 19V5M6 11l6-6 6 6"),
    STOP("M8 8h8v8H8z"),
    MIC("M12 4a2.5 2.5 0 0 1 2.5 2.5v5a2.5 2.5 0 0 1-5 0v-5A2.5 2.5 0 0 1 12 4zM6 11.5a6 6 0 0 0 12 0M12 17.5V21"),
    MIC_OFF("M12 4a2.5 2.5 0 0 1 2.5 2.5v5a2.5 2.5 0 0 1-5 0v-5A2.5 2.5 0 0 1 12 4zM6 11.5a6 6 0 0 0 12 0M12 17.5V21M4.5 4.5l15 15"),
    TALK("M5 10v4M9 7v10M13 4.5v15M17 8v8M21 10.5v3"),
    SPEAK("M5 10v4h3l4 3.5v-11L8 10zM15.5 9.5a4 4 0 0 1 0 5M18 7a7.5 7.5 0 0 1 0 10"),
    SEARCH("M10.5 5a5.5 5.5 0 1 1 0 11 5.5 5.5 0 0 1 0-11zM15 15l4.5 4.5"),
    MORE("M6 11.9v.2M12 11.9v.2M18 11.9v.2"),
    COPY("M9 9h10v10H9zM5 15V5h10"),
    UNDO("M9 6.5L4.5 11 9 15.5M4.5 11H14a4.5 4.5 0 0 1 0 9h-2.5"),
    REDO("M15 6.5l4.5 4.5-4.5 4.5M19.5 11H10a4.5 4.5 0 0 0 0 9h2.5"),
    RETRY("M19 12a7 7 0 1 1-2.2-5.1M19 4v4h-4"),
    INFO("M12 4a8 8 0 1 1 0 16 8 8 0 0 1 0-16zM12 11v5M12 8v.1"),
    DOCUMENT("M7 3.5h7l4 4V20.5H7zM14 3.5v4h4"),
    LOOP("M8 7h7a4 4 0 0 1 4 4v1M16 17H9a4 4 0 0 1-4-4v-1M16.5 9.5L19 12l2.5-2.5M7.5 14.5L5 12l-2.5 2.5"),
    PLAY("M8 5l11 7-11 7z"),
    EDIT("M5 19l1-4L16 5l3 3L9 18z"),
    DELETE("M5 7h14M10 7V5h4v2M7 7l1 12h8l1-12"),
    IMAGE("M4 5h16v14H4zM4 16l5-5 4 4 2-2 5 5M15.5 9v.1"),
    CAMERA("M4 8h4l1.5-2h5L16 8h4v11H4zM12 10.5a3 3 0 1 1 0 6 3 3 0 0 1 0-6z"),
    SOLID("M12 3.5l7.5 4.25v8.5L12 20.5l-7.5-4.25v-8.5zM12 12l7.5-4.25M12 12v8.5M12 12L4.5 7.750"),
    BOOKMARK("M7 4h10v16l-5-4-5 4z"),
    PAUSE("M9 6v12M15 6v12"),
    CHECK("M5 12.5l4.5 4.5L19 7.5"),
    FILTER("M4 7h16M7 12h10M10 17h4"),
    /** A trunk with two branches: a conversation that forks. */
    TREE("M7 4v16M7 9h6a4 4 0 0 0 4-4M7 15h6a4 4 0 0 1 4 4"),
    GLOBE("M12 4a8 8 0 1 1 0 16 8 8 0 0 1 0-16zM4 12h16M12 4c5 5 5 11 0 16M12 4c-5 5-5 11 0 16"),
    /** A nucleus and its cell walls: the map of an app whose rooms sit around a centre. */
    CELL("M12 3.5c5 0 8.5 3.5 8.5 8.5s-3.5 8.5-8.5 8.5S3.5 17 3.5 12 7 3.5 12 3.5zM12 3.5v5M12 15.5v5M3.5 12h5M15.5 12h5M12 8.5c2 0 3.5 1.5 3.5 3.5s-1.5 3.5-3.5 3.5S8.5 14 8.5 12 10 8.5 12 8.5z"),
}

/** Draws one [glyph]. Decorative by default: the control around it carries the spoken name.
 *  [solid] fills its outline: how a two-state action (a bookmark, a rating) shows that it is on. */
@Composable
fun HyleGlyphIcon(glyph: HyleGlyph, tint: Color, modifier: Modifier = Modifier, size: Dp = 22.dp, solid: Boolean = false) {
    val path = remember(glyph) { PathParser().parsePathString(glyph.path).toPath() }
    Canvas(modifier.size(size)) {
        val k = this.size.minDimension / 24f
        scale(k, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            val stroke = Stroke(width = if (glyph == HyleGlyph.MORE) 2.6f else 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (solid || glyph == HyleGlyph.STOP) drawPath(path, tint)
            drawPath(path, tint, style = stroke)
        }
    }
}

/** A round icon button with a full 48 dp target. [filled] gives it the capsule field's ground. */
@Composable
fun HyleGlyphButton(
    glyph: HyleGlyph,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = false,
    fill: Color? = null,
    tint: Color? = null,
    size: Dp = 48.dp,
    glyphSize: Dp = 22.dp,
    solid: Boolean = false,
) {
    val c = LocalHyleColors.current
    val haptics = rememberHyleHaptics()
    val ground = fill ?: if (filled) c.raised else Color.Transparent
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(ground)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                onClick = { haptics.tap(); onClick() },
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        HyleGlyphIcon(glyph, if (enabled) tint ?: c.textHigh else c.textDisabled, size = glyphSize, solid = solid)
    }
}
