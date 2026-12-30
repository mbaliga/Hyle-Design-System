package com.asystemofcells.hyle.cells

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.component.HyleCheckState
import com.asystemofcells.hyle.component.HyleCheckbox
import com.asystemofcells.hyle.component.HyleTypedConfirmField
import com.asystemofcells.hyle.component.HyleTypedMatch
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * The one confirmation anatomy (plan C6): title, body, optional facts, optional gate, then the
 * answers in the fixed order of [planHyleConfirm] (safe first and filled with the initial focus,
 * optional neutral, risky last, outlined, glyphed). Back / Esc / tapping the ground answers SAFE.
 * Built on [HyleFocusLens], so the host decides where the lens grows from.
 *
 * [layout] is [HyleConfirmLayout.STACKED] (full-width buttons, phones, portrait and landscape)
 * unless docked. The gate (tick or typed phrase) keeps the risky button disabled, with its
 * reason as the button text, until met. State of the gate is held here and resets each time the
 * dialog is shown.
 *
 * Needs a device: scrim legibility, IME with the typed gate, focus restoration to the summoning
 * control, the back gesture. Initial focus is requested on the safe button (best effort).
 */
@Composable
fun HyleConfirmDialog(
    spec: HyleConfirmSpec,
    onSafe: () -> Unit,
    onRisky: () -> Unit,
    modifier: Modifier = Modifier,
    onNeutral: () -> Unit = {},
    layout: HyleConfirmLayout = HyleConfirmLayout.STACKED,
    visible: Boolean = true,
) {
    HyleFocusLens(
        visible = visible,
        onDismiss = onSafe,
        modifier = modifier,
    ) {
        // Large text and long names can be taller than the phone: the answers are then reached by scrolling.
        Column(Modifier.verticalScroll(rememberScrollState())) { HyleConfirmContent(spec, onSafe, onNeutral, onRisky, layout) }
    }
}

/** The dialog's content without the lens host, so a probe or another host can place it. */
@Composable
fun HyleConfirmContent(
    spec: HyleConfirmSpec,
    onSafe: () -> Unit,
    onNeutral: () -> Unit,
    onRisky: () -> Unit,
    layout: HyleConfirmLayout = HyleConfirmLayout.STACKED,
) {
    val c = LocalHyleColors.current
    var ticked by rememberSaveable(spec) { mutableStateOf(false) }
    var typed by rememberSaveable(spec) { mutableStateOf("") }
    var match by rememberSaveable(spec) { mutableStateOf(HyleTypedMatch.EMPTY) }
    val gate = spec.gate
    val satisfied = when (gate?.kind) {
        null -> true
        HyleConfirmGateKind.TICK -> ticked
        HyleConfirmGateKind.TYPED -> match == HyleTypedMatch.MATCH
    }
    val plan = planHyleConfirm(spec, satisfied, docked = layout == HyleConfirmLayout.SIDE_BY_SIDE)
    val focus = remember { FocusRequester() }
    LaunchedEffect(spec) { runCatching { focus.requestFocus() } }

    Column(
        Modifier
            .fillMaxWidth()
            .semantics {
                paneTitle = spec.title
                isTraversalGroup = true
            },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Body is read before the actions (traversal order = composition order).
        HyleLensHeading(spec.title, spec.body)
        if (spec.facts.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                spec.facts.forEach { fact ->
                    Text(fact, style = MaterialTheme.typography.bodySmall, color = c.textMid)
                }
            }
        }
        if (gate != null) {
            when (gate.kind) {
                HyleConfirmGateKind.TICK -> HyleCheckbox(
                    state = if (ticked) HyleCheckState.CHECKED else HyleCheckState.UNCHECKED,
                    onToggle = { ticked = !ticked },
                    label = gate.label,
                )
                HyleConfirmGateKind.TYPED -> HyleTypedConfirmField(
                    expected = gate.expected.orEmpty(),
                    value = typed,
                    onValueChange = { typed = it },
                    onMatchChange = { match = it },
                    label = gate.label,
                )
            }
        }
        val buttons: @Composable (Modifier) -> Unit = { weightless ->
            plan.buttons.forEach { b ->
                val click = when (b.role) {
                    HyleConfirmRole.SAFE -> onSafe
                    HyleConfirmRole.NEUTRAL -> onNeutral
                    HyleConfirmRole.RISKY -> onRisky
                }
                HyleButton(
                    text = b.label,
                    onClick = click,
                    modifier = weightless
                        .then(if (b.initialFocus) Modifier.focusRequester(focus) else Modifier)
                        .then(if (b.enabled) Modifier.semantics(mergeDescendants = true) { contentDescription = b.spoken } else Modifier),
                    enabled = b.enabled,
                    style = HyleButtonStyle.FIELD,
                    tone = b.tone,
                    glyph = b.glyph,
                    disabledReason = b.disabledReason,
                )
            }
        }
        when (plan.layout) {
            HyleConfirmLayout.STACKED -> Column(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) { buttons(Modifier.fillMaxWidth()) }
            HyleConfirmLayout.SIDE_BY_SIDE -> Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) { buttons(Modifier.weight(1f, fill = false)) }
        }
    }
}
