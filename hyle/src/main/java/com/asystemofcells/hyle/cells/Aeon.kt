package com.asystemofcells.hyle.cells

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.error as semanticsError
import androidx.compose.ui.semantics.text as semanticsText
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.asystemofcells.hyle.component.hyleFieldText
import com.asystemofcells.hyle.component.hyleFieldHeight
import com.asystemofcells.hyle.component.resolve
import com.asystemofcells.hyle.tokens.HyleTokens
import com.asystemofcells.hyle.theme.LocalHyleColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.cos
import kotlin.math.sin
import com.asystemofcells.hyle.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.selected

/**
 * The Aeon component layer, built from the owner's Figma exports (geometry
 * measured off the selector-state SVGs and the Buttons sheet, dark-remapped):
 *
 * - Selector: label ABOVE the box (12/600), container with the Aeon signature
 *   slanted LEFT edge (~0.25 slope) and a 2dp accent bar inset at the RIGHT
 *   (present in every state), 4dp corners, a mandatory star riding the slant edge.
 * - Buttons: 6dp-radius rounded rects, 40dp tall — not M3 pills. Primary =
 *   violet fill (pressed = the darker ramp step); secondary = raised + hairline.
 *
 * Colours come from [LocalHyleColors] (runtime dark/light + accent), never raw
 * tokens, so the whole layer re-themes with the user's choice.
 */

// The slant ratio is NOT restated here any more. This file used to carry its own
// `FIELD_SLANT_RATIO = 0.25f // measured: 6px run over the 24px straight edge`, and
// Segments.kt a second `0.25f // same slope as HyleFieldShape`; both were ~8% shallow
// against HyleFieldShape's actual Figma transcription (65.1428 run / 240 rise =
// 0.271428, CellGeometry.kt:152-153). One slope, one place: [HyleSeam.SLOPE].

/** Shared height for every field-like Aeon control (inputs AND dropdowns), so they
 *  line up. Matches the 32px design box. */
internal val FIELD_MIN_HEIGHT = com.asystemofcells.hyle.component.HyleControlHeight

/** The Aeon selector silhouette now lives in CellGeometry.kt, transcribed exactly
 *  from the owner's export rather than approximated by a radius/slant formula. */

/** Mirror of HyleFieldShape: slant on the RIGHT edge (for left-side nav chips). */
internal object HyleRightSlantShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        if (size.width <= 0f || size.height <= 0f) return Outline.Generic(Path())
        // 4dp, NOT [HyleSeam.CORNER]'s 8dp: this is the field/nav-chip silhouette's
        // sibling, and HyleFieldShape's authored radius is 40 of the 320-unit canvas
        // (= h/8), which lands at ~4dp for a 32dp chip. A packed seam cell is the
        // softer register; a file-tab chip is not.
        val r = with(density) { 4.dp.toPx() }.coerceAtMost(size.height / 4f)
        // Same slope as every other seam, and — as in [HyleSegmentShape] — no 12dp
        // height cap: a cap makes the LEAN change with height, a second way for two
        // slants to stop being parallel alongside the mirroring fault recorded below.
        // Clamp against the WIDTH instead, which is the real degeneracy (a cell too
        // narrow to hold its own diagonal). At the 36dp both callers use — HyleNavChip
        // and HyleHeaderButton — the old cap never bound anyway, so this is purely the
        // 0.25 → 0.271428 correction: 9.00dp of run becomes 9.77dp.
        val slant = (size.height * HyleSeam.SLOPE).coerceAtMost((size.width - 2f * r).coerceAtLeast(0f))
        val len = kotlin.math.sqrt(slant * slant + size.height * size.height).coerceAtLeast(1f)
        val dx = r * slant / len
        val dy = r * size.height / len
        val w = size.width
        val h = size.height
        // The slanted edge leans the SAME "/" way as HyleFieldShape's. It used to be a
        // true mirror, which put the two chips' slants at opposing angles — the same
        // fault that produced V-shaped gaps in the seam grammar before HyleSegmentShape
        // was corrected. Every slant in Hyle is parallel; nothing mirrors.
        val path = Path().apply {
            moveTo(r, 0f)
            lineTo(w - r, 0f)
            quadraticBezierTo(w, 0f, w - dx, dy)
            lineTo(w - slant + dx, h - dy)
            quadraticBezierTo(w - slant, h, w - slant - r, h)
            lineTo(r, h)
            quadraticBezierTo(0f, h, 0f, h - r)
            lineTo(0f, r)
            quadraticBezierTo(0f, 0f, r, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

/** Room title: display weight, hard to the top-left, generous space beneath. */
@Composable
fun HyleTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        color = LocalHyleColors.current.textHigh,
        modifier = modifier.padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 16.dp),
    )
}

/** Label sits tight above the box. No asterisk here — the mandatory marker lives
 *  inside the field (right edge), so repeating it in the label is redundant. A screen
 *  reader hears the label on the control itself, so it is not read a second time here. */
@Composable
internal fun HyleLabelRow(label: String) {
    val c = LocalHyleColors.current
    Row(modifier = Modifier.clearAndSetSemantics {}.padding(start = FIELD_MIN_HEIGHT * 0.04f, bottom = FIELD_MIN_HEIGHT * 0.16f)) {
        Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontSize = hyleFieldText()), color = c.textHigh.copy(alpha = 0.8f))
    }
}

private val CapsuleBaseLight = Color(HyleTokens.Color.themeLightPane)
private val WashErrorLight = Color(HyleTokens.Color.themeLightWashSignal)
private val WashOkLight = Color(HyleTokens.Color.themeLightWashOk)

internal fun capsulePaint(
    c: com.asystemofcells.hyle.theme.HyleColors,
    glyph: FieldGlyph,
    wash: CapsuleWash,
    enabled: Boolean = true,
    chevrons: Boolean = false,
    flag: Painter? = null,
    ring: Color? = null,
    /** The tick circle's colour while the field still has focus (violet); null = the usual green. */
    checkColor: Color? = null,
): FieldPaint {
    val light = c.inset.luminance() >= 0.5f
    val washColor = when (wash) {
        CapsuleWash.None -> null
        CapsuleWash.Error -> if (light) WashErrorLight else c.error.copy(alpha = 0.38f)
        CapsuleWash.Ok -> if (light) WashOkLight else c.success.copy(alpha = 0.34f)
        CapsuleWash.Focus -> c.violet.copy(alpha = if (light) 0.26f else 0.34f)
    }
    return FieldPaint(
        base = if (light) CapsuleBaseLight else c.inset,
        wash = if (enabled) washColor else null,
        washFraction = when (wash) {
            CapsuleWash.Error -> FieldGeometry.WASH_ERROR
            CapsuleWash.Ok -> FieldGeometry.WASH_FOCUS
            else -> FieldGeometry.WASH_FOCUS
        },
        badge = if (light) Color.White else Color(HyleTokens.Color.themeDarkBadge),
        edge = Color(if (light) HyleTokens.Color.themeLightEdge else HyleTokens.Color.themeDarkEdge),
        glyph = glyph,
        glyphColor = when (glyph) {
            FieldGlyph.Alert -> Color(HyleTokens.Color.colorPaletteSignalDanger)
            FieldGlyph.Check -> checkColor ?: Color(HyleTokens.Color.colorPaletteSignalSuccess)
            FieldGlyph.Star -> c.violet
            else -> c.textMid
        },
        flag = flag,
        chevrons = chevrons,
        chevron = c.textMid,
        ring = ring,
    )
}

internal enum class CapsuleWash { None, Error, Ok, Focus }

/** The shared capsule: draws the owner's field silhouette ([drawHyleCapsule]) behind the content. */
internal fun Modifier.hyleContainer(paint: FieldPaint, line: Dp = Dp.Unspecified): Modifier =
    this.drawBehind { drawHyleCapsule(paint, if (line.isSpecified) line.toPx() else size.height) }

/** Room above the first line and below the last in a field that takes several. */
private val FIELD_LINE_PADDING = 10.dp

/**
 * Aeon selector: label above the box, slanted-edge container, accent bar at the
 * right, error caption beneath. States: empty/filled/disabled/error.
 */
@Composable
fun HyleField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "",
    modifier: Modifier = Modifier,
    mandatory: Boolean = false,
    enabled: Boolean = true,
    error: String? = null,
    /** Error ring and dot without a message line (the caller shows its own text). */
    isError: Boolean = false,
    /** Passed validation: green wash and a tick. Set only for fields that have a validator. */
    valid: Boolean = false,
    placeholder: String? = null,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: androidx.compose.foundation.text.KeyboardActions = androidx.compose.foundation.text.KeyboardActions.Default,
    supportingText: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    /** Applied to the editable node itself (test tags, semantics), not the wrapping column. */
    fieldModifier: Modifier = Modifier,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null,
) {
    val c = LocalHyleColors.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val caret = remember { FocusRequester() }
    val keys = LocalSoftwareKeyboardController.current
    val hasError = error != null || isError
    val ring = keyboardFocusRing(focused && enabled, c.violet)
    val paint = rememberCapsuleAnim(capsulePaint(
        c,
        glyph = when {
            !enabled -> FieldGlyph.Off
            hasError -> FieldGlyph.Alert
            valid -> FieldGlyph.Check
            mandatory && value.isEmpty() -> FieldGlyph.Star
            else -> FieldGlyph.Dot
        },
        wash = when {
            hasError -> CapsuleWash.Error
            // Accepted text keeps the focus colour (violet, tick included) until the field is left.
            valid && !focused -> CapsuleWash.Ok
            focused -> CapsuleWash.Focus
            else -> CapsuleWash.None
        },
        enabled = enabled,
        ring = ring,
        checkColor = if (focused) c.violet else null,
    ))
    // On error the typed value steps back so the message reads first, and stays readable; the message slides in.
    val valueColor by animateColorAsState(
        when {
            !enabled -> c.textDisabled
            hasError -> c.textMid
            else -> c.textHigh
        },
        tween(320), label = "hyleFieldValue",
    )
    val hintT by animateFloatAsState(if (error != null) 1f else 0f, tween(320), label = "hyleFieldHint")
    val lastError = remember { arrayOfNulls<String>(1) }
    if (error != null) lastError[0] = error
    val textSize = hyleFieldText()
    val hintSize = textSize * (FieldGeometry.HINT_H / FieldGeometry.TEXT_H)
    val tall = hyleFieldHeight()
    // A message too long for the space beside the value goes under the field, whole.
    var cut by remember(error, tall) { mutableStateOf(false) }
    val needed = stringResource(R.string.hyle_needed)
    val refused = stringResource(R.string.hyle_not_accepted)
    // On the field itself, where a screen reader lands.
    val told = Modifier.semantics {
        if (error != null) semanticsError(error) else if (isError) semanticsError(refused)
        if (mandatory && value.isEmpty()) stateDescription = needed
    }
    Column(modifier) {
        if (label.isNotBlank()) HyleLabelRow(label)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = tall)
                .hyleContainer(paint, if (singleLine) Dp.Unspecified else tall + 4.dp)
                // The badge is part of the field: a tap there starts typing too.
                .pointerInput(enabled) { if (enabled) detectTapGestures { caret.requestFocus(); keys?.show() } }
                // Text clears the status slot (1.08 pill heights from the left edge).
                // A second line needs room above and below it, or it runs into the capsule's ends.
                .padding(vertical = if (singleLine) 0.dp else FIELD_LINE_PADDING)
                .padding(start = tall * FieldGeometry.TEXT_START_H, end = tall * FieldGeometry.HINT_END_H),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = singleLine,
                maxLines = if (singleLine) 1 else 5,
                // Value and label read at 0.445 of the pill height (the owner's SVG).
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = valueColor,
                    fontSize = textSize,
                    fontFamily = fontFamily ?: MaterialTheme.typography.bodyLarge.fontFamily,
                ),
                cursorBrush = SolidColor(c.violet),
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                interactionSource = interaction,
                modifier = Modifier.fillMaxWidth().focusRequester(caret).then(told).then(fieldModifier),
                decorationBox = { inner ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            // The label, inside the field, so the two are one thing to a screen reader.
                            if (label.isNotBlank()) Box(Modifier.matchParentSize().semantics { semanticsText = AnnotatedString(label) })
                            if (value.isEmpty() && placeholder != null) {
                                Text(
                                    placeholder,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = textSize),
                                    color = c.textMid,
                                    maxLines = 1,
                                )
                            }
                            inner()
                        }
                        if (hintT > 0.001f && !cut) {
                            Text(
                                lastError[0].orEmpty(),
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = hintSize),
                                color = c.textHigh,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                onTextLayout = { if (it.hasVisualOverflow && error != null) cut = true },
                                modifier = Modifier
                                    .clearAndSetSemantics {}
                                    .padding(start = 8.dp)
                                    .widthIn(max = 180.dp)
                                    .graphicsLayer { alpha = hintT; translationX = (1f - hintT) * 8.dp.toPx() },
                            )
                        }
                        if (trailing != null) trailing()
                    }
                },
            )
        }
        if (error != null && cut) {
            Text(
                error,
                style = MaterialTheme.typography.bodyMedium,
                color = c.textHigh,
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics {}.padding(top = 6.dp, start = tall * FieldGeometry.TEXT_START_H),
            )
        }
        if (supportingText != null && error == null) {
            Text(
                supportingText,
                style = MaterialTheme.typography.labelSmall,
                color = c.textMid,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, start = 4.dp),
            )
        }
    }
}

/**
 * Aeon selector with a popover: tapping opens the list over the field so the field's frame (status badge and
 * chevron disc) stays where it is and the list scrolls through it. A short list stops at its ends; a long list
 * ([looped], on by default past nine items) wraps round. The row in the frame is the choice. Tap a row, tap the
 * frame, or press Enter to confirm; tap outside or press Back/Escape to cancel. The first row is [placeholder]
 * (choosing it clears the value: [onSelect] gets -1). [optionPainter] puts a small round picture (e.g. a flag)
 * beside each option; the focused one grows into the badge. [error] is said on the control and stands under it; a list
 * that is not [enabled] does not open.
 */
@Composable
fun HyleDropdownField(
    value: String,
    options: List<String>,
    onSelect: (Int) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    mandatory: Boolean = false,
    placeholder: String = stringResource(R.string.hyle_select),
    looped: Boolean = options.size > 9,
    optionPainter: (@Composable (Int) -> Painter?)? = null,
    enabled: Boolean = true,
    error: String? = null,
) = HyleSelectField(value, options, onSelect, label, modifier, mandatory, placeholder, looped, optionPainter, enabled, error)

/**
 * Aeon button (Buttons sheet). [HyleButtonStyle.CLASSIC] (default): 6dp corners, 40dp tall;
 * primary = violet fill, pressed steps down the ramp; secondary = raised fill with a hairline
 * edge. [HyleButtonStyle.FIELD] (opt-in): field-card with a leaning tick, 16dp radius, 48dp target.
 * All state resolution is the pure [resolveHyleButton]. [secondary] is superseded by [tone]
 * and only seeds its default. Disabled is DASHED + barred-circle glyph in FIELD, or in CLASSIC only
 * when [strongDisabled] is set (CLASSIC otherwise keeps its pre-W1b disabled look); pass [disabledReason] to replace the label with what blocks the action.
 * Render, press feel and focus ring are NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HyleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    secondary: Boolean = false,
    style: HyleButtonStyle = HyleButtonStyle.CLASSIC,
    tone: HyleButtonTone = if (secondary) HyleButtonTone.SECONDARY else HyleButtonTone.PRIMARY,
    glyph: HyleMark? = null,
    disabledReason: String? = null,
    strongDisabled: Boolean = false,
) {
    val c = LocalHyleColors.current
    val roles = com.asystemofcells.hyle.theme.LocalHyleRoles.current
    val haptics = com.asystemofcells.hyle.cells.rememberHyleHaptics()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val d = resolveHyleButton(style, tone, enabled, pressed, focused, glyph, strongDisabled)
    val field = style == HyleButtonStyle.FIELD
    val shape = if (field) RoundedCornerShape(com.asystemofcells.hyle.theme.HyleRadius.CARD) else RoundedCornerShape(6.dp)
    val fill = when (d.fill) {
        HyleButtonFill.ACCENT -> c.violet
        HyleButtonFill.ACCENT_PRESSED -> c.violetPressed
        HyleButtonFill.RAISED -> c.raised
        HyleButtonFill.INSET -> c.inset
        HyleButtonFill.NONE -> Color.Transparent
    }
    val content = when (d.labelRole) {
        HyleButtonLabelRole.ON_ACCENT -> c.onViolet
        HyleButtonLabelRole.HIGH -> c.textHigh
        HyleButtonLabelRole.MID -> c.textMid
        HyleButtonLabelRole.DISABLED -> c.textDisabled
        HyleButtonLabelRole.DANGER -> roles.dangerText
        HyleButtonLabelRole.WATCHED -> roles.cloudText
    }
    val line = when (d.borderLine) {
        HyleButtonLine.HAIRLINE -> c.hairline
        HyleButtonLine.MID -> c.textMid
        HyleButtonLine.DANGER -> roles.dangerText
        HyleButtonLine.WATCHED -> roles.cloudText
        null -> Color.Transparent
    }
    val label = hyleButtonLabel(text, enabled, disabledReason)
    val stateDesc = hyleButtonStateDescription(enabled, disabledReason)
    val tickShape = remember { com.asystemofcells.hyle.component.HyleSlantedSlab(2f) }
    Box(
        modifier = modifier
            .then(if (field) Modifier.minimumInteractiveComponentSize() else Modifier)
            .heightIn(min = 40.dp)
            .clip(shape)
            .background(fill)
            .drawBehind {
                if (d.borderStyle != HyleButtonBorder.NONE) {
                    val w = 1.dp.toPx()
                    drawRoundRect(
                        color = line,
                        topLeft = Offset(w / 2f, w / 2f),
                        size = Size(size.width - w, size.height - w),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(if (field) 16.dp.toPx() else 6.dp.toPx()),
                        style = Stroke(
                            width = w,
                            pathEffect = if (d.borderStyle == HyleButtonBorder.DASHED)
                                androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())) else null,
                        ),
                    )
                }
                if (d.focusRing) {
                    val w = 2.dp.toPx()
                    drawRoundRect(
                        color = c.violet,
                        topLeft = Offset(w / 2f, w / 2f),
                        size = Size(size.width - w, size.height - w),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(if (field) 16.dp.toPx() else 6.dp.toPx()),
                        style = Stroke(width = w),
                    )
                }
            }
            .semantics(mergeDescendants = true) {
                if (stateDesc != null) stateDescription = stateDesc
            }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = { haptics.tap(); onClick() },
            )
            .padding(horizontal = if (field) 14.dp else 18.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (field && d.tickRole != null) {
                Box(
                    Modifier
                        .width(5.dp)
                        .height(22.dp)
                        .clip(tickShape)
                        .background(d.tickRole.resolve(c, roles)),
                )
                Spacer(Modifier.width(10.dp))
            }
            if (d.glyph != null) {
                // Decorative: the label beside it already speaks.
                HyleMarkCanvas(d.glyph, content, null, size = HyleMarkSize.MEDIUM)
                Spacer(Modifier.width(8.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge, color = content, textAlign = TextAlign.Center)
        }
    }
}

/**
 * Aeon card: raised fill, hairline edge, 10dp corners — the box register for grouped content.
 * Optionally clickable/selectable (e.g. a picker row) — [onClick] makes it tappable, and
 * [selected] swaps the fill to a violet-dim tint with a violet border so a selected card reads
 * distinctly without touching hue outside the violet/cyan axis. [tone] (additive, default unchanged)
 * changes the edge: PENDING_DASHED is a dashed accent edge, WARNING / DANGER / CLOUD recolour it; a
 * tone never carries meaning alone, the caller adds the word (see [cardToneNeedsWord]).
 */
@Composable
fun HyleCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    tone: HyleCardTone = HyleCardTone.DEFAULT,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalHyleColors.current
    val roles = com.asystemofcells.hyle.theme.LocalHyleRoles.current
    val haptics = com.asystemofcells.hyle.cells.rememberHyleHaptics()
    val shape = RoundedCornerShape(10.dp)
    val edge = resolveHyleCardBorder(tone, selected)
    val edgeColour = hyleCardLineColour(edge.line, c, roles)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) c.violetDim else c.raised, shape)
            .hyleCardEdge(edge, edgeColour, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = { haptics.tap(); onClick() })
                } else {
                    Modifier
                },
            )
            .padding(14.dp),
        content = content,
    )
}

/** One entry in a [HyleTabBar]: a label and a small hand-drawn Canvas glyph, tinted by the bar. */
class HyleTabSpec(val label: String, val glyph: DrawScope.(tint: Color) -> Unit)

/**
 * The app's one fixed-width tab bar, in the **seam grammar** (the owner's designs are the
 * canonical reference, 2026-07-24): EVERY tab is its own cell, packed along parallel `/`
 * seams with a thin strip of ground between — no slash dividers, no strip; the cells
 * themselves are the structure. Selection is carried by the cell's fill (the violet-on-dim-
 * violet selection register, as chips/cards) AND the label/glyph tint — never hue alone; the
 * old 2dp underline is superseded by the fill. Tabs stay equal-weight and never scroll —
 * first built for [dev.fonebrew.ui.rooms.SettingsRoom]'s SettingsTabBar, consolidated here so
 * every screen with a small fixed set of top-level categories uses the same widget.
 * [trailing] is an optional fixed-width slot after the tabs (e.g. a filter-toggle icon) —
 * always reserve its space in the caller rather than conditionally including it, or the tabs
 * will visibly resize when it appears/disappears (the exact "tab bar jitter" bug this bar's
 * callers have already hit once).
 *
 * [position] is `"TOP"` or `"BOTTOM"` (matching every other string-enum preference in
 * [dev.fonebrew.data.SessionStore], e.g. `themeMode`) — it only flips the divider to the edge that
 * faces away from this bar's own content (top: divider below the tabs; bottom: divider above
 * them), so the bar reads correctly wherever it's placed. It does NOT move the bar within the
 * caller's layout — a room wanting its tab bar to sit at the screen's bottom edge, not just have
 * a bottom-facing divider, must place this composable last in its own Column (see
 * [dev.fonebrew.data.SessionStore.tabBarPositionFor] for the per-room-overridable preference each
 * caller should read to decide that placement).
 */
@Composable
fun HyleTabBar(
    tabs: List<HyleTabSpec>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    position: String = "TOP",
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = LocalHyleColors.current
    val haptics = com.asystemofcells.hyle.cells.rememberHyleHaptics()
    val tabRow: @Composable () -> Unit = {
        Row(
            Modifier.fillMaxWidth()
                .height(androidx.compose.foundation.layout.IntrinsicSize.Min)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Boxes overlap by (slant − seam gap) so the parallel `/` seams read as a
            // constant 3dp of ground. This used to be a Row with a hard-coded
            // `Arrangement.spacedBy((-9).dp)`, which only balanced because the slant was
            // capped at 12dp and every tab happened to be tall enough to hit the cap —
            // i.e. it was right for the wrong reason, and any change to the slope or the
            // cap opened a gap in every tab bar in the app. [HyleSeamRow] derives the
            // overlap from the MEASURED cell height instead, so a font-scale-grown bar
            // stays packed too.
            HyleSeamRow(
                modifier = Modifier.weight(1f).fillMaxHeight(),
            ) {
                tabs.forEachIndexed { i, tab ->
                    val on = i == selected
                    val tint = if (on) c.violet else c.textMid
                    // Every tab is a cell; outer edges of the group stay square-rounded,
                    // every seam toward a neighbour (or the trailing slot) is slanted.
                    val slantStart = i > 0
                    val slantEnd = i < tabs.lastIndex || trailing != null
                    val cellShape = HyleSegmentShape(slantStart = slantStart, slantEnd = slantEnd)
                    Column(
                        modifier = Modifier
                            .seamCell(slantStart = slantStart, slantEnd = slantEnd, weight = 1f)
                            .clip(cellShape)
                            .background(if (on) c.violetDim else c.raised, cellShape)
                            .selectable(on, role = Role.Tab) { haptics.tap(); onSelect(i) }
                            // Horizontal seam padding keeps the glyph+label centred in the
                            // PARALLELOGRAM, not in the box — a cell slanted on one side
                            // only (the first and last tabs) is not symmetric about its box.
                            .seamPadding(slantStart = slantStart, slantEnd = slantEnd)
                            .padding(vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    ) {
                        Canvas(Modifier.size(22.dp)) { tab.glyph(this, tint) }
                        Spacer(Modifier.height(5.dp))
                        Text(tab.label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
                    }
                }
            }
            trailing?.invoke()
        }
    }
    Column(modifier) {
        if (position == "BOTTOM") {
            HorizontalDivider()
            tabRow()
        } else {
            tabRow()
            HorizontalDivider()
        }
    }
}

/** Aeon chip: the selection register — violet on dim violet, 6dp corners. */
@Composable
fun HyleChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = LocalHyleColors.current
    val haptics = com.asystemofcells.hyle.cells.rememberHyleHaptics()
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .height(32.dp)
            .clip(shape)
            .background(if (selected) c.violetDim else Color.Transparent)
            .border(1.dp, if (selected) c.violet else c.hairline, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = { haptics.tap(); onClick() })
            .semantics { this.selected = selected }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = when {
                !enabled -> c.textDisabled
                selected -> c.violet
                else -> c.textMid
            },
            maxLines = 1,
        )
    }
}

/**
 * Aeon "candy" navigation chip: compact slant-edged button for the chat header.
 * [slantLeft] = slant on the left edge (Settings, right side of header — HyleFieldShape).
 * [slantLeft] = false → slant on the RIGHT edge (Chats/Back, left side — HyleRightSlantShape).
 */
@Composable
fun HyleNavChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    slantLeft: Boolean = true,
    contentDescription: String? = null,
) {
    val c = LocalHyleColors.current
    val haptics = com.asystemofcells.hyle.cells.rememberHyleHaptics()
    val shape = if (slantLeft) HyleFieldShape else HyleRightSlantShape
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(shape)
            .background(if (pressed) c.inset else c.raised, shape)
            .border(1.dp, c.hairline, shape)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = { haptics.tap(); onClick() })
            .padding(horizontal = 14.dp)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = c.textMid, maxLines = 1)
    }
}

/** Which glyph a [HyleHeaderButton] draws. */
enum class HeaderGlyph { ROOM_LEFT, SETTINGS }

/**
 * The chat header's corner buttons, per the owner's detailed mockups: a slant-edged slab
 * **filled with the accent** (owner-set — buttons, swipe affordances and selected text all
 * take the user's chosen accent), carrying stroked line-art in [HyleColors.onViolet].
 *
 * The slant mirrors across the header: the left button slants on its right edge, the right
 * button on its left, so the pair leans *into* the title between them rather than marching
 * in one direction. Both reuse the module's existing shapes, so they lean at the same slope
 * as every other slanted Hyle surface.
 */
@Composable
fun HyleHeaderButton(
    glyph: HeaderGlyph,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    slantLeft: Boolean = false,
) {
    val c = LocalHyleColors.current
    val haptics = rememberHyleHaptics()
    val shape = if (slantLeft) HyleFieldShape else HyleRightSlantShape
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(
        modifier = modifier
            .size(width = 44.dp, height = 36.dp)
            .clip(shape)
            .background(if (pressed) c.violetPressed else c.violet, shape)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = { haptics.tap(); onClick() })
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(18.dp)) {
            val w = size.width
            val h = size.height
            val sw = w * 0.10f
            val stroke = Stroke(width = sw, cap = StrokeCap.Round)
            fun line(x0: Float, y0: Float, x1: Float, y1: Float) =
                drawLine(c.onViolet, Offset(x0, y0), Offset(x1, y1), strokeWidth = sw, cap = StrokeCap.Round)

            when (glyph) {
                // An arrow travelling left into a wall: "the room parked off the left edge".
                HeaderGlyph.ROOM_LEFT -> {
                    line(w * 0.16f, h * 0.14f, w * 0.16f, h * 0.86f)
                    line(w * 0.38f, h * 0.50f, w * 0.88f, h * 0.50f)
                    line(w * 0.38f, h * 0.50f, w * 0.56f, h * 0.30f)
                    line(w * 0.38f, h * 0.50f, w * 0.56f, h * 0.70f)
                }
                // Gear: hub, rim, six spokes — same construction as the room glyphs.
                HeaderGlyph.SETTINGS -> {
                    val cx = w * 0.5f
                    val cy = h * 0.5f
                    val rOuter = w * 0.30f
                    drawCircle(c.onViolet, radius = rOuter, center = Offset(cx, cy), style = stroke)
                    drawCircle(c.onViolet, radius = w * 0.13f, center = Offset(cx, cy), style = stroke)
                    val inner = rOuter + w * 0.04f
                    val outer = rOuter + w * 0.16f
                    for (i in 0 until 6) {
                        val a = (i * 60.0) * (Math.PI / 180.0)
                        val ca = kotlin.math.cos(a).toFloat()
                        val sa = kotlin.math.sin(a).toFloat()
                        line(cx + inner * ca, cy + inner * sa, cx + outer * ca, cy + outer * sa)
                    }
                }
            }
        }
    }
}

/**
 * Generated monogram tile (brief §10): the clean-room family mark. Every model
 * gets one — bundling third-party brand art is deliberately avoided, so
 * unbranded models look exactly as finished as branded ones.
 */
@Composable
fun MonogramTile(name: String, modifier: Modifier = Modifier) {
    val c = LocalHyleColors.current
    val letter = name.firstOrNull { it.isLetter() }?.uppercase() ?: "?"
    Box(
        modifier = modifier
            .size(40.dp)
            .background(c.violetDim, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            letter,
            style = MaterialTheme.typography.titleMedium,
            color = c.violet,
        )
    }
}

/** Decodes a file to a bitmap off the main thread (no image library dependency). */
@Composable
fun FileImage(path: String, modifier: Modifier = Modifier) {
    val bmp by produceState<ImageBitmap?>(initialValue = null, path) {
        value = withContext(Dispatchers.IO) {
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            runCatching { BitmapFactory.decodeFile(path, opts)?.asImageBitmap() }.getOrNull()
        }
    }
    val image = bmp
    if (image != null) {
        Image(bitmap = image, contentDescription = null, modifier = modifier, contentScale = ContentScale.Fit)
    } else {
        Box(modifier) { Text("…", modifier = Modifier.padding(8.dp)) }
    }
}
