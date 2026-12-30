package com.asystemofcells.hyle.cells

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.theme.HyleRadius
import com.asystemofcells.hyle.theme.LocalHyleColors
import kotlinx.coroutines.delay

/**
 * One transient, non-failure notice ("Committed e4f5a6b, 3 files" with an optional Undo).
 * Failure is never a snackbar. The status is a [mark] AND a [word] (DEPARTURE from the plan:
 * the plan types this as `HyleStatusSpec`, which wave W1a introduces; this wave must not
 * depend on it, so the two plain fields stand in. Swap when W1a lands.)
 */
data class HyleSnackbarMessage(
    val mark: HyleMark,
    val word: String,
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
) {
    val hasAction: Boolean get() = actionLabel != null && onAction != null
}

/** 8000 ms when there is an action to reach, 4000 ms otherwise (plan B8: the files design, the superset). */
fun snackbarDurationMs(hasAction: Boolean): Long = if (hasAction) 8000L else 4000L

/** What is spoken: message, then the action label. e.g. "Committed e4f5a6b, 3 files. Undo". */
fun snackbarAnnouncement(msg: HyleSnackbarMessage): String =
    if (msg.hasAction) "${msg.message}. ${msg.actionLabel}" else msg.message

/** Reducer state. [token] changes on every [SnackbarEvent.Show] so a stale timer cannot dismiss a newer message. */
data class HyleSnackbarModel(val current: HyleSnackbarMessage? = null, val token: Long = 0L)

sealed interface SnackbarEvent {
    data class Show(val msg: HyleSnackbarMessage) : SnackbarEvent
    object ActionPressed : SnackbarEvent
    /** The timer started for [token] fired. Ignored if a newer message replaced that one. */
    data class Timeout(val token: Long) : SnackbarEvent
    object Dismiss : SnackbarEvent
}

/** Side effect for the caller to run once: invoke the action of the message that was just consumed. */
data class SnackbarReduction(val model: HyleSnackbarModel, val invoke: (() -> Unit)? = null)

/**
 * Pure, one-at-a-time reducer (no clock): a new message replaces the old one and bumps the
 * token (cancelling its timer); the action is consumed exactly once (pressing consumes the
 * message, so a second press is a no-op).
 */
fun reduceSnackbar(state: HyleSnackbarModel, event: SnackbarEvent): SnackbarReduction = when (event) {
    is SnackbarEvent.Show -> SnackbarReduction(HyleSnackbarModel(event.msg, state.token + 1))
    SnackbarEvent.ActionPressed -> {
        val cur = state.current
        if (cur == null) SnackbarReduction(state)
        else SnackbarReduction(state.copy(current = null), if (cur.hasAction) cur.onAction else null)
    }
    is SnackbarEvent.Timeout ->
        if (state.current != null && event.token == state.token) SnackbarReduction(state.copy(current = null))
        else SnackbarReduction(state)
    SnackbarEvent.Dismiss -> SnackbarReduction(state.copy(current = null))
}

/** Holder for the host. One message at a time. */
class HyleSnackbarState {
    private var model by mutableStateOf(HyleSnackbarModel())
    val current: HyleSnackbarMessage? get() = model.current
    internal val token: Long get() = model.token

    private fun dispatch(e: SnackbarEvent) {
        val r = reduceSnackbar(model, e)
        model = r.model
        r.invoke?.invoke()
    }

    fun show(msg: HyleSnackbarMessage) = dispatch(SnackbarEvent.Show(msg))
    fun dismiss() = dispatch(SnackbarEvent.Dismiss)
    internal fun actionPressed() = dispatch(SnackbarEvent.ActionPressed)
    internal fun timeout(token: Long) = dispatch(SnackbarEvent.Timeout(token))
}

/**
 * Docked host: the caller places it in layout above the footer, never over a row; Hyle does
 * not float it. Polite live region, does not take focus. Placement with the IME up and the
 * gesture inset is NEEDS-DEVICE-VALIDATION.
 */
@Composable
fun HyleSnackbarHost(state: HyleSnackbarState, modifier: Modifier = Modifier) {
    val msg = state.current ?: return
    val token = state.token
    // The phone's own "time to take action" setting lengthens it, for whoever needs longer to read or to reach Undo.
    val access = LocalAccessibilityManager.current
    LaunchedEffect(token) {
        val ms = snackbarDurationMs(msg.hasAction)
        delay(access?.calculateRecommendedTimeoutMillis(ms, containsIcons = true, containsText = true, containsControls = msg.hasAction) ?: ms)
        state.timeout(token)
    }
    val c = LocalHyleColors.current
    val shape = RoundedCornerShape(HyleRadius.CARD)
    val spoken = snackbarAnnouncement(msg)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.raised, shape)
            .border(1.dp, c.hairline, shape)
            .heightIn(min = 48.dp)
            .padding(horizontal = 14.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The announcement is the message (+ action); mark and word are visible but not re-read.
        HyleMarkCanvas(msg.mark, c.textHigh, null)
        Spacer(Modifier.width(8.dp))
        Text(msg.word, style = MaterialTheme.typography.labelMedium, color = c.textHigh,
            modifier = Modifier.clearAndSetSemantics {})
        Spacer(Modifier.width(10.dp))
        Text(msg.message, style = MaterialTheme.typography.bodyMedium, color = c.textHigh,
            modifier = Modifier.weight(1f).semantics { contentDescription = spoken })
        if (msg.hasAction) {
            Text(
                msg.actionLabel!!,
                style = MaterialTheme.typography.labelLarge,
                color = c.violet,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Button, onClick = { state.actionPressed() })
                    .padding(horizontal = 8.dp, vertical = 12.dp),
            )
        }
    }
}
